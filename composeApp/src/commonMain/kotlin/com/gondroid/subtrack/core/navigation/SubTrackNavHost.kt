package com.gondroid.subtrack.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import org.koin.compose.viewmodel.koinViewModel

import com.gondroid.subtrack.AppStateViewModel

import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.gondroid.subtrack.feature.profile.debug.DebugScreen
import com.gondroid.subtrack.feature.createsubscription.CreateSubscriptionScreen
import com.gondroid.subtrack.feature.dashboard.DashboardScreen
import com.gondroid.subtrack.feature.people.PeopleScreen
import com.gondroid.subtrack.feature.profile.ProfileScreen
import com.gondroid.subtrack.feature.profile.alias.AliasEditScreen
import com.gondroid.subtrack.feature.profile.editprofile.EditProfileScreen
import com.gondroid.subtrack.feature.profile.referral.ReferralScreen
import com.gondroid.subtrack.feature.profile.templates.EditTemplateScreen
import com.gondroid.subtrack.feature.profile.templates.TemplatesScreen
import com.gondroid.subtrack.feature.subscriptiondetail.SubscriptionDetailScreen
import com.gondroid.subtrack.feature.subscriptionlist.SubscriptionListScreen
import androidx.compose.runtime.LaunchedEffect
import com.gondroid.subtrack.feature.subscriptiondetail.history.MemberHistoryScreen
import com.gondroid.subtrack.feature.profile.settings.SettingsScreen

const val NAV_TRANSITION_MS = 220

internal fun NavDestination?.isMainRoute(): Boolean =
    this?.hasRoute(Route.Dashboard::class) == true ||
    this?.hasRoute(Route.SubscriptionList::class) == true ||
    this?.hasRoute(Route.People::class) == true ||
    this?.hasRoute(Route.Profile::class) == true

private fun AnimatedContentTransitionScope<NavBackStackEntry>.betweenTabs() =
    initialState.destination.isMainRoute() && targetState.destination.isMainRoute()

@Composable
fun SubTrackNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Route = Route.Dashboard,
    pendingRoute: Route? = null,
    onPendingRouteOpened: () -> Unit = {}
) {
    val appState: AppStateViewModel = koinViewModel()
    // Tabs switch at once; detail screens slide over a short distance. The defaults differ per platform
    // (iOS slides the tabs too, Android cross-fades for 700 ms).
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            if (betweenTabs()) EnterTransition.None
            else slideInHorizontally(tween(NAV_TRANSITION_MS)) { it / 4 } + fadeIn(tween(NAV_TRANSITION_MS))
        },
        exitTransition = { if (betweenTabs()) ExitTransition.None else fadeOut(tween(NAV_TRANSITION_MS)) },
        popEnterTransition = { if (betweenTabs()) EnterTransition.None else fadeIn(tween(NAV_TRANSITION_MS)) },
        popExitTransition = {
            if (betweenTabs()) ExitTransition.None
            else slideOutHorizontally(tween(NAV_TRANSITION_MS)) { it / 4 } + fadeOut(tween(NAV_TRANSITION_MS))
        }
    ) {

        composable<Route.Dashboard> {
            DashboardScreen(
                modifier = Modifier.padding(bottom = BOTTOM_NAV_HEIGHT),
                onNavigateToDetail = { id -> navController.navigate(Route.SubscriptionDetail(id)) },
                onNavigateToCreate = { navController.navigate(Route.CreateSubscription()) },
                onNavigateToProfile = { navController.navigate(Route.Profile) },
                onNavigateToCreateShared = { navController.navigate(Route.CreateSubscription(startWithShared = true)) },
                onNavigateToAlias = { navController.navigate(Route.AliasEdit) }
            )
        }

        composable<Route.SubscriptionList> {
            SubscriptionListScreen(
                modifier = Modifier.padding(bottom = BOTTOM_NAV_HEIGHT),
                onNavigateToDetail = { id -> navController.navigate(Route.SubscriptionDetail(id)) },
                onCreateSubscription = { navController.navigate(Route.CreateSubscription()) }
            )
        }

        composable<Route.People> {
            PeopleScreen(
                modifier = Modifier.padding(bottom = BOTTOM_NAV_HEIGHT),
                onNavigateToDetail = { id -> navController.navigate(Route.SubscriptionDetail(id)) },
                onCreateShared = { navController.navigate(Route.CreateSubscription(startWithShared = true)) }
            )
        }

        composable<Route.Profile> {
            ProfileScreen(
                modifier = Modifier.padding(bottom = BOTTOM_NAV_HEIGHT),
                onNavigateToTemplates = { navController.navigate(Route.Templates) },
                onNavigateToReferral = { navController.navigate(Route.Referral) },
                onNavigateToAliasEdit = { navController.navigate(Route.AliasEdit) },
                onNavigateToEditUser = { navController.navigate(Route.EditUser) },
                onNavigateToSettings = { navController.navigate(Route.Settings) },
                onNavigateToEditTemplate = { id -> navController.navigate(Route.EditTemplate(id)) },
                // The root follows the same DataStore flag, so the real onboarding shows
                onDebugOnboarding = appState::resetOnboarding,
                onDebugData = { navController.navigate(Route.Debug) }
            )
        }

        composable<Route.EditUser> {
            EditProfileScreen(onBack = { navController.popBackStack() })
        }

        composable<Route.AliasEdit> {
            AliasEditScreen(onBack = { navController.popBackStack() })
        }

        composable<Route.Debug> {
            DebugScreen(onBack = { navController.popBackStack() })
        }

        composable<Route.SubscriptionDetail> { entry ->
            val args = entry.toRoute<Route.SubscriptionDetail>()
            SubscriptionDetailScreen(
                subscriptionId = args.id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Route.EditSubscription(args.id)) },
                onMemberHistory = { memberId -> navController.navigate(Route.MemberHistory(args.id, memberId)) }
            )
        }

        composable<Route.MemberHistory> { entry ->
            val args = entry.toRoute<Route.MemberHistory>()
            MemberHistoryScreen(
                subscriptionId = args.subscriptionId,
                memberId = args.memberId,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Route.Settings> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onEditUser = { navController.navigate(Route.EditUser) }
            )
        }

        composable<Route.EditSubscription> { entry ->
            val args = entry.toRoute<Route.EditSubscription>()
            CreateSubscriptionScreen(
                onBack = { navController.popBackStack() },
                onCreated = {},
                editSubscriptionId = args.id
            )
        }

        composable<Route.CreateSubscription> { entry ->
            val args = entry.toRoute<Route.CreateSubscription>()
            CreateSubscriptionScreen(
                onBack = { navController.popBackStack() },
                onCreated = { id ->
                    navController.navigate(Route.SubscriptionDetail(id)) {
                        popUpTo<Route.CreateSubscription> { inclusive = true }
                    }
                },
                startWithShared = args.startWithShared
            )
        }

        composable<Route.Templates> {
            TemplatesScreen(
                onBack = { navController.popBackStack() },
                onEditTemplate = { id -> navController.navigate(Route.EditTemplate(id)) }
            )
        }

        composable<Route.EditTemplate> { entry ->
            val args = entry.toRoute<Route.EditTemplate>()
            EditTemplateScreen(
                templateId = args.id,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Route.Referral> {
            ReferralScreen(onBack = { navController.popBackStack() })
        }
    }

    // Opened over the dashboard after the onboarding; runs once the graph above is set.
    LaunchedEffect(pendingRoute) {
        if (pendingRoute != null) {
            navController.navigate(pendingRoute)
            onPendingRouteOpened()
        }
    }
}
