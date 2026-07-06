package com.example.plantdiseasedetection

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import com.example.plantdiseasedetection.model.PredictionResponse
import com.example.plantdiseasedetection.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.min

class HomeActivity : AppCompatActivity() {

    // --- Views & Variables ---
    private lateinit var recentImage: ImageView
    private lateinit var pickImageButton: Button
    private lateinit var startDetectionButton: Button
    private lateinit var capturePhotoButton: Button
    private lateinit var viewHistoryButton: Button
    private lateinit var viewBuyProductButton: Button
    private lateinit var btnLogout: Button
    private lateinit var tvDashboardTitle: TextView
    private lateinit var tvTotalDetections: TextView
    private lateinit var tvRecentActivity: TextView
    private lateinit var tvMemberSince: TextView
    private lateinit var tvDatabaseCount: TextView
    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null
    private lateinit var userPrefs: SharedPreferences
    private lateinit var historyPrefs: SharedPreferences

    // --- Activity Result Launchers ---
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            recentImage.setImageURI(it)
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success) {
            selectedImageUri = cameraImageUri
            recentImage.setImageURI(selectedImageUri)
        } else {
            Toast.makeText(this, "Camera capture failed or cancelled.", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Lifecycle Methods ---
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE),
            100
        )
        initViews()
        initSharedPreferences()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        updateDashboardStats()
    }

    // --- Initialization ---
    private fun initViews() {
        recentImage = findViewById(R.id.recentDetectionImage)
        pickImageButton = findViewById(R.id.pickImageButton)
        startDetectionButton = findViewById(R.id.btnStartDetection)
        capturePhotoButton = findViewById(R.id.btnCapturePhoto)
        viewHistoryButton = findViewById(R.id.btnViewHistory)
        viewBuyProductButton = findViewById(R.id.btn_buy_pesticide)
        btnLogout = findViewById(R.id.btnLogout)
        tvDashboardTitle = findViewById(R.id.tvDashboardTitle)
        tvTotalDetections = findViewById(R.id.tvTotalDetections)
        tvRecentActivity = findViewById(R.id.tvRecentActivity)
        tvMemberSince = findViewById(R.id.tvMemberSince)
        tvDatabaseCount = findViewById(R.id.tvDatabaseCount)
    }

    private fun initSharedPreferences() {
        userPrefs = getSharedPreferences("UserData", Context.MODE_PRIVATE)
        historyPrefs = getSharedPreferences("PlantDetectionHistory", Context.MODE_PRIVATE)
    }

    // --- Click Listeners ---
    private fun setupClickListeners() {
        pickImageButton.setOnClickListener { pickImageLauncher.launch("image/*") }
        capturePhotoButton.setOnClickListener {
            val tempUri = getTmpFileUri()
            cameraImageUri = tempUri
            takePictureLauncher.launch(tempUri)
        }
        startDetectionButton.setOnClickListener {
            selectedImageUri?.let { uri ->
                uploadImageWithRetrofit(uri)
            } ?: Toast.makeText(this, "Please select or capture an image first", Toast.LENGTH_SHORT).show()
        }
        viewHistoryButton.setOnClickListener { startActivity(Intent(this, HistoryActivity::class.java)) }
        viewBuyProductButton.setOnClickListener { startActivity(Intent(this, PesticideHomeActivity::class.java)) }
        btnLogout.setOnClickListener { performLogout() }
    }

    // --- Core Network Logic ---
    private fun uploadImageWithRetrofit(imageUri: Uri) {
        Toast.makeText(this, "Processing image...", Toast.LENGTH_SHORT).show()
        CoroutineScope(Dispatchers.IO).launch {
            val processedFile = preprocessImage(imageUri)
            if (processedFile == null) {
                withContext(Dispatchers.Main) { Toast.makeText(this@HomeActivity, "Failed to process image.", Toast.LENGTH_SHORT).show() }
                return@launch
            }

            withContext(Dispatchers.Main) { Toast.makeText(this@HomeActivity, "Detecting disease...", Toast.LENGTH_SHORT).show() }

            try {
                val requestFile = processedFile.asRequestBody("image/jpg".toMediaType())
                val body = MultipartBody.Part.createFormData("image", processedFile.name, requestFile)
                val response = RetrofitClient.instance.uploadImage(body)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val prediction = response.body()
                        if (prediction != null && prediction.status == "success" && prediction.label != null) {

                            // ⭐ FIX: DO NOT SAVE TO HISTORY HERE. LET THE RESULT ACTIVITY DO IT. ⭐
                            // saveDetectionToHistory(prediction, imageUri.toString()) // <-- THIS LINE IS REMOVED

                            // Simply pass the data to the result activity
                            val intent = Intent(this@HomeActivity, DetectionResultActivity::class.java).apply {
                                putExtra("DISEASE_LABEL", prediction.label)
                                putExtra("CONFIDENCE_SCORE", prediction.confidence.toString())
                                putExtra("SOLUTION", prediction.solution)
                                putExtra("PESTICIDE", prediction.pesticide)
                                putExtra("IMAGE_URI", imageUri.toString())
                            }
                            startActivity(intent)
                        } else {
                            val errorMessage = prediction?.message ?: "Unknown server error"
                            Toast.makeText(this@HomeActivity, "Detection failed: $errorMessage", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@HomeActivity, "Server Error: ${response.code()} ${response.message()}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("UploadError", "Network request failed in HomeActivity", e)
                    Toast.makeText(this@HomeActivity, "Network failed: Could not connect to server.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // ⭐ FIX: THIS ENTIRE FUNCTION IS NO LONGER NEEDED HERE AND HAS BEEN REMOVED. ⭐
    /*
    private fun saveDetectionToHistory(prediction: PredictionResponse, imageUri: String) {
        // ... all logic removed ...
    }
    */

    // --- Image Preprocessing Function ---
    private fun preprocessImage(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
                ?: throw Exception("Failed to decode bitmap")

            // Resize to 224x224 (NO CROPPING)
            val modelInputSize = 224
            val resizedBitmap =
                Bitmap.createScaledBitmap(originalBitmap, modelInputSize, modelInputSize, true)

            // Save as PNG (NO JPEG LOSS)
            val file = File(cacheDir, "processed.jpg")
            FileOutputStream(file).use { out ->
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }

            originalBitmap.recycle()
            resizedBitmap.recycle()

            file
        } catch (e: Exception) {
            Log.e("ImageProcessing", "Error preprocessing", e)
            null
        }
    }


    // --- Other Helper Functions ---
    private fun performLogout() {
        getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit().clear().apply()
        getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE).edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun getTmpFileUri(): Uri {
        val tmpFile = File.createTempFile("captured_image_", ".jpg", cacheDir)
        return FileProvider.getUriForFile(this, "${applicationContext.packageName}.provider", tmpFile)
    }

    private fun updateDashboardStats() {
        val userName = userPrefs.getString("name", "User")
        tvDashboardTitle.text = "Welcome, $userName"
        val registrationDate = userPrefs.getString("registrationDate", "2025")
        tvMemberSince.text = registrationDate

        val historyJson = historyPrefs.getString("history_list", null)
        if (historyJson.isNullOrEmpty() || historyJson == "[]") {
            tvTotalDetections.text = "0"
            tvRecentActivity.text = "None"
        } else {
            try {
                val historyArray = JSONArray(historyJson)
                tvTotalDetections.text = historyArray.length().toString()
                if (historyArray.length() > 0) {
                    val mostRecentItem = historyArray.getJSONObject(historyArray.length() - 1)
                    val recentDate = mostRecentItem.getString("date").split(" ")[0]
                    tvRecentActivity.text = recentDate
                } else {
                    tvRecentActivity.text = "None"
                }
            } catch (e: Exception) {
                tvTotalDetections.text = "N/A"
                tvRecentActivity.text = "N/A"
            }
        }
        tvDatabaseCount.text = "38+"
    }
}
