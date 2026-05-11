package com.example.nallanudi

import android.app.Application
import com.example.nallanudi.data.repository.WordRepository
import com.example.nallanudi.utils.ThemeUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NallaNudiApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ThemeUtils.applyStoredTheme(this)

        // Seed Room database from assets on app startup if needed.
        appScope.launch {
            WordRepository.getInstance(this@NallaNudiApp).seedWordsIfRequired()
        }
    }
}
