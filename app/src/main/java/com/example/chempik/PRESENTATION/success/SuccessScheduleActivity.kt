package com.example.chempik.PRESENTATION.success

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.PRESENTATION.discover.DiscoverActivity
import com.example.chempik.PRESENTATION.gamecircle.GameCircleActivity
import com.example.chempik.PRESENTATION.gameimage.GameImageActivity
import com.example.chempik.PRESENTATION.landing.LandingActivity
import com.example.chempik.R
import com.example.uikit2.R as UIKitR
import android.view.View

class SuccessScheduleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_BUTTON_TEXT = "extra_button_text"
        const val EXTRA_ACTION = "extra_action"      // ACTION_STATISTICS | ACTION_DISCOVER | ACTION_START_GAME
        const val EXTRA_CLOSE_TO_LANDING = "extra_close_to_landing"

        const val ACTION_STATISTICS = "statistics"
        const val ACTION_DISCOVER = "discover"
        const val ACTION_START_GAME = "start_game"
    }

    private val startGameHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_successful_schedule)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes.blurBehindRadius = (14 * resources.displayMetrics.density).toInt()
        }
        Log.i("SuccessScheduleActivity", "Жизненный цикл: onCreate вызван")

        // edge-to-edge: отступ под статус-бар
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.successRoot)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        // Тексты: из Intent, с дефолтами под сценарий Schedule
        findViewById<View>(R.id.tvSuccessTitle).let { view ->
            (view as android.widget.TextView).text =
                intent.getStringExtra(EXTRA_TITLE) ?: "Published\nSuccessful"
        }

        // Подзаголовок: пустой — скрываем (сценарий Game End без подзаголовка)
        val subtitleView = findViewById<android.widget.TextView>(R.id.tvSuccessSubtitle)
        val subtitleText = intent.getStringExtra(EXTRA_SUBTITLE) ?: ""
        if (subtitleText.isBlank()) {
            subtitleView.visibility = View.GONE
        } else {
            subtitleView.visibility = View.VISIBLE
            subtitleView.text = subtitleText
        }

        // Текст библиотечной кнопки
        findViewById<View>(R.id.btnStatisticsInclude)
            .findViewById<AppCompatButton>(UIKitR.id.prbtn)
            ?.text = intent.getStringExtra(EXTRA_BUTTON_TEXT) ?: "Statistics"

        findViewById<View>(R.id.btnStatisticsInclude)
            .findViewById<AppCompatButton>(UIKitR.id.prbtn)
            ?.setOnClickListener {
                Log.i("SuccessScheduleActivity", "Событие: кнопка оверлея")
                when (intent.getStringExtra(EXTRA_ACTION) ?: ACTION_STATISTICS) {
                    ACTION_DISCOVER, ACTION_START_GAME -> goDiscover()
                    else -> Toast.makeText(this, "Statistics — в разработке", Toast.LENGTH_SHORT).show()
                }
            }

        // --- ЗАКРЫТЬ: со Schedule — на лендинг с чисткой стека, во всех остальных сценариях — в Discover Combats ---
        findViewById<View>(R.id.btnClose).setOnClickListener {
            Log.i("SuccessScheduleActivity", "Событие: Закрыть")
            startGameHandler.removeCallbacksAndMessages(null)
            if (intent.getBooleanExtra(EXTRA_CLOSE_TO_LANDING, true)) {
                val intent = Intent(this, LandingActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(intent)
            } else {
                goDiscover()
            }
            finish()
        }

        // --- Автостарт боя: через 2 секунды открываем игру выбранной категории (имитация старта без сервера) ---
        if ((intent.getStringExtra(EXTRA_ACTION) ?: ACTION_STATISTICS) == ACTION_START_GAME) {
            val target = if (intent.getStringExtra("combat_category") == "circle") {
                GameCircleActivity::class.java
            } else {
                GameImageActivity::class.java
            }
            val combatId = intent.getStringExtra("combat_id")
            val combatCategory = intent.getStringExtra("combat_category")
            startGameHandler.postDelayed({
                startActivity(
                    Intent(this, target)
                        .putExtra("combat_id", combatId)
                        .putExtra("combat_category", combatCategory)
                )
                finish()
            }, 2000)
        }
    }

    private fun goDiscover() {
        startActivity(
            Intent(this, DiscoverActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
    }

    override fun onStart() { super.onStart(); Log.i("SuccessScheduleActivity", "onStart вызван") }
    override fun onResume() { super.onResume(); Log.i("SuccessScheduleActivity", "onResume вызван") }
    override fun onPause() { super.onPause(); Log.i("SuccessScheduleActivity", "onPause вызван") }
    override fun onStop() { super.onStop(); Log.i("SuccessScheduleActivity", "onStop вызван") }
    override fun onDestroy() { super.onDestroy(); Log.i("SuccessScheduleActivity", "onDestroy вызван") }
}
