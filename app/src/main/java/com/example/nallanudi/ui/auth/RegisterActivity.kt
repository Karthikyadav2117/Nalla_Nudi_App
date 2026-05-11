package com.example.nallanudi.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nallanudi.databinding.ActivityRegisterBinding
import com.example.nallanudi.ui.home.HomeActivity
import com.example.nallanudi.utils.SharedPrefManager

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var prefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = SharedPrefManager(this)

        binding.btnCreateAccount.setOnClickListener { attemptRegistration() }
        binding.tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun attemptRegistration() {
        val name = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        when {
            name.isBlank() -> {
                binding.tilFullName.error = "Full name is required"
                return
            }

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = "Enter a valid email address"
                return
            }

            password.length < 6 -> {
                binding.tilPassword.error = "Password must be at least 6 characters"
                return
            }

            password != confirmPassword -> {
                binding.tilConfirmPassword.error = "Passwords do not match"
                return
            }
        }

        clearErrors()
        val result = prefManager.registerUser(name, email, password)
        if (result.isSuccess) {
            Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show()
            openHome()
        } else {
            Toast.makeText(this, result.exceptionOrNull()?.message ?: "Registration failed", Toast.LENGTH_LONG).show()
        }
    }

    private fun clearErrors() {
        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
    }

    private fun openHome() {
        startActivity(
            Intent(this, HomeActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
