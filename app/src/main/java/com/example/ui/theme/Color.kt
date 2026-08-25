package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ==========================================
// MIDNIGHT LUXURY THEME PALETTE
// Deep obsidian midnight velvet & regal champagne gold
// ==========================================

// Midnight Canvas & Surfaces
val ImmersiveBackground = Color(0xFF07080E) // Deep Obsidian Midnight
val ImmersiveSurface = Color(0xFF0F111B)    // Midnight Velvet
val ImmersiveSurfaceContainer = Color(0xFF151826) // Luxury Card Background
val ImmersiveSurfaceVariant = Color(0xFF1D2235)   // Elevated Midnight Slate
val ImmersiveGlassCard = Color(0xFF131624)

// Regal Champagne Gold (Primary Accent)
val GoldAccentPrimary = Color(0xFFE5C158)
val GoldAccentPrimaryVariant = Color(0xFFC69223)
val GoldOnPrimary = Color(0xFF1A1202)
val GoldPrimaryContainer = Color(0xFF2E2208)
val GoldOnPrimaryContainer = Color(0xFFFDE68A)

// Backward-compatible alias for primary accent
val RoseAccentPrimary = GoldAccentPrimary
val RoseAccentPrimaryVariant = GoldAccentPrimaryVariant
val RoseOnPrimary = GoldOnPrimary
val RosePrimaryContainer = GoldPrimaryContainer
val RoseOnPrimaryContainer = GoldOnPrimaryContainer

// Warm Rose Gold & Bronze Amber (Secondary Accent)
val RoseGoldSecondary = Color(0xFFE5A882)
val RoseGoldOnSecondary = Color(0xFF261208)
val RoseGoldSecondaryContainer = Color(0xFF3B2012)
val RoseGoldOnSecondaryContainer = Color(0xFFFFDEC9)

// Backward-compatible alias for secondary accent
val CoralSecondary = RoseGoldSecondary
val CoralOnSecondary = RoseGoldOnSecondary
val CoralSecondaryContainer = RoseGoldSecondaryContainer
val CoralOnSecondaryContainer = RoseGoldOnSecondaryContainer

// Royal Velvet Amethyst (Tertiary Accent)
val AmethystTertiary = Color(0xFFA78BFA)
val AmethystOnTertiary = Color(0xFF230D42)
val AmethystTertiaryContainer = Color(0xFF371C61)
val AmethystOnTertiaryContainer = Color(0xFFEDE9FE)

// Backward-compatible alias for tertiary accent
val VioletTertiary = AmethystTertiary
val VioletOnTertiary = AmethystOnTertiary
val VioletTertiaryContainer = AmethystTertiaryContainer
val VioletOnTertiaryContainer = AmethystOnTertiaryContainer

// Luxury Typography
val TextPrimary = Color(0xFFFDFBF7)   // Warm Ivory Silk
val TextSecondary = Color(0xFFB4BAC9) // Silvered Pearl Slate
val TextMuted = Color(0xFF727A92)     // Muted Midnight Slate

// Luxury Gold-Shimmer Glass Borders
val GlassBorderColor = Color(0x38D4AF37)        // 22% Translucent Champagne Gold
val GlassBorderColorSubtle = Color(0x1CD4AF37)  // 11% Translucent Champagne Gold
val GlassFillColor = Color(0x12FFFFFF)          // Frosted Glass Fill

// Luxury Gradient Brushes
val LuxuryGoldGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFFDE087), Color(0xFFE5C158), Color(0xFFB38118))
)

val RoseGoldGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFF5C6A5), Color(0xFFE5A882), Color(0xFF9E5C38))
)

val MidnightVelvetGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF181C2C), Color(0xFF0B0D14))
)

// Backward-compatible alias for gradient brush
val RoseGradientBrush = LuxuryGoldGradientBrush

val CardGlowBrush = Brush.radialGradient(
    colors = listOf(Color(0x33E5C158), Color(0x00E5C158)),
    radius = 300f
)
