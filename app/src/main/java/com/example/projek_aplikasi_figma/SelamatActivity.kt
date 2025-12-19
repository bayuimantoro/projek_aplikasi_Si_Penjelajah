package com.example.projek_aplikasi_figma

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class SelamatActivity : AppCompatActivity() {

    private lateinit var confettiContainer: FrameLayout
    private val handler = Handler(Looper.getMainLooper())
    private val confettiColors = listOf(
        Color.parseColor("#FF6B6B"),  // Merah
        Color.parseColor("#4ECDC4"),  // Cyan
        Color.parseColor("#FFE66D"),  // Kuning
        Color.parseColor("#95E1D3"),  // Mint
        Color.parseColor("#F38181"),  // Pink
        Color.parseColor("#AA96DA"),  // Ungu
        Color.parseColor("#FCBAD3"),  // Pink Muda
        Color.parseColor("#A8D8EA"),  // Biru Muda
        Color.parseColor("#FF9F43"),  // Orange
        Color.parseColor("#5BE7C4")   // Hijau Terang
    )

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
        val ivPartyHornLeft: ImageView = findViewById(R.id.iv_party_horn_left)
        val ivPartyHornRight: ImageView = findViewById(R.id.iv_party_horn_right)
        confettiContainer = findViewById(R.id.confetti_container)
        
        // Mulai animasi bounce untuk maskot
        val bounceAnimation = AnimationUtils.loadAnimation(this, R.anim.bounce_animation)
        ivMascot.startAnimation(bounceAnimation)

        // Mulai animasi untuk terompet kiri
        val partyHornLeftAnimation = AnimationUtils.loadAnimation(this, R.anim.party_horn_left_animation)
        ivPartyHornLeft.startAnimation(partyHornLeftAnimation)

        // Mulai animasi untuk terompet kanan
        val partyHornRightAnimation = AnimationUtils.loadAnimation(this, R.anim.party_horn_right_animation)
        ivPartyHornRight.startAnimation(partyHornRightAnimation)

        // Mulai confetti
        startConfettiAnimation()
        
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

    private fun startConfettiAnimation() {
        // Spawn confetti continuously
        val confettiRunnable = object : Runnable {
            override fun run() {
                spawnConfetti()
                handler.postDelayed(this, 100) // Spawn every 100ms
            }
        }
        handler.post(confettiRunnable)
    }

    private fun spawnConfetti() {
        val screenWidth = resources.displayMetrics.widthPixels

        // Create multiple confetti particles
        repeat(3) {
            val confetti = View(this).apply {
                val size = Random.nextInt(8, 16)
                layoutParams = FrameLayout.LayoutParams(size, size * 2)
                setBackgroundColor(confettiColors.random())
                rotation = Random.nextFloat() * 360
                x = Random.nextFloat() * screenWidth
                y = -50f
            }

            confettiContainer.addView(confetti)

            // Animate falling
            val duration = Random.nextLong(2000, 4000)
            val targetY = resources.displayMetrics.heightPixels + 100f
            val swayAmount = Random.nextFloat() * 200 - 100

            confetti.animate()
                .y(targetY)
                .xBy(swayAmount)
                .rotation(Random.nextFloat() * 720)
                .setDuration(duration)
                .withEndAction {
                    confettiContainer.removeView(confetti)
                }
                .start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        // Tidak melakukan apapun agar user menekan tombol Lihat Hasil
    }
}

