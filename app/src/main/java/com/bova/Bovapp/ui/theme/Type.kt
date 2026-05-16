package com.bova.Bovapp.ui.theme

import com.bova.Bovapp.R
import androidx.compose.material3.Typography
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

// ─── Google Fonts (Downloadable Fonts via Google Play Services) ───

private val provider = GoogleFont.Provider(
    "com.google.android.gms.fonts",
    "com.google.android.gms",
    R.array.com_google_android_gms_fonts_certs,
)

private val DisplayFontName = GoogleFont("Plus Jakarta Sans")
private val BodyFontName = GoogleFont("Inter")

private val DisplayFontFamily = FontFamily(
    Font(googleFont = DisplayFontName, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = DisplayFontName, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = DisplayFontName, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = DisplayFontName, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = DisplayFontName, fontProvider = provider, weight = FontWeight.ExtraBold),
)

private val BodyFontFamily = FontFamily(
    Font(googleFont = BodyFontName, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = BodyFontName, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = BodyFontName, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = BodyFontName, fontProvider = provider, weight = FontWeight.Bold),
)

// ─── Monospace (system fallback — JetBrains Mono needs local file) ───
private val bovMono = FontFamily.Monospace

// ─── Full Material 3 Typography Scale ───

val bovTypography = Typography(
    // Display / Hero amounts (56px)
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 56.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 61.6.sp,
        letterSpacing = (-0.025).sp,
    ),
    // H1 (38px)
    displayMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 38.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 41.8.sp,
        letterSpacing = (-0.02).sp,
    ),
    // H2 (28px)
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 35.sp,
        letterSpacing = (-0.015).sp,
    ),
    // H3 (22px)
    headlineLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 27.5.sp,
        letterSpacing = (-0.01).sp,
    ),
    // Headline medium (20px) — for card titles, section headers
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    // Headline small (18px)
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    // Title large (22px)
    titleLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    // Title medium (16px) — for cards, dialogs
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 24.sp,
        letterSpacing = 0.015.sp,
    ),
    // Title small (14px) — for section headers
    titleSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 20.sp,
        letterSpacing = 0.01.sp,
    ),
    // Body large (18px) — for reading content
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 18.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 25.2.sp,
    ),
    // Body (16px) — default text
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 22.4.sp,
    ),
    // Small (14px) — secondary text
    bodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 19.6.sp,
    ),
    // Label large (14px) — button text
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 20.sp,
        letterSpacing = 0.01.sp,
    ),
    // Label medium (12px) — uppercase eyebrows, captions
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        letterSpacing = 0.05.sp,
    ),
    // Label small (11px) — tiny labels, legal text
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        letterSpacing = 0.05.sp,
    ),
)

// ─── Monetary amount styles (monospace for readability) ───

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
