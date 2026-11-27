package com.gondroid.subtrack.feature.subscriptiondetail.member

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.subtrack.core.designsystem.components.feedback.LocalSnackbarMessenger
import com.gondroid.subtrack.core.designsystem.components.text.Eyebrow
import com.gondroid.subtrack.core.designsystem.theme.BgPage
import com.gondroid.subtrack.core.designsystem.theme.BgSheet
import com.gondroid.subtrack.core.designsystem.theme.BorderDefault
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackTheme
import com.gondroid.subtrack.domain.model.AdminPublicInfo
import com.gondroid.subtrack.domain.model.MemberSubscriptionView
import com.gondroid.subtrack.domain.model.Payment
import com.gondroid.subtrack.domain.model.enums.BillingCycle
import com.gondroid.subtrack.domain.model.enums.PaymentStatus
import com.gondroid.subtrack.feature.subscriptiondetail.components.PaymentHistoryRow
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.common_error_generic
import com.gondroid.subtrack.resources.member_detail_exit_requested
import com.gondroid.subtrack.resources.member_detail_history_section
import com.gondroid.subtrack.resources.member_detail_payment_marked
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MemberDetailScreen(
    subscriptionId: String,
    memberId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vm = koinViewModel<MemberDetailViewModel>(
        key = "$subscriptionId/$memberId",
        parameters = { parametersOf(memberId, subscriptionId) }
    )
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val activeSheet by vm.activeSheet.collectAsStateWithLifecycle()

    MemberDetailEventsEffect(vm.events)

    when (val state = uiState) {
        is MemberDetailUiState.Loading -> {}
        is MemberDetailUiState.NotFound -> LaunchedEffect(Unit) { onBack() }
        is MemberDetailUiState.Success -> {
            MemberDetailContent(
                view = state.view,
                recentPayments = state.recentPayments,
                onBack = onBack,
                onMarkAsPaid = vm::openMarkAsPaid,
                onRequestExit = vm::openRequestExit,
                modifier = modifier
            )
            MemberDetailSheetHost(activeSheet = activeSheet, view = state.view, vm = vm)
        }
    }
}

/** Shows each one-shot event as a snackbar. */
@Composable
private fun MemberDetailEventsEffect(events: Flow<MemberDetailEvent>) {
    val messenger = LocalSnackbarMessenger.current
    LaunchedEffect(Unit) {
        events.collect { event ->
            when (event) {
                is MemberDetailEvent.PaymentMarked ->
                    messenger.show(Res.string.member_detail_payment_marked)
                is MemberDetailEvent.ExitRequested ->
                    messenger.show(Res.string.member_detail_exit_requested)
                MemberDetailEvent.Error ->
                    messenger.show(Res.string.common_error_generic)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberDetailSheetHost(
    activeSheet: MemberActionSheet,
    view: MemberSubscriptionView,
    vm: MemberDetailViewModel
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    if (activeSheet != MemberActionSheet.None) {
        ModalBottomSheet(
            onDismissRequest = vm::closeSheet,
            sheetState = sheetState,
            containerColor = BgSheet
        ) {
            when (activeSheet) {
                is MemberActionSheet.MarkAsPaid -> MarkAsPaidSheetContent(
                    shareAmount = view.myShareAmount,
                    adminName = view.adminInfo.name,
                    onConfirm = { note -> vm.markAsPaid(note) },
                    onCancel = vm::closeSheet
                )
                is MemberActionSheet.RequestExit -> RequestExitSheetContent(
                    serviceName = view.serviceName,
                    onConfirm = vm::requestExit,
                    onCancel = vm::closeSheet
                )
            }
        }
    }
}

@Composable
internal fun MemberDetailContent(
    view: MemberSubscriptionView,
    recentPayments: List<Payment>,
    onBack: () -> Unit,
    onMarkAsPaid: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BgPage)
    ) {
        item { MemberDetailTopBar(serviceName = view.serviceName, onBack = onBack) }

        item {
            MemberHeroCard(view = view)
            Spacer(Modifier.height(Spacing.m))
        }

        if (view.pendingExitRequest != null) {
            item {
                ExitPendingBanner()
                Spacer(Modifier.height(Spacing.m))
            }
        }

        item {
            MemberStatusCard(view = view, recentPayments = recentPayments, onMarkAsPaid = onMarkAsPaid)
            Spacer(Modifier.height(Spacing.m))
        }

        item {
            AdminContactCard(view = view)
            Spacer(Modifier.height(Spacing.m))
        }

        item {
            MemberStatsCard(view = view, recentPayments = recentPayments)
            Spacer(Modifier.height(Spacing.m))
        }

        if (recentPayments.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = Spacing.base)) {
                    Eyebrow(text = stringResource(Res.string.member_detail_history_section))
                    Spacer(Modifier.height(Spacing.s))
                }
            }
            items(recentPayments) { payment ->
                PaymentHistoryRow(payment = payment, modifier = Modifier.padding(horizontal = Spacing.base))
                HorizontalDivider(color = BorderDefault, modifier = Modifier.padding(horizontal = Spacing.base))
            }
            item { Spacer(Modifier.height(Spacing.m)) }
        }

        item {
            MemberPlanCard(view = view)
            Spacer(Modifier.height(Spacing.m))
        }

        item {
            if (view.pendingExitRequest == null) RequestExitAction(onRequestExit = onRequestExit)
            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050506)
@Composable
internal fun MemberDetailPreview() {
    SubTrackTheme {
        MemberDetailContent(
            view = MemberSubscriptionView(
                subscriptionId = "sub_disney",
                serviceName = "Disney+",
                brandColor = "#113CCF",
                cycle = BillingCycle.MONTHLY,
                cutoffDay = 5,
                currency = "PEN",
                myMemberId = "mem_gonzalo_disney",
                myShareAmount = 12.25,
                myCurrentStatus = PaymentStatus.PENDING,
                myJoinedAt = 1759305600000L,
                adminInfo = AdminPublicInfo("María Rodríguez", "+51 912 345 678")
            ),
            recentPayments = emptyList(),
            onBack = {},
            onMarkAsPaid = {},
            onRequestExit = {}
        )
    }
}
