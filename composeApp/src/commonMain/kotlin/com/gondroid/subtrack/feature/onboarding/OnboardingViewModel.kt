package com.gondroid.subtrack.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.subtrack.core.preferences.UsageRole
import com.gondroid.subtrack.core.preferences.UserPreferences
import com.gondroid.subtrack.core.result.AppResult
import com.gondroid.subtrack.core.result.DataError
import com.gondroid.subtrack.core.result.onFailure
import com.gondroid.subtrack.core.result.onSuccess
import com.gondroid.subtrack.core.util.logError
import com.gondroid.subtrack.domain.model.SignInCredential
import com.gondroid.subtrack.domain.model.User
import com.gondroid.subtrack.domain.usecase.auth.AuthenticateUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ── Step enum ────────────────────────────────────────────────────────────────

/** Welcome → sign in → how the user will use the app; the role then opens the create wizard. */
enum class OnboardingStep { WELCOME, AUTH, ROLE }

// ── Auth state ────────────────────────────────────────────────────────────────

sealed interface AuthState {
    data object Idle : AuthState
    data object Authenticating : AuthState
    data class Authenticated(val user: User) : AuthState
    /** The UI explains [error] (no connection or generic); the cause goes to the log. */
    data class Error(val error: DataError) : AuthState
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

class OnboardingViewModel(
    private val authenticateUser: AuthenticateUserUseCase,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _currentStep = MutableStateFlow(OnboardingStep.WELCOME)
    val currentStep: StateFlow<OnboardingStep> = _currentStep.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /**
     * Back to the first step. This ViewModel lives as long as the Activity, so after a sign-out
     * the onboarding would otherwise reopen on its last screen.
     */
    fun restart() {
        _currentStep.value = OnboardingStep.WELCOME
        _authState.value = AuthState.Idle
    }

    fun goToAuth() {
        _currentStep.value = OnboardingStep.AUTH
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    fun signIn(credential: SignInCredential) = authenticate { authenticateUser(credential) }

    /** The sign-in sheet failed before reaching Firebase (no Google account, no network...). */
    fun onSignInSheetFailed() {
        _authState.value = AuthState.Error(DataError.Unknown("Sign-in sheet failed"))
    }

    private fun authenticate(block: suspend () -> AppResult<User>) {
        viewModelScope.launch {
            _authState.value = AuthState.Authenticating
            block()
                .onSuccess { user ->
                    _authState.value = AuthState.Authenticated(user)
                    _currentStep.value = OnboardingStep.ROLE
                }
                .onFailure { error ->
                    logError(TAG, "Sign-in failed: $error")
                    _authState.value = AuthState.Error(error)
                }
        }
    }

    // ── Role ──────────────────────────────────────────────────────────────────

    /** Saved so Inicio knows whether to show the getting-started checklist. */
    suspend fun saveRole(role: UsageRole) = userPreferences.setUsageRole(role)

    private companion object {
        const val TAG = "OnboardingViewModel"
    }
}
