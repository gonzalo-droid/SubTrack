package com.gondroid.subtrack.feature.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.subtrack.core.designsystem.components.cards.SurfaceCard
import com.gondroid.subtrack.core.designsystem.components.indicators.ProgressBar
import com.gondroid.subtrack.core.designsystem.theme.AccentGreen
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackTheme
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextSecondary
import com.gondroid.subtrack.core.designsystem.theme.TextTertiary
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.dashboard_getting_started_add_people
import com.gondroid.subtrack.resources.dashboard_getting_started_add_people_desc
import com.gondroid.subtrack.resources.dashboard_getting_started_add_subscription
import com.gondroid.subtrack.resources.dashboard_getting_started_add_subscription_desc
import com.gondroid.subtrack.resources.dashboard_getting_started_dismiss_cd
import com.gondroid.subtrack.resources.dashboard_getting_started_done_state
import com.gondroid.subtrack.resources.dashboard_getting_started_progress
import com.gondroid.subtrack.resources.dashboard_getting_started_send_charge
import com.gondroid.subtrack.resources.dashboard_getting_started_send_charge_desc
import com.gondroid.subtrack.resources.dashboard_getting_started_set_alias
import com.gondroid.subtrack.resources.dashboard_getting_started_set_alias_desc
import com.gondroid.subtrack.resources.dashboard_getting_started_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val GettingStartedStep.title: StringResource get() = when (this) {
    GettingStartedStep.ADD_SUBSCRIPTION -> Res.string.dashboard_getting_started_add_subscription
    GettingStartedStep.ADD_PEOPLE -> Res.string.dashboard_getting_started_add_people
    GettingStartedStep.SET_ALIAS -> Res.string.dashboard_getting_started_set_alias
    GettingStartedStep.SEND_CHARGE -> Res.string.dashboard_getting_started_send_charge
}

private val GettingStartedStep.desc: StringResource get() = when (this) {
    GettingStartedStep.ADD_SUBSCRIPTION -> Res.string.dashboard_getting_started_add_subscription_desc
    GettingStartedStep.ADD_PEOPLE -> Res.string.dashboard_getting_started_add_people_desc
    GettingStartedStep.SET_ALIAS -> Res.string.dashboard_getting_started_set_alias_desc
    GettingStartedStep.SEND_CHARGE -> Res.string.dashboard_getting_started_send_charge_desc
}

/** "Primeros pasos": each pending step opens the screen that completes it. */
@Composable
internal fun GettingStartedCard(
    state: GettingStarted,
    onStepClick: (GettingStartedStep) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = GettingStartedStep.entries.size
    SurfaceCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.m)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(Res.string.dashboard_getting_started_title), style = SubTrackType.headlineS, color = TextPrimary)
                Text(
                    stringResource(Res.string.dashboard_getting_started_progress, state.doneCount, total),
                    style = SubTrackType.monoXS,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = stringResource(Res.string.dashboard_getting_started_dismiss_cd),
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(Spacing.s))
        ProgressBar(progress = state.doneCount / total.toFloat(), progressColor = SolidColor(AccentGreen))
        Spacer(Modifier.height(Spacing.xs))
        GettingStartedStep.entries.forEach { step ->
            StepRow(step = step, done = step in state.done, onClick = { onStepClick(step) })
        }
    }
}

@Composable
private fun StepRow(step: GettingStartedStep, done: Boolean, onClick: () -> Unit) {
    val doneState = stringResource(Res.string.dashboard_getting_started_done_state)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (done) Modifier.semantics { stateDescription = doneState } else Modifier.clickable(role = Role.Button, onClick = onClick))
            .padding(vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Icon(
            if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) AccentGreen else TextTertiary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(step.title), style = SubTrackType.bodyM, color = if (done) TextSecondary else TextPrimary)
            if (!done) Text(stringResource(step.desc), style = SubTrackType.bodyXS, color = TextSecondary)
        }
        if (!done) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(20.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C)
@Composable
private fun GettingStartedCardPreview() {
    SubTrackTheme {
        GettingStartedCard(
            state = GettingStarted(setOf(GettingStartedStep.ADD_SUBSCRIPTION)),
            onStepClick = {},
            onDismiss = {},
            modifier = Modifier.padding(Spacing.base)
        )
    }
}
