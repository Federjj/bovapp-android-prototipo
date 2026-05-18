package com.bova.Bovapp.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

// ─── Dark-theme toggle (set by BovAppTheme) ───
val isBovDarkTheme = mutableStateOf(false)

// ═══════════════════════════════════════════════════════════════
// Brand: Azul Petróleo (always static)
// ═══════════════════════════════════════════════════════════════
val bovTeal50 = Color(0xFFE6F0F2)
val bovTeal100 = Color(0xFFC5DDE2)
val bovTeal200 = Color(0xFF8FB7C0)
val bovTeal300 = Color(0xFF4E8590)
val bovTeal400 = Color(0xFF14525E) // Primary brand
val bovTeal500 = Color(0xFF0E3D46)
val bovTeal600 = Color(0xFF0A2A31)
val bovTeal700 = Color(0xFF06181C)

// ═══════════════════════════════════════════════════════════════
// Light-theme values (private)
// ═══════════════════════════════════════════════════════════════
private val bovFg1_L = Color(0xFF0F1A1D)
private val bovFg2_L = Color(0xFF4B5961)
private val bovFg3_L = Color(0xFF7B8A93)
private val bovFg4_L = Color(0xFFAEBAC1)
private val bovInk_L = Color(0xFF0F1A1D)
private val bovInk2_L = Color(0xFF1E2A2E)
private val bovInk3_L = Color(0xFF3D4A4F)
private val bovLine_L = Color(0xFFE2E8EA)
private val bovLine2_L = Color(0xFFCFD7DA)
private val bovSurface_L = Color(0xFFFFFFFF)
private val bovSurface2_L = Color(0xFFEEF3F5)
private val bovBg_L = Color(0xFFF4F7F8)
private val bovBgDeep_L = Color(0xFFE8EEF0)
private val bovGlassBg_L = Color(0xB8FFFFFF)
private val bovGlassBgStrong_L = Color(0xDBFFFFFF)
private val bovGlassInk_L = Color(0x8C0F1A1D) // dark-on-light glass (used only in dark-mode contexts)

// ═══════════════════════════════════════════════════════════════
// Dark-theme values for TEXT / foreground (private)
// ═══════════════════════════════════════════════════════════════
private val bovFg1_D = Color(0xFFE8EEF0)
private val bovFg2_D = Color(0xFFAEBAC1)
private val bovFg3_D = Color(0xFF8A9BA6)
private val bovFg4_D = Color(0xFF4B5961)
private val bovInk_D = Color(0xFFE8EEF0)
private val bovInk2_D = Color(0xFFCFD7DA)
private val bovInk3_D = Color(0xFFAEBAC1)
private val bovLine_D = Color(0xFF2A383E)
private val bovLine2_D = Color(0xFF3D4A4F)

// ═══════════════════════════════════════════════════════════════
// Theme-aware TEXT colors (auto-switch via isBovDarkTheme)
// Backgrounds stay static — only text/ink/line reacts to dark mode
// ═══════════════════════════════════════════════════════════════
val bovFg1: Color get() = if (isBovDarkTheme.value) bovFg1_D else bovFg1_L
val bovFg2: Color get() = if (isBovDarkTheme.value) bovFg2_D else bovFg2_L
val bovFg3: Color get() = if (isBovDarkTheme.value) bovFg3_D else bovFg3_L
val bovFg4: Color get() = if (isBovDarkTheme.value) bovFg4_D else bovFg4_L

val bovInk: Color get() = if (isBovDarkTheme.value) bovInk_D else bovInk_L
val bovInk2: Color get() = if (isBovDarkTheme.value) bovInk2_D else bovInk2_L
val bovInk3: Color get() = if (isBovDarkTheme.value) bovInk3_D else bovInk3_L

val bovLine: Color get() = if (isBovDarkTheme.value) bovLine_D else bovLine_L
val bovLine2: Color get() = if (isBovDarkTheme.value) bovLine2_D else bovLine2_L

// ═══════════════════════════════════════════════════════════════
// Glass backgrounds (static — app is always light theme)
// ═══════════════════════════════════════════════════════════════
val bovSurface: Color = bovSurface_L
val bovSurface2: Color = bovSurface2_L
val bovBg: Color = bovBg_L
val bovBgDeep: Color = bovBgDeep_L

/** Frosted white glass — 80% opaque (0xCC = 204/255). Background subtly shows through. */
val bovGlassBg: Color = Color(0xCCFFFFFF)
/** Stronger glass — 90% opaque. For emphasis. */
val bovGlassBgStrong: Color = Color(0xE6FFFFFF)
/** Dark-tinted glass — 60% dark teal. Used sparingly for depth. */
val bovGlassInk: Color = Color(0x990F1A1D)

// ═══════════════════════════════════════════════════════════════
// Semantic (static)
// ═══════════════════════════════════════════════════════════════
val bovWorked = Color(0xFF2F8F66)
val bovWorkedBg = Color(0xFFE0F0E8)
val bovWorkedStrong = Color(0xFF1F6A47)

val bovNotWorked = Color(0xFFC94A4A)
val bovNotWorkedBg = Color(0xFFF6E1E1)
val bovNotWorkedStrong = Color(0xFFA03333)

val bovNoRecord = Color(0xFFAEBAC1)
val bovNoRecordBg = Color(0xFFEAEFF1)

val bovInfo = bovTeal400
val bovInfoBg = bovTeal50

val bovWarn = Color(0xFFCC8A1F)
val bovWarnBg = Color(0xFFF6ECD4)

val bovGreen400 = Color(0xFF2F8F66)

// ═══════════════════════════════════════════════════════════════
// Brand: Amber/Orange (aliased → teal)
// ═══════════════════════════════════════════════════════════════
val bovAmber50 get() = bovTeal50
val bovAmber100 get() = bovTeal100
val bovAmber200 get() = bovTeal200
val bovAmber300 get() = bovTeal300
val bovAmber400 get() = bovTeal400
val bovAmber500 get() = bovTeal500
val bovAmber600 get() = bovTeal600
val bovAmber700 get() = bovTeal700

// ═══════════════════════════════════════════════════════════════
// Dark-mode-aware semantic backgrounds
// ═══════════════════════════════════════════════════════════════
val bovWorkedBgDark get() = if (isBovDarkTheme.value) Color(0xFF1A3A28) else bovWorkedBg
val bovWorkedStrongDark get() = if (isBovDarkTheme.value) Color(0xFF4AAF7A) else bovWorkedStrong
val bovNotWorkedBgDark get() = if (isBovDarkTheme.value) Color(0xFF3A1A1A) else bovNotWorkedBg
val bovNotWorkedStrongDark get() = if (isBovDarkTheme.value) Color(0xFFE06060) else bovNotWorkedStrong
