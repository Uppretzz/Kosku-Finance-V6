package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.IndonesianStrings
import com.example.ui.i18n.LocalAppStrings

private val MonochromeDarkScheme = darkColorScheme(
    primary = PureWhiteText,
    onPrimary = ObsidianBlack,
    primaryContainer = CharcoalElevated,
    onPrimaryContainer = PureWhiteText,
    secondary = SoftGrayText,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = PureWhiteText,
    tertiary = IncomeGreenDark,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhiteText,
    surface = CharcoalSurface,
    onSurface = PureWhiteText,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = SoftGrayText,
    outline = DarkHairline,
    error = ExpenseRedDark,
    onError = ObsidianBlack,
)

private val MonochromeLightScheme = lightColorScheme(
    primary = InkBlackText,
    onPrimary = CrispWhite,
    primaryContainer = SoftAlabaster,
    onPrimaryContainer = InkBlackText,
    secondary = MediumGrayText,
    onSecondary = CrispWhite,
    secondaryContainer = LightElevated,
    onSecondaryContainer = InkBlackText,
    tertiary = IncomeGreenLight,
    onTertiary = CrispWhite,
    background = CrispWhite,
    onBackground = InkBlackText,
    surface = LightElevated,
    onSurface = InkBlackText,
    surfaceVariant = SoftAlabaster,
    onSurfaceVariant = MediumGrayText,
    outline = LightHairline,
    error = ExpenseRedLight,
    onError = CrispWhite,
)

val KosKuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val LocalKosKuColors = staticCompositionLocalOf { DarkSemanticColors }
val LocalAppearancePrefs = staticCompositionLocalOf { AppearancePreferences() }

@Composable
fun KosKuTheme(
    appearance: AppearancePreferences = AppearancePreferences(),
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearance.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (useDark) MonochromeDarkScheme else MonochromeLightScheme
    val semanticColors = if (useDark) DarkSemanticColors else LightSemanticColors
    val strings = when (appearance.language) {
        AppLanguage.INDONESIAN -> IndonesianStrings
        AppLanguage.ENGLISH -> EnglishStrings
    }

    CompositionLocalProvider(
        LocalKosKuColors provides semanticColors,
        LocalAppearancePrefs provides appearance,
        LocalAppStrings provides strings,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = KosKuShapes,
            content = content,
        )
    }
}
