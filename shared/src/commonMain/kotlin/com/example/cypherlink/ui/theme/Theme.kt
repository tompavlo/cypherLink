package com.example.cypherlink.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = NeonPurple,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = CyanNeon,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    background = Obsidian,
    onBackground = OnSurface,
    surface = Obsidian,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

@Composable
fun KineticTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Initialize logging once
    remember { 
        Napier.base(DebugAntilog())
        true 
    }

    // We prioritize Dark Theme for OLED efficiency as per design specs
    val colorScheme = DarkColorScheme 

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KineticTypography(),
        shapes = KineticShapes,
        content = content
    )
}
