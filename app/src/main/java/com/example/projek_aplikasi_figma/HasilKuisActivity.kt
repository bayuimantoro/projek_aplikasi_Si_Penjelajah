package com.example.projek_aplikasi_figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HasilKuisActivity : AppCompatActivity() {

    private lateinit var tvHasilTitle: TextView
    private lateinit var tvScore: TextView
    private lateinit var tvMessage: TextView
    private lateinit var tvCorrectCount: TextView
    private lateinit var tvWrongCount: TextView
    private lateinit var btnPlayAgain: Button
    private lateinit var btnHome: Button

    private val sharedPrefs by lazy {
        getSharedPreferences("UserProfile", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hasil_kuis)

        // Inisialisasi views
        tvHasilTitle = findViewById(R.id.tv_hasil_title)
        tvScore = findViewById(R.id.tv_score)
        tvMessage = findViewById(R.id.tv_message)
        tvCorrectCount = findViewById(R.id.tv_correct_count)
        tvWrongCount = findViewById(R.id.tv_wrong_count)
        btnPlayAgain = findViewById(R.id.btn_play_again)
        btnHome = findViewById(R.id.btn_home)

        // Ambil data dari intent
        val score = intent.getIntExtra("SCORE", 0)
        val correctAnswers = intent.getIntExtra("CORRECT_ANSWERS", 0)
        val wrongAnswers = intent.getIntExtra("WRONG_ANSWERS", 0)
        val totalQuestions = intent.getIntExtra("TOTAL_QUESTIONS", 15)

        // Simpan poin ke profil
        updateUserProfile(score)

        // Tampilkan hasil
        displayResults(score, correctAnswers, wrongAnswers, totalQuestions)

        // Setup button listeners
        setupButtonListeners()
    }

    private fun updateUserProfile(score: Int) {
        // Tambahkan poin ke total poin yang sudah ada
        val currentPoints = sharedPrefs.getInt("total_points", 0)
        val newTotalPoints = currentPoints + score

        // Tambahkan jumlah kuis yang sudah diselesaikan
        val currentQuizCount = sharedPrefs.getInt("total_quiz", 0)
        val newQuizCount = currentQuizCount + 1

        // Simpan ke SharedPreferences
        sharedPrefs.edit().apply {
            putInt("total_points", newTotalPoints)
            putInt("total_quiz", newQuizCount)
            apply()
        }
    }

    private fun displayResults(score: Int, correctAnswers: Int, wrongAnswers: Int, totalQuestions: Int) {
        // Set judul hasil
        tvHasilTitle.text = "Hasil Kuis"
        
        // Set skor
        tvScore.text = score.toString()

        // Set statistik jawaban
        tvCorrectCount.text = "Jawaban Benar: $correctAnswers"
        tvWrongCount.text = "Jawaban Salah: $wrongAnswers"

        // Set pesan motivasi berdasarkan performa
        val percentage = (correctAnswers.toFloat() / totalQuestions * 100).toInt()
        tvMessage.text = when {
            percentage >= 80 -> "Luar biasa! 🌟 Kamu sangat mengenal kota dan makanan khas Indonesia dengan baik. Terus pertahankan ya!"
            percentage >= 60 -> "Keren banget! 👏 Kamu berhasil menebak sebagian besar dengan benar. Terus jelajahi kota-kota Indonesia bareng Si Penjelajah ya!"
            percentage >= 40 -> "Bagus! 👍 Kamu sudah cukup mengenal Indonesia. Ayo belajar lagi untuk hasil yang lebih baik!"
            else -> "Jangan menyerah! 💪 Ayo belajar lagi tentang kota dan makanan khas Indonesia. Kamu pasti bisa!"
        }
    }

    private fun setupButtonListeners() {
        // Tombol main lagi - kembali ke halaman pilih level
        btnPlayAgain.setOnClickListener {
            val intent = Intent(this, PilihLevelActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        // Tombol kembali ke beranda
        btnHome.setOnClickListener {
            navigateToHome()
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        navigateToHome()
    }
}

