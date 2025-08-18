package com.example.fastfood.splash

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property to create DataStore instance
private val Context.dataStore by preferencesDataStore(name = "user_prefs")

object UserPreferences {

    private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")

    // Save login state (true or false)
    suspend fun setUserLoggedIn(context: Context, loggedIn: Boolean) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[IS_LOGGED_IN] = loggedIn
        }
    }

    // Read login state as a Flow<Boolean>
    fun isUserLoggedIn(context: Context): Flow<Boolean> =
        context.dataStore.data
            .map {
                prefs ->
                prefs[IS_LOGGED_IN] ?: false
                 }

}
