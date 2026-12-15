package com.example.chempik.PRESENTATION.registration

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.util.Patterns
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.R
import com.example.chempik.PRESENTATION.login.LoginActivity
import com.example.chempik.DATA.repository.AuthRepositoryImpl
class RegistrationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)
        Log.i("RegistrationActivity", "Жизненный цикл: onCreate вызван")

        // --- 0. ОТСТУП ПОД СТАТУС-БАР (edge-to-edge, только сверху) ---
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sp_scr)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        // --- 1. ПОДСКАЗКИ ПОЛЕЙ ---
        setInputHint(R.id.containerFullName, "Full Name")
        setInputHint(R.id.containerUserName, "User Name")
        setInputHint(R.id.containerEmail, "Email")
        setInputHint(R.id.containerPassword, "Password")
        setInputHint(R.id.containerConfirmPassword, "Confirm Password")

        // --- 2. ГЛАЗИКИ ---
        setupPasswordToggle(R.id.containerPassword, R.id.ivTogglePassword)
        setupPasswordToggle(R.id.containerConfirmPassword, R.id.ivToggleConfirmPassword)

        // --- 3. КНОПКА "CREATE ACCOUNT" ---
        findViewById<View>(R.id.btnCreateAccountInclude).setOnClickListener {
            onCreateAccountClicked()
        }

        // --- 4. ПЕРЕХОД НА ЛОГИН ---
        findViewById<TextView>(R.id.tvLoginLink).setOnClickListener {
            Log.i("RegistrationActivity", "Событие: Нажата ссылка Login")
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun onCreateAccountClicked() {
        val fullNameInput = findEditText(findViewById(R.id.containerFullName))
        val userNameInput = findEditText(findViewById(R.id.containerUserName))
        val emailInput = findEditText(findViewById(R.id.containerEmail))
        val passwordInput = findEditText(findViewById(R.id.containerPassword))
        val confirmPasswordInput = findEditText(findViewById(R.id.containerConfirmPassword))
        val phoneInput = findViewById<EditText>(R.id.etPhone)

        val fullName = fullNameInput?.text.toString().trim()
        val userName = userNameInput?.text.toString().trim()
        val email = emailInput?.text.toString().trim()
        val password = passwordInput?.text.toString()
        val confirmPassword = confirmPasswordInput?.text.toString()
        val phone = phoneInput?.text?.toString()?.trim() ?: ""
        val phoneDigits = phone.count { it.isDigit() }

        when {
            fullName.isEmpty() ->
                showMessage("Please enter your full name")
            userName.isEmpty() ->
                showMessage("Please enter your user name")
            phoneDigits !in 7..10 ->
                showMessage("Phone number must contain 7–10 digits")
            email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                showMessage("Email must be formatted as name@example.com")
            password.length < 6 ->
                showMessage("Password must be at least 6 characters")
            password != confirmPassword ->
                showMessage("Passwords do not match")
            else -> {
                Log.i("RegistrationActivity", "Регистрация: поля валидны, сохраняем аккаунт")
                val repository = AuthRepositoryImpl(applicationContext)

                if (repository.register(fullName, userName, email, phone, password)) {
                    showMessage("Account created successfully! Welcome, $userName")
                    Handler(Looper.getMainLooper()).postDelayed({
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }, 1500)
                } else {
                    showMessage("Email is already registered. Please log in")
                }
            }
        }
    }


    // --- СООБЩЕНИЕ ВНИЗУ ЭКРАНА ---
    private fun showMessage(text: String) {
        val tv = findViewById<TextView>(R.id.tvStatusMessage)
        tv.text = text
        tv.visibility = View.VISIBLE
    }

    // --- ГЛАЗИК ---
    private fun setupPasswordToggle(containerId: Int, toggleId: Int) {
        val input = findEditText(findViewById(containerId)) ?: return
        val toggle = findViewById<ImageView>(toggleId)

        // Порядок важен: установка inputType сбрасывает маску,
        // поэтому сначала inputType, потом transformationMethod
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        input.transformationMethod = PasswordTransformationMethod.getInstance()

        toggle.setOnClickListener {
            val isHidden = input.transformationMethod is PasswordTransformationMethod
            input.transformationMethod = if (isHidden) null
            else PasswordTransformationMethod.getInstance()
            input.setSelection(input.text?.length ?: 0)
        }
    }

    // --- ПОИСК EditText ВНУТРИ INCLUDE ---
    private fun findEditText(view: View): EditText? = when (view) {
        is EditText -> view
        is ViewGroup -> (0 until view.childCount).asSequence()
            .mapNotNull { findEditText(view.getChildAt(it)) }
            .firstOrNull()
        else -> null
    }

    private fun setInputHint(containerId: Int, hint: String) {
        findEditText(findViewById(containerId))?.hint = hint
    }

    // --- ЛОГИРОВАНИЕ ЖИЗНЕННОГО ЦИКЛА ---
    override fun onStart() { super.onStart(); Log.i("RegistrationActivity", "onStart вызван") }
    override fun onResume() { super.onResume(); Log.i("RegistrationActivity", "onResume вызван") }
    override fun onPause() { super.onPause(); Log.i("RegistrationActivity", "onPause вызван") }
    override fun onStop() { super.onStop(); Log.i("RegistrationActivity", "onStop вызван") }
    override fun onDestroy() { super.onDestroy(); Log.i("RegistrationActivity", "onDestroy вызван") }
}
