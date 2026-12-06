package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "matemagica_prefs")

data class AppPreferences(
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val largeText: Boolean = false,
    val activeStudentId: String = "",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 17,
    val reminderMinute: Int = 30,
    val lastCloudSyncMillis: Long = 0L,
    val pendingDeletedStudentIds: Set<String> = emptySet()
)

class UserPreferencesManager(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val ACTIVE_STUDENT_ID = stringPreferencesKey("active_student_id")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val PENDING_DELETED_STUDENTS = stringSetPreferencesKey("pending_deleted_students")
    }

    val preferencesFlow: Flow<AppPreferences> = appContext.dataStore.data.map { prefs ->
        val themeRaw = prefs[Keys.THEME] ?: ThemePreference.LIGHT.name
        val theme = ThemePreference.entries.firstOrNull { it.name == themeRaw } ?: ThemePreference.LIGHT
        AppPreferences(
            themePreference = theme,
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            activeStudentId = prefs[Keys.ACTIVE_STUDENT_ID] ?: "",
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 17,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            lastCloudSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
            pendingDeletedStudentIds = prefs[Keys.PENDING_DELETED_STUDENTS] ?: emptySet()
        )
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        appContext.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setLargeText(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun setActiveStudentId(studentId: String) {
        appContext.dataStore.edit { it[Keys.ACTIVE_STUDENT_ID] = studentId }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        appContext.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setLastCloudSyncMillis(millis: Long) {
        appContext.dataStore.edit { it[Keys.LAST_SYNC_MILLIS] = millis }
    }

    suspend fun addPendingDeletedStudentId(studentId: String) {
        appContext.dataStore.edit { prefs ->
            val current = prefs[Keys.PENDING_DELETED_STUDENTS] ?: emptySet()
            prefs[Keys.PENDING_DELETED_STUDENTS] = current + studentId
        }
    }

    suspend fun removePendingDeletedStudentId(studentId: String) {
        appContext.dataStore.edit { prefs ->
            val current = prefs[Keys.PENDING_DELETED_STUDENTS] ?: emptySet()
            prefs[Keys.PENDING_DELETED_STUDENTS] = current - studentId
        }
    }
}
