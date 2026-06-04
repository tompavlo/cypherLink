package com.example.cypherlink.ui

import androidx.compose.runtime.Composable

@Composable
actual fun CommonBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop typically uses ESC key or other buttons, 
    // can be handled at the Window level.
}
