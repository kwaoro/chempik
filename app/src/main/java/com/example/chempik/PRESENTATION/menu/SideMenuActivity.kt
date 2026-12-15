package com.example.chempik.PRESENTATION.menu

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.chempik.PRESENTATION.login.LoginActivity
import com.example.chempik.R
import com.example.chempik.DATA.repository.AuthRepositoryImpl
import com.example.chempik.PRESENTATION.discover.DiscoverActivity
import com.example.chempik.PRESENTATION.shedule.ScheduleGameActivity
import com.example.chempik.PRESENTATION.statistics.StatisticsActivity

class SideMenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_side_menu)
        Log.i("MenuActivity", "Жизненный цикл: onCreate вызван")

        // --- 1. ИМЯ ПОЛЬЗОВАТЕЛЯ ИЗ PREFS ---
        // Берём тот же prefs, куда пишет RegistrationActivity
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userName = prefs.getString("user_user_name", null)
        findViewById<TextView>(R.id.tvMenuUserName).text =
            userName?.replaceFirstChar { it.uppercase() } ?: "Guest"

        // --- 2. КРЕСТИК — ЗАКРЫТЬ МЕНЮ ---
        findViewById<ImageView>(R.id.btnCloseMenu).setOnClickListener {
            Log.i("MenuActivity", "Событие: Закрытие меню")
            finish()
        }

        // --- 3. ПУНКТЫ МЕНЮ ---
        // Пока заглушки с логом, как карточки на ландинге
        findViewById<View>(R.id.menuSchedule).setOnClickListener {
            Log.i("SideMenuActivity", "Событие: Нажат пункт Schedule")
            startActivity(Intent(this, ScheduleGameActivity::class.java))
        }
        setupItem(R.id.menuMyProfile, "My Profile")

        findViewById<View>(R.id.menuStatistics).setOnClickListener {
            Log.i("SideMenuActivity", "Событие: Нажат пункт Statistics")
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        findViewById<View>(R.id.menuDiscover).setOnClickListener {
            Log.i("SideMenuActivity", "Событие: Нажат пункт DiscoverCombat")
            startActivity(Intent(this, DiscoverActivity::class.java))
        }
        setupItem(R.id.menuChat, "Chat")
        setupItem(R.id.menuLanguage, "Change Language")
        setupItem(R.id.menuAppSkin, "Change App Skin")
        // --- 4. LOGOUT ---
        // menuLogout — это include view_tertiary_button из библиотеки,
        // клик вешаем на сам include целиком
        findViewById<View>(R.id.menuLogout).setOnClickListener {
            Log.i("MenuActivity", "Событие: Logout")
            AuthRepositoryImpl(applicationContext).logout()

            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupItem(itemId: Int, name: String) {
        findViewById<View>(itemId).setOnClickListener {
            Log.i("SideMenuActivity", "Событие: Нажат пункт $name")
            Toast.makeText(this, "$name — в разработке", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart(); Log.i("MenuActivity", "onStart вызван")
    }

    override fun onResume() {
        super.onResume(); Log.i("MenuActivity", "onResume вызван")
    }

    override fun onPause() {
        super.onPause(); Log.i("MenuActivity", "onPause вызван")
    }

    override fun onStop() {
        super.onStop(); Log.i("MenuActivity", "onStop вызван")
    }

    override fun onDestroy() {
        super.onDestroy(); Log.i("MenuActivity", "onDestroy вызван")
    }
}
