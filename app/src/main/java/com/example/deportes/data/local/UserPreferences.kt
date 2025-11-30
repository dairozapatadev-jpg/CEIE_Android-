package com.example.deportes.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {
    
    companion object {
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_ADMIN = booleanPreferencesKey("is_admin")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val REGISTERED_USERS = stringSetPreferencesKey("registered_users")
    }
    
    val userName: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_NAME]
    }
    
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }
    
    val isAdmin: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_ADMIN] ?: false
    }
    
    val isPremium: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_PREMIUM] ?: false
    }
    
    val registeredUsers: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[REGISTERED_USERS] ?: emptySet()
    }
    
    suspend fun saveUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME] = name
            preferences[IS_LOGGED_IN] = true
            
            // Agregar a usuarios registrados
            val currentUsers = preferences[REGISTERED_USERS]?.toMutableSet() ?: mutableSetOf()
            currentUsers.add(name)
            preferences[REGISTERED_USERS] = currentUsers
        }
    }
    
    suspend fun setAdmin(isAdmin: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_ADMIN] = isAdmin
            preferences[IS_LOGGED_IN] = true
        }
    }
    
    suspend fun setPremium(isPremium: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_PREMIUM] = isPremium
        }
    }
    
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences[IS_ADMIN] = false
        }
    }
    
    suspend fun getRegisteredUsersSet(): Set<String> {
        return context.dataStore.data.map { preferences ->
            preferences[REGISTERED_USERS] ?: emptySet()
        }.first()
    }
}

