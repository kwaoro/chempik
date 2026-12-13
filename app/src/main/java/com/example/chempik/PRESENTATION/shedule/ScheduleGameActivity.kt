package com.example.chempik.PRESENTATION.shedule

import android.content.Intent
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.R
import com.example.uikit2.R as UIKitR
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.chempik.PRESENTATION.success.SuccessScheduleActivity


class ScheduleGameActivity : AppCompatActivity() {

    private var fromDate: Calendar? = null
    private var toDate: Calendar? = null
    private var fromTimeSet: Boolean = false
    private var toTimeSet: Boolean = false

    private lateinit var tvFromDate: TextView
    private lateinit var tvToDate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_game)
        Log.i("ScheduleGameActivity", "Жизненный цикл: onCreate вызван")

        // edge-to-edge: отступ под статус-бар
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        // --- НАЗАД ---
        findViewById<View>(R.id.btnBack).setOnClickListener {
            Log.i("ScheduleGameActivity", "Событие: Назад")
            finish()
        }

        // --- ПОДСКАЗКИ ПОЛЕЙ ---
        setHint(R.id.inputGameName, "Game Name")
        setHint(R.id.inputWinningPrice, "Winning Price")
        setHint(R.id.inputDescription, "Description")

        // --- ТЕКСТ КНОПКИ: на этом экране «Publish», а не «Let's combat!» ---
        findViewById<View>(R.id.btnPublish)
            .findViewById<androidx.appcompat.widget.AppCompatButton>(UIKitR.id.prbtn)
            ?.text = "Publish"

        // --- КАТЕГОРИЯ: выбор из списка ---
        val categoryRow = findViewById<View>(R.id.selectCategoryRow)
        val tvCategory = findViewById<TextView>(R.id.tvCategory)
        categoryRow.setOnClickListener {
            val categories = arrayOf("Action", "Adventure", "RPG", "Sports", "Strategy", "Other")
            android.app.AlertDialog.Builder(this)
                .setTitle("Category")
                .setItems(categories) { _, which ->
                    tvCategory.text = categories[which]
                    Log.i("ScheduleGameActivity", "Категория: ${categories[which]}")
                }
                .show()
        }

        // --- ДАТЫ (внутри библиотечных селекторов view_select) ---
        val fromSelector = findViewById<View>(R.id.selectFromDate)
        val toSelector = findViewById<View>(R.id.selectToDate)

        // Метку второго селектора меняем с FROM на TO
        toSelector.findViewById<TextView>(UIKitR.id.tvLabel).text = "TO"

        tvFromDate = fromSelector.findViewById(UIKitR.id.tvDate)
        tvToDate = toSelector.findViewById(UIKitR.id.tvDate)

        // Клик вешаем на строку с датой и стрелочкой
        fromSelector.findViewById<View>(UIKitR.id.dateSelector).setOnClickListener {
            pickDate(tvFromDate) { fromDate = it }
        }
        toSelector.findViewById<View>(UIKitR.id.dateSelector).setOnClickListener {
            pickDate(tvToDate) { toDate = it }
        }

        // --- ВРЕМЯ (клик по строке «12:30 AM» со стрелкой) ---
        val tvFromTime = findViewById<TextView>(R.id.tvFromTime)
        val tvToTime = findViewById<TextView>(R.id.tvToTime)
        findViewById<View>(R.id.timeFromRow).setOnClickListener { pickTime(tvFromTime) { fromTimeSet = true } }
        findViewById<View>(R.id.timeToRow).setOnClickListener { pickTime(tvToTime) { toTimeSet = true } }

        // --- ЧЕКБОКС NOTIFICATION ---
        findViewById<View>(R.id.notificationRow).setOnClickListener {
            val mark = findViewById<View>(R.id.checkNotification)
                .findViewById<ImageView>(UIKitR.id.ivCheckboxCheck)
            mark.visibility = if (mark.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            Log.i("ScheduleGameActivity", "Notification: ${mark.visibility == View.VISIBLE}")
        }

        // --- PUBLISH ---
        findViewById<View>(R.id.btnPublish).setOnClickListener {
            Log.i("ScheduleGameActivity", "Событие: Publish")
            onPublishClicked(tvCategory.text.toString())
        }
    }

    // --- ПУБЛИКАЦИЯ С ВАЛИДАЦИЕЙ ---
    private fun onPublishClicked(category: String) {
        val gameName = findEditText(findViewById(R.id.inputGameName))?.text.toString().trim()
        val price = findEditText(findViewById(R.id.inputWinningPrice))?.text.toString().trim()
        val description = findEditText(findViewById(R.id.inputDescription))?.text.toString().trim()

        when {
            gameName.isEmpty() -> showMessage("Enter the game name")
            category == "Category" -> showMessage("Choose a category")
            price.isEmpty() -> showMessage("Enter the winning price")
            fromDate == null || !fromTimeSet -> showMessage("Set the FROM date and time")
            toDate == null || !toTimeSet -> showMessage("Set the TO date and time")
            fromDate != null && toDate != null && fromDate!!.timeInMillis > toDate!!.timeInMillis ->
                showMessage("FROM must be before TO")
            else -> {
                Log.i("ScheduleGameActivity", "Игра опубликована: $gameName, $category, price=$price")

                getSharedPreferences("app_prefs", MODE_PRIVATE)
                    .edit()
                    .putString("last_game_name", gameName)
                    .putString("last_game_category", category)
                    .apply()

                startActivity(Intent(this, SuccessScheduleActivity::class.java))
            }
        }
    }

    private fun showMessage(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

    // --- ВЫБОР ДАТЫ ---
    private fun pickDate(target: TextView, onPicked: (Calendar) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            val picked = cal.clone() as Calendar
            picked.set(year, month, day)
            val fmt = SimpleDateFormat("EEE, MMM d, yyyy", Locale.ENGLISH)
            target.text = fmt.format(picked.time).uppercase(Locale.ENGLISH)
            onPicked(picked)
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    // --- ВЫБОР ВРЕМЕНИ ---
    private fun pickTime(target: TextView, onPicked: () -> Unit) {
        val cal = Calendar.getInstance()
        TimePickerDialog(this, { _, hour, minute ->
            val c = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            target.text = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(c.time)
            onPicked()
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
    }

    // --- УТИЛИТЫ: поиск EditText внутри include ---
    private fun setHint(containerId: Int, hint: String) {
        findEditText(findViewById(containerId))?.hint = hint
    }

    private fun findEditText(view: View): EditText? = when (view) {
        is EditText -> view
        is ViewGroup -> (0 until view.childCount).asSequence()
            .mapNotNull { findEditText(view.getChildAt(it)) }
            .firstOrNull()
        else -> null
    }

    override fun onStart() { super.onStart(); Log.i("ScheduleGameActivity", "onStart вызван") }
    override fun onResume() { super.onResume(); Log.i("ScheduleGameActivity", "onResume вызван") }
    override fun onPause() { super.onPause(); Log.i("ScheduleGameActivity", "onPause вызван") }
    override fun onStop() { super.onStop(); Log.i("ScheduleGameActivity", "onStop вызван") }
    override fun onDestroy() { super.onDestroy(); Log.i("ScheduleGameActivity", "onDestroy вызван") }
}
