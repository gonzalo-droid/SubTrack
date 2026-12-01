package com.gondroid.subtrack.core.designsystem.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.StartOffset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State

// Slide transition duration between onboarding screens
const val ONBOARDING_TRANSITION_MS = 400

// Float animation for orbit cards in ValueTracker
@Composable
fun rememberFloatOffset(delayMs: Int = 0): State<Float> {
    val inf = rememberInfiniteTransition(label = "float_$delayMs")
    return inf.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            // A delay inside the tween would pause on every cycle
            initialStartOffset = StartOffset(delayMs)
        ),
        label = "float_offset_$delayMs"
    )
}

// Infinite rotation for auth orbit ring
@Composable
fun rememberRotation(): State<Float> {
    val inf = rememberInfiniteTransition(label = "rotation")
    return inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(30_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_rotation"
    )
}

// Sparkle animation (scale + alpha cycle)
@Composable
fun rememberSparkleScale(delayMs: Int): State<Float> {
    val inf = rememberInfiniteTransition(label = "sparkle_$delayMs")
    return inf.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMs)
        ),
        label = "sparkle_scale_$delayMs"
    )
}

@Composable
fun rememberSparkleAlpha(delayMs: Int): State<Float> {
    val inf = rememberInfiniteTransition(label = "sparkle_alpha_$delayMs")
    return inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMs)
        ),
        label = "sparkle_alpha_$delayMs"
    )
}

// Success pop spring spec
val successPopSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMedium
)

/**
 * 0 to 1 for the item at [index]: starts once the step has finished sliding in and never changes the
 * layout (read it in graphicsLayer), so the items that are already visible stay still.
 */
@Composable
fun rememberStaggeredEntrance(index: Int): State<Float> {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(ONBOARDING_TRANSITION_MS + index * 120L)
        progress.animateTo(1f, tween(350, easing = FastOutSlowInEasing))
    }
    return progress.asState()
}
