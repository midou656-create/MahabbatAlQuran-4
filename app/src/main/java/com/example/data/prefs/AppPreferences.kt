package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.dataStore by preferencesDataStore(name = "mahabbat_prefs")

data class SecuritySettings(
    val isPinEnabled: Boolean = false,
    val hasPinSet: Boolean = false,
    val teacherDisplayName: String = ""
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val TEACHER_NAME = stringPreferencesKey("teacher_name")
    }

    val securitySettings: Flow<SecuritySettings> = context.dataStore.data.map { prefs ->
        SecuritySettings(
            isPinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            hasPinSet = !prefs[Keys.PIN_HASH].isNullOrEmpty(),
            teacherDisplayName = prefs[Keys.TEACHER_NAME].orEmpty()
        )
    }

    suspend fun saveTeacherName(name: String) {
        context.dataStore.edit { it[Keys.TEACHER_NAME] = name.trim() }
    }

    suspend fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hash = hashPin(pin, saltB64)
        context.dataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = saltB64
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_ENABLED] = true
        }
    }

    suspend fun setPinEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            if (!enabled) {
                prefs[Keys.PIN_ENABLED] = false
            } else if (!prefs[Keys.PIN_HASH].isNullOrEmpty()) {
                prefs[Keys.PIN_ENABLED] = true
            }
        }
    }

    suspend fun clearPin() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.PIN_SALT)
            prefs[Keys.PIN_ENABLED] = false
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        var matched = false
        context.dataStore.edit { prefs ->
            val storedHash = prefs[Keys.PIN_HASH]
            val storedSalt = prefs[Keys.PIN_SALT]
            if (!storedHash.isNullOrEmpty() && !storedSalt.isNullOrEmpty()) {
                matched = MessageDigest.isEqual(
                    storedHash.toByteArray(Charsets.UTF_8),
                    hashPin(pin, storedSalt).toByteArray(Charsets.UTF_8)
                )
            }
        }
        return matched
    }

    private fun hashPin(pin: String, saltB64: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val input = "$saltB64:$pin".toByteArray(Charsets.UTF_8)
        return Base64.encodeToString(md.digest(input), Base64.NO_WRAP)
    }
}
