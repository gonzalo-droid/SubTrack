package com.gondroid.subtrack.domain.usecase.auth

import com.gondroid.subtrack.domain.model.SignInProvider
import com.gondroid.subtrack.domain.repository.AuthRepository

class GetSignInProviderUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): SignInProvider? = repository.signInProvider()
}
