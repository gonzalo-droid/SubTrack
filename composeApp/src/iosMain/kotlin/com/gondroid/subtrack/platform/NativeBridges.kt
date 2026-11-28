package com.gondroid.subtrack.platform

/**
 * PLT-02: Firebase and Google Sign-In only exist as Swift packages, so Swift implements these
 * interfaces (iosApp/iosApp/FirebaseBridges.swift) and hands them to [com.gondroid.subtrack.di.initKoinIos].
 * Data crosses as JSON strings to avoid NSNumber/Bool ambiguity; errors as their message.
 */
interface FirestoreNativeBridge {
    /** [completion] gets the document as a JSON object, null JSON when it does not exist, or an error. */
    fun getDocument(path: String, completion: (json: String?, error: String?) -> Unit)

    /** [completion] gets `{"<docId>": {...}, ...}` with every document of the collection, or an error. */
    fun listCollection(path: String, completion: (json: String?, error: String?) -> Unit)

    /** [writesJson] is `[{"op":"set","path":"…","data":{…}}, {"op":"delete","path":"…"}]`, applied as one batch. */
    fun commit(writesJson: String, completion: (error: String?) -> Unit)
}

interface AuthNativeBridge {
    fun currentUserId(): String?

    /** Firebase's provider id of the signed-in account ("google.com", "apple.com"), or null. */
    fun currentProviderId(): String?

    /** [completion] gets the signed-in user as JSON (uid, displayName, email, phone, photoUrl, createdAt) or an error. */
    fun signInWithGoogle(idToken: String, accessToken: String, completion: (userJson: String?, error: String?) -> Unit)

    /** Like [signInWithGoogle]; [fullName] is saved as the display name when Firebase has none. */
    fun signInWithApple(idToken: String, rawNonce: String, fullName: String?, completion: (userJson: String?, error: String?) -> Unit)

    fun reauthenticate(idToken: String, accessToken: String, completion: (error: String?) -> Unit)

    fun reauthenticateWithApple(idToken: String, rawNonce: String, completion: (error: String?) -> Unit)

    fun signOut(completion: (error: String?) -> Unit)

    /** With an Apple [appleAuthorizationCode], revokes the Apple token before deleting the user. */
    fun deleteCurrentUser(appleAuthorizationCode: String?, completion: (error: String?) -> Unit)
}

interface AppleSignInNativeBridge {
    /**
     * Shows Apple's sign-in sheet. [completion] gets the identity token, the raw nonce, the name
     * (first sign-in only) and the authorization code; an error; or all nulls when the user cancels.
     */
    fun requestSignIn(
        completion: (idToken: String?, rawNonce: String?, fullName: String?, authorizationCode: String?, error: String?) -> Unit
    )

    /** Apple's own "Sign in with Apple" button ([onTap] runs on tap), white style for the dark onboarding. */
    fun makeButton(onTap: () -> Unit): platform.UIKit.UIView
}

interface GoogleSignInNativeBridge {
    /**
     * Shows Google's account picker. [completion] gets both tokens, an error, or all nulls when
     * the user cancels.
     */
    fun signIn(completion: (idToken: String?, accessToken: String?, error: String?) -> Unit)
}
