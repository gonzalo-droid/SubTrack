package com.gondroid.subtrack.feature.onboarding.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.gondroid.subtrack.core.designsystem.components.buttons.PrimaryButton
import com.gondroid.subtrack.core.designsystem.components.text.Eyebrow
import com.gondroid.subtrack.core.designsystem.theme.AccentBlue
import com.gondroid.subtrack.core.designsystem.theme.AccentBlueBg
import com.gondroid.subtrack.core.designsystem.theme.AccentGreen
import com.gondroid.subtrack.core.designsystem.theme.AccentGreenBg
import com.gondroid.subtrack.core.designsystem.theme.AccentPurple
import com.gondroid.subtrack.core.designsystem.theme.AccentPurpleBg
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackTheme
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextSecondary
import com.gondroid.subtrack.core.preferences.UsageRole
import com.gondroid.subtrack.feature.createsubscription.steps.WhoPaysOption
import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.onboarding_role_charge
import com.gondroid.subtrack.resources.onboarding_role_charge_desc
import com.gondroid.subtrack.resources.onboarding_role_continue
import com.gondroid.subtrack.resources.onboarding_role_eyebrow
import com.gondroid.subtrack.resources.onboarding_role_hint
import com.gondroid.subtrack.resources.onboarding_role_pay_share
import com.gondroid.subtrack.resources.onboarding_role_pay_share_desc
import com.gondroid.subtrack.resources.onboarding_role_personal
import com.gondroid.subtrack.resources.onboarding_role_personal_desc
import com.gondroid.subtrack.resources.onboarding_role_title
import com.gondroid.subtrack.resources.onboarding_skip_for_now
import org.jetbrains.compose.resources.stringResource

/** After sign-in: how the user will use the app. The answer opens the create wizard in the right mode. */
@Composable
fun RoleScreen(
    onContinue: (UsageRole) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selected by rememberSaveable { mutableStateOf<UsageRole?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = Spacing.base)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(Spacing.xl))
            Eyebrow(text = stringResource(Res.string.onboarding_role_eyebrow))
            Spacer(Modifier.height(Spacing.xs))
            Text(stringResource(Res.string.onboarding_role_title), style = SubTrackType.displayS, color = TextPrimary)
            Spacer(Modifier.height(Spacing.xs))
            Text(stringResource(Res.string.onboarding_role_hint), style = SubTrackType.bodyS, color = TextSecondary)
            Spacer(Modifier.height(Spacing.l))
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
                modifier = Modifier.selectableGroup()
            ) {
                WhoPaysOption(
                    icon = Icons.Outlined.People,
                    iconBg = AccentGreenBg,
                    iconTint = AccentGreen,
                    title = stringResource(Res.string.onboarding_role_charge),
                    desc = stringResource(Res.string.onboarding_role_charge_desc),
                    selected = selected == UsageRole.CHARGE_OTHERS,
                    onClick = { selected = UsageRole.CHARGE_OTHERS }
                )
                WhoPaysOption(
                    icon = Icons.Outlined.Person,
                    iconBg = AccentPurpleBg,
                    iconTint = AccentPurple,
                    title = stringResource(Res.string.onboarding_role_personal),
                    desc = stringResource(Res.string.onboarding_role_personal_desc),
                    selected = selected == UsageRole.PERSONAL,
                    onClick = { selected = UsageRole.PERSONAL }
                )
                WhoPaysOption(
                    icon = Icons.Outlined.Receipt,
                    iconBg = AccentBlueBg,
                    iconTint = AccentBlue,
                    title = stringResource(Res.string.onboarding_role_pay_share),
                    desc = stringResource(Res.string.onboarding_role_pay_share_desc),
                    selected = selected == UsageRole.PAY_MY_SHARE,
                    onClick = { selected = UsageRole.PAY_MY_SHARE }
                )
            }
            Spacer(Modifier.height(Spacing.l))
        }
        PrimaryButton(
            text = stringResource(Res.string.onboarding_role_continue),
            onClick = { selected?.let(onContinue) },
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            stringResource(Res.string.onboarding_skip_for_now),
            style = SubTrackType.bodyS,
            color = TextSecondary,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable(role = Role.Button, onClick = onSkip)
                .minimumInteractiveComponentSize()
                .padding(horizontal = Spacing.m)
        )
        Spacer(Modifier.height(Spacing.s))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF050506)
@Composable
private fun RolePreview() {
    SubTrackTheme { RoleScreen(onContinue = {}, onSkip = {}, modifier = Modifier.fillMaxSize()) }
}
