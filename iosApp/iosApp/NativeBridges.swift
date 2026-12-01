import AuthenticationServices
import CryptoKit
import Foundation
import UIKit
import ComposeApp
import FirebaseAuth
import FirebaseCore
import FirebaseFirestore
import GoogleSignIn

// PLT-02: the Firebase and Google Sign-In SDKs only exist as Swift packages, so these classes implement the
// Kotlin interfaces in composeApp/src/iosMain/.../platform/NativeBridges.kt. Data crosses as JSON strings.

/// Without GoogleService-Info.plist Firebase is not configured; calling it would crash, so the bridges fail softly.
private var firebaseReady: Bool { FirebaseApp.app() != nil }
private let notConfigured = "Firebase is not configured: GoogleService-Info.plist is missing"

/// Error text for Kotlin; connectivity errors get the "network:" prefix IosFirebase.kt maps to DataError.Network.
private func describe(_ error: Error) -> String {
    let ns = error as NSError
    let offline = ns.domain == NSURLErrorDomain
        || (ns.domain == AuthErrorDomain && ns.code == AuthErrorCode.networkError.rawValue)
        || (ns.domain == FirestoreErrorDomain && ns.code == FirestoreErrorCode.unavailable.rawValue)
    return (offline ? "network:" : "") + ns.localizedDescription
}

private func jsonString(_ object: Any) -> String? {
    guard JSONSerialization.isValidJSONObject(object),
          let data = try? JSONSerialization.data(withJSONObject: object) else { return nil }
    return String(data: data, encoding: .utf8)
}

final class FirestoreBridge: FirestoreNativeBridge {
    private var db: Firestore { Firestore.firestore() }

    func getDocument(path: String, completion: @escaping (String?, String?) -> Void) {
        guard firebaseReady else { return completion(nil, notConfigured) }
        db.document(path).getDocument { snapshot, error in
            if let error { return completion(nil, describe(error)) }
            guard let snapshot, snapshot.exists else { return completion(nil, nil) }
            completion(jsonString(snapshot.data() ?? [:]) ?? "{}", nil)
        }
    }

    func listCollection(path: String, completion: @escaping (String?, String?) -> Void) {
        guard firebaseReady else { return completion(nil, notConfigured) }
        db.collection(path).getDocuments { snapshot, error in
            if let error { return completion(nil, describe(error)) }
            var documents: [String: Any] = [:]
            snapshot?.documents.forEach { documents[$0.documentID] = $0.data() }
            completion(jsonString(documents) ?? "{}", nil)
        }
    }

    func commit(writesJson: String, completion: @escaping (String?) -> Void) {
        guard firebaseReady else { return completion(notConfigured) }
        guard let data = writesJson.data(using: .utf8),
              let writes = (try? JSONSerialization.jsonObject(with: data)) as? [[String: Any]] else {
            return completion("Invalid writes")
        }
        let batch = db.batch()
        for write in writes {
            guard let path = write["path"] as? String else { continue }
            let document = db.document(path)
            if write["op"] as? String == "delete" {
                batch.deleteDocument(document)
            } else if let fields = write["data"] as? [String: Any] {
                batch.setData(fields, forDocument: document)
            }
        }
        batch.commit { error in completion(error.map(describe)) }
    }
}

final class FirebaseAuthBridge: AuthNativeBridge {
    func currentUserId() -> String? { firebaseReady ? Auth.auth().currentUser?.uid : nil }

    func currentProviderId() -> String? {
        guard firebaseReady, let user = Auth.auth().currentUser else { return nil }
        let providers = user.providerData.map(\.providerID)
        return providers.contains("apple.com") ? "apple.com" : (providers.first ?? user.providerID)
    }

    func signInWithGoogle(idToken: String, accessToken: String, completion: @escaping (String?, String?) -> Void) {
        signIn(with: GoogleAuthProvider.credential(withIDToken: idToken, accessToken: accessToken), fullName: nil, completion: completion)
    }

    func signInWithApple(idToken: String, rawNonce: String, fullName: String?, completion: @escaping (String?, String?) -> Void) {
        let credential = OAuthProvider.appleCredential(withIDToken: idToken, rawNonce: rawNonce, fullName: nil)
        signIn(with: credential, fullName: fullName, completion: completion)
    }

    private func signIn(with credential: AuthCredential, fullName: String?, completion: @escaping (String?, String?) -> Void) {
        guard firebaseReady else { return completion(nil, notConfigured) }
        Auth.auth().signIn(with: credential) { result, error in
            if let error { return completion(nil, describe(error)) }
            guard let user = result?.user else { return completion(nil, "Firebase returned no user") }
            // Apple shares the name only on the first sign-in: keep it in the Firebase profile
            if user.displayName == nil, let fullName, !fullName.isEmpty {
                let change = user.createProfileChangeRequest()
                change.displayName = fullName
                change.commitChanges(completion: nil)
            }
            var json: [String: Any] = ["uid": user.uid]
            json["displayName"] = user.displayName ?? fullName
            json["email"] = user.email
            json["phone"] = user.phoneNumber
            json["photoUrl"] = user.photoURL?.absoluteString
            if let created = user.metadata.creationDate { json["createdAt"] = Int64(created.timeIntervalSince1970 * 1000) }
            completion(jsonString(json), nil)
        }
    }

    func reauthenticate(idToken: String, accessToken: String, completion: @escaping (String?) -> Void) {
        reauthenticate(with: GoogleAuthProvider.credential(withIDToken: idToken, accessToken: accessToken), completion: completion)
    }

    func reauthenticateWithApple(idToken: String, rawNonce: String, completion: @escaping (String?) -> Void) {
        reauthenticate(with: OAuthProvider.appleCredential(withIDToken: idToken, rawNonce: rawNonce, fullName: nil), completion: completion)
    }

    private func reauthenticate(with credential: AuthCredential, completion: @escaping (String?) -> Void) {
        guard firebaseReady else { return completion(notConfigured) }
        guard let user = Auth.auth().currentUser else { return completion("No signed-in user") }
        user.reauthenticate(with: credential) { _, error in completion(error.map(describe)) }
    }

    func signOut(completion: @escaping (String?) -> Void) {
        guard firebaseReady else { return completion(notConfigured) }
        do {
            try Auth.auth().signOut()
            GIDSignIn.sharedInstance.signOut()
            completion(nil)
        } catch {
            completion(describe(error))
        }
    }

    func deleteCurrentUser(appleAuthorizationCode: String?, completion: @escaping (String?) -> Void) {
        guard firebaseReady else { return completion(notConfigured) }
        guard let user = Auth.auth().currentUser else { return completion("No signed-in user") }
        let delete = { user.delete { error in completion(error.map(describe)) } }
        // App Store guideline 5.1.1(v): deleting an Apple account also revokes its token
        guard let appleAuthorizationCode else { return delete() }
        Auth.auth().revokeToken(withAuthorizationCode: appleAuthorizationCode) { error in
            // The cloud data is already gone here: a failed revocation must not leave the account half deleted
            if let error { print("Apple token revocation failed: \(describe(error))") }
            delete()
        }
    }
}

final class GoogleSignInBridge: GoogleSignInNativeBridge {
    func signIn(completion: @escaping (String?, String?, String?) -> Void) {
        guard GIDSignIn.sharedInstance.configuration != nil else {
            return completion(nil, nil, "Google Sign-In is not configured: GoogleService-Info.plist is missing")
        }
        guard let presenter = Self.topViewController() else { return completion(nil, nil, "No window to present from") }
        GIDSignIn.sharedInstance.signIn(withPresenting: presenter) { result, error in
            if let error = error as NSError? {
                // Closing the picker is not an error for the app
                if error.domain == kGIDSignInErrorDomain && error.code == GIDSignInError.canceled.rawValue {
                    return completion(nil, nil, nil)
                }
                return completion(nil, nil, describe(error))
            }
            guard let user = result?.user, let idToken = user.idToken?.tokenString else {
                return completion(nil, nil, "Google returned no token")
            }
            completion(idToken, user.accessToken.tokenString, nil)
        }
    }

    private static func topViewController() -> UIViewController? {
        var top = keyWindow()?.rootViewController
        while let presented = top?.presentedViewController { top = presented }
        return top
    }
}

private func keyWindow() -> UIWindow? {
    UIApplication.shared.connectedScenes
        .compactMap { $0 as? UIWindowScene }
        .flatMap { $0.windows }
        .first { $0.isKeyWindow }
}

/// Sign in with Apple (App Store guideline 4.8). Firebase checks the identity token against the SHA-256 of the nonce.
final class AppleSignInBridge: NSObject, AppleSignInNativeBridge, ASAuthorizationControllerDelegate,
    ASAuthorizationControllerPresentationContextProviding {
    private var pending: ((String?, String?, String?, String?, String?) -> Void)?
    private var rawNonce = ""

    func requestSignIn(completion: @escaping (String?, String?, String?, String?, String?) -> Void) {
        pending = completion
        rawNonce = Self.randomNonce()
        let request = ASAuthorizationAppleIDProvider().createRequest()
        request.requestedScopes = [.fullName, .email]
        request.nonce = SHA256.hash(data: Data(rawNonce.utf8)).map { String(format: "%02x", $0) }.joined()
        let controller = ASAuthorizationController(authorizationRequests: [request])
        controller.delegate = self
        controller.presentationContextProvider = self
        controller.performRequests()
    }

    func makeButton(onTap: @escaping () -> Void) -> UIView {
        let button = ASAuthorizationAppleIDButton(authorizationButtonType: .continue, authorizationButtonStyle: .white)
        button.cornerRadius = 12
        button.addAction(UIAction { _ in onTap() }, for: .touchUpInside)
        return button
    }

    func presentationAnchor(for controller: ASAuthorizationController) -> ASPresentationAnchor {
        keyWindow() ?? ASPresentationAnchor()
    }

    func authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization authorization: ASAuthorization) {
        guard let credential = authorization.credential as? ASAuthorizationAppleIDCredential,
              let tokenData = credential.identityToken, let idToken = String(data: tokenData, encoding: .utf8) else {
            return finish(nil, nil, nil, nil, "Apple returned no identity token")
        }
        let name = credential.fullName.map { PersonNameComponentsFormatter().string(from: $0) }.flatMap { $0.isEmpty ? nil : $0 }
        let code = credential.authorizationCode.flatMap { String(data: $0, encoding: .utf8) }
        finish(idToken, rawNonce, name, code, nil)
    }

    func authorizationController(controller: ASAuthorizationController, didCompleteWithError error: Error) {
        // Closing the sheet is not an error for the app
        if (error as? ASAuthorizationError)?.code == .canceled { return finish(nil, nil, nil, nil, nil) }
        finish(nil, nil, nil, nil, describe(error))
    }

    private func finish(_ idToken: String?, _ nonce: String?, _ name: String?, _ code: String?, _ error: String?) {
        let completion = pending
        pending = nil
        completion?(idToken, nonce, name, code, error)
    }

    private static func randomNonce(length: Int = 32) -> String {
        let charset = Array("0123456789ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz-._")
        var generator = SystemRandomNumberGenerator()
        return String((0..<length).map { _ in charset[Int(generator.next() % UInt64(charset.count))] })
    }
}
