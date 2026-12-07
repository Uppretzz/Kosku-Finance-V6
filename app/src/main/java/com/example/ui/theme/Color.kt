package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Monochrome Dark Palette
val ObsidianBlack = Color(0xFF07080A)
val CharcoalSurface = Color(0xFF111317)
val CharcoalElevated = Color(0xFF181B21)
val PureWhiteText = Color(0xFFF5F6F8)
val SoftGrayText = Color(0xFF989FA9)
val MutedGrayDark = Color(0xFF626872)
val DarkHairline = Color(0xFF242830)

// Monochrome Light Palette
val CrispWhite = Color(0xFFF1F4F8)
val SoftAlabaster = Color(0xFFE6EBF2)
val LightElevated = Color(0xFFFFFFFF)
val InkBlackText = Color(0xFF0D0F12)
val MediumGrayText = Color(0xFF525A66)
val MutedGrayLight = Color(0xFF838B97)
val LightHairline = Color(0xFFCCD3DF)

// Restrained Financial Semantic Indicators
val IncomeGreenDark = Color(0xFF4CC38A)
val IncomeGreenLight = Color(0xFF1E7E54)
val ExpenseRedDark = Color(0xFFE06C75)
val ExpenseRedLight = Color(0xFFC23E48)
val WarningAmberDark = Color(0xFFD99B4E)
val WarningAmberLight = Color(0xFFB5721E)

@Immutable
data class KosKuSemanticColors(
    val isDark: Boolean,
    val primaryBg: Color,
    val secondaryBg: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val hairline: Color,
    val income: Color,
    val expense: Color,
    val warning: Color,
    val glassBaseTint: Color,
    val glassHighlight: Color,
    val glassShadow: Color,
)

val DarkSemanticColors = KosKuSemanticColors(
    isDark = true,
    primaryBg = ObsidianBlack,
    secondaryBg = CharcoalSurface,
    primaryText = PureWhiteText,
    secondaryText = SoftGrayText,
    mutedText = MutedGrayDark,
    hairline = DarkHairline,
    income = IncomeGreenDark,
    expense = ExpenseRedDark,
    warning = WarningAmberDark,
    glassBaseTint = Color(0xFF1A1D24),
    glassHighlight = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000),
)

val LightSemanticColors = KosKuSemanticColors(
    isDark = false,
    primaryBg = CrispWhite,
    secondaryBg = SoftAlabaster,
    primaryText = InkBlackText,
    secondaryText = MediumGrayText,
    mutedText = MutedGrayLight,
    hairline = LightHairline,
    income = IncomeGreenLight,
    expense = ExpenseRedLight,
    warning = WarningAmberLight,
    glassBaseTint = Color(0xFFFFFFFF),
    glassHighlight = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF1C2026),
)
