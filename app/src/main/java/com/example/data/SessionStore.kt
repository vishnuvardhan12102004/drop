package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lifeDropDataStore: DataStore<Preferences> by preferencesDataStore(name = "lifedrop_prefs")

data class SessionState(
    val loggedInDonorId: Long = 0L,
    val isAdminAuthenticated: Boolean = false,
    val adminPinHash: String = hashSecret("1234"),
    val emergencyAlertsEnabled: Boolean = true
)

class SessionStore(private val context: Context) {
    private object Keys {
        val LOGGED_IN_DONOR_ID = longPreferencesKey("logged_in_donor_id")
        val IS_ADMIN_LOGGED_IN = booleanPreferencesKey("is_admin_logged_in")
        val ADMIN_PIN_HASH = stringPreferencesKey("admin_pin_hash")
        val EMERGENCY_ALERTS_ENABLED = booleanPreferencesKey("emergency_alerts_enabled")
    }

    val sessionFlow: Flow<SessionState> = context.lifeDropDataStore.data.map { prefs ->
        SessionState(
            loggedInDonorId = prefs[Keys.LOGGED_IN_DONOR_ID] ?: 0L,
            isAdminAuthenticated = prefs[Keys.IS_ADMIN_LOGGED_IN] ?: false,
            adminPinHash = prefs[Keys.ADMIN_PIN_HASH] ?: hashSecret("1234"),
            emergencyAlertsEnabled = prefs[Keys.EMERGENCY_ALERTS_ENABLED] ?: true
        )
    }

    suspend fun setLoggedInDonor(donorId: Long) {
        context.lifeDropDataStore.edit { it[Keys.LOGGED_IN_DONOR_ID] = donorId }
    }

    suspend fun logoutDonor() {
        context.lifeDropDataStore.edit { it[Keys.LOGGED_IN_DONOR_ID] = 0L }
    }

    suspend fun setAdminAuthenticated(authenticated: Boolean) {
        context.lifeDropDataStore.edit { it[Keys.IS_ADMIN_LOGGED_IN] = authenticated }
    }

    suspend fun updateAdminPin(newPin: String) {
        context.lifeDropDataStore.edit { it[Keys.ADMIN_PIN_HASH] = hashSecret(newPin) }
    }

    suspend fun setEmergencyAlerts(enabled: Boolean) {
        context.lifeDropDataStore.edit { it[Keys.EMERGENCY_ALERTS_ENABLED] = enabled }
    }
}
