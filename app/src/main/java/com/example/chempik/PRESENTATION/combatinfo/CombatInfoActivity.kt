package com.example.chempik.PRESENTATION.combatinfo

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.PRESENTATION.success.SuccessScheduleActivity
import com.example.chempik.R
import com.example.uikit2.R as UIKitR
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CombatInfoActivity : AppCompatActivity() {

    private data class Player(val name: String, val role: String)

    private val players = listOf(
        Player("Scott Brown", "Host"),
        Player("Stona Stella", "Guest"),
        Player("Teslar Fullar", "Guest"),
        Player("Shema Laset", "Guest"),
        Player("Tobi Dubala", "Guest")
    )

    private var reminderChecked = true

    // данные боя: приходят из Discover, пока нет сервера — с дефолтами
    private var combatId: String = "0"
    private var combatCategory: String = "image"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combat_info)

        // edge-to-edge: строго ПОСЛЕ setContentView
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        combatId = intent.getStringExtra("combat_id") ?: "0"
        combatCategory = intent.getStringExtra("combat_category") ?: "image"

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        fillCombatCard()
        fillPlayers()
        setupTimeSelectors()
        setupReminder()
        setupJoinButton()
    }

    private fun fillCombatCard() {
        findViewById<TextView>(R.id.tvGameName).text = "NFS(Rivals 2)"
        findViewById<TextView>(R.id.tvPrice).text = "$4000"
        findViewById<TextView>(R.id.tvStatusValue).text = "Open"
        findViewById<TextView>(R.id.tvDescription).text =
            "Hi players, here's the jerk: I need 6 solid gamers to join me on this quest " +
                    "playing NFS(Rivals 2) you all will be rewarded according to the yat positions, " +
                    "its hits and points. Ready for this challange? Let's rock!!!"
        findViewById<TextView>(R.id.tvCategory).text =
            combatCategory.replaceFirstChar { it.uppercase() }
        findViewById<TextView>(R.id.tvPrize1).text = "$2000"
        findViewById<TextView>(R.id.tvPrize2).text = "$1000"
        findViewById<TextView>(R.id.tvPrize3).text = "$500"
        findViewById<TextView>(R.id.tvPrize4).text = "$100"
    }

    private fun fillPlayers() {
        val ids = listOf(R.id.pw1, R.id.pw2, R.id.pw3, R.id.pw4, R.id.pw5)
        players.forEachIndexed { index, player ->
            val view = findViewById<View>(ids[index])
            view.findViewById<TextView>(R.id.tvPlayerName).text = player.name
            view.findViewById<TextView>(R.id.tvRole).text = player.role
        }
    }

    private fun setupTimeSelectors() {
        tuneSelectForPinkCard(R.id.selFromDate)
        tuneSelectForPinkCard(R.id.selFromTime)
        tuneSelectForPinkCard(R.id.selToDate)
        tuneSelectForPinkCard(R.id.selToTime)

        // дефолтные значения, как на макете
        setTextOf(R.id.selFromDate, "MON, NOV 4, 2019")
        setTextOf(R.id.selFromTime, "12:30 AM")
        setTextOf(R.id.selToDate, "MON, NOV 4, 2019")
        setTextOf(R.id.selToTime, "3:30 AM")

        // лейблы: левая колонка FROM, правая тоже FROM, нижний ряд TO — как на макете
        setLabelOf(R.id.selFromDate, "FROM")
        setLabelOf(R.id.selFromTime, "FROM")
        setLabelOf(R.id.selToDate, "TO")
        setLabelOf(R.id.selToTime, "TO")

        findViewById<View>(R.id.selFromDate).setOnClickListener { openDatePicker(R.id.selFromDate) }
        findViewById<View>(R.id.selToDate).setOnClickListener { openDatePicker(R.id.selToDate) }
        findViewById<View>(R.id.selFromTime).setOnClickListener { openTimePicker(R.id.selFromTime) }
        findViewById<View>(R.id.selToTime).setOnClickListener { openTimePicker(R.id.selToTime) }
    }

    private fun setLabelOf(includeId: Int, label: String) {
        findViewById<View>(includeId).findViewById<TextView>(UIKitR.id.tvLabel).text = label
    }

    // select рисовался под белый фон — на розовой карточке перекрашиваем в белый
    private fun tuneSelectForPinkCard(includeId: Int) {
        val sel = findViewById<View>(includeId)
        sel.findViewById<TextView>(UIKitR.id.tvLabel).setTextColor(Color.WHITE)
        sel.findViewById<TextView>(UIKitR.id.tvDate).setTextColor(Color.WHITE)
        sel.findViewById<ImageView>(UIKitR.id.ivDropdown).visibility = View.GONE
        // dateSelector кликабелен и съедает тапы — отдаём их корню селектора
        sel.findViewById<View>(UIKitR.id.dateSelector)?.isClickable = false
        sel.findViewById<View>(UIKitR.id.dateSelector)?.isFocusable = false
    }

    private fun setTextOf(includeId: Int, text: String) {
        findViewById<View>(includeId).findViewById<TextView>(UIKitR.id.tvDate).text = text
    }

    private fun openDatePicker(includeId: Int) {
        val tv = findViewById<View>(includeId).findViewById<TextView>(UIKitR.id.tvDate)
        val now = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val cal = Calendar.getInstance().apply { set(year, month, day) }
                tv.text = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)
                    .format(cal.time)
                    .uppercase(Locale.US)
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun openTimePicker(includeId: Int) {
        val tv = findViewById<View>(includeId).findViewById<TextView>(UIKitR.id.tvDate)
        val now = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute ->
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                }
                tv.text = SimpleDateFormat("h:mm a", Locale.US).format(cal.time)
            },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun setupReminder() {
        val check = findViewById<View>(R.id.viewCheckbox)
            .findViewById<ImageView>(UIKitR.id.ivCheckboxCheck)
        applyReminderState(check)

        findViewById<View>(R.id.boxReminder).setOnClickListener {
            reminderChecked = !reminderChecked
            applyReminderState(check)
        }
    }

    private fun applyReminderState(check: ImageView) {
        check.visibility = if (reminderChecked) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun setupJoinButton() {
        val box = findViewById<View>(R.id.boxJoin)
        val btn = box.findViewById<AppCompatButton>(UIKitR.id.prbtn)
        btn.text = "Join Combat!"
        btn.setOnClickListener {
            startActivity(Intent(this, SuccessScheduleActivity::class.java).apply {
                putExtra(SuccessScheduleActivity.EXTRA_TITLE, "Successfully\nJoin Combat")
                putExtra(SuccessScheduleActivity.EXTRA_SUBTITLE,
                    "Wanna know more information bout' this competition?")
                putExtra(SuccessScheduleActivity.EXTRA_BUTTON_TEXT, "Discover combats")
                putExtra(SuccessScheduleActivity.EXTRA_ACTION, SuccessScheduleActivity.ACTION_START_GAME)
                putExtra(SuccessScheduleActivity.EXTRA_CLOSE_TO_LANDING, false)
                putExtra("combat_id", combatId)
                putExtra("combat_category", combatCategory)
            })
        }
    }
}
