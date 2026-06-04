package com.example.cypherlink.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A layered Glassmorphism component.
 * Blurs the background without affecting the content placed inside it.
 */
@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    blurRadius: Dp = 20.dp,
    opacity: Float = 0.08f,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .graphicsLayer {
                this.shape = shape
                clip = true
            }
            .wrapContentSize() // Ensure parent wraps content
    ) {
        // Background layer: This is what gets blurred.
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(blurRadius)
                .background(Color.White.copy(alpha = opacity))
        )
        
        // Border and Content layer
        Box(
            modifier = Modifier
                .wrapContentSize()
                .border(
                    width = 0.5.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = shape
                )
        ) {
            content()
        }
    }
}

fun Modifier.primaryGradient(): Modifier = this.then(
    Modifier.background(
        brush = Brush.linearGradient(
            colors = listOf(ElectricBlue, PrimaryContainer)
        )
    )
)
