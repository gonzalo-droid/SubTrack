package com.gondroid.subtrack.feature.dashboard

import com.gondroid.subtrack.domain.util.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.subtrack.core.preferences.UserPreferences
import com.gondroid.subtrack.domain.usecase.alias.GetUserAliasUseCase
import com.gondroid.subtrack.domain.usecase.subscription.GetDebtorsUseCase
import com.gondroid.subtrack.domain.usecase.subscription.GetInsightsUseCase
import com.gondroid.subtrack.domain.usecase.subscription.GetSubscriptionsUseCase
import com.gondroid.subtrack.domain.usecase.subscription.GetUpcomingCutoffsUseCase
import com.gondroid.subtrack.domain.usecase.user.GetCurrentUserUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getSubscriptionsUseCase: GetSubscriptionsUseCase,
    private val getUpcomingCutoffsUseCase: GetUpcomingCutoffsUseCase,
    private val getDebtorsUseCase: GetDebtorsUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getInsightsUseCase: GetInsightsUseCase,
    getUserAlias: GetUserAliasUseCase,
    private val userPreferences: UserPreferences
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        getCurrentUserUseCase(),
        getSubscriptionsUseCase(),
        getDebtorsUseCase(),
        getInsightsUseCase()
    ) { user, summary, debtors, insight ->
        if (user == null) return@combine DashboardUiState.Empty
        val allSubs = summary.personalSubscriptions + summary.sharedSubscriptions
        if (allSubs.isEmpty()) {
            DashboardUiState.Empty
        } else {
            DashboardUiState.Success(
                DashboardData(
                    user = user,
                    today = today(),
                    totalMonthlySpend = summary.totalMonthlySpend,
                    personalAmount = summary.personalSubscriptions.sumOf { it.totalAmount },
                    sharedAmount = summary.sharedSubscriptions.sumOf { it.totalAmount },
                    personalCount = summary.personalSubscriptions.size,
                    sharedCount = summary.sharedSubscriptions.size,
                    debtorCount = debtors.size,
                    upcomingCutoffs = summary.upcomingCutoffs,
                    personalSubscriptions = summary.personalSubscriptions,
                    sharedSubscriptions = summary.sharedSubscriptions,
                    debtors = debtors,
                    insight = insight
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState.Loading
    )

    /** "Primeros pasos" card; null when it shouldn't show. */
    val gettingStarted: StateFlow<GettingStarted?> = combine(
        userPreferences.usageRole,
        userPreferences.gettingStartedDismissed,
        getSubscriptionsUseCase(),
        getUserAlias(),
        userPreferences.chargeSent
    ) { role, dismissed, summary, alias, chargeSent ->
        gettingStarted(role, dismissed, summary.personalSubscriptions + summary.sharedSubscriptions, alias, chargeSent)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun dismissGettingStarted() {
        viewModelScope.launch { userPreferences.dismissGettingStarted() }
    }

    fun onReminderSent() {
        viewModelScope.launch { userPreferences.setChargeSent() }
    }

}
