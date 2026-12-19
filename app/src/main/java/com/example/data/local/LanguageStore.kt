package com.example.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores the user's selected in-app language in SharedPreferences so switching
 * between Spanish and English persists across restarts without altering the
 * Room database schema or resetting saved restaurants.
 */
class LanguageStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private val _language = MutableStateFlow(readSavedLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private fun readSavedLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, null)
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.ES
    }

    fun setLanguage(language: AppLanguage) {
        if (_language.value == language) return
        prefs.edit { putString(KEY_LANGUAGE, language.code) }
        _language.value = language
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.ES) AppLanguage.EN else AppLanguage.ES
        setLanguage(next)
    }

    companion object {
        private const val PREFS_NAME = "recorrido_language_prefs"
        private const val KEY_LANGUAGE = "app_language"
    }
}
