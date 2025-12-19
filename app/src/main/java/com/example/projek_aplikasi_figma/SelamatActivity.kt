package com.example.projek_aplikasi_figma

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class SelamatActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selamat)

        // Ambil data dari intent
        val score = intent.getIntExtra("SCORE", 0)
        val correctAnswers = intent.getIntExtra("CORRECT_ANSWERS", 0)
        val wrongAnswers = intent.getIntExtra("WRONG_ANSWERS", 0)
        val totalQuestions = intent.getIntExtra("TOTAL_QUESTIONS", 0)

        val btnLihatHasil: Button = findViewById(R.id.btn_lihat_hasil)
        val ivMascot: ImageView = findViewById(R.id.iv_mascot)
        
        // Mulai animasi bounce untuk maskot
        val bounceAnimation = AnimationUtils.loadAnimation(this, R.anim.bounce_animation)
        ivMascot.startAnimation(bounceAnimation)
        
        btnLihatHasil.setOnClickListener {
            // Arahkan ke halaman hasil kuis
            val intent = Intent(this, HasilKuisActivity::class.java).apply {
                putExtra("SCORE", score)
                putExtra("CORRECT_ANSWERS", correctAnswers)
                putExtra("WRONG_ANSWERS", wrongAnswers)
                putExtra("TOTAL_QUESTIONS", totalQuestions)
            }
            startActivity(intent)
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        // Tidak melakukan apapun agar user menekan tombol Lihat Hasil
    }
}
