package com.gondroid.subtrack.feature.onboarding

import com.gondroid.subtrack.platform.SignInLauncher
import com.gondroid.subtrack.platform.rememberAppleSignIn
import com.gondroid.subtrack.platform.rememberGoogleSignIn

import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.onboarding_success_fallback_name

import org.koin.compose.viewmodel.koinViewModel

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.subtrack.core.designsystem.animation.ONBOARDING_TRANSITION_MS
import com.gondroid.subtrack.core.designsystem.theme.BgPage
import com.gondroid.subtrack.core.navigation.Route
import com.gondroid.subtrack.feature.onboarding.screens.AuthOnboardingScreen
import com.gondroid.subtrack.feature.onboarding.screens.FirstSubscriptionScreen
import com.gondroid.subtrack.feature.onboarding.screens.NotificationsPermissionScreen
import com.gondroid.subtrack.feature.onboarding.screens.OnboardingSuccessScreen
import com.gondroid.subtrack.feature.onboarding.screens.ValueInsightsScreen
import com.gondroid.subtrack.feature.onboarding.screens.ValueShareScreen
import com.gondroid.subtrack.feature.onboarding.screens.ValueTrackerScreen
import org.jetbrains.compose.resources.stringResource

@Composable
fun OnboardingFlow(
    /** Finishes the onboarding; [then] is an optional screen to open over the dashboard. */
    onComplete: (then: Route?) -> Unit,
    modifier: Modifier = Modifier
) {
    val vm: OnboardingViewModel = koinViewModel()

    val step by vm.currentStep.collectAsStateWithLifecycle()
    val authState by vm.authState.collectAsStateWithLifecycle()
    val selectedService by vm.selectedService.collectAsStateWithLifecycle()
    val isCreating by vm.isCreatingSubscription.collectAsStateWithLifecycle()
    val createdServiceName by vm.createdServiceName.collectAsStateWithLifecycle()
    val userFirstName by vm.userFirstName.collectAsStateWithLifecycle()
    val googleSignIn = rememberGoogleSignIn()
    val appleSignIn = rememberAppleSignIn()

    // Each time the flow enters composition (first launch or after a sign-out) it starts over;
    // rememberSaveable keeps a rotation from restarting it.
    var started by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!started) {
            vm.restart()
            started = true
        }
    }
    val scope = rememberCoroutineScope()
    // The sheets are platform UI, so they run here; a closed sheet does nothing
    fun signInWith(launcher: SignInLauncher) {
        if (authState is AuthState.Authenticating) return
        scope.launch {
            launcher.signIn()
                .onSuccess { credential -> credential?.let(vm::signIn) }
                .onFailure { vm.onSignInSheetFailed() }
        }
    }

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            val enter = slideInHorizontally(
                initialOffsetX = { if (forward) it else -it },
                animationSpec = tween(ONBOARDING_TRANSITION_MS)
            ) + fadeIn(tween(ONBOARDING_TRANSITION_MS))
            val exit = slideOutHorizontally(
                targetOffsetX = { if (forward) -it else it },
                animationSpec = tween(ONBOARDING_TRANSITION_MS)
            ) + fadeOut(tween(ONBOARDING_TRANSITION_MS))
            enter togetherWith exit
        },
        label = "onboarding_step",
        modifier = modifier
            .fillMaxSize()
            .background(BgPage)
    ) { currentStep ->
        when (currentStep) {
            OnboardingStep.VALUE_TRACKER -> ValueTrackerScreen(
                onNext = vm::goToNextValue,
                onSkip = vm::skipToAuth,
                modifier = Modifier.fillMaxSize()
            )
            OnboardingStep.VALUE_SHARE -> ValueShareScreen(
                onNext = vm::goToNextValue,
                onSkip = vm::skipToAuth,
                modifier = Modifier.fillMaxSize()
            )
            OnboardingStep.VALUE_INSIGHTS -> ValueInsightsScreen(
                onNext = vm::goToNextValue,
                onSkip = vm::skipToAuth,
                modifier = Modifier.fillMaxSize()
            )
            OnboardingStep.AUTH -> AuthOnboardingScreen(
                authState = authState,
                onGoogleSignIn = { signInWith(googleSignIn) },
                appleButton = appleSignIn?.let { apple ->
                    { modifier -> apple.button({ signInWith(apple.launcher) }, modifier) }
                },
                modifier = Modifier.fillMaxSize()
            )
            OnboardingStep.NOTIFICATIONS -> NotificationsPermissionScreen(
                onGrant = vm::onNotificationPromptDone,
                onSkip = vm::onNotificationPromptDone,
                progressStep = 1,
                modifier = Modifier.fillMaxSize()
            )
            OnboardingStep.FIRST_SUBSCRIPTION -> FirstSubscriptionScreen(
                popularServices = vm.popularServices,
                selectedService = selectedService,
                isCreating = isCreating,
                onSelectService = vm::selectService,
                onContinue = vm::createFirstSubscription,
                onSkip = vm::skipFirstSubscription,
                modifier = Modifier.fillMaxSize()
            )
            OnboardingStep.SUCCESS -> OnboardingSuccessScreen(
                userName = userFirstName ?: stringResource(Res.string.onboarding_success_fallback_name),
                createdServiceName = createdServiceName,
                onAddAnother = { onComplete(Route.CreateSubscription()) },
                onShareWithFriends = { onComplete(Route.CreateSubscription(startWithShared = true)) },
                onGoHome = { onComplete(null) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
