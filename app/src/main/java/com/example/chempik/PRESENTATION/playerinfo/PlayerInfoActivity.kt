package com.example.chempik.PRESENTATION.playerinfo

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.chempik.PRESENTATION.combatinfo.CombatInfoActivity
import com.example.chempik.R

class PlayerInfoActivity : AppCompatActivity() {

    private data class PlayerCombat(
        val id: Int,
        val host: String,
        val guest: String,
        val gameName: String,
        val status: String,
        val price: String
    )

    // имя игрока из Discover, читаем один раз и используем везде
    private val playerName: String
        get() = intent.getStringExtra("player_name") ?: "Scott Brown"

    // бои каждого игрока, пока данные идут заглушками
    private val combatsByPlayer = mapOf(
        "Scott Brown" to listOf(
            PlayerCombat(1, "Scott Brown", "Stona Stella", "Halo 5", "Open", "$4,000"),
            PlayerCombat(2, "Scott Brown", "Stona Stella", "Mortal Kombat", "Closed", "$10,000"),
            PlayerCombat(3, "Scott Brown", "Stona Stella", "Mortal Kombat", "Closed", "$10,000")
        ),
        "Teslar fullar" to listOf(
            PlayerCombat(4, "Teslar fullar", "Usman Terik", "NFS (Divals 2)", "Active", "$7,000"),
            PlayerCombat(5, "Shedrac Bety", "Teslar fullar", "God Hand", "Open", "$1,000")
        )
    )

    // категории пока общие для всех
    private val categories = listOf("Image", "Circles")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player_info)

        // edge-to-edge: отступ под статус-бар
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, 0)
            insets
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        fillProfile()
        fillCategories()
        fillCombats()
    }

    private fun fillProfile() {
        findViewById<TextView>(R.id.tvPlayerName).text = playerName

        // статус и его цвет — как в карточке Popular на Discover
        val status = intent.getStringExtra("player_status") ?: "Online"
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        tvStatus.text = status
        tvStatus.setTextColor(
            when (status) {
                "Online" -> color(R.color.status_active)
                "Away" -> color(R.color.status_away)
                else -> color(R.color.status_cancelled)
            }
        )

        // точка рядом с аватаром повторяет статус
        val dot = findViewById<View>(R.id.onlineDot)
        when (status) {
            "Online" -> {
                dot.visibility = View.VISIBLE
                dot.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.status_active)
            }
            "Away" -> {
                dot.visibility = View.VISIBLE
                dot.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.status_away)
            }
            else -> dot.visibility = View.GONE
        }

        findViewById<TextView>(R.id.tvEarned).text =
            intent.getStringExtra("player_earned") ?: "$5000"
        findViewById<TextView>(R.id.tvStaked).text =
            intent.getStringExtra("player_staked") ?: "$2000"

        val echelon = intent.getStringExtra("player_echelon") ?: "Gold Player"
        val tvEchelon = findViewById<TextView>(R.id.tvEchelon)
        tvEchelon.text = echelon
        tvEchelon.setTextColor(
            when (echelon) {
                "Gold Player" -> color(R.color.echelon_gold)
                "Silver Player" -> color(R.color.echelon_silver)
                else -> color(R.color.echelon_gold)
            }
        )
    }

    private fun fillCategories() {
        val box = findViewById<LinearLayout>(R.id.boxCategories)
        val inflater = LayoutInflater.from(this)
        for ((index, category) in categories.withIndex()) {
            val chip = inflater.inflate(R.layout.item_category_chip, box, false)
            chip.findViewById<TextView>(R.id.tvCategoryName).text = category
            if (index > 0) (chip.layoutParams as LinearLayout.LayoutParams).marginStart = 10.dp()
            box.addView(chip)
        }
    }

    private fun fillCombats() {
        val box = findViewById<LinearLayout>(R.id.boxCombats)
        val inflater = LayoutInflater.from(this)
        val combats = combatsByPlayer[playerName] ?: emptyList()
        for (combat in combats) {
            val row = inflater.inflate(R.layout.item_disc_combat, box, false)

            // игрок 1 — Host
            row.findViewById<TextView>(R.id.tvPlayer1).text = combat.host
            row.findViewById<TextView>(R.id.tvRole1).text = "Host"

            // игрок 2 — Guest
            row.findViewById<TextView>(R.id.tvPlayer2).text = combat.guest
            row.findViewById<TextView>(R.id.tvRole2).text = "Guest"
            row.findViewById<TextView>(R.id.tvLvl2).visibility = View.GONE

            row.findViewById<TextView>(R.id.tvGameName).text = combat.gameName

            val tvStatus = row.findViewById<TextView>(R.id.tvStatus)
            tvStatus.text = combat.status
            when (combat.status) {
                "Open", "Processing" -> tvStatus.setTextColor(color(R.color.status_open))
                "Active" -> tvStatus.setTextColor(color(R.color.status_active))
                else -> tvStatus.setTextColor(color(R.color.status_cancelled))
            }

            row.findViewById<TextView>(R.id.tvPrice).text = combat.price

            row.setOnClickListener {
                startActivity(
                    Intent(this, CombatInfoActivity::class.java)
                        .putExtra("combat_id", combat.id)
                )
            }
            box.addView(row)
        }
    }

    private fun color(id: Int) = ContextCompat.getColor(this, id)

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
