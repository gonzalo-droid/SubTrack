package com.gondroid.subtrack.domain.repository

import com.gondroid.subtrack.core.result.AppResult

import com.gondroid.subtrack.domain.model.SignInCredential
import com.gondroid.subtrack.domain.model.SignInProvider
import com.gondroid.subtrack.domain.model.User

interface AuthRepository {
    /** Signs in with the Google or Apple account the user picked. */
    suspend fun signIn(credential: SignInCredential): AppResult<User>

    /** How the current account signs in, or null when signed out. */
    fun signInProvider(): SignInProvider?

    /** Ends the session and clears this device; the account data stays in the cloud. */
    suspend fun signOut(): AppResult<Unit>

    /**
     * Deletes the account, its cloud data and this device's data. [credential] is a fresh sign-in
     * with the account's provider: Firebase requires a recent login before deleting an account.
     */
    suspend fun deleteAccount(credential: SignInCredential): AppResult<Unit>
}
