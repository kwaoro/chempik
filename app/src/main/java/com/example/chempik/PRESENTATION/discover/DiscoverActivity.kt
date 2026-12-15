package com.example.chempik.PRESENTATION.discover

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.chempik.PRESENTATION.combatinfo.CombatInfoActivity
import com.example.chempik.R
import com.example.chempik.model.Combat
import com.example.chempik.model.PopularPlayer
import com.example.uikit2.R as UIKitR
import com.example.chempik.PRESENTATION.shedule.ScheduleGameActivity
import com.example.chempik.PRESENTATION.playerinfo.PlayerInfoActivity
import com.example.chempik.PRESENTATION.statistics.StatisticsActivity

class DiscoverActivity : AppCompatActivity() {

    // тестовые данные по макетам, пока не подключён сервер
    private val trending = listOf(
        Combat(1, "Scott Brown", "Stina Stells", null, "Halo 5", "Open", "$4,000"),
        Combat(2, "Shedrac Bety", "Usman Terik", 3, "Mortal Kombat", "Cancelled", "$7,000"),
        Combat(3, "July Pogo", "Dada Anuri", null, "NFS (Divals 2)", "Active", "$4,000"),
        Combat(4, "Oyibo Peppet", "Sheraa Lasuit", null, "God Hand", "Active", "$1,000")
    )

    private val popularPlayers = listOf(
        PopularPlayer("Scott Brown", "Gold Player", "Online", "Action, Soccer..."),
        PopularPlayer("Teslar fullar", "Silver Player", "Away", "Action, Soccer...")
    )

    private val latest = listOf(
        // боев с категорией Circle: на игру откроется GameCircleActivity
        Combat(5, "Bababa Dlina", "Yusuff Usman", null, "Avengers", "Open", "$3000", category = "circle"),
        Combat(6, "Fatima Kadjen", "Tobi Dusube", null, "WWE", "Closed", "$1,000"),
        Combat(7, "Bababa Dlina", "Yusuff Usman", 2, "Modern Combat", "Active", "$100"),
        Combat(8, "Fatima Kadjen", "Tobi D...", null, "COD 2018", "Processing", "$1000")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_discover)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<TextView>(R.id.tvFilter).setOnClickListener {
            Toast.makeText(this, "Фильтр в разработке", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.tvViewAllTrending).setOnClickListener {
            Toast.makeText(this, "Все бои секции Trending", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.tvViewAllPopular).setOnClickListener {
            Toast.makeText(this, "Все игроки секции Popular", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.tvViewAllLatest).setOnClickListener {
            Toast.makeText(this, "Все бои секции Latest", Toast.LENGTH_SHORT).show()
        }

        fillCombats(findViewById(R.id.boxTrendingContent), trending)
        fillPlayers(findViewById(R.id.boxPopularContent), popularPlayers)
        fillCombats(findViewById(R.id.boxLatestContent), latest)

        setupBottomNav()
    }

    private fun setupBottomNav() {
        val bottomBar = findViewById<View>(R.id.bottomBar)

        bottomBar.findViewById<ImageButton>(UIKitR.id.btnCenterCalendar).setOnClickListener {
            startActivity(Intent(this, ScheduleGameActivity::class.java))
        }
        bottomBar.findViewById<View>(UIKitR.id.btnStatistics).setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        bottomBar.findViewById<View>(UIKitR.id.btnDiscover).setOnClickListener {
        }
        bottomBar.findViewById<View>(UIKitR.id.btnChat).setOnClickListener {
            Toast.makeText(this, "Chat — в разработке", Toast.LENGTH_SHORT).show()
        }
        bottomBar.findViewById<View>(UIKitR.id.btnProfile).setOnClickListener {
            Toast.makeText(this, "Profile — в разработке", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fillCombats(box: LinearLayout, list: List<Combat>) {
        val inflater = LayoutInflater.from(this)
        for (combat in list) {
            val view = inflater.inflate(R.layout.item_disc_combat, box, false)

            view.findViewById<TextView>(R.id.tvPlayer1).text = combat.player1

            val tvPlayer2 = view.findViewById<TextView>(R.id.tvPlayer2)
            val boxP2 = view.findViewById<LinearLayout>(R.id.boxP2)
            if (combat.player2 != null) {
                tvPlayer2.text = combat.player2
                boxP2.visibility = View.VISIBLE
            } else {
                boxP2.visibility = View.GONE
            }

            val tvLvl2 = view.findViewById<TextView>(R.id.tvLvl2)
            if (combat.lvl2 != null) {
                tvLvl2.visibility = View.VISIBLE
                tvLvl2.text = "+${combat.lvl2}"
            } else {
                tvLvl2.visibility = View.GONE
            }

            view.findViewById<TextView>(R.id.tvGameName).text = combat.gameName
            view.findViewById<TextView>(R.id.tvPrice).text = combat.price

            val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
            tvStatus.text = combat.status
            when (combat.status) {
                "Open", "Processing" -> tvStatus.setTextColor(color(R.color.status_open))
                "Active" -> tvStatus.setTextColor(color(R.color.status_active))
                "Cancelled", "Closed" -> {
                    // у отменённых/закрытых боёв всё значение серое, как на макете
                    tvStatus.setTextColor(color(R.color.status_cancelled))
                    view.findViewById<TextView>(R.id.tvGameName)
                        .setTextColor(color(R.color.status_cancelled))
                    view.findViewById<TextView>(R.id.tvPrice)
                        .setTextColor(color(R.color.status_cancelled))
                }
            }

            view.setOnClickListener {
                startActivity(
                    Intent(this, CombatInfoActivity::class.java)
                        .putExtra("combat_id", combat.id.toString())
                        .putExtra("combat_category", combat.category)
                )
            }
            box.addView(view)
        }
    }

    private fun fillPlayers(box: LinearLayout, list: List<PopularPlayer>) {
        val inflater = LayoutInflater.from(this)
        for ((index, player) in list.withIndex()) {
            val view = inflater.inflate(R.layout.item_disc_player, box, false)

            val params = view.layoutParams as LinearLayout.LayoutParams
            params.width = 0
            params.weight = 1f
            if (index > 0) params.marginStart = 8.dp()
            view.layoutParams = params

            view.findViewById<TextView>(R.id.tvPlayerName).text = player.name

            // корона и эшелон: золото или серебро
            val ivCrown = view.findViewById<ImageView>(R.id.ivCrown)
            val tvEchelon = view.findViewById<TextView>(R.id.tvEchelon)
            tvEchelon.text = player.echelon
            if (player.echelon == "Gold Player") {
                ivCrown.setImageResource(R.drawable.echelon)
                tvEchelon.setTextColor(color(R.color.echelon_gold))
            } else {
                ivCrown.setImageResource(R.drawable.ic_crown_gray)
                tvEchelon.setTextColor(color(R.color.echelon_silver))
            }

            // статус: Online — зелёный, Away — оранжевый, прочее — серый
            val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
            tvStatus.text = player.status
            tvStatus.setTextColor(
                when (player.status) {
                    "Online" -> color(R.color.status_active)
                    "Away" -> color(R.color.status_away)
                    else -> color(R.color.status_cancelled)
                }
            )

            view.findViewById<TextView>(R.id.tvCategories).text = player.categories


            view.setOnClickListener {
                startActivity(
                    Intent(this, PlayerInfoActivity::class.java).apply {
                        putExtra("player_name", player.name)
                        putExtra("player_status", player.status)
                        putExtra("player_echelon", player.echelon)
                        putExtra("player_earned", player.earned)
                        putExtra("player_staked", player.staked)
                    }
                )
            }
            box.addView(view)
        }
    }

    private fun color(id: Int) = ContextCompat.getColor(this, id)

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
