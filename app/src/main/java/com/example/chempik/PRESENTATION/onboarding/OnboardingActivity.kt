package com.example.chempik.PRESENTATION.onboarding

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.chempik.R
import com.example.chempik.PRESENTATION.login.LoginActivity

class OnboardingActivity : AppCompatActivity() {
    private lateinit var viewPager: ViewPager2
    private lateinit var dot1: ImageView
    private lateinit var dot2: ImageView
    private lateinit var dot3: ImageView
    private lateinit var btnGlobalContainer: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.i("FLOW", "Onboarding onCreate")
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        Log.i("OnboardingActivity", "Жизненный цикл: onCreate вызван")

        viewPager = findViewById(R.id.viewPager)
        btnGlobalContainer = findViewById(R.id.btnGlobalContainer)

        // ПРИНУДИТЕЛЬНО ПОКАЗЫВАЕМ (для теста)
        btnGlobalContainer.visibility = View.VISIBLE

        val paginationContainer = findViewById<FrameLayout>(R.id.paginationContainer)
        val paginationLinearLayout = paginationContainer.getChildAt(0) as LinearLayout
        dot1 = paginationLinearLayout.getChildAt(0) as ImageView
        dot2 = paginationLinearLayout.getChildAt(1) as ImageView
        dot3 = paginationLinearLayout.getChildAt(2) as ImageView

        // ВЕШАЕМ КЛИК НА САМУ КНОПКУ (ID prbtn из view_primary_button.xml)
        val actualButton = btnGlobalContainer.findViewById<View>(com.example.uikit2.R.id.prbtn)
        actualButton?.setOnClickListener {
            Log.i("OnboardingActivity", "КЛИК ПО КНОПКЕ LET'S COMBAT!")
            navigateToLogin()
        }

        setupViewPager()
        setupPagination()
    }

    private fun setupViewPager() {
        val pages = listOf(
            OnboardingPage(R.drawable.img_onboard_1, "Get Paid! Playing\nVideo Game", "Earn points and real cash when you win a battle with no delay in cashing out"),
            OnboardingPage(R.drawable.img_onboard_2, "Schedule Games\nWith Friends", "Easily create an upcoming event and get ready for battle. Yeah! real combat fella."),
            OnboardingPage(R.drawable.img_onboard_3, "Text, Audio and\nVideo Chat", "Intuitive real life experience on mobile. Chat with fellow gamers before and after combat for free!", isLastPage = true)
        )
        viewPager.adapter = OnboardingAdapter(
            pages = pages,
            onSkipClick = { navigateToLogin() },
            onFinishClick = { navigateToLogin() }
        )
    }

    private fun setupPagination() {
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                Log.d("OnboardingActivity", "Выбрана страница: $position")

                dot1.alpha = 0.35f
                dot2.alpha = 0.35f
                dot3.alpha = 0.35f

                when (position) {
                    0 -> dot1.alpha = 1.0f
                    1 -> dot2.alpha = 1.0f
                    2 -> dot3.alpha = 1.0f
                }

                // СКРЫВАЕМ/ПОКАЗЫВАЕМ КНОПКУ
                if (position == 2) {
                    btnGlobalContainer.visibility = View.VISIBLE
                } else {
                    btnGlobalContainer.visibility = View.GONE
                }
            }
        })
    }

    private fun navigateToLogin() {
        Log.i("OnboardingActivity", "Событие: Переход на LoginActivity")

        // Запоминаем, что онбординг показан — сплеш больше не будет его открывать
        getSharedPreferences("app_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("is_onboarding_shown", true)
            .apply()

        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onStart() { super.onStart(); Log.i("OnboardingActivity", "Жизненный цикл: onStart вызван") }
    override fun onResume() { super.onResume(); Log.i("OnboardingActivity", "Жизненный цикл: onResume вызван") }
    override fun onPause() { super.onPause(); Log.i("OnboardingActivity", "Жизненный цикл: onPause вызван") }
    override fun onStop() { super.onStop(); Log.i("OnboardingActivity", "Жизненный цикл: onStop вызван") }
    override fun onDestroy() { super.onDestroy(); Log.i("OnboardingActivity", "Жизненный цикл: onDestroy вызван") }
}