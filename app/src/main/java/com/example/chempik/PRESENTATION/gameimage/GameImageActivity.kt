package com.example.chempik.PRESENTATION.gameimage

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.R
import com.example.uikit2.R as UIKitR
import java.util.Locale
import com.example.chempik.PRESENTATION.success.SuccessScheduleActivity
import android.content.Intent
class GameImageActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var seconds = 0
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            seconds++
            showTime()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_image)

        // edge-to-edge: отступ под статус-бар
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        showTime()

        // кнопка из uikit2: текст по макету — Surrender
        findViewById<AppCompatButton>(UIKitR.id.prbtn).apply {
            text = "Surrender"
            setOnClickListener {
                running = false          // таймер встал — игра окончена
                handler.removeCallbacks(tick)
                startActivity(
                    Intent(this@GameImageActivity, SuccessScheduleActivity::class.java).apply {
                        putExtra(SuccessScheduleActivity.EXTRA_TITLE, "You Winner")
                        putExtra(SuccessScheduleActivity.EXTRA_SUBTITLE, "")
                        putExtra(SuccessScheduleActivity.EXTRA_BUTTON_TEXT, "Discover combats")
                        putExtra(SuccessScheduleActivity.EXTRA_ACTION, SuccessScheduleActivity.ACTION_DISCOVER)
                        putExtra(SuccessScheduleActivity.EXTRA_CLOSE_TO_LANDING, false)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        running = true
        handler.postDelayed(tick, 1000)
    }

    override fun onPause() {
        super.onPause()
        running = false
        handler.removeCallbacks(tick)
    }

    private fun showTime() {
        val minutes = seconds / 60
        val secs = seconds % 60
        findViewById<AppCompatTextView>(UIKitR.id.tvTimerValue).text =
            String.format(Locale.US, "%02d:%02d", minutes, secs)
    }
}
