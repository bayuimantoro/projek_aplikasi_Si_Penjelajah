package com.example.projek_aplikasi_figma

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.yalantis.ucrop.UCrop
import de.hdodenhof.circleimageview.CircleImageView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var ivProfilePicture: CircleImageView
    private lateinit var ivCameraOverlay: ImageView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnSave: Button

    private var selectedPhotoUri: Uri? = null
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
                    selectedPhotoUri = it
                    ivProfilePicture.setImageURI(it)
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
        setContentView(R.layout.activity_edit_profile)

        initViews()
        loadCurrentData()
        setupClickListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        ivProfilePicture = findViewById(R.id.iv_profile_picture)
        ivCameraOverlay = findViewById(R.id.iv_camera_overlay)
        etName = findViewById(R.id.et_name)
        etEmail = findViewById(R.id.et_email)
        btnSave = findViewById(R.id.btn_save)
    }

    private fun loadCurrentData() {
        val userName = sharedPrefs.getString("user_name", "")
        val email = sharedPrefs.getString("user_email", "")
        val profilePhotoUri = sharedPrefs.getString("profile_photo_uri", null)

        etName.setText(userName)
        etEmail.setText(email)

        profilePhotoUri?.let {
            try {
                ivProfilePicture.setImageURI(Uri.parse(it))
                selectedPhotoUri = Uri.parse(it)
            } catch (e: Exception) {
                ivProfilePicture.setImageResource(R.drawable.img_icon_app)
            }
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        ivProfilePicture.setOnClickListener { showImageSourceDialog() }
        ivCameraOverlay.setOnClickListener { showImageSourceDialog() }

        btnSave.setOnClickListener {
            saveProfile()
        }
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
                setToolbarColor(ContextCompat.getColor(this@EditProfileActivity, R.color.primary))
                setStatusBarColor(ContextCompat.getColor(this@EditProfileActivity, R.color.primary_dark))
                setActiveControlsWidgetColor(ContextCompat.getColor(this@EditProfileActivity, R.color.primary))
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

    private fun saveProfile() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Nama tidak boleh kosong"
            etName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            etEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Format email tidak valid"
            etEmail.requestFocus()
            return
        }

        sharedPrefs.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            selectedPhotoUri?.let {
                putString("profile_photo_uri", it.toString())
            }
            apply()
        }

        Toast.makeText(this, "Profil berhasil disimpan!", Toast.LENGTH_SHORT).show()
        finish()
    }
}

