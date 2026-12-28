package com.blinkbus.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// BLINK BUS Unified Design System Palette
// Primary Accent: Sunset Orange (#F97316)
// Secondary Pairing: Deep Midnight Navy (#102A43)
// ─────────────────────────────────────────────────────────────────────────────
val MidnightNavy = Color(0xFF102A43)       // Secondary brand colour (contrast & authority)
val MidnightNavyLight = Color(0xFF1E3A5F)  // Subtle tonal navy for pressed/elevated states

// Primary Brand Action Accent — Sunset Orange
val SunsetOrange = Color(0xFFF97316)
val SunsetOrangeDark = Color(0xFFEA580C)
val SunsetOrangeSoft = Color(0xFFFFF3E4)

// Mapped aliases so every screen across BlinkBus inherits Sunset Orange consistently
val VibrantTeal = SunsetOrange
val VibrantTealDark = SunsetOrangeDark
val VibrantTealSoft = SunsetOrangeSoft

val PureWhite = Color(0xFFFFFFFF)          // Cards & main surfaces
val CloudGrey = Color(0xFFF3F6F9)          // Screen background
val LightBlueGrey = Color(0xFFECF1F7)      // Secondary surfaces & staff bubbles
val WarmAmber = Color(0xFFFFB547)          // Highlights & rating stars

// Functional semantic colours
val StatusGreen = Color(0xFF16A36A)        // Success
val StatusGreenSoft = Color(0xFFE7F6EF)
val StatusRed = Color(0xFFE05252)          // Error / Cancelled
val StatusRedSoft = Color(0xFFFDECEC)
val StatusAmber = Color(0xFFE89B27)        // Delayed / Warning
val StatusAmberSoft = Color(0xFFFFF4E3)
val StatusBlue = Color(0xFF3984D6)         // Informational
val StatusBlueSoft = Color(0xFFEBF3FC)

// Neutrals & typography inks
val TextPrimary = Color(0xFF102A43)
val TextSecondary = Color(0xFF52667A)
val TextMuted = Color(0xFF7B8E9F)
val DividerSubtle = Color(0xFFDAE3EC)
val SlateInactive = Color(0xFF8395A7)

// ─────────────────────────────────────────────────────────────────────────────
// Preserved legacy aliases (used by existing NH 58 Rider/Conductor/Cab screens)
// ─────────────────────────────────────────────────────────────────────────────
val BrandPrimary = MidnightNavy
val SignalEmerald = StatusGreen
val AmberCaution = StatusAmber
val AlertCrimson = StatusRed

val SurfaceDaylight = CloudGrey
val SurfaceCardLight = PureWhite
val BorderLight = DividerSubtle
val TextDaylightPrimary = TextPrimary
val TextDaylightMuted = TextSecondary

// High-Contrast Dark HUD surface (Cab Driver mode only)
val SurfaceCabDark = Color(0xFF0F172A)
val SurfaceCabCard = Color(0xFF1E293B)
val BorderDark = Color(0xFF334155)
val TextCabPrimary = Color(0xFFF8FAFC)
val TextCabMuted = Color(0xFFCBD5E1)
