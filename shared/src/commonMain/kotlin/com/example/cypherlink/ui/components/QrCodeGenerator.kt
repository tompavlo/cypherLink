package com.example.cypherlink.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb

@Composable
fun QrCodeImage(
    content: String,
    size: Int = 512,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    backgroundColor: Color = Color.White
) {
    val bitmap = remember(content) {
        generateQrCode(content, size, color.toArgb(), backgroundColor.toArgb())
    }
    
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = "QR Code",
            modifier = modifier
        )
    }
}

expect fun generateQrCode(content: String, size: Int, color: Int, backgroundColor: Int): ImageBitmap?
