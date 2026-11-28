package com.gondroid.subtrack.platform

import com.gondroid.subtrack.domain.model.SignInCredential
import com.gondroid.subtrack.domain.model.SignInProvider

/** The signed-in account as Firebase Auth reports it. */
data class AuthUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val phone: String?,
    val photoUrl: String?,
    /** Account creation time in epoch milliseconds, when Firebase knows it. */
    val createdAt: Long?
)

/** Firebase Auth, implemented with the native SDK on each platform (PLT-02). */
interface AuthBridge {
    /** The uid kept by the SDK from an earlier run, or null when signed out. */
    fun currentUserId(): String?

    /** The provider of the signed-in account, or null when signed out. */
    fun currentProvider(): SignInProvider?

    suspend fun signIn(credential: SignInCredential): AuthUser

    /** Firebase only deletes an account after a recent sign-in. */
    suspend fun reauthenticate(credential: SignInCredential)

    suspend fun signOut()

    /** [credential] is the fresh sign-in from [reauthenticate]; an Apple one also revokes the Apple token. */
    suspend fun deleteCurrentUser(credential: SignInCredential)
}
