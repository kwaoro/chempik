package com.example.chempik.PRESENTATION.success

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.PRESENTATION.landing.LandingActivity
import com.example.chempik.R
import com.example.uikit2.R as UIKitR
import android.os.Build
import android.view.WindowManager
class SuccessScheduleActivity : AppCompatActivity() {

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

        // Текст библиотечной кнопки: здесь «Statistics», а не «Let's combat!»
        findViewById<View>(R.id.btnStatisticsInclude)
            .findViewById<androidx.appcompat.widget.AppCompatButton>(UIKitR.id.prbtn)
            ?.text = "Statistics"

        // --- ЗАКРЫТЬ: возвращаемся на ландинг, чистя стек ---
        findViewById<View>(R.id.btnClose).setOnClickListener {
            Log.i("SuccessScheduleActivity", "Событие: Закрыть")
            val intent = Intent(this, LandingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
            finish()
        }

        // --- STATISTICS: пока заглушка ---
        findViewById<View>(R.id.btnStatisticsContainer).setOnClickListener {
            Log.i("SuccessScheduleActivity", "Событие: Statistics")
            Toast.makeText(this, "Statistics — в разработке", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() { super.onStart(); Log.i("SuccessScheduleActivity", "onStart вызван") }
    override fun onResume() { super.onResume(); Log.i("SuccessScheduleActivity", "onResume вызван") }
    override fun onPause() { super.onPause(); Log.i("SuccessScheduleActivity", "onPause вызван") }
    override fun onStop() { super.onStop(); Log.i("SuccessScheduleActivity", "onStop вызван") }
    override fun onDestroy() { super.onDestroy(); Log.i("SuccessScheduleActivity", "onDestroy вызван") }
}
