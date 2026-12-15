package com.example.chempik.PRESENTATION.landing

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.PRESENTATION.menu.SideMenuActivity
import com.example.chempik.PRESENTATION.shedule.ScheduleGameActivity
import com.example.chempik.R
import com.example.uikit2.R as UIKitR
import android.widget.ImageButton
import com.example.chempik.PRESENTATION.discover.DiscoverActivity
import com.example.chempik.PRESENTATION.statistics.StatisticsActivity

class LandingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landing)
        Log.i("LandingActivity", "Жизненный цикл: onCreate вызван")

        // edge-to-edge: строго ПОСЛЕ setContentView
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        // Приветствие: User Name из регистрации
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userName = prefs.getString("user_user_name", null)
        findViewById<TextView>(R.id.tvLogoText).text =
            userName?.replaceFirstChar { it.uppercase() } ?: "Guest"

        // Заполнение карточек
        fillCard(
            R.id.cardSchedule,
            title = "Schedule",
            description = "Easily schedule event/games then find like-minded players for battle. You up for it?",
            imageResId = UIKitR.drawable.character,
            imgWidthDp = 152, imgHeightDp = 146
        )
        fillCard(
            R.id.cardStatistics,
            title = "Statistics",
            description = "All data from previous and upcoming games can be found here",
            imageResId = R.drawable.stats_img,
            imgWidthDp = 164, imgHeightDp = 125
        )
        fillCard(
            R.id.cardDiscover,
            title = "Discover Combats",
            description = "Find out what's new and compete among players with new challenges and earn cash with game points",
            imageResId = R.drawable.discover_img,
            imgWidthDp = 232, imgHeightDp = 135
        )
        fillCard(
            R.id.cardMessage,
            title = "Message Players",
            description = "Found the profile of a player that interests you? Start a conversation",
            imageResId = R.drawable.message_img,
            imgWidthDp = 166, imgHeightDp = 130
        )


        // Тень и кружок — только в карточке "Schedule"
        val cardSchedule = findViewById<View>(R.id.cardSchedule)
        cardSchedule.findViewById<View>(UIKitR.id.shadow).visibility = View.VISIBLE
        cardSchedule.findViewById<View>(UIKitR.id.circle).visibility = View.VISIBLE

        // Клик по карточкам
        setupCardClick(R.id.cardSchedule, "Schedule", goSchedule = true)
        setupCardClick(R.id.cardStatistics, "Statistics", goStatistics = true)
        setupCardClick(R.id.cardDiscover, "Discover Combats", goDiscover = true)
        setupCardClick(R.id.cardMessage, "Message Players")

        // Нижний бар: кнопки живут внутри include, поэтому ищем через него
        setupBottomBar()

        // Гамбургер — открывает Side Menu
        findViewById<ImageView>(R.id.btnHamburger).setOnClickListener {
            Log.i("LandingActivity", "Событие: Нажат гамбургер (открытие меню)")
            startActivity(Intent(this, SideMenuActivity::class.java))
        }
    }
    private fun openScheduleGame() {
        startActivity(Intent(this, ScheduleGameActivity::class.java))
    }

    private fun setupBottomBar() {
        val bottomBar = findViewById<View>(R.id.bottomBar)

        bottomBar.findViewById<ImageButton>(UIKitR.id.btnCenterCalendar).setOnClickListener {
            Log.i("LandingActivity", "Событие: Нажата центральная кнопка (Schedule)")
            openScheduleGame()
        }
        bottomBar.findViewById<View>(UIKitR.id.btnStatistics).setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        bottomBar.findViewById<View>(UIKitR.id.btnDiscover).setOnClickListener {
            startActivity(Intent(this, DiscoverActivity::class.java))
        }
        bottomBar.findViewById<View>(UIKitR.id.btnChat).setOnClickListener {
            Toast.makeText(this, "Chat — в разработке", Toast.LENGTH_SHORT).show()
        }
        bottomBar.findViewById<View>(UIKitR.id.btnProfile).setOnClickListener {
            Toast.makeText(this, "Profile — в разработке", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fillCard(
        cardId: Int,
        title: String,
        description: String,
        imageResId: Int,
        imgWidthDp: Int,
        imgHeightDp: Int
    ) {
        val card = findViewById<View>(cardId)
        card.findViewById<TextView>(UIKitR.id.tvTitle).text = title

        val desc = card.findViewById<TextView>(UIKitR.id.tvDescription)
        desc.text = description

        val lp = desc.layoutParams
        lp.width = dp(160) // фиксированная ширина колонки текста, как на фигме
        desc.layoutParams = lp
        desc.requestLayout()

        val img = card.findViewById<ImageView>(UIKitR.id.imgCharacter)
        img.setImageResource(imageResId)
        img.layoutParams = (img.layoutParams as FrameLayout.LayoutParams).apply {
            width = dp(imgWidthDp)
            height = dp(imgHeightDp)
        }

        Log.d("LandingActivity", "Карточка заполнена: $title")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun setupCardClick(
        cardId: Int,
        cardName: String,
        goSchedule: Boolean = false,
        goDiscover: Boolean = false,
        goStatistics: Boolean = false
    ) {
        findViewById<View>(cardId).setOnClickListener {
            Log.i("LandingActivity", "Событие: Нажата карточка $cardName")
            when {
                goSchedule -> startActivity(Intent(this, ScheduleGameActivity::class.java))
                goDiscover -> startActivity(Intent(this, DiscoverActivity::class.java))
                goStatistics -> startActivity(Intent(this, StatisticsActivity::class.java))
                else -> Toast.makeText(this, "$cardName — в разработке", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onStart() { super.onStart(); Log.i("LandingActivity", "onStart вызван") }
    override fun onResume() { super.onResume(); Log.i("LandingActivity", "onResume вызван") }
    override fun onPause() { super.onPause(); Log.i("LandingActivity", "onPause вызван") }
    override fun onStop() { super.onStop(); Log.i("LandingActivity", "onStop вызван") }
    override fun onDestroy() { super.onDestroy(); Log.i("LandingActivity", "onDestroy вызван") }
}
