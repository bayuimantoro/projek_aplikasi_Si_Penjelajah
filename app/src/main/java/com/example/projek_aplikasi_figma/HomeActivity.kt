package com.example.projek_aplikasi_figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var trophyIcon: ImageView
    private lateinit var pointsText: TextView

    private val sharedPrefs by lazy {
        getSharedPreferences("UserProfile", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        bottomNavigationView = findViewById(R.id.bottom_navigation)
        trophyIcon = findViewById(R.id.trophy_icon)
        pointsText = findViewById(R.id.points_text)

        setupBottomNavigation()
        setupTrophyClick()
        updatePointsDisplay()
    }

    override fun onResume() {
        super.onResume()
        updatePointsDisplay()
    }

    private fun updatePointsDisplay() {
        val totalPoints = sharedPrefs.getInt("total_points", 0)
        pointsText.text = "$totalPoints Poin"
    }

    private fun setupTrophyClick() {
        trophyIcon.setOnClickListener {
            showAchievementsDialog()
        }
        pointsText.setOnClickListener {
            showAchievementsDialog()
        }
    }

    private fun showAchievementsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_achievements, null)

        val tvStatsPoints = dialogView.findViewById<TextView>(R.id.tv_stats_points)
        val tvStatsQuiz = dialogView.findViewById<TextView>(R.id.tv_stats_quiz)
        val tvBadgeIcon = dialogView.findViewById<TextView>(R.id.tv_badge_icon)
        val tvBadgeTitle = dialogView.findViewById<TextView>(R.id.tv_badge_title)
        val tvBadgeDesc = dialogView.findViewById<TextView>(R.id.tv_badge_desc)
        val btnMainKuis = dialogView.findViewById<Button>(R.id.btn_main_kuis)

        // Load stats
        val totalPoints = sharedPrefs.getInt("total_points", 0)
        val totalQuiz = sharedPrefs.getInt("total_quiz", 0)

        tvStatsPoints.text = totalPoints.toString()
        tvStatsQuiz.text = totalQuiz.toString()

        // Set badge based on points
        when {
            totalPoints >= 500 -> {
                tvBadgeIcon.text = "🏆"
                tvBadgeTitle.text = "Penjelajah Master"
                tvBadgeDesc.text = "Kamu adalah master penjelajah Indonesia!"
            }
            totalPoints >= 300 -> {
                tvBadgeIcon.text = "🥇"
                tvBadgeTitle.text = "Penjelajah Ahli"
                tvBadgeDesc.text = "Kumpulkan ${500 - totalPoints} poin lagi untuk Master!"
            }
            totalPoints >= 150 -> {
                tvBadgeIcon.text = "🥈"
                tvBadgeTitle.text = "Penjelajah Handal"
                tvBadgeDesc.text = "Kumpulkan ${300 - totalPoints} poin lagi untuk Ahli!"
            }
            totalPoints >= 50 -> {
                tvBadgeIcon.text = "🥉"
                tvBadgeTitle.text = "Penjelajah Muda"
                tvBadgeDesc.text = "Kumpulkan ${150 - totalPoints} poin lagi untuk Handal!"
            }
            else -> {
                tvBadgeIcon.text = "🌟"
                tvBadgeTitle.text = "Penjelajah Pemula"
                tvBadgeDesc.text = "Kumpulkan ${50 - totalPoints} poin lagi untuk naik level!"
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnMainKuis.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, PilihLevelActivity::class.java))
        }

        dialog.show()
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.selectedItemId = R.id.navigation_home
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    true
                }
                R.id.navigation_materi -> {
                    startActivity(Intent(this, PilihLevelActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_profil -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
