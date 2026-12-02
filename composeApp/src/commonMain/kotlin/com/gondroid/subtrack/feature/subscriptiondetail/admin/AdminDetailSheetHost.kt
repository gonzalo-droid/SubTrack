package com.gondroid.subtrack.feature.subscriptiondetail.admin

import com.gondroid.subtrack.core.designsystem.theme.BgSheet
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.gondroid.subtrack.core.designsystem.components.feedback.LocalSnackbarMessenger
import com.gondroid.subtrack.core.util.WhatsAppHelper
import com.gondroid.subtrack.domain.model.Member
import com.gondroid.subtrack.domain.model.Template
import com.gondroid.subtrack.domain.model.enums.DebtDecision
import com.gondroid.subtrack.domain.model.enums.isUnpaid
import com.gondroid.subtrack.domain.util.formatTwoDecimals
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.AddMemberStep1Sheet
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.AddMemberStep2Sheet
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.BulkReminderItem
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.BulkReminderSheet
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.EditMemberDataSheet
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.EditMemberSheet
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.ExitRequestSheet
import com.gondroid.subtrack.feature.subscriptiondetail.admin.sheets.RemoveMemberSheet
import com.gondroid.subtrack.platform.ExternalActions
import org.koin.compose.koinInject

/** Hosts the admin detail bottom sheets; `data` is null until the subscription loads. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminDetailSheetHost(
    activeSheet: ActiveSheet,
    data: AdminDetailData?,
    templates: List<Template>,
    viewModel: AdminDetailViewModel,
    onMemberHistory: (memberId: String) -> Unit
) {
    if (activeSheet !is ActiveSheet.None) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::closeSheet,
            sheetState = sheetState,
            containerColor = BgSheet,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Box(Modifier.imePadding()) { AdminDetailSheetContent(activeSheet, data, templates, viewModel, onMemberHistory) }
        }
    }
}

@Composable
private fun AdminDetailSheetContent(
    sheet: ActiveSheet,
    data: AdminDetailData?,
    templates: List<Template>,
    viewModel: AdminDetailViewModel,
    onMemberHistory: (memberId: String) -> Unit
) {
    val sub = data?.subscription
    fun activeMember(id: String) = data?.activeMembers?.find { it.id == id }

    when (sheet) {
        is ActiveSheet.AddMemberStep1 ->
            AddMemberStep1Sheet(
                onContactSelected = viewModel::onContactSelected,
                onDismiss = viewModel::closeSheet
            )

        is ActiveSheet.AddMemberStep2 ->
            AddMemberStep2Sheet(
                contact = sheet.selectedContact,
                subscriptionName = sub?.name ?: "",
                subscriptionTotal = sub?.totalAmount ?: 0.0,
                currentMembersTotal = data?.activeMembers?.sumOf { it.shareAmount } ?: 0.0,
                typicalShareAmount = data?.activeMembers?.firstOrNull()?.shareAmount ?: 0.0,
                onConfirm = viewModel::addMember,
                onBack = viewModel::closeSheet
            )

        is ActiveSheet.EditMember -> activeMember(sheet.memberId)?.let { member ->
            EditMemberSheetEntry(member, data, viewModel, onMemberHistory)
        }

        is ActiveSheet.EditMemberData -> activeMember(sheet.memberId)?.let { member ->
            EditMemberDataSheet(
                member = member,
                onConfirm = viewModel::updateMember,
                onDismiss = viewModel::closeSheet
            )
        }

        is ActiveSheet.RemoveMember -> activeMember(sheet.memberId)?.let { member ->
            RemoveMemberSheet(
                member = member,
                onConfirm = { decision -> viewModel.archiveMember(member.id, decision) },
                onDismiss = viewModel::closeSheet
            )
        }

        is ActiveSheet.ExitRequest ->
            ExitRequestSheet(
                requestId = sheet.requestId,
                memberName = "",
                subscriptionName = sub?.name ?: "",
                onApprove = viewModel::closeSheet,
                onReject = viewModel::closeSheet,
                onDismiss = viewModel::closeSheet
            )

        is ActiveSheet.BulkReminder ->
            BulkReminderSheet(
                pendingItems = data?.pendingMembers.orEmpty().map {
                    BulkReminderItem(
                        member = it,
                        subscriptionId = sub?.id ?: "",
                        subscriptionName = sub?.name ?: ""
                    )
                },
                templates = templates,
                adminName = data?.adminName.orEmpty(),
                onDone = { sent ->
                    viewModel.onBulkReminderSent(sent)
                    viewModel.closeSheet()
                }
            )

        ActiveSheet.None -> Unit
    }
}

@Composable
private fun EditMemberSheetEntry(
    member: Member,
    data: AdminDetailData?,
    viewModel: AdminDetailViewModel,
    onMemberHistory: (memberId: String) -> Unit
) {
    val externalActions = koinInject<ExternalActions>()
    val messenger = LocalSnackbarMessenger.current
    val serviceName = data?.subscription?.name ?: ""

    EditMemberSheet(
        member = member,
        subscriptionName = serviceName,
        onSendReminder = {
            val msg = WhatsAppHelper.buildReminderMessage(
                memberName = member.name,
                serviceName = serviceName,
                amount = formatTwoDecimals(member.shareAmount),
                adminName = data?.adminName.orEmpty()
            )
            val error = WhatsAppHelper.openWhatsApp(externalActions, member.phone, msg)
            if (error == null) viewModel.onReminderSent() else messenger.show(error)
            viewModel.closeSheet()
        },
        onMarkAsPaid = { viewModel.markAsPaid(member.id) },
        onEditData = { viewModel.openEditMemberData(member.id) },
        onViewHistory = {
            viewModel.closeSheet()
            onMemberHistory(member.id)
        },
        onRemove = {
            if (member.currentStatus.isUnpaid) {
                viewModel.openRemoveMember(member.id)
            } else {
                viewModel.archiveMember(member.id, DebtDecision.FORGIVE)
            }
        },
        onDismiss = viewModel::closeSheet
    )
}
