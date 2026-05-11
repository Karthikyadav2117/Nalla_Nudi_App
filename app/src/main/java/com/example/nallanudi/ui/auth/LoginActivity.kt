package com.example.nallanudi.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nallanudi.databinding.ActivityLoginBinding
import com.example.nallanudi.ui.home.HomeActivity
import com.example.nallanudi.utils.SharedPrefManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = SharedPrefManager(this)

        binding.btnLogin.setOnClickListener { attemptLogin() }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        if (prefManager.isLoggedIn()) {
            openHome()
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        if (email.isBlank()) {
            binding.tilEmail.error = "Email is required"
            return
        }
        if (password.isBlank()) {
            binding.tilPassword.error = "Password is required"
            return
        }

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        val success = prefManager.login(email, password)
        if (success) {
            Toast.makeText(this, "Welcome back", Toast.LENGTH_SHORT).show()
            openHome()
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openHome() {
        startActivity(
            Intent(this, HomeActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
