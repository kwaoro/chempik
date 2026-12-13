package com.example.chempik.PRESENTATION.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.chempik.R
import com.example.chempik.PRESENTATION.login.LoginActivity
import com.example.chempik.PRESENTATION.onboarding.OnboardingActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)
        Log.i("SplashActivity", "Жизненный цикл: onCreate вызван")
        Log.i("FLOW", "Splash onCreate")
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, 2000)
    }

    private fun navigateToNextScreen() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val isOnboardingShown = prefs.getBoolean("is_onboarding_shown", false)

        val intent = if (isOnboardingShown) {
            Log.i("SplashActivity", "Переход на LoginActivity")
            Intent(this, LoginActivity::class.java)
        } else {
            Log.i("SplashActivity", "Переход на OnboardingActivity")
            Intent(this, OnboardingActivity::class.java)
        }
        startActivity(intent)
        finish()
    }

    override fun onStart() { super.onStart(); Log.i("SplashActivity", "onStart") }
    override fun onResume() { super.onResume(); Log.i("SplashActivity", "onResume") }
    override fun onPause() { super.onPause(); Log.i("SplashActivity", "onPause") }
    override fun onStop() { super.onStop(); Log.i("SplashActivity", "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.i("SplashActivity", "onDestroy") }
}