package com.bova.Bovapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Using system sans-serif (Roboto) as fallback for Manrope.
// For production, download Manrope and JetBrains Mono fonts and place in res/font/.
// Then reference them here as FontFamily(Font(R.font.manrope_*))
private val bovSans = FontFamily.Default
private val bovMono = FontFamily.Monospace

val bovTypography = Typography(
    // Display / Hero amounts (56px)
    displayLarge = TextStyle(
        fontFamily = bovSans,
        fontSize = 56.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 61.6.sp,
        letterSpacing = (-0.025).sp,
    ),
    // H1 (38px)
    displayMedium = TextStyle(
        fontFamily = bovSans,
        fontSize = 38.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 41.8.sp,
        letterSpacing = (-0.02).sp,
    ),
    // H2 (28px)
    displaySmall = TextStyle(
        fontFamily = bovSans,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 35.sp,
        letterSpacing = (-0.015).sp,
    ),
    // H3 (22px)
    headlineLarge = TextStyle(
        fontFamily = bovSans,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 27.5.sp,
        letterSpacing = (-0.01).sp,
    ),
    // Body large (18px)
    bodyLarge = TextStyle(
        fontFamily = bovSans,
        fontSize = 18.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 25.2.sp,
    ),
    // Body (16px)
    bodyMedium = TextStyle(
        fontFamily = bovSans,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 22.4.sp,
    ),
    // Small (14px)
    bodySmall = TextStyle(
        fontFamily = bovSans,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 19.6.sp,
    ),
    // Label / caption (12px uppercase)
    labelSmall = TextStyle(
        fontFamily = bovSans,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.8.sp,
        letterSpacing = 0.02.sp,
    ),
)

// Monospace style for amounts
val bovAmountStyle = TextStyle(
    fontFamily = bovMono,
    fontWeight = FontWeight.Medium,
    letterSpacing = (-0.02).sp,
)

val bovAmountHeroStyle = TextStyle(
    fontFamily = bovMono,
    fontSize = 56.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 61.6.sp,
    letterSpacing = (-0.03).sp,
)

val bovAmountLgStyle = TextStyle(
    fontFamily = bovMono,
    fontSize = 38.sp,
    fontWeight = FontWeight.Medium,
    lineHeight = 41.8.sp,
    letterSpacing = (-0.02).sp,
)
