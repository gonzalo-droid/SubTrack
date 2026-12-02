package com.gondroid.subtrack.feature.profile.settings

import com.gondroid.subtrack.core.result.onFailure

import com.gondroid.subtrack.core.result.DataError

import com.gondroid.subtrack.domain.model.SignInCredential
import com.gondroid.subtrack.domain.model.SignInProvider
import com.gondroid.subtrack.domain.usecase.auth.GetSignInProviderUseCase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.subtrack.domain.usecase.auth.DeleteAccountUseCase
import com.gondroid.subtrack.domain.usecase.subscription.ExportSubscriptionsCsvUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isDeletingAccount: Boolean = false,
    /** Deleting the account asks for a fresh sign-in with this provider. */
    val signInProvider: SignInProvider? = null
)

class SettingsViewModel(
    private val exportSubscriptionsCsv: ExportSubscriptionsCsvUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    getSignInProvider: GetSignInProviderUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState(signInProvider = getSignInProvider()))
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _deleteFailed = Channel<DataError>(Channel.BUFFERED)
    /** Emits when the deletion failed; on success the app goes back to the onboarding by itself. */
    val deleteFailed = _deleteFailed.receiveAsFlow()

    suspend fun buildExport(): String = exportSubscriptionsCsv()

    /** [credential] comes from a fresh sign-in (Firebase needs a recent login to delete). */
    fun deleteAccount(credential: SignInCredential) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingAccount = true) }
            deleteAccountUseCase(credential).onFailure { _deleteFailed.send(it) }
            _uiState.update { it.copy(isDeletingAccount = false) }
        }
    }

    fun onReauthFailed() {
        viewModelScope.launch { _deleteFailed.send(DataError.Unknown("Re-authentication failed")) }
    }
}
