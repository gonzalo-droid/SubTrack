package com.gondroid.subtrack.feature.onboarding

import kotlinx.coroutines.cancel

import androidx.lifecycle.viewModelScope

import androidx.lifecycle.ViewModel

import app.cash.turbine.test
import com.gondroid.subtrack.core.preferences.UsageRole
import com.gondroid.subtrack.core.preferences.UserPreferences
import com.gondroid.subtrack.core.preferences.createUserPrefsDataStore
import com.gondroid.subtrack.core.result.AppResult
import com.gondroid.subtrack.core.result.DataError
import com.gondroid.subtrack.domain.model.SignInCredential
import com.gondroid.subtrack.domain.model.User
import com.gondroid.subtrack.domain.repository.AuthRepository
import com.gondroid.subtrack.domain.usecase.auth.AuthenticateUserUseCase
import com.gondroid.subtrack.domain.util.randomId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okio.FileSystem
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** TST-05: the onboarding's sign-in states, observed with Turbine. */
class OnboardingViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val user = User(id = "u1", name = "Ana Pérez", phone = "", email = null, referralCode = "U1", createdAt = 0)

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    private fun <T : ViewModel> track(vm: T): T = vm.also { created += it }
    private val created = mutableListOf<ViewModel>()

    // Main stays on a test dispatcher (each setUp installs a fresh one): DataStore resumes cancelled
    // ViewModel work on Main from its IO thread, and a reset Main would crash the next test
    @AfterTest fun tearDown() = created.forEach { it.viewModelScope.cancel() }

    private class FakeAuth(private val result: AppResult<User>) : AuthRepository {
        override suspend fun signIn(credential: SignInCredential) = result
        override fun signInProvider() = null
        override suspend fun signOut(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun deleteAccount(credential: SignInCredential): AppResult<Unit> = AppResult.Success(Unit)
    }

    private fun viewModel(signIn: AppResult<User>) = track(OnboardingViewModel(
        authenticateUser = AuthenticateUserUseCase(FakeAuth(signIn)),
        userPreferences = prefs
    ))

    private val prefs = UserPreferences(
        createUserPrefsDataStore((FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "prefs-${randomId()}.preferences_pb").toString())
    )

    @Test fun signInGoesFromAuthenticatingToTheRoleQuestion() = runTest(dispatcher) {
        val vm = viewModel(AppResult.Success(user))
        vm.authState.test {
            assertEquals(AuthState.Idle, awaitItem())
            vm.signIn(SignInCredential.Google("token"))
            assertEquals(AuthState.Authenticating, awaitItem())
            assertEquals(AuthState.Authenticated(user), awaitItem())
        }
        assertEquals(OnboardingStep.ROLE, vm.currentStep.value)
    }

    @Test fun offlineSignInShowsAConnectivityErrorAndStaysOnAuth() = runTest(dispatcher) {
        val vm = viewModel(AppResult.Failure(DataError.Network))
        vm.goToAuth()
        vm.authState.test {
            assertEquals(AuthState.Idle, awaitItem())
            vm.signIn(SignInCredential.Google("token"))
            assertEquals(AuthState.Authenticating, awaitItem())
            assertEquals(AuthState.Error(DataError.Network), awaitItem())
        }
        assertEquals(OnboardingStep.AUTH, vm.currentStep.value)
    }

    @Test fun restartGoesBackToTheWelcome() = runTest(dispatcher) {
        val vm = viewModel(AppResult.Success(user))
        vm.currentStep.test {
            assertEquals(OnboardingStep.WELCOME, awaitItem())
            vm.goToAuth()
            assertEquals(OnboardingStep.AUTH, awaitItem())
            vm.restart()
            assertEquals(OnboardingStep.WELCOME, awaitItem())
        }
    }

    @Test fun theChosenRoleIsSaved() = runTest(dispatcher) {
        val vm = viewModel(AppResult.Success(user))
        assertEquals(null, prefs.usageRole.first())
        vm.saveRole(UsageRole.CHARGE_OTHERS)
        assertEquals(UsageRole.CHARGE_OTHERS, prefs.usageRole.first())
    }
}
