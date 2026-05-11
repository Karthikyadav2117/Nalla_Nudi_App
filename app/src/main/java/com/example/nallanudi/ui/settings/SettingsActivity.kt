package com.example.nallanudi.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.nallanudi.R
import com.example.nallanudi.databinding.ActivitySettingsBinding
import com.example.nallanudi.ui.auth.LoginActivity
import com.example.nallanudi.ui.flashcards.FlashcardActivity
import com.example.nallanudi.ui.home.HomeActivity
import com.example.nallanudi.ui.saved.SavedWordsActivity
import com.example.nallanudi.utils.SharedPrefManager
import com.example.nallanudi.utils.ThemeUtils

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = SharedPrefManager(this)

        binding.btnBack.setOnClickListener { finish() }

        binding.switchDarkMode.isChecked = prefs.isDarkModeEnabled()
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            ThemeUtils.setTheme(this, isChecked)
        }

        binding.btnLogout.setOnClickListener {
            prefs.logout()
            startActivity(
                Intent(this, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }

        setupBottomNav()
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_settings
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_saved -> {
                    startActivity(Intent(this, SavedWordsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_flashcards -> {
                    startActivity(Intent(this, FlashcardActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_settings -> true
                else -> false
            }
        }
    }
}
