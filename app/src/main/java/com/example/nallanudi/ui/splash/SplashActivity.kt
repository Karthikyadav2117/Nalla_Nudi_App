package com.example.nallanudi.ui.splash

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.nallanudi.databinding.ActivitySplashBinding
import com.example.nallanudi.ui.home.HomeActivity
import com.example.nallanudi.ui.landing.LandingActivity
import com.example.nallanudi.utils.SharedPrefManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startIntroAnimation()

        lifecycleScope.launch {
            delay(1600)
            val destination = if (SharedPrefManager(this@SplashActivity).isLoggedIn()) {
                HomeActivity::class.java
            } else {
                LandingActivity::class.java
            }
            startActivity(
                Intent(this@SplashActivity, destination)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }

    private fun startIntroAnimation() {
        binding.logoContainer.alpha = 0f
        binding.logoContainer.translationY = 40f
        binding.logoContainer.scaleX = 0.9f
        binding.logoContainer.scaleY = 0.9f
        binding.logoContainer.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setInterpolator(OvershootInterpolator(1.2f))
            .setDuration(720)
            .start()
    }
}
