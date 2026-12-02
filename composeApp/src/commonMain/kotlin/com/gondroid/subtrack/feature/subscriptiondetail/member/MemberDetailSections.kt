package com.gondroid.subtrack.feature.subscriptiondetail.member

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.gondroid.subtrack.core.designsystem.components.avatar.Avatar
import com.gondroid.subtrack.core.designsystem.components.avatar.ServiceLogo
import com.gondroid.subtrack.core.designsystem.components.buttons.STIconButton
import com.gondroid.subtrack.core.designsystem.components.feedback.LocalSnackbarMessenger
import com.gondroid.subtrack.core.designsystem.components.text.AmountDisplay
import com.gondroid.subtrack.core.designsystem.components.text.AmountSize
import com.gondroid.subtrack.core.designsystem.components.text.Eyebrow
import com.gondroid.subtrack.core.designsystem.components.text.StatusPill
import com.gondroid.subtrack.core.designsystem.theme.AccentAmber
import com.gondroid.subtrack.core.designsystem.theme.AccentAmberBg
import com.gondroid.subtrack.core.designsystem.theme.AccentGreen
import com.gondroid.subtrack.core.designsystem.theme.AccentRed
import com.gondroid.subtrack.core.designsystem.theme.BgSurface
import com.gondroid.subtrack.core.designsystem.theme.BorderDefault
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackShapes
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextSecondary
import com.gondroid.subtrack.core.designsystem.theme.TextTertiary
import com.gondroid.subtrack.core.util.WhatsAppHelper
import com.gondroid.subtrack.core.util.asMoney
import com.gondroid.subtrack.core.util.monthYear
import com.gondroid.subtrack.core.util.toComposeColor
import com.gondroid.subtrack.domain.model.MemberSubscriptionView
import com.gondroid.subtrack.domain.model.Payment
import com.gondroid.subtrack.domain.model.enums.BillingCycle
import com.gondroid.subtrack.domain.model.enums.PaymentStatus
import com.gondroid.subtrack.platform.ExternalActions
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.common_back
import com.gondroid.subtrack.resources.member_detail_admin_section
import com.gondroid.subtrack.resources.member_detail_contact_admin
import com.gondroid.subtrack.resources.member_detail_cycle_monthly
import com.gondroid.subtrack.resources.member_detail_cycle_yearly
import com.gondroid.subtrack.resources.member_detail_exit_action
import com.gondroid.subtrack.resources.member_detail_exit_pending_banner
import com.gondroid.subtrack.resources.member_detail_mark_paid
import com.gondroid.subtrack.resources.member_detail_member_since
import com.gondroid.subtrack.resources.member_detail_my_share
import com.gondroid.subtrack.resources.member_detail_on_time_payments
import com.gondroid.subtrack.resources.member_detail_plan_currency
import com.gondroid.subtrack.resources.member_detail_plan_cutoff
import com.gondroid.subtrack.resources.member_detail_plan_cycle
import com.gondroid.subtrack.resources.member_detail_plan_section
import com.gondroid.subtrack.resources.member_detail_stats_section
import com.gondroid.subtrack.resources.member_detail_status_section
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
internal fun MemberDetailTopBar(serviceName: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.base, vertical = Spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        STIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(Res.string.common_back),
            onClick = onBack
        )
        Spacer(Modifier.width(Spacing.s))
        Text(serviceName, style = SubTrackType.titleL, color = TextPrimary, modifier = Modifier.weight(1f))
    }
}

@Composable
internal fun MemberHeroCard(view: MemberSubscriptionView) {
    Column(
        modifier = Modifier
            .padding(horizontal = Spacing.base)
            .fillMaxWidth()
            .clip(SubTrackShapes.l)
            .background(BgSurface)
            .border(1.dp, BorderDefault, SubTrackShapes.l)
            .padding(Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ServiceLogo(
            serviceName = view.serviceName,
            brandColor = view.brandColor.toComposeColor(),
            size = 56.dp,
            serviceId = view.serviceTemplateId
        )
        Spacer(Modifier.height(Spacing.m))
        Eyebrow(text = stringResource(Res.string.member_detail_my_share))
        Spacer(Modifier.height(Spacing.xs))
        AmountDisplay(
            amount = view.myShareAmount,
            currencySymbol = if (view.currency == "USD") "$" else "S/",
            size = AmountSize.LARGE
        )
        Spacer(Modifier.height(Spacing.s))
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(status = view.myCurrentStatus)
            Text(
                when (view.cycle) {
                    BillingCycle.MONTHLY -> stringResource(Res.string.member_detail_cycle_monthly)
                    BillingCycle.YEARLY -> stringResource(Res.string.member_detail_cycle_yearly)
                    else -> view.cycle.name.lowercase()
                },
                style = SubTrackType.monoXS,
                color = TextTertiary
            )
        }
    }
}

@Composable
internal fun ExitPendingBanner() {
    Row(
        modifier = Modifier
            .padding(horizontal = Spacing.base)
            .fillMaxWidth()
            .clip(SubTrackShapes.m)
            .background(AccentAmberBg)
            .border(1.dp, AccentAmber.copy(alpha = 0.3f), SubTrackShapes.m)
            .padding(Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Warning, null, tint = AccentAmber, modifier = Modifier.size(16.dp))
        Text(
            stringResource(Res.string.member_detail_exit_pending_banner),
            style = SubTrackType.bodyXS,
            color = AccentAmber
        )
    }
}

@Composable
internal fun MemberStatusCard(
    view: MemberSubscriptionView,
    recentPayments: List<Payment>,
    onMarkAsPaid: () -> Unit
) {
    SectionCard(modifier = Modifier.padding(horizontal = Spacing.base)) {
        Eyebrow(text = stringResource(Res.string.member_detail_status_section))
        Spacer(Modifier.height(Spacing.s))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    view.myShareAmount.asMoney(),
                    style = SubTrackType.headlineL,
                    color = when (view.myCurrentStatus) {
                        PaymentStatus.PAID -> AccentGreen
                        PaymentStatus.OVERDUE -> AccentRed
                        else -> AccentAmber
                    }
                )
                Text(
                    "Corte día ${view.cutoffDay}",
                    style = SubTrackType.bodyXS,
                    color = TextTertiary
                )
            }
            if (view.myCurrentStatus != PaymentStatus.PAID) {
                Text(
                    stringResource(Res.string.member_detail_mark_paid),
                    style = SubTrackType.monoXS,
                    color = AccentGreen,
                    modifier = Modifier
                        .clip(SubTrackShapes.s)
                        .background(AccentGreen.copy(alpha = 0.12f))
                        .clickable(onClick = onMarkAsPaid)
                        .padding(horizontal = Spacing.s, vertical = Spacing.xs)
                )
            }
        }

        if (recentPayments.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.s))
            HorizontalDivider(color = BorderDefault)
            Spacer(Modifier.height(Spacing.s))
            RecentPaymentsTimeline(recentPayments.take(3))
        }
    }
}

/** Mini timeline: one dot per recent payment, colored by status. */
@Composable
private fun RecentPaymentsTimeline(payments: List<Payment>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        payments.forEach { payment ->
            val color = when (payment.status) {
                PaymentStatus.PAID -> AccentGreen
                PaymentStatus.LATE -> AccentAmber
                PaymentStatus.OVERDUE -> AccentRed
                PaymentStatus.PENDING -> TextTertiary
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(payment.monthKey.takeLast(2) + "/" + payment.monthKey.take(4).takeLast(2),
                    style = SubTrackType.monoXS, color = TextTertiary)
                Spacer(Modifier.height(2.dp))
                Text("●", style = SubTrackType.monoXS, color = color)
            }
        }
    }
}

@Composable
internal fun AdminContactCard(view: MemberSubscriptionView) {
    val externalActions = koinInject<ExternalActions>()
    val messenger = LocalSnackbarMessenger.current

    SectionCard(modifier = Modifier.padding(horizontal = Spacing.base)) {
        Eyebrow(text = stringResource(Res.string.member_detail_admin_section))
        Spacer(Modifier.height(Spacing.s))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.s)
            ) {
                Avatar(name = view.adminInfo.name, size = 36.dp)
                Text(view.adminInfo.name, style = SubTrackType.bodyM, color = TextPrimary)
            }
            if (view.adminInfo.phone.isNotBlank()) {
                Text(
                    stringResource(Res.string.member_detail_contact_admin),
                    style = SubTrackType.monoXS,
                    color = AccentGreen,
                    modifier = Modifier
                        .clip(SubTrackShapes.s)
                        .background(AccentGreen.copy(alpha = 0.12f))
                        .clickable {
                            val msg = WhatsAppHelper.buildMemberQueryMessage(
                                adminName = view.adminInfo.name,
                                serviceName = view.serviceName
                            )
                            WhatsAppHelper.openWhatsApp(externalActions, view.adminInfo.phone, msg)?.let(messenger::show)
                        }
                        .padding(horizontal = Spacing.s, vertical = Spacing.xs)
                )
            }
        }
    }
}

@Composable
internal fun MemberStatsCard(view: MemberSubscriptionView, recentPayments: List<Payment>) {
    val onTimeCount = recentPayments.count { it.status == PaymentStatus.PAID }
    val joinedFormatted = monthYear(view.myJoinedAt)
    SectionCard(modifier = Modifier.padding(horizontal = Spacing.base)) {
        Eyebrow(text = stringResource(Res.string.member_detail_stats_section))
        Spacer(Modifier.height(Spacing.s))
        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(Res.string.member_detail_member_since, joinedFormatted),
                style = SubTrackType.bodyXS,
                color = TextSecondary
            )
            Text(
                pluralStringResource(Res.plurals.member_detail_on_time_payments, onTimeCount, onTimeCount),
                style = SubTrackType.monoXS,
                color = AccentGreen
            )
        }
    }
}

@Composable
internal fun MemberPlanCard(view: MemberSubscriptionView) {
    SectionCard(modifier = Modifier.padding(horizontal = Spacing.base)) {
        Eyebrow(text = stringResource(Res.string.member_detail_plan_section))
        Spacer(Modifier.height(Spacing.s))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            PlanInfoRow(label = stringResource(Res.string.member_detail_plan_cutoff, view.cutoffDay))
            PlanInfoRow(label = stringResource(Res.string.member_detail_plan_cycle,
                when (view.cycle) {
                    BillingCycle.MONTHLY -> "Mensual"
                    BillingCycle.YEARLY -> "Anual"
                    else -> view.cycle.name
                }
            ))
            PlanInfoRow(label = stringResource(Res.string.member_detail_plan_currency, view.currency))
        }
    }
}

@Composable
internal fun RequestExitAction(onRequestExit: () -> Unit) {
    Text(
        stringResource(Res.string.member_detail_exit_action),
        style = SubTrackType.bodyS,
        color = AccentRed,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRequestExit)
            .padding(horizontal = Spacing.base, vertical = Spacing.m)
    )
}
