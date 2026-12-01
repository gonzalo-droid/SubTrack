package com.gondroid.subtrack

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** iOS entry point: ContentView.swift hosts it. */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController = ComposeUIViewController(
    // The screens make room for the keyboard themselves (imePadding); moving the whole view too would leave a gap
    configure = { onFocusBehavior = OnFocusBehavior.DoNothing }
) { App() }
