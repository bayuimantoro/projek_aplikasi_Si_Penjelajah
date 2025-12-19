package com.example.projek_aplikasi_figma

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        setupBottomNavigation()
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
                    // Ganti dengan ProfilActivity jika sudah ada
                    // startActivity(Intent(this, ProfilActivity::class.java))
                    // finish()
                    true
                }
                else -> false
            }
        }
    }
}