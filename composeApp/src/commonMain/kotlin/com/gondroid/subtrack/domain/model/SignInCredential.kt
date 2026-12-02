package com.gondroid.subtrack.domain.model

/** What a sign-in sheet returns, handed to Firebase Auth. */
sealed interface SignInCredential {
    /** Android only gets the [idToken]; iOS also gets an [accessToken], which Firebase needs there. */
    data class Google(val idToken: String, val accessToken: String? = null) : SignInCredential

    /**
     * Sign in with Apple (iOS only). [rawNonce] is the nonce whose hash went in the request; Apple
     * shares [fullName] only on the first sign-in; [authorizationCode] lets Firebase revoke the
     * Apple token when the account is deleted (App Store guideline 5.1.1(v)).
     */
    data class Apple(
        val idToken: String,
        val rawNonce: String,
        val fullName: String? = null,
        val authorizationCode: String? = null
    ) : SignInCredential
}

/** The provider of the signed-in account; account deletion asks for a fresh sign-in with it. */
enum class SignInProvider { GOOGLE, APPLE }
