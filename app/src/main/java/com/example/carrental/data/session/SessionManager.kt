package com.example.carrental.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(
    name = "user_session"
)

class SessionManager(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    private val userIdKey = longPreferencesKey("user_id")

    val userId: Flow<Long?> = dataStore.data.map { preferences ->
        preferences[userIdKey]
    }

    suspend fun saveSession(userId: Long) {
        dataStore.edit { preferences ->
            preferences[userIdKey] = userId
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(userIdKey)
        }
    }
}


