package com.example.myapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
val SageGreenLight = Color(0xFFE8ECE5)
val SageGreenMain = Color(0xFFB1C2A3)
val SageGreenDark = Color(0xFF7A8F6A)
val SageGreenDeep = Color(0xFF4C5E40)
val SoftDangerRed = Color(0xFFD67D7D) // A muted brick-red that pairs well with sage

// The Gradient for your Box background
val SageGreenGradient = Brush.verticalGradient(
    colors = listOf(SageGreenLight, SageGreenMain)
)
val DesignSage = Color(0xFF9FB2A8)
val DesignCream = Color(0xFFF6F0E2)
val SoftPeach = Color(0xFFFDE8D0)
val LightCream = Color(0xFFF9F6E5)
val SageGreen = Color(0xFF8BA88E)
val TextGray = Color(0xFF4A4A4A)
val BackgroundStart = Color(0xFFE0EADF)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Reuse the app's color palette
val SagePrimary = Color(0xFF6B9071)
val SageLight = Color(0xFFF1F7F3)
val SageMedium = Color(0xFFD3E4D6)
val SageDark = Color(0xFF3E4E42)
val SageAccent = Color(0xFF8AAE8C)
val WhiteSoft = Color(0xFFFAFAFA)
val Charcoal = Color(0xFF2C3E50)

// New accent colors for visual interest
val CalmBlue = Color(0xFF7EC8E3)
val CalmBlueLight = Color(0xFFD4F0FF)
val SoftLavender = Color(0xFFE6E6FA)
val MintGreen = Color(0xFF98FB98).copy(alpha = 0.3f)

// App's sage color palette

val BackgroundSage = Color(0xFFE8F0E6)
val CardCream = Color(0xFFFEFDF7)

// App's sage color palette


// Supporting soft colors
val DustyRose = Color(0xFFE9D4D0)
val LavenderMist = Color(0xFFE2E0F0)
val PowderBlue = Color(0xFFDAEAF0)
val Seafoam = Color(0xFFD8ECE0)
val Butter = Color(0xFFF9F0D6)
val PeachSorbet = Color(0xFFFFE5D9)
val SoftCoral = Color(0xFFFFB5A0)
val Honey = Color(0xFFFFE0A3)
val MintCream = Color(0xFFF2F9F0)

// Gradient definitions
val SageGradient = Brush.linearGradient(
    colors = listOf(SagePrimary, SageAccent)
)

val SoftSunsetGradient = Brush.linearGradient(
    colors = listOf(PeachSorbet, Butter)
)

val CalmGradient = Brush.linearGradient(
    colors = listOf(PowderBlue, LavenderMist)
)

val SageToSeafoamGradient = Brush.linearGradient(
    colors = listOf(SagePrimary, Seafoam)
)

// App's sage color palette


// Supporting soft colors (different set from Terms popup)
val SoftLilac = Color(0xFFE6E0F0)
val MistyBlue = Color(0xFFD4E4F0)
val SageMint = Color(0xFFD0ECD0)
val SoftApricot = Color(0xFFFFE0C0)
val BlushPink = Color(0xFFFADADD)

val PaleMint = Color(0xFFE0F0E0)

val CloudBlue = Color(0xFFD8ECF0)
val SoftRose = Color(0xFFF7D9E0)



val OceanBreezeGradient = Brush.linearGradient(
    colors = listOf(MistyBlue, CloudBlue)
)

val SoftBloomGradient = Brush.linearGradient(
    colors = listOf(BlushPink, SoftRose)
)

val MintGradient = Brush.linearGradient(
    colors = listOf(PaleMint, SageMint)
)
// ==========================================
// SUBTLE SAGE GREEN BACKGROUND
// ==========================================

// Background with subtle sage green

val BackgroundEnd = Color(0xFFEAF2EA)           // Soft sage green
val BackgroundGradient: Brush = Brush.verticalGradient(
    colors = listOf(BackgroundStart, BackgroundEnd)
)

// Text colors
val TextDark = Color(0xFF2D3436)
val TextMedium = Color(0xFF636E72)
val TextLight = Color(0xFFB2BEC3)

// SOFTER TOOL CARD COLORS - More pastel and gentle
val SoftPink = Color(0xFFFFD1D1)                 // Softer pink
val SoftPinkDark = Color(0xFFFFB5B5)              // Softer dark pink

val SkyBlue = Color(0xFFC2E0FF)                   // Softer sky blue
val SkyBlueDark = Color(0xFF9FC9FF)                // Softer dark blue

val SoftPurple = Color(0xFFE8D1FF)                 // Softer lavender
val SoftPurpleDark = Color(0xFFD4B5FF)              // Softer dark purple

// Light backgrounds for cards - Even softer
val PinkLight = Color(0xFFFFF5F5)                  // Very light pink
val BlueLight = Color(0xFFF5FBFF)                   // Very light blue
val PurpleLight = Color(0xFFFAF5FF)                 // Very light purple
