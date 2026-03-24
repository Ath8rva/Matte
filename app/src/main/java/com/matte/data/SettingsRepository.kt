package com.matte.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "matte_settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val OLLAMA_URL = stringPreferencesKey("ollama_url")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val DEFAULT_TRANSLATE_LANG = stringPreferencesKey("default_translate_lang")
        val SHOW_INDICATOR = booleanPreferencesKey("show_indicator")
        val SETUP_COMPLETED = booleanPreferencesKey("setup_completed")
    }

    val ollamaUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[OLLAMA_URL] ?: "http://localhost:11434"
    }

    val modelName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[MODEL_NAME] ?: "llama3.2"
    }

    val defaultTranslateLang: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[DEFAULT_TRANSLATE_LANG] ?: "English"
    }

    val showIndicator: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SHOW_INDICATOR] ?: true
    }

    val setupCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SETUP_COMPLETED] ?: false
    }

    suspend fun setOllamaUrl(url: String) {
        context.dataStore.edit { it[OLLAMA_URL] = url }
    }

    suspend fun setModelName(model: String) {
        context.dataStore.edit { it[MODEL_NAME] = model }
    }

    suspend fun setDefaultTranslateLang(lang: String) {
        context.dataStore.edit { it[DEFAULT_TRANSLATE_LANG] = lang }
    }

    suspend fun setShowIndicator(show: Boolean) {
        context.dataStore.edit { it[SHOW_INDICATOR] = show }
    }

    suspend fun setSetupCompleted(completed: Boolean) {
        context.dataStore.edit { it[SETUP_COMPLETED] = completed }
    }

    suspend fun getOllamaUrlSync(): String = ollamaUrl.first()
    suspend fun getModelNameSync(): String = modelName.first()
    suspend fun getDefaultTranslateLangSync(): String = defaultTranslateLang.first()
    suspend fun getShowIndicatorSync(): Boolean = showIndicator.first()
}
