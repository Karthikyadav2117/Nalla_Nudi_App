package com.example.nallanudi.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemeUtils {

    fun applyStoredTheme(context: Context) {
        val prefs = SharedPrefManager(context)
        val mode = if (prefs.isDarkModeEnabled()) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun setTheme(context: Context, isDarkMode: Boolean) {
        SharedPrefManager(context).setDarkMode(isDarkMode)
        applyStoredTheme(context)
    }
}
