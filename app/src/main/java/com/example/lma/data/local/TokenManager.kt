package com.example.lma.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "auth_preferences")

data class CachedUser(
    val id: Int,
    val email: String,
    val createdAt: String
)

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("access_token")
        private val USER_ID_KEY = intPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_CREATED_AT_KEY = stringPreferencesKey("user_created_at")
    }

    suspend fun getToken(): String? {
        return context.dataStore.data.first()[TOKEN_KEY]
    }

    suspend fun getCachedUser(): CachedUser? {
        val preferences = context.dataStore.data.first()
        val id = preferences[USER_ID_KEY] ?: return null
        val email = preferences[USER_EMAIL_KEY] ?: return null
        val createdAt = preferences[USER_CREATED_AT_KEY] ?: return null

        return CachedUser(id, email, createdAt)
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit {
            it[TOKEN_KEY] = token
        }
    }

    suspend fun saveUser(user: CachedUser) {
        context.dataStore.edit {
            it[USER_ID_KEY] = user.id
            it[USER_EMAIL_KEY] = user.email
            it[USER_CREATED_AT_KEY] = user.createdAt
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(TOKEN_KEY)
            it.remove(USER_ID_KEY)
            it.remove(USER_EMAIL_KEY)
            it.remove(USER_CREATED_AT_KEY)
        }
    }
}