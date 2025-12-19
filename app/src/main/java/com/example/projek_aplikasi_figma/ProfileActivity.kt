package com.example.projek_aplikasi_figma

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.yalantis.ucrop.UCrop
import de.hdodenhof.circleimageview.CircleImageView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var ivProfilePicture: CircleImageView
    private lateinit var ivAddPhoto: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTotalPoints: TextView
    private lateinit var tvTotalQuiz: TextView
    private lateinit var tvEditProfile: TextView

    private var currentPhotoUri: Uri? = null

    private val sharedPrefs by lazy {
        getSharedPreferences("UserProfile", MODE_PRIVATE)
    }

    // Activity Result untuk memilih gambar dari galeri
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            startCropActivity(it)
        }
    }

    // Activity Result untuk mengambil foto dari kamera
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            currentPhotoUri?.let {
                startCropActivity(it)
            }
        }
    }

    // Activity Result untuk UCrop
    private val cropLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { data ->
                val resultUri = UCrop.getOutput(data)
                resultUri?.let {
                    ivProfilePicture.setImageURI(it)
                    sharedPrefs.edit().putString("profile_photo_uri", it.toString()).apply()
                }
            }
        } else if (result.resultCode == UCrop.RESULT_ERROR) {
            result.data?.let { data ->
                val cropError = UCrop.getError(data)
                Toast.makeText(this, "Gagal memotong gambar: ${cropError?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Permission launcher untuk galeri
    private val requestGalleryPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openGallery()
        } else {
            Toast.makeText(this, "Izin diperlukan untuk memilih foto", Toast.LENGTH_SHORT).show()
        }
    }

    // Permission launcher untuk kamera
    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Izin diperlukan untuk menggunakan kamera", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        initViews()
        loadUserData()
        setupClickListeners()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    private fun initViews() {
        bottomNavigationView = findViewById(R.id.bottom_navigation)
        ivProfilePicture = findViewById(R.id.iv_profile_picture)
        ivAddPhoto = findViewById(R.id.iv_add_photo)
        tvUserName = findViewById(R.id.tv_user_name)
        tvEmail = findViewById(R.id.tv_email)
        tvTotalPoints = findViewById(R.id.tv_total_points)
        tvTotalQuiz = findViewById(R.id.tv_total_quiz)
        tvEditProfile = findViewById(R.id.tv_edit_profile)
    }

    private fun loadUserData() {
        val userName = sharedPrefs.getString("user_name", "Pengguna Baru")
        val email = sharedPrefs.getString("user_email", "-")
        val totalPoints = sharedPrefs.getInt("total_points", 0)
        val totalQuiz = sharedPrefs.getInt("total_quiz", 0)
        val profilePhotoUri = sharedPrefs.getString("profile_photo_uri", null)

        tvUserName.text = userName
        tvEmail.text = email
        tvTotalPoints.text = totalPoints.toString()
        tvTotalQuiz.text = totalQuiz.toString()

        profilePhotoUri?.let {
            try {
                ivProfilePicture.setImageURI(Uri.parse(it))
            } catch (e: Exception) {
                ivProfilePicture.setImageResource(R.drawable.ic_profile_placeholder)
            }
        }
    }

    private fun setupClickListeners() {
        // Klik foto profil untuk preview
        ivProfilePicture.setOnClickListener { showPhotoPreviewDialog() }
        // Klik ikon kamera untuk langsung ganti foto
        ivAddPhoto.setOnClickListener { showImageSourceDialog() }

        tvEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        // Tombol Logout
        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Keluar")
            .setMessage("Apakah kamu yakin ingin keluar? Semua data profilmu akan dihapus.")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("Ya, Keluar") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun performLogout() {
        // Hapus semua data dari SharedPreferences
        sharedPrefs.edit().clear().apply()

        // Tampilkan pesan
        Toast.makeText(this, "Berhasil keluar!", Toast.LENGTH_SHORT).show()

        // Kembali ke halaman login/daftar
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showPhotoPreviewDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_photo_preview, null)
        val ivPreviewPhoto = dialogView.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.iv_preview_photo)
        val tvPreviewName = dialogView.findViewById<TextView>(R.id.tv_preview_name)
        val btnChangePhoto = dialogView.findViewById<Button>(R.id.btn_change_photo)

        // Set foto profil ke preview
        val profilePhotoUri = sharedPrefs.getString("profile_photo_uri", null)
        if (profilePhotoUri != null) {
            try {
                ivPreviewPhoto.setImageURI(Uri.parse(profilePhotoUri))
            } catch (e: Exception) {
                ivPreviewPhoto.setImageResource(R.drawable.ic_profile_placeholder)
            }
        } else {
            ivPreviewPhoto.setImageResource(R.drawable.ic_profile_placeholder)
        }

        // Set nama pengguna
        val userName = sharedPrefs.getString("user_name", "Pengguna Baru")
        tvPreviewName.text = userName

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // Tombol ganti foto
        btnChangePhoto.setOnClickListener {
            dialog.dismiss()
            showImageSourceDialog()
        }

        dialog.show()
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("📷 Kamera", "🖼️ Galeri")
        AlertDialog.Builder(this)
            .setTitle("Pilih Sumber Foto")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> checkGalleryPermissionAndOpen()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun checkGalleryPermissionAndOpen() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_MEDIA_IMAGES
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    openGallery()
                } else {
                    requestGalleryPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    openGallery()
                } else {
                    requestGalleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                }
            }
            else -> {
                openGallery()
            }
        }
    }

    private fun openCamera() {
        val photoFile = createImageFile()
        photoFile?.let {
            currentPhotoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                it
            )
            currentPhotoUri?.let { uri ->
                takePictureLauncher.launch(uri)
            }
        }
    }

    private fun createImageFile(): File? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            File.createTempFile("PROFILE_${timeStamp}_", ".jpg", storageDir)
        } catch (e: Exception) {
            null
        }
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun startCropActivity(sourceUri: Uri) {
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val destinationFile = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "cropped_${timeStamp}.jpg")
            val destinationUri = Uri.fromFile(destinationFile)

            // Copy file dari content URI ke file lokal jika diperlukan
            val inputUri = if (sourceUri.scheme == "content") {
                val tempFile = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "temp_${timeStamp}.jpg")
                contentResolver.openInputStream(sourceUri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                Uri.fromFile(tempFile)
            } else {
                sourceUri
            }

            val options = UCrop.Options().apply {
                setCompressionQuality(90)
                setCircleDimmedLayer(true)
                setShowCropGrid(false)
                setShowCropFrame(false)
                setToolbarTitle("Atur Foto Profil")
                setToolbarColor(ContextCompat.getColor(this@ProfileActivity, R.color.primary))
                setStatusBarColor(ContextCompat.getColor(this@ProfileActivity, R.color.primary_dark))
                setActiveControlsWidgetColor(ContextCompat.getColor(this@ProfileActivity, R.color.primary))
            }

            val uCropIntent = UCrop.of(inputUri, destinationUri)
                .withAspectRatio(1f, 1f)
                .withMaxResultSize(500, 500)
                .withOptions(options)
                .getIntent(this)

            cropLauncher.launch(uCropIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal memproses gambar: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.selectedItemId = R.id.navigation_profil
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_materi -> {
                    startActivity(Intent(this, PilihLevelActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_profil -> {
                    true
                }
                else -> false
            }
        }
    }
}

