package com.fitfat.user

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController(configure = {
    // The scrollable screen handles IME insets and focused-field relocation.
    onFocusBehavior = OnFocusBehavior.DoNothing
}) { App() }
