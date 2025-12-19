package com.example.projek_aplikasi_figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class PilihLevelActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var btnMudah: Button
    private lateinit var btnNormal: Button
    private lateinit var btnSulit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_level)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        btnMudah = findViewById(R.id.btn_mudah)
        btnNormal = findViewById(R.id.btn_normal)
        btnSulit = findViewById(R.id.btn_sulit)
    }

    private fun setupListeners() {
        // Tombol kembali ke beranda
        btnBack.setOnClickListener {
            navigateToHome()
        }

        // Tombol level Mudah
        btnMudah.setOnClickListener {
            startQuiz("MUDAH")
        }

        // Tombol level Normal
        btnNormal.setOnClickListener {
            startQuiz("NORMAL")
        }

        // Tombol level Sulit
        btnSulit.setOnClickListener {
            startQuiz("SULIT")
        }
    }

    private fun startQuiz(difficultyLevel: String) {
        val intent = Intent(this, MateriActivity::class.java).apply {
            putExtra("DIFFICULTY_LEVEL", difficultyLevel)
        }
        startActivity(intent)
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    // Handle tombol back sistem
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        navigateToHome()
    }
}
