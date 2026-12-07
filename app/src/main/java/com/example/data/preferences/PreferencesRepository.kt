package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.GlassLayerConfig
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kosku_preferences")

data class BackupPreferences(
    val autoBackupEnabled: Boolean = false,
    val backupDirectoryUri: String? = null,
    val backupDirectoryLabel: String = "Not selected",
    val retentionCount: Int = 5,
    val scheduleIntervalHours: Int = 24,
    val lastBackupMillis: Long? = null,
    val lastBackupStatus: String = "No backup yet",
    val lastBackupError: String? = null,
)

data class UserProfileState(
    val onboardingCompleted: Boolean = false,
    val name: String = "",
    val age: Int = 0,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val APP_LANGUAGE = stringPreferencesKey("app_language")

        // Animation, Navigation & Splash
        val PAGE_TRANSITION_SPEED = floatPreferencesKey("page_transition_speed")
        val INDICATOR_TRANSITION_SPEED = floatPreferencesKey("indicator_transition_speed")
        val BOTTOM_NAV_RADIUS = floatPreferencesKey("bottom_nav_radius_dp")
        val INDICATOR_RADIUS = floatPreferencesKey("indicator_radius_dp")
        val SHOW_SPLASH_SCREEN = booleanPreferencesKey("show_splash_screen")
        val SPLASH_DURATION = floatPreferencesKey("splash_duration_seconds")
        val SPLASH_TRANSITION_DURATION_MS = intPreferencesKey("splash_transition_duration_ms")

        // Button Glass
        val BTN_ENABLED = booleanPreferencesKey("btn_glass_enabled")
        val BTN_BLUR = floatPreferencesKey("btn_glass_blur")
        val BTN_TRANSPARENCY = floatPreferencesKey("btn_glass_transparency")
        val BTN_REFRACTION = floatPreferencesKey("btn_glass_refraction")
        val BTN_REFLECTION = floatPreferencesKey("btn_glass_reflection")
        val BTN_BORDER = floatPreferencesKey("btn_glass_border")
        val BTN_DEPTH = floatPreferencesKey("btn_glass_depth")

        // Surface Glass
        val SURF_ENABLED = booleanPreferencesKey("surf_glass_enabled")
        val SURF_BLUR = floatPreferencesKey("surf_glass_blur")
        val SURF_TRANSPARENCY = floatPreferencesKey("surf_glass_transparency")
        val SURF_REFRACTION = floatPreferencesKey("surf_glass_refraction")
        val SURF_REFLECTION = floatPreferencesKey("surf_glass_reflection")
        val SURF_BORDER = floatPreferencesKey("surf_glass_border")
        val SURF_DEPTH = floatPreferencesKey("surf_glass_depth")

        // Page Indicator Glass
        val IND_ENABLED = booleanPreferencesKey("ind_glass_enabled")
        val IND_BLUR = floatPreferencesKey("ind_glass_blur")
        val IND_TRANSPARENCY = floatPreferencesKey("ind_glass_transparency")
        val IND_REFRACTION = floatPreferencesKey("ind_glass_refraction")
        val IND_REFLECTION = floatPreferencesKey("ind_glass_reflection")
        val IND_BORDER = floatPreferencesKey("ind_glass_border")
        val IND_DEPTH = floatPreferencesKey("ind_glass_depth")

        // User Profile & Onboarding
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_AGE = intPreferencesKey("user_age")

        // Backup
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val BACKUP_DIR_URI = stringPreferencesKey("backup_dir_uri")
        val BACKUP_DIR_LABEL = stringPreferencesKey("backup_dir_label")
        val BACKUP_RETENTION = intPreferencesKey("backup_retention")
        val BACKUP_INTERVAL_HOURS = intPreferencesKey("backup_interval_hours")
        val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
        val LAST_BACKUP_STATUS = stringPreferencesKey("last_backup_status")
        val LAST_BACKUP_ERROR = stringPreferencesKey("last_backup_error")

        // Security & App Mode
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val DEMO_MODE_ACTIVE = booleanPreferencesKey("demo_mode_active")

        // Celebrations & Confetti
        val CONFETTI_ENABLED = booleanPreferencesKey("confetti_enabled")
        val CONFETTI_INTENSITY = floatPreferencesKey("confetti_intensity")
        val CELEBRATED_MILESTONES = stringSetPreferencesKey("celebrated_balance_milestones")
    }

    private val safePreferencesFlow: Flow<Preferences> = context.dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    val appearanceFlow: Flow<AppearancePreferences> = safePreferencesFlow.map { prefs ->
        val theme = runCatching {
            ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)

        val language = runCatching {
            AppLanguage.valueOf(prefs[Keys.APP_LANGUAGE] ?: AppLanguage.INDONESIAN.name)
        }.getOrDefault(AppLanguage.INDONESIAN)

        AppearancePreferences(
            themeMode = theme,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            language = language,
            pageTransitionSpeed = (prefs[Keys.PAGE_TRANSITION_SPEED] ?: 0.7f).coerceIn(0f, 1f),
            indicatorTransitionSpeed = (prefs[Keys.INDICATOR_TRANSITION_SPEED] ?: 0.7f).coerceIn(0f, 1f),
            bottomNavRadiusDp = (prefs[Keys.BOTTOM_NAV_RADIUS] ?: 28f).coerceIn(8f, 36f),
            indicatorRadiusDp = (prefs[Keys.INDICATOR_RADIUS] ?: 20f).coerceIn(6f, 28f),
            showSplashScreen = prefs[Keys.SHOW_SPLASH_SCREEN] ?: true,
            splashDurationSeconds = (prefs[Keys.SPLASH_DURATION] ?: 4.0f).coerceIn(3.0f, 6.0f),
            splashTransitionDurationMs = (prefs[Keys.SPLASH_TRANSITION_DURATION_MS] ?: 1200).coerceIn(300, 2000),
            buttonGlass = GlassLayerConfig(
                enabled = prefs[Keys.BTN_ENABLED] ?: GlassLayerConfig.DefaultButton.enabled,
                blurIntensity = prefs[Keys.BTN_BLUR] ?: GlassLayerConfig.DefaultButton.blurIntensity,
                transparency = prefs[Keys.BTN_TRANSPARENCY] ?: GlassLayerConfig.DefaultButton.transparency,
                refractionIntensity = prefs[Keys.BTN_REFRACTION] ?: GlassLayerConfig.DefaultButton.refractionIntensity,
                reflectionIntensity = prefs[Keys.BTN_REFLECTION] ?: GlassLayerConfig.DefaultButton.reflectionIntensity,
                borderBrightness = prefs[Keys.BTN_BORDER] ?: GlassLayerConfig.DefaultButton.borderBrightness,
                depthIntensity = prefs[Keys.BTN_DEPTH] ?: GlassLayerConfig.DefaultButton.depthIntensity,
            ),
            surfaceGlass = GlassLayerConfig(
                enabled = prefs[Keys.SURF_ENABLED] ?: GlassLayerConfig.DefaultSurface.enabled,
                blurIntensity = prefs[Keys.SURF_BLUR] ?: GlassLayerConfig.DefaultSurface.blurIntensity,
                transparency = prefs[Keys.SURF_TRANSPARENCY] ?: GlassLayerConfig.DefaultSurface.transparency,
                refractionIntensity = prefs[Keys.SURF_REFRACTION] ?: GlassLayerConfig.DefaultSurface.refractionIntensity,
                reflectionIntensity = prefs[Keys.SURF_REFLECTION] ?: GlassLayerConfig.DefaultSurface.reflectionIntensity,
                borderBrightness = prefs[Keys.SURF_BORDER] ?: GlassLayerConfig.DefaultSurface.borderBrightness,
                depthIntensity = prefs[Keys.SURF_DEPTH] ?: GlassLayerConfig.DefaultSurface.depthIntensity,
            ),
            indicatorGlass = GlassLayerConfig(
                enabled = prefs[Keys.IND_ENABLED] ?: GlassLayerConfig.DefaultIndicator.enabled,
                blurIntensity = prefs[Keys.IND_BLUR] ?: GlassLayerConfig.DefaultIndicator.blurIntensity,
                transparency = prefs[Keys.IND_TRANSPARENCY] ?: GlassLayerConfig.DefaultIndicator.transparency,
                refractionIntensity = prefs[Keys.IND_REFRACTION] ?: GlassLayerConfig.DefaultIndicator.refractionIntensity,
                reflectionIntensity = prefs[Keys.IND_REFLECTION] ?: GlassLayerConfig.DefaultIndicator.reflectionIntensity,
                borderBrightness = prefs[Keys.IND_BORDER] ?: GlassLayerConfig.DefaultIndicator.borderBrightness,
                depthIntensity = prefs[Keys.IND_DEPTH] ?: GlassLayerConfig.DefaultIndicator.depthIntensity,
            ),
            confettiEnabled = prefs[Keys.CONFETTI_ENABLED] ?: true,
            confettiIntensity = (prefs[Keys.CONFETTI_INTENSITY] ?: 0.75f).coerceIn(0.25f, 1.0f),
        )
    }

    val userProfileFlow: Flow<UserProfileState> = safePreferencesFlow.map { prefs ->
        UserProfileState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            name = prefs[Keys.USER_NAME] ?: "",
            age = prefs[Keys.USER_AGE] ?: 0,
        )
    }

    val backupPreferencesFlow: Flow<BackupPreferences> = safePreferencesFlow.map { prefs ->
        BackupPreferences(
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: false,
            backupDirectoryUri = prefs[Keys.BACKUP_DIR_URI],
            backupDirectoryLabel = prefs[Keys.BACKUP_DIR_LABEL] ?: "Not selected",
            retentionCount = prefs[Keys.BACKUP_RETENTION] ?: 5,
            scheduleIntervalHours = prefs[Keys.BACKUP_INTERVAL_HOURS] ?: 24,
            lastBackupMillis = prefs[Keys.LAST_BACKUP_MILLIS],
            lastBackupStatus = prefs[Keys.LAST_BACKUP_STATUS] ?: "No backup yet",
            lastBackupError = prefs[Keys.LAST_BACKUP_ERROR],
        )
    }

    val isPinEnabledFlow: Flow<Boolean> = safePreferencesFlow.map { prefs ->
        !prefs[Keys.PIN_HASH].isNullOrEmpty()
    }

    val demoModeActiveFlow: Flow<Boolean> = safePreferencesFlow.map { prefs ->
        prefs[Keys.DEMO_MODE_ACTIVE] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setPageTransitionSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.PAGE_TRANSITION_SPEED] = speed.coerceIn(0f, 1f) }
    }

    suspend fun setIndicatorTransitionSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.INDICATOR_TRANSITION_SPEED] = speed.coerceIn(0f, 1f) }
    }

    suspend fun setBottomNavRadius(radiusDp: Float) {
        context.dataStore.edit { it[Keys.BOTTOM_NAV_RADIUS] = radiusDp.coerceIn(8f, 36f) }
    }

    suspend fun setIndicatorRadius(radiusDp: Float) {
        context.dataStore.edit { it[Keys.INDICATOR_RADIUS] = radiusDp.coerceIn(6f, 28f) }
    }

    suspend fun setShowSplashScreen(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SPLASH_SCREEN] = enabled }
    }

    suspend fun setSplashDurationSeconds(seconds: Float) {
        context.dataStore.edit { it[Keys.SPLASH_DURATION] = seconds.coerceIn(3.0f, 6.0f) }
    }

    suspend fun setSplashTransitionDurationMs(durationMs: Int) {
        context.dataStore.edit { it[Keys.SPLASH_TRANSITION_DURATION_MS] = durationMs.coerceIn(300, 2000) }
    }

    suspend fun resetSplashSettings() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_SPLASH_SCREEN] = true
            prefs[Keys.SPLASH_DURATION] = 4.0f
            prefs[Keys.SPLASH_TRANSITION_DURATION_MS] = 1200
        }
    }

    suspend fun saveUserProfile(name: String, age: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim()
            prefs[Keys.USER_AGE] = age.coerceIn(1, 120)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateButtonGlass(config: GlassLayerConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BTN_ENABLED] = config.enabled
            prefs[Keys.BTN_BLUR] = config.blurIntensity.coerceIn(0f, 1f)
            prefs[Keys.BTN_TRANSPARENCY] = config.transparency.coerceIn(0f, 1f)
            prefs[Keys.BTN_REFRACTION] = config.refractionIntensity.coerceIn(0f, 1f)
            prefs[Keys.BTN_REFLECTION] = config.reflectionIntensity.coerceIn(0f, 1f)
            prefs[Keys.BTN_BORDER] = config.borderBrightness.coerceIn(0f, 1f)
            prefs[Keys.BTN_DEPTH] = config.depthIntensity.coerceIn(0f, 1f)
        }
    }

    suspend fun updateSurfaceGlass(config: GlassLayerConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SURF_ENABLED] = config.enabled
            prefs[Keys.SURF_BLUR] = config.blurIntensity.coerceIn(0f, 1f)
            prefs[Keys.SURF_TRANSPARENCY] = config.transparency.coerceIn(0f, 1f)
            prefs[Keys.SURF_REFRACTION] = config.refractionIntensity.coerceIn(0f, 1f)
            prefs[Keys.SURF_REFLECTION] = config.reflectionIntensity.coerceIn(0f, 1f)
            prefs[Keys.SURF_BORDER] = config.borderBrightness.coerceIn(0f, 1f)
            prefs[Keys.SURF_DEPTH] = config.depthIntensity.coerceIn(0f, 1f)
        }
    }

    suspend fun updateIndicatorGlass(config: GlassLayerConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IND_ENABLED] = config.enabled
            prefs[Keys.IND_BLUR] = config.blurIntensity.coerceIn(0f, 1f)
            prefs[Keys.IND_TRANSPARENCY] = config.transparency.coerceIn(0f, 1f)
            prefs[Keys.IND_REFRACTION] = config.refractionIntensity.coerceIn(0f, 1f)
            prefs[Keys.IND_REFLECTION] = config.reflectionIntensity.coerceIn(0f, 1f)
            prefs[Keys.IND_BORDER] = config.borderBrightness.coerceIn(0f, 1f)
            prefs[Keys.IND_DEPTH] = config.depthIntensity.coerceIn(0f, 1f)
        }
    }

    suspend fun resetButtonGlass() = updateButtonGlass(GlassLayerConfig.DefaultButton)

    suspend fun resetSurfaceGlass() = updateSurfaceGlass(GlassLayerConfig.DefaultSurface)

    suspend fun resetIndicatorGlass() = updateIndicatorGlass(GlassLayerConfig.DefaultIndicator)

    suspend fun resetAllGlass() {
        resetButtonGlass()
        resetSurfaceGlass()
        resetIndicatorGlass()
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_BACKUP_ENABLED] = enabled }
    }

    suspend fun setBackupDirectory(uri: String?, label: String) {
        context.dataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(Keys.BACKUP_DIR_URI)
            } else {
                prefs[Keys.BACKUP_DIR_URI] = uri
            }
            prefs[Keys.BACKUP_DIR_LABEL] = label
        }
    }

    suspend fun setBackupRetention(count: Int) {
        context.dataStore.edit { it[Keys.BACKUP_RETENTION] = count.coerceIn(1, 30) }
    }

    suspend fun setBackupIntervalHours(hours: Int) {
        context.dataStore.edit { it[Keys.BACKUP_INTERVAL_HOURS] = hours.coerceIn(6, 168) }
    }

    suspend fun recordBackupOutcome(timestampMillis: Long, status: String, error: String?) {
        context.dataStore.edit { prefs ->
            if (error == null) {
                prefs[Keys.LAST_BACKUP_MILLIS] = timestampMillis
                prefs.remove(Keys.LAST_BACKUP_ERROR)
            } else {
                prefs[Keys.LAST_BACKUP_ERROR] = error
            }
            prefs[Keys.LAST_BACKUP_STATUS] = status
        }
    }

    suspend fun getBackupPreferencesOnce(): BackupPreferences = backupPreferencesFlow.first()

    suspend fun setDemoModeActive(active: Boolean) {
        context.dataStore.edit { it[Keys.DEMO_MODE_ACTIVE] = active }
    }

    suspend fun setConfettiEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFETTI_ENABLED] = enabled }
    }

    suspend fun setConfettiIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.CONFETTI_INTENSITY] = intensity.coerceIn(0.25f, 1.0f) }
    }

    suspend fun getCelebratedMilestonesOnce(): Set<Long> {
        val prefs = safePreferencesFlow.first()
        return prefs[Keys.CELEBRATED_MILESTONES]
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun markMilestonesCelebrated(tiers: Collection<Long>) {
        if (tiers.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CELEBRATED_MILESTONES].orEmpty().toMutableSet()
            tiers.forEach { current.add(it.toString()) }
            prefs[Keys.CELEBRATED_MILESTONES] = current
        }
    }

    suspend fun clearCelebratedMilestones() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.CELEBRATED_MILESTONES)
        }
    }

    suspend fun setPin(pin: String) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = sha256("$saltHex:$pin")
        context.dataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = saltHex
            prefs[Keys.PIN_HASH] = hash
        }
    }

    suspend fun clearPin() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.PIN_SALT)
            prefs.remove(Keys.PIN_HASH)
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = safePreferencesFlow.first()
        val salt = prefs[Keys.PIN_SALT] ?: return false
        val expectedHash = prefs[Keys.PIN_HASH] ?: return false
        return sha256("$salt:$pin") == expectedHash
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
