package com.gondroid.subtrack.core.designsystem.components.indicators

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/** Shows [content] only when loading takes noticeably long: local data arrives in a frame or two and a skeleton would flash. */
@Composable
fun DelayedLoading(content: @Composable () -> Unit) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(250)
        show = true
    }
    if (show) content()
}
