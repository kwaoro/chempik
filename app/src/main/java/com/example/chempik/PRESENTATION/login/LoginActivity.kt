package com.example.chempik.PRESENTATION.login

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.chempik.PRESENTATION.landing.LandingActivity
import com.example.chempik.PRESENTATION.registration.RegistrationActivity
import com.example.chempik.R

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        Log.i("FLOW", "Login onCreate")
        Log.i("LoginActivity", "Жизненный цикл: onCreate вызван")

        // --- 1. ПОИСК ПОЛЕЙ ВВОДА ---
        val containerEmail = findViewById<FrameLayout>(R.id.containerEmail)
        val containerPassword = findViewById<FrameLayout>(R.id.containerPassword)

        // Достаем ConstraintLayout из контейнера
        val emailConstraintLayout = containerEmail.getChildAt(0) as androidx.constraintlayout.widget.ConstraintLayout
        val passwordConstraintLayout = containerPassword.getChildAt(0) as androidx.constraintlayout.widget.ConstraintLayout

        // Достаем EditText уже из ConstraintLayout
        val etEmail = emailConstraintLayout.getChildAt(0) as EditText
        val etPassword = passwordConstraintLayout.getChildAt(0) as EditText

        etEmail.hint = "Email"
        etPassword.hint = "Password"

        // Включаем скрытие пароля
        etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

        // --- 2. КНОПКА "ГЛАЗ" ДЛЯ ПАРОЛЯ ---
        val ivTogglePassword = findViewById<ImageView>(R.id.ivTogglePassword)
        ivTogglePassword.setOnClickListener {
            Log.i("LoginActivity", "Событие: Переключение видимости пароля")
            val isHidden = etPassword.transformationMethod is android.text.method.PasswordTransformationMethod
            etPassword.transformationMethod = if (isHidden) null
            else android.text.method.PasswordTransformationMethod.getInstance()
            etPassword.setSelection(etPassword.text?.length ?: 0)
        }


        // --- 3. ПЕРЕХОД НА ЭКРАН РЕГИСТРАЦИИ ---
        val tvCreateAccountLink = findViewById<TextView>(R.id.tvCreateAccountLink)
        tvCreateAccountLink.setOnClickListener {
            Log.i("LoginActivity", "Событие: Нажата ссылка Create Account")
            startActivity(Intent(this, RegistrationActivity::class.java))
        }

        // --- 4. КНОПКА ВХОДА (Let's Combat!) ---
        val btnContainer = findViewById<FrameLayout>(R.id.btnContainer)
        btnContainer.setOnClickListener {
            Log.i("LoginActivity", "Событие: Попытка авторизации")

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            // --- Валидация email (стандартная, принимает любые домены) ---
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Неверный формат email"
                Toast.makeText(this, "Проверьте формат Email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Введите пароль"
                Toast.makeText(this, "Введите пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- Проверка зарегистрированного аккаунта ---
            val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
            val savedEmail = prefs.getString("user_email", null)
            val savedPassword = prefs.getString("user_password", null)

            Log.i("LoginActivity", "Введено: '$email' / Сохранено: '$savedEmail'")

            if (email != savedEmail || password != savedPassword) {
                etPassword.error = "Неверный email или пароль"
                Toast.makeText(this, "Аккаунт не найден. Зарегистрируйтесь", Toast.LENGTH_SHORT).show()
                Log.i("LoginActivity", "Ошибка входа: аккаунт не найден или пароль неверный")
                return@setOnClickListener
            }

            Toast.makeText(this, "Успешный вход!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LandingActivity::class.java))
            finish()
        }

        // --- 5. ТЕКСТ "FORGOT PASSWORD?" ---
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        tvForgotPassword.setOnClickListener {
            Log.i("LoginActivity", "Событие: Нажата ссылка Forgot Password")
            Toast.makeText(this, "Восстановление пароля в разработке", Toast.LENGTH_SHORT).show()
        }
    }

    // --- ЛОГИРОВАНИЕ ЖИЗНЕННОГО ЦИКЛА (Модуль А) ---
    override fun onStart() {
        super.onStart()
        Log.i("LoginActivity", "Жизненный цикл: onStart вызван")
    }

    override fun onResume() {
        super.onResume()
        Log.i("LoginActivity", "Жизненный цикл: onResume вызван")
    }

    override fun onPause() {
        super.onPause()
        Log.i("LoginActivity", "Жизненный цикл: onPause вызван")
    }

    override fun onStop() {
        super.onStop()
        Log.i("LoginActivity", "Жизненный цикл: onStop вызван")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i("LoginActivity", "Жизненный цикл: onDestroy вызван")
    }
}
