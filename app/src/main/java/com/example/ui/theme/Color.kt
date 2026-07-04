package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Gen Z "Moneyz" Branding Palette
val NeonGreen = Color(0xFF00E676)
val ElectricBlue = Color(0xFF00B0FF)
val GenZPink = Color(0xFFF50057)

// Premium Dark Slate surfaces (Brutalist Modernism - AMOLED Pure Black Theme)
val CosmicBlack = Color(0xFF000000)
val DarkSlateSec = Color(0xFF0A0A0A)
val CardSlateTer = Color(0xFF121212)

// UI indicators (green for Owed, red for Owes, soft gray for labels)
val GreenOwed = Color(0xFF00E676)
val RedOwes = Color(0xFFFF3366)
val TextGray = Color(0xFF95A1B2)

// Theme mapping colors - Dark Mode focus
val PrimaryDark = NeonGreen
val OnPrimaryDark = Color(0xFF00210B)
val SecondaryDark = ElectricBlue
val OnSecondaryDark = Color(0xFF001A33)
val TertiaryDark = GenZPink
val OnTertiaryDark = Color(0xFF3F0012)
val BackgroundDark = CosmicBlack
val OnBackgroundDark = Color(0xFFE2E6ED)
val SurfaceDark = DarkSlateSec
val OnSurfaceDark = Color(0xFFE2E6ED)
val SurfaceVariantDark = CardSlateTer
val OnSurfaceVariantDark = TextGray

// Theme mapping colors - Light Mode fallback
val PrimaryLight = Color(0xFF007A3B)
val OnPrimaryLight = Color(0xFFFFFFFF)
val SecondaryLight = Color(0xFF00609C)
val OnSecondaryLight = Color(0xFFFFFFFF)
val TertiaryLight = Color(0xFF9E003D)
val OnTertiaryLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFF7F9FC)
val OnBackgroundLight = Color(0xFF121824)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF121824)
val SurfaceVariantLight = Color(0xFFE2E6ED)
val OnSurfaceVariantLight = Color(0xFF4A5568)
