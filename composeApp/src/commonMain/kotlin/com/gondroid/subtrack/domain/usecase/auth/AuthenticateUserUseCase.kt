package com.gondroid.subtrack.domain.usecase.auth

import com.gondroid.subtrack.core.result.AppResult

import com.gondroid.subtrack.domain.model.SignInCredential
import com.gondroid.subtrack.domain.model.User
import com.gondroid.subtrack.domain.repository.AuthRepository

class AuthenticateUserUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(credential: SignInCredential): AppResult<User> = repository.signIn(credential)
}
