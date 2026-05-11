package com.example.nallanudi.utils

import android.content.Context
import android.util.Patterns
import androidx.core.content.edit
import java.security.MessageDigest

class SharedPrefManager(context: Context) {

    private val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun isUserRegistered(): Boolean =
        prefs.getString(Constants.KEY_USER_EMAIL, null) != null

    fun registerUser(name: String, email: String, password: String): Result<Unit> {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }

        val existingEmail = prefs.getString(Constants.KEY_USER_EMAIL, null)
        if (existingEmail != null && existingEmail != email.trim()) {
            return Result.failure(IllegalStateException("A different user is already registered on this device"))
        }

        prefs.edit {
            putString(Constants.KEY_USER_NAME, name.trim())
            putString(Constants.KEY_USER_EMAIL, email.trim())
            putString(Constants.KEY_USER_PASSWORD, hashPassword(password))
            putBoolean(Constants.KEY_IS_LOGGED_IN, true)
        }
        return Result.success(Unit)
    }

    fun login(email: String, password: String): Boolean {
        val storedEmail = prefs.getString(Constants.KEY_USER_EMAIL, null)
        val storedHash = prefs.getString(Constants.KEY_USER_PASSWORD, null)
        val isValid = storedEmail == email.trim() && storedHash == hashPassword(password)
        if (isValid) {
            prefs.edit { putBoolean(Constants.KEY_IS_LOGGED_IN, true) }
        }
        return isValid
    }

    fun logout() {
        prefs.edit { putBoolean(Constants.KEY_IS_LOGGED_IN, false) }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false)

    fun getUserName(): String = prefs.getString(Constants.KEY_USER_NAME, "Student") ?: "Student"

    fun setDarkMode(enabled: Boolean) {
        prefs.edit { putBoolean(Constants.KEY_THEME_DARK, enabled) }
    }

    fun isDarkModeEnabled(): Boolean = prefs.getBoolean(Constants.KEY_THEME_DARK, false)

    fun isDbSeeded(): Boolean = prefs.getBoolean(Constants.KEY_DB_SEEDED, false)

    fun setDbSeeded(seedStatus: Boolean) {
        prefs.edit { putBoolean(Constants.KEY_DB_SEEDED, seedStatus) }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(password.toByteArray())
            .joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}
