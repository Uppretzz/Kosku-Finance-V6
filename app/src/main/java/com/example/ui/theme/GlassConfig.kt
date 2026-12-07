package com.example.ui.theme

import androidx.compose.runtime.Immutable

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
}

enum class AppLanguage(val code: String) {
    INDONESIAN("id"),
    ENGLISH("en"),
}

@Immutable
data class GlassLayerConfig(
    val enabled: Boolean,
    val blurIntensity: Float,       // 0.0f .. 1.0f
    val transparency: Float,        // 0.0f .. 1.0f
    val refractionIntensity: Float, // 0.0f .. 1.0f
    val reflectionIntensity: Float, // 0.0f .. 1.0f
    val borderBrightness: Float,    // 0.0f .. 1.0f
    val depthIntensity: Float = 0.55f, // 0.0f .. 1.0f
) {
    companion object {
        val DefaultButton = GlassLayerConfig(
            enabled = true,
            blurIntensity = 0.75f,
            transparency = 0.20f,
            refractionIntensity = 0.65f,
            reflectionIntensity = 0.70f,
            borderBrightness = 0.65f,
            depthIntensity = 0.55f,
        )

        val DefaultSurface = GlassLayerConfig(
            enabled = true,
            blurIntensity = 0.08f,
            transparency = 0.18f,
            refractionIntensity = 0.35f,
            reflectionIntensity = 0.45f,
            borderBrightness = 0.35f,
            depthIntensity = 0.40f,
        )

        val DefaultIndicator = GlassLayerConfig(
            enabled = true,
            blurIntensity = 0.45f,
            transparency = 0.28f,
            refractionIntensity = 0.72f,
            reflectionIntensity = 0.75f,
            borderBrightness = 0.72f,
            depthIntensity = 0.68f,
        )
    }
}

@Immutable
data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val animationsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val pageTransitionSpeed: Float = 0.7f,      // 0f (slow) .. 1f (fast)
    val indicatorTransitionSpeed: Float = 0.7f, // 0f (slow) .. 1f (fast)
    val bottomNavRadiusDp: Float = 28f,         // 8f .. 36f
    val indicatorRadiusDp: Float = 20f,         // 6f .. 28f
    val showSplashScreen: Boolean = true,
    val splashDurationSeconds: Float = 4.0f,    // 3.0f .. 6.0f
    val splashTransitionDurationMs: Int = 1200, // 300 .. 2000
    val buttonGlass: GlassLayerConfig = GlassLayerConfig.DefaultButton,
    val surfaceGlass: GlassLayerConfig = GlassLayerConfig.DefaultSurface,
    val indicatorGlass: GlassLayerConfig = GlassLayerConfig.DefaultIndicator,
    val confettiEnabled: Boolean = true,
    val confettiIntensity: Float = 0.75f,       // 0.3f .. 1.0f
) {
    fun pageTransitionDurationMs(): Int {
        if (!animationsEnabled) return 0
        // 0.0 -> 650ms, 1.0 -> 90ms
        return (650f - pageTransitionSpeed.coerceIn(0f, 1f) * 560f).toInt()
    }

    fun indicatorSpringStiffness(): Float {
        // 0.0 -> 140f (slow silky), 1.0 -> 950f (snappy fast)
        return 140f + indicatorTransitionSpeed.coerceIn(0f, 1f) * 810f
    }
}
