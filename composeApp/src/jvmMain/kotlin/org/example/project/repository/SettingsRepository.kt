package org.example.project.repository

import org.example.project.database.Database
import org.example.project.ui.theme.ThemeType

/**
 * Repository for managing user settings and preferences.
 * Handles persistence of settings through the database layer.
 */
class SettingsRepository {
    companion object {
        // Setting keys
        const val KEY_THEME_TYPE = "theme_type"
        const val KEY_FONT_SCALE = "font_scale"
        
        // Default values
        const val DEFAULT_THEME_TYPE = "LIGHT"
        const val DEFAULT_FONT_SCALE = "1.0"
    }
    
    /**
     * Get the user's preferred theme type
     */
    fun getThemeType(): ThemeType {
        val themeName = Database.getSetting(KEY_THEME_TYPE) ?: DEFAULT_THEME_TYPE
        return try {
            ThemeType.valueOf(themeName)
        } catch (e: IllegalArgumentException) {
            ThemeType.LIGHT
        }
    }
    
    /**
     * Save the user's preferred theme type
     */
    fun saveThemeType(themeType: ThemeType) {
        Database.saveSetting(KEY_THEME_TYPE, themeType.name)
    }
    
    /**
     * Get the user's preferred font scale
     */
    fun getFontScale(): Float {
        val scaleStr = Database.getSetting(KEY_FONT_SCALE) ?: DEFAULT_FONT_SCALE
        return try {
            scaleStr.toFloat()
        } catch (e: NumberFormatException) {
            1.0f
        }
    }
    
    /**
     * Save the user's preferred font scale
     */
    fun saveFontScale(scale: Float) {
        Database.saveSetting(KEY_FONT_SCALE, scale.toString())
    }
    
    /**
     * Get all settings as a map
     */
    fun getAllSettings(): Map<String, String> {
        return Database.getAllSettings()
    }
    
    /**
     * Save a custom setting
     */
    fun saveSetting(key: String, value: String) {
        Database.saveSetting(key, value)
    }
    
    /**
     * Get a custom setting
     */
    fun getSetting(key: String, defaultValue: String): String {
        return Database.getSetting(key) ?: defaultValue
    }
}