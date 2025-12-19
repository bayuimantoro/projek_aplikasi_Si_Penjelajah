package com.example.projek_aplikasi_figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val sharedPrefs by lazy {
        getSharedPreferences("UserProfile", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cek apakah user sudah terdaftar sebelumnya
        val existingName = sharedPrefs.getString("user_name", null)
        if (!existingName.isNullOrEmpty()) {
            // Langsung ke HomeActivity jika sudah terdaftar
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val nameEditText = findViewById<EditText>(R.id.name_edit_text)
        val emailEditText = findViewById<EditText>(R.id.email_edit_text)
        val saveButton = findViewById<Button>(R.id.save_button)

        saveButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()

            // Validasi input
            if (name.isEmpty()) {
                nameEditText.error = "Nama tidak boleh kosong"
                nameEditText.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                emailEditText.error = "Email tidak boleh kosong"
                emailEditText.requestFocus()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEditText.error = "Format email tidak valid"
                emailEditText.requestFocus()
                return@setOnClickListener
            }

            // Simpan data ke SharedPreferences
            sharedPrefs.edit().apply {
                putString("user_name", name)
                putString("user_email", email)
                putInt("total_points", 0)  // Poin awal 0
                putInt("total_quiz", 0)    // Total kuis awal 0
                apply()
            }

            Toast.makeText(this, "Selamat datang, $name!", Toast.LENGTH_SHORT).show()

            // Pindah ke HomeActivity
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}