package com.example.cypherlink.ui.components

import androidx.compose.runtime.Composable

@Composable
expect fun QrCodeScanner(
    onResult: (String) -> Unit
)
