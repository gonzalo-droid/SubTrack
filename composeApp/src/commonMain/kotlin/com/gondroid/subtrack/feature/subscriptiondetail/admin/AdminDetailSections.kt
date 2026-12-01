package com.gondroid.subtrack.feature.subscriptiondetail.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gondroid.subtrack.core.designsystem.components.avatar.ServiceLogo
import com.gondroid.subtrack.core.designsystem.components.buttons.STIconButton
import com.gondroid.subtrack.core.designsystem.components.text.AmountDisplay
import com.gondroid.subtrack.core.designsystem.components.text.AmountSize
import com.gondroid.subtrack.core.designsystem.components.text.Badge
import com.gondroid.subtrack.core.designsystem.components.text.BadgeVariant
import com.gondroid.subtrack.core.designsystem.theme.AccentRed
import com.gondroid.subtrack.core.designsystem.theme.BgSurface
import com.gondroid.subtrack.core.designsystem.theme.BorderDefault
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextSecondary
import com.gondroid.subtrack.core.designsystem.theme.TextTertiary
import com.gondroid.subtrack.core.util.toComposeColor
import com.gondroid.subtrack.domain.util.formatTwoDecimals
import com.gondroid.subtrack.feature.subscriptiondetail.admin.components.ArchivedDivider
import com.gondroid.subtrack.feature.subscriptiondetail.admin.components.ArchivedMemberRow
import com.gondroid.subtrack.feature.subscriptiondetail.admin.components.CobranzaBar
import com.gondroid.subtrack.feature.subscriptiondetail.admin.components.MemberRow
import com.gondroid.subtrack.feature.subscriptiondetail.admin.components.TimelineItem
import com.gondroid.subtrack.feature.subscriptiondetail.admin.components.TimelineLegend
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.common_cancel
import com.gondroid.subtrack.resources.member_sheet_add_step1_title
import com.gondroid.subtrack.resources.subscription_delete_desc
import com.gondroid.subtrack.resources.subscription_delete_title
import com.gondroid.subtrack.resources.subscription_detail_admin_tag
import com.gondroid.subtrack.resources.subscription_detail_back_cd
import com.gondroid.subtrack.resources.subscription_detail_history_months
import com.gondroid.subtrack.resources.subscription_detail_history_title
import com.gondroid.subtrack.resources.subscription_detail_members_count
import com.gondroid.subtrack.resources.subscription_detail_members_title
import com.gondroid.subtrack.resources.subscription_detail_plan_label
import com.gondroid.subtrack.resources.subscription_menu_delete
import com.gondroid.subtrack.resources.subscription_paused_tag
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DeleteSubscriptionDialog(
    subscriptionName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.subscription_delete_title, subscriptionName), color = TextPrimary) },
        text = { Text(stringResource(Res.string.subscription_delete_desc), color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Res.string.subscription_menu_delete), color = AccentRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.common_cancel), color = TextSecondary)
            }
        },
        containerColor = BgSurface
    )
}

@Composable
internal fun AdminDetailTopBar(
    isPaused: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onDeleteRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.l, vertical = Spacing.s),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        STIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(Res.string.subscription_detail_back_cd),
            onClick = onBack
        )
        SubscriptionMenu(
            isPaused = isPaused,
            onEdit = onEdit,
            onSetPaused = onSetPaused,
            onDelete = onDeleteRequest
        )
    }
}

@Composable
internal fun AdminDetailHero(data: AdminDetailData) {
    val sub = data.subscription
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.base),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        ServiceLogo(serviceName = sub.name, brandColor = sub.brandColor.toComposeColor(), size = 64.dp, serviceId = sub.serviceTemplateId)
        Text(
            text = sub.name,
            style = SubTrackType.displayS,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        val activeCount = data.activeMembers.size + 1
        Text(
            text = pluralStringResource(
                Res.plurals.subscription_detail_plan_label,
                activeCount,
                sub.category.name.lowercase().replaceFirstChar { it.uppercase() },
                activeCount
            ),
            style = SubTrackType.monoXS,
            color = TextTertiary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Badge(text = stringResource(Res.string.subscription_detail_admin_tag), variant = BadgeVariant.ADMIN)
            if (sub.isPaused) {
                Badge(text = stringResource(Res.string.subscription_paused_tag), variant = BadgeVariant.NEUTRAL)
            }
        }
        AmountDisplay(amount = sub.totalAmount, size = AmountSize.MEDIUM)
        CutoffPill(cutoffDay = sub.cutoffDay)
    }
}

@Composable
private fun MembersHeader(data: AdminDetailData, onAddMember: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.base),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.subscription_detail_members_title),
            style = SubTrackType.headlineS,
            color = TextPrimary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            // "each" only makes sense when everyone pays the same
            val share = data.activeMembers.map { it.shareAmount }.distinct().singleOrNull()
            Text(
                text = if (share == null) "${data.activeMembers.size}" else stringResource(
                    Res.string.subscription_detail_members_count,
                    data.activeMembers.size,
                    formatTwoDecimals(share)
                ),
                style = SubTrackType.monoXS,
                color = TextTertiary
            )
            Spacer(Modifier.width(Spacing.s))
            STIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = stringResource(Res.string.member_sheet_add_step1_title),
                onClick = onAddMember
            )
        }
    }
}

/** Members header, active member rows and the collect bar. */
internal fun LazyListScope.adminMembersSection(
    data: AdminDetailData,
    onAddMember: () -> Unit,
    onMemberTap: (String) -> Unit,
    onCobranzaTap: () -> Unit
) {
    item { MembersHeader(data = data, onAddMember = onAddMember) }

    items(data.activeMembers, key = { it.id }) { member ->
        MemberRow(
            member = member,
            onClick = { onMemberTap(member.id) },
            modifier = Modifier.padding(horizontal = Spacing.base)
        )
        HorizontalDivider(
            modifier = Modifier.padding(start = (Spacing.base.value + 40 + Spacing.m.value).dp),
            color = BorderDefault,
            thickness = 0.5.dp
        )
    }

    if (data.pendingPaymentsCount > 0) {
        item {
            Spacer(Modifier.height(Spacing.m))
            CobranzaBar(
                pendingCount = data.pendingPaymentsCount,
                singlePendingName = data.singlePendingName,
                totalAmount = data.pendingAmount,
                onClick = onCobranzaTap,
                modifier = Modifier.padding(horizontal = Spacing.base)
            )
        }
    }
}

/** Monthly payment timeline with its legend. */
internal fun LazyListScope.adminHistorySection(data: AdminDetailData) {
    item {
        SectionHeader(
            title = stringResource(Res.string.subscription_detail_history_title),
            trailing = pluralStringResource(Res.plurals.subscription_detail_history_months, data.monthlyHistory.size, data.monthlyHistory.size),
            modifier = Modifier.padding(horizontal = Spacing.base)
        )
    }

    items(data.monthlyHistory, key = { it.monthKey }) { summary ->
        TimelineItem(summary = summary, modifier = Modifier.padding(horizontal = Spacing.base))
    }
    if (data.monthlyHistory.isNotEmpty()) {
        item {
            TimelineLegend(Modifier.padding(horizontal = Spacing.base).padding(top = Spacing.xs))
        }
    }
}

/** Archived members, shown only when there are any. */
internal fun LazyListScope.adminArchivedSection(data: AdminDetailData, onArchivedTap: (String) -> Unit) {
    if (data.archivedMembers.isEmpty()) return
    item { Spacer(Modifier.height(Spacing.l)) }
    item {
        ArchivedDivider(
            count = data.archivedMembers.size,
            modifier = Modifier.padding(horizontal = Spacing.base)
        )
    }
    item {
        Spacer(Modifier.height(Spacing.s))
        ArchivedHelpCard(modifier = Modifier.padding(horizontal = Spacing.base))
    }
    items(data.archivedMembers, key = { "archived_${it.id}" }) { member ->
        Spacer(Modifier.height(Spacing.s))
        ArchivedMemberRow(
            member = member,
            onClick = { onArchivedTap(member.id) },
            modifier = Modifier.padding(horizontal = Spacing.base)
        )
    }
}
