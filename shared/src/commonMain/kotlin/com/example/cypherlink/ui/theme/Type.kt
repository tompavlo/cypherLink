package com.example.cypherlink.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import org.jetbrains.compose.resources.Font
import cypherlink.shared.generated.resources.Res
import cypherlink.shared.generated.resources.geist_regular
import cypherlink.shared.generated.resources.geist_semibold
import cypherlink.shared.generated.resources.jetbrains_mono

@Composable
fun KineticTypography(): Typography {
    val Geist = FontFamily(
        Font(Res.font.geist_regular, FontWeight.Normal),
        Font(Res.font.geist_semibold, FontWeight.SemiBold)
    )
    
    val JetBrainsMono = FontFamily(
        Font(Res.font.jetbrains_mono, FontWeight.Medium)
    )

    return Typography(
        headlineLarge = TextStyle(
            fontFamily = Geist,
            fontSize = 32.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 40.sp,
            letterSpacing = (-0.02).em
        ),
        headlineMedium = TextStyle(
            fontFamily = Geist,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 32.sp,
            letterSpacing = (-0.01).em
        ),
        bodyLarge = TextStyle(
            fontFamily = Geist,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = Geist,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 20.sp
        ),
        labelSmall = TextStyle(
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 16.sp,
            letterSpacing = 0.05.em
        )
    )
}
