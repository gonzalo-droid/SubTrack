package com.gondroid.subtrack.feature.onboarding.screens

import com.gondroid.subtrack.core.designsystem.animation.rememberStaggeredEntrance
import com.gondroid.subtrack.core.designsystem.theme.BrandWhatsAppDark

import com.gondroid.subtrack.core.designsystem.theme.AccentPurpleDeep

import com.gondroid.subtrack.core.designsystem.theme.IllustrationYellow

import com.gondroid.subtrack.core.designsystem.theme.IllustrationOrange

import com.gondroid.subtrack.core.designsystem.theme.IllustrationCoralDark

import com.gondroid.subtrack.core.designsystem.theme.IllustrationCoral

import com.gondroid.subtrack.core.designsystem.theme.BrandWhatsApp

import com.gondroid.subtrack.core.designsystem.theme.BgApp

import com.gondroid.subtrack.core.designsystem.theme.AccentPurple

import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.onboarding_welcome_bubble
import com.gondroid.subtrack.resources.onboarding_welcome_calc_result
import com.gondroid.subtrack.resources.onboarding_welcome_calc_total
import com.gondroid.subtrack.resources.onboarding_welcome_cta
import com.gondroid.subtrack.resources.onboarding_welcome_desc_bold
import com.gondroid.subtrack.resources.onboarding_welcome_desc_prefix
import com.gondroid.subtrack.resources.onboarding_welcome_eyebrow
import com.gondroid.subtrack.resources.onboarding_welcome_title

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import com.gondroid.subtrack.core.designsystem.components.buttons.PrimaryButton
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gondroid.subtrack.core.designsystem.animation.rememberFloatOffset
import com.gondroid.subtrack.core.designsystem.theme.AccentGreen
import com.gondroid.subtrack.core.designsystem.theme.BgSurface
import com.gondroid.subtrack.core.designsystem.theme.BorderStrong
import com.gondroid.subtrack.core.designsystem.theme.Spacing
import com.gondroid.subtrack.core.designsystem.theme.SubTrackShapes
import com.gondroid.subtrack.core.designsystem.theme.SubTrackTheme
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextSecondary
import com.gondroid.subtrack.core.designsystem.theme.TextTertiary

private val MEMBER_COLORS = listOf(
    Brush.linearGradient(listOf(IllustrationCoral, IllustrationCoralDark)),
    Brush.linearGradient(listOf(IllustrationYellow, IllustrationOrange)),
    Brush.linearGradient(listOf(AccentPurple, AccentPurpleDeep))
)
private val MEMBER_INITIALS = listOf("M", "C", "S")

/** The one screen before sign-in: what the app does, shown with the WhatsApp charge it writes. */
@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val description = buildAnnotatedString {
        append(stringResource(Res.string.onboarding_welcome_desc_prefix))
        withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
            append(stringResource(Res.string.onboarding_welcome_desc_bold))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = Spacing.base)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            ShareVisual()
        }
        Column(modifier = Modifier.padding(bottom = Spacing.s)) {
            Text(stringResource(Res.string.onboarding_welcome_eyebrow).uppercase(), style = SubTrackType.monoXS, color = AccentGreen)
            Spacer(Modifier.height(Spacing.s))
            Text(stringResource(Res.string.onboarding_welcome_title), style = SubTrackType.displayS, color = TextPrimary)
            Spacer(Modifier.height(Spacing.s))
            Text(description, style = SubTrackType.bodyM, color = TextSecondary)
        }
        PrimaryButton(
            text = stringResource(Res.string.onboarding_welcome_cta),
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.xl)
        )
    }
}

@Composable
private fun ShareVisual() {
    val arrowOffset by rememberFloatOffset(0)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        // WhatsApp bubble
        Box(
            modifier = Modifier
                .shadow(16.dp, SubTrackShapes.l, spotColor = BrandWhatsApp.copy(alpha = 0.3f))
                .clip(SubTrackShapes.l)
                .background(Brush.linearGradient(listOf(BrandWhatsApp, BrandWhatsAppDark)))
                .padding(horizontal = Spacing.m, vertical = Spacing.s)
        ) {
            Text(
                stringResource(Res.string.onboarding_welcome_bubble),
                style = SubTrackType.bodyXS,
                color = Color.White
            )
        }

        // Arrow
        Text(
            "↓",
            style = SubTrackType.headlineL,
            color = AccentGreen,
            modifier = Modifier.graphicsLayer { translationY = arrowOffset.dp.toPx() }
        )

        // Member avatars (staggered)
        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
            MEMBER_INITIALS.forEachIndexed { i, initial ->
                val scale by rememberStaggeredEntrance(i)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .size(44.dp)
                        .clip(SubTrackShapes.circle)
                        .background(MEMBER_COLORS[i])
                        .border(3.dp, BgApp, SubTrackShapes.circle)
                ) {
                    Text(initial, style = SubTrackType.titleL, color = Color.White)
                }
            }
        }

        // Split calculator
        Row(
            modifier = Modifier
                .clip(SubTrackShapes.l)
                .background(BgSurface)
                .border(1.dp, BorderStrong, SubTrackShapes.l)
                .padding(horizontal = Spacing.m, vertical = Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            Text(
                stringResource(Res.string.onboarding_welcome_calc_total),
                style = SubTrackType.monoXS,
                color = TextSecondary
            )
            Text("÷ 4", style = SubTrackType.monoXS, color = TextTertiary)
            Text("=", style = SubTrackType.monoXS, color = TextTertiary)
            Text(
                stringResource(Res.string.onboarding_welcome_calc_result),
                style = SubTrackType.titleL,
                color = AccentGreen
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0C)
@Composable
private fun WelcomePreview() {
    SubTrackTheme {
        WelcomeScreen(onStart = {}, modifier = Modifier.fillMaxSize())
    }
}
