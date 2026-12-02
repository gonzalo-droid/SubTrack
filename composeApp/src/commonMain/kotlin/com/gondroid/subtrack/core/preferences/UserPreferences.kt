package com.gondroid.subtrack.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

/** File name kept from the Android-only version, so existing installs keep their flags. */
const val USER_PREFS_FILE = "user_prefs.preferences_pb"

/** Each platform passes the absolute path of [USER_PREFS_FILE]. */
fun createUserPrefsDataStore(path: String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { path.toPath() })

class UserPreferences(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val NOTIFICATION_PERMISSION_REQUESTED = booleanPreferencesKey("notif_permission_requested")
        private val USAGE_ROLE = stringPreferencesKey("usage_role")
        private val CHARGE_SENT = booleanPreferencesKey("charge_sent")
        private val GETTING_STARTED_DISMISSED = booleanPreferencesKey("getting_started_dismissed")
    }

    val onboardingCompleted: Flow<Boolean>
        get() = dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    val notificationPermissionRequested: Flow<Boolean>
        get() = dataStore.data.map { it[NOTIFICATION_PERMISSION_REQUESTED] ?: false }

    suspend fun setNotificationPermissionRequested(requested: Boolean) {
        dataStore.edit { it[NOTIFICATION_PERMISSION_REQUESTED] = requested }
    }

    /** What the user said they use the app for in the onboarding; null if they skipped. */
    val usageRole: Flow<UsageRole?>
        get() = dataStore.data.map { prefs -> UsageRole.entries.find { it.name == prefs[USAGE_ROLE] } }

    suspend fun setUsageRole(role: UsageRole) {
        dataStore.edit { it[USAGE_ROLE] = role.name }
    }

    /** True once the user opened a WhatsApp charge; the app keeps no other record of sends. */
    val chargeSent: Flow<Boolean>
        get() = dataStore.data.map { it[CHARGE_SENT] ?: false }

    suspend fun setChargeSent() {
        dataStore.edit { it[CHARGE_SENT] = true }
    }

    val gettingStartedDismissed: Flow<Boolean>
        get() = dataStore.data.map { it[GETTING_STARTED_DISMISSED] ?: false }

    suspend fun dismissGettingStarted() {
        dataStore.edit { it[GETTING_STARTED_DISMISSED] = true }
    }
}

enum class UsageRole { CHARGE_OTHERS, PERSONAL, PAY_MY_SHARE }
