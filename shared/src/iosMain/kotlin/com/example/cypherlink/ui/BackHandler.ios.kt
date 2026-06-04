package com.example.cypherlink.ui

import androidx.compose.runtime.Composable

@Composable
actual fun CommonBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS handles back navigation via gestures mostly, 
    // but we can implement specific logic if needed.
}
