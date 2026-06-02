package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kise_settings")

class AppSettingsRepository(private val context: Context) {

    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("language") // "am" or "en"
        val THEME_KEY = booleanPreferencesKey("is_dark_mode")
        val APP_THEME_KEY = stringPreferencesKey("app_theme")
        val PIN_KEY = stringPreferencesKey("app_pin")
        val PROFILE_NAME_KEY = stringPreferencesKey("profile_name")
        val PROFILE_PIC_URI_KEY = stringPreferencesKey("profile_pic_uri")

        fun hashPin(pin: String): String {
            val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: "am"
    }

    val isDarkModeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[THEME_KEY] ?: false
    }

    val appThemeFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[APP_THEME_KEY] ?: "white"
    }

    val pinFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PIN_KEY]
    }

    val profileNameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PROFILE_NAME_KEY] ?: "Kise User"
    }

    val profilePicUriFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PROFILE_PIC_URI_KEY]
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = lang
        }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = isDark
        }
    }

    suspend fun setAppTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[APP_THEME_KEY] = theme
        }
    }

    suspend fun setPin(pin: String?) {
        context.dataStore.edit { preferences ->
            if (pin == null) {
                preferences.remove(PIN_KEY)
            } else {
                preferences[PIN_KEY] = hashPin(pin)
            }
        }
    }

    suspend fun setProfileName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PROFILE_NAME_KEY] = name
        }
    }

    suspend fun setProfilePicUri(uriString: String?) {
        context.dataStore.edit { preferences ->
            if (uriString == null) {
                preferences.remove(PROFILE_PIC_URI_KEY)
            } else {
                preferences[PROFILE_PIC_URI_KEY] = uriString
            }
        }
    }
}
