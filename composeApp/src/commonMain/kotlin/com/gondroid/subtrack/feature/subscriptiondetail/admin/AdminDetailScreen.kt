package com.gondroid.subtrack.feature.subscriptiondetail.admin

import com.gondroid.subtrack.core.designsystem.components.indicators.DelayedLoading
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gondroid.subtrack.core.designsystem.components.feedback.LocalSnackbarMessenger
import com.gondroid.subtrack.core.designsystem.theme.BgPage
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackTheme
import com.gondroid.subtrack.data.demo.DemoData
import com.gondroid.subtrack.domain.model.MemberPaymentStatus
import com.gondroid.subtrack.domain.model.MonthlyPaymentSummary
import com.gondroid.subtrack.domain.model.enums.PaymentStatus
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.common_error_generic
import com.gondroid.subtrack.resources.member_sheet_added_toast
import com.gondroid.subtrack.resources.member_sheet_archived_toast
import com.gondroid.subtrack.resources.member_sheet_bulk_done
import com.gondroid.subtrack.resources.member_sheet_forgiven_toast
import com.gondroid.subtrack.resources.member_sheet_paid_toast
import com.gondroid.subtrack.resources.member_sheet_updated_toast
import com.gondroid.subtrack.resources.subscription_deleted_toast
import com.gondroid.subtrack.resources.subscription_paused_toast
import com.gondroid.subtrack.resources.subscription_resumed_toast
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AdminDetailScreen(
    subscriptionId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onMemberHistory: (memberId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminDetailViewModel = koinViewModel<AdminDetailViewModel>(
        key = subscriptionId,
        parameters = { parametersOf(subscriptionId) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeSheet by viewModel.activeSheet.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf(false) }

    AdminDetailEventsEffect(viewModel.events)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgPage)
    ) {
        when (val state = uiState) {
            AdminDetailUiState.Loading -> DelayedLoading { AdminDetailSkeleton(modifier = Modifier.padding(top = Spacing.s)) }
            // Right after deleting, the router leaves this screen; don't flash "not found" meanwhile.
            AdminDetailUiState.NotFound -> if (!deleting) AdminDetailNotFound(onBack = onBack)
            is AdminDetailUiState.Success -> AdminDetailContent(
                data = state.data,
                onBack = onBack,
                onAddMember = viewModel::openAddMember,
                onMemberTap = viewModel::openEditMember,
                onArchivedTap = viewModel::openEditMember,
                onCobranzaTap = viewModel::openBulkReminder,
                onEdit = onEdit,
                onSetPaused = viewModel::setPaused,
                onDelete = {
                    deleting = true
                    viewModel.deleteSubscription()
                }
            )
        }

        AdminDetailSheetHost(
            activeSheet = activeSheet,
            data = (uiState as? AdminDetailUiState.Success)?.data,
            templates = templates,
            viewModel = viewModel,
            onMemberHistory = onMemberHistory
        )
    }
}

/** Shows each one-shot event as a snackbar. */
@Composable
private fun AdminDetailEventsEffect(events: Flow<AdminDetailEvent>) {
    val messenger = LocalSnackbarMessenger.current
    LaunchedEffect(Unit) {
        events.collect { event ->
            val msg = when (event) {
                is AdminDetailEvent.MemberAdded ->
                    getString(Res.string.member_sheet_added_toast, event.name)
                is AdminDetailEvent.MemberMarkedAsPaid ->
                    getString(Res.string.member_sheet_paid_toast, event.name)
                is AdminDetailEvent.MemberArchived ->
                    getString(Res.string.member_sheet_archived_toast, event.name)
                is AdminDetailEvent.MemberForgiven ->
                    getString(Res.string.member_sheet_forgiven_toast, event.name)
                is AdminDetailEvent.MemberUpdated ->
                    getString(Res.string.member_sheet_updated_toast, event.name)
                is AdminDetailEvent.BulkReminderSent ->
                    getPluralString(Res.plurals.member_sheet_bulk_done, event.count, event.count)
                is AdminDetailEvent.PausedChanged -> getString(
                    if (event.paused) Res.string.subscription_paused_toast else Res.string.subscription_resumed_toast
                )
                AdminDetailEvent.Deleted -> getString(Res.string.subscription_deleted_toast)
                AdminDetailEvent.Error -> getString(Res.string.common_error_generic)
            }
            messenger.show(msg)
        }
    }
}

// ── Content ───────────────────────────────────────────────────────────────────

@Composable
internal fun AdminDetailContent(
    data: AdminDetailData,
    onBack: () -> Unit,
    onAddMember: () -> Unit,
    onMemberTap: (String) -> Unit,
    onArchivedTap: (String) -> Unit,
    onCobranzaTap: () -> Unit,
    onEdit: () -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteSubscriptionDialog(
            subscriptionName = data.subscription.name,
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.huge)
    ) {
        item {
            AdminDetailTopBar(
                isPaused = data.subscription.isPaused,
                onBack = onBack,
                onEdit = onEdit,
                onSetPaused = onSetPaused,
                onDeleteRequest = { showDeleteConfirm = true }
            )
        }
        item { AdminDetailHero(data = data) }
        item { Spacer(Modifier.height(Spacing.l)) }
        adminMembersSection(data, onAddMember, onMemberTap, onCobranzaTap)
        item { Spacer(Modifier.height(Spacing.l)) }
        adminHistorySection(data)
        adminArchivedSection(data, onArchivedTap)
    }
}

// ── Sub-components ────────────────────────────────────────────────────────────

internal fun previewData(includeArchived: Boolean = true): AdminDetailData {
    val sub = DemoData.subscriptions.first { it.id == "sub_netflix" }
    val active = sub.members
    val archived = if (includeArchived) listOf(DemoData.memCarlos) else emptyList()
    val history = listOf(
        MonthlyPaymentSummary("2026-02", 21.96,
            active.map { MemberPaymentStatus(it.id, it.name, if (it.id == "mem_maria") PaymentStatus.LATE else PaymentStatus.PAID) }),
        MonthlyPaymentSummary("2026-03", 32.94,
            active.map { MemberPaymentStatus(it.id, it.name, PaymentStatus.PAID) }),
        MonthlyPaymentSummary("2026-04", 10.98,
            active.map { MemberPaymentStatus(it.id, it.name, it.currentStatus) })
    )
    return buildAdminDetailData(sub, active, archived, history, adminName = "Gonzalo")
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C, name = "Success – con archivados")
@Composable
internal fun AdminDetailSuccessPreview() {
    SubTrackTheme {
        AdminDetailContent(
            data = previewData(includeArchived = true),
            onBack = {}, onAddMember = {}, onMemberTap = {}, onArchivedTap = {}, onCobranzaTap = {},
            onEdit = {}, onSetPaused = {}, onDelete = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C, name = "Success – sin archivados")
@Composable
internal fun AdminDetailNoArchivedPreview() {
    SubTrackTheme {
        AdminDetailContent(
            data = previewData(includeArchived = false),
            onBack = {}, onAddMember = {}, onMemberTap = {}, onArchivedTap = {}, onCobranzaTap = {},
            onEdit = {}, onSetPaused = {}, onDelete = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C, name = "Loading")
@Composable
internal fun AdminDetailLoadingPreview() {
    SubTrackTheme { AdminDetailSkeleton() }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C, name = "NotFound")
@Composable
internal fun AdminDetailNotFoundPreview() {
    SubTrackTheme { AdminDetailNotFound(onBack = {}) }
}
