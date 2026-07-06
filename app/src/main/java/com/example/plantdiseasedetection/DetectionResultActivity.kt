package com.example.plantdiseasedetection

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetectionResultActivity : AppCompatActivity() {

    private lateinit var resultImageView: ImageView
    private lateinit var diseaseTextView: TextView
    private lateinit var confidenceTextView: TextView
    private lateinit var solutionTextView: TextView
    private lateinit var pesticideTextView: TextView
    private lateinit var backButton: Button

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detection_result)

        // Initialize views from the layout
        resultImageView = findViewById(R.id.ivPlantImage)
        diseaseTextView = findViewById(R.id.tvDisease)
        confidenceTextView = findViewById(R.id.tvConfidence)
        solutionTextView = findViewById(R.id.tvSolution)
        pesticideTextView = findViewById(R.id.tvPesticide)
        backButton = findViewById(R.id.btnBack)

        // Get the data passed from HomeActivity
        val extras = intent.extras
        if (extras != null) {
            val disease = extras.getString("DISEASE_LABEL")
            val confidence = extras.getString("CONFIDENCE_SCORE")
            val solution = extras.getString("SOLUTION")
            val pesticide = extras.getString("PESTICIDE")
            val imageUriString = extras.getString("IMAGE_URI")

            // Update the UI with the received data
            diseaseTextView.text = "Disease: ${disease ?: "Unknown"}"
            confidenceTextView.text = "Confidence: ${confidence ?: "0.00"}%"
            solutionTextView.text = "Solution: ${solution ?: "Not available"}"
            pesticideTextView.text = "Pesticide: ${pesticide ?: "Not available"}"

            // Load and display the image from its URI
            if (imageUriString != null) {
                try {
                    val imageUri = Uri.parse(imageUriString)
                    resultImageView.setImageURI(imageUri)
                } catch (e: Exception) {
                    Log.e("ResultActivity", "Error loading image: ${e.message}")
                    // Optionally set a placeholder image on error
                    resultImageView.setImageResource(R.drawable.ic_image_error) // Make sure you have this drawable
                }
            }

            // ⭐ Save this successful detection to history
            if (disease != null && imageUriString != null) {
                saveDetectionToHistory(disease, imageUriString)
            }
        }

        backButton.setOnClickListener {
            // Finish this activity and go back to the HomeActivity
            finish()
        }
    }

    /**
     * Saves the detection result to SharedPreferences.
     * This allows the dashboard and HistoryActivity to show updated data.
     */
    private fun saveDetectionToHistory(diseaseName: String, imageUri: String) {
        val historyPrefs = getSharedPreferences("PlantDetectionHistory", Context.MODE_PRIVATE)
        val editor = historyPrefs.edit()

        // Get the current date and time
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDateAndTime = sdf.format(Date())

        // Create a JSON object for the new entry
        val newEntry = JSONObject()
        newEntry.put("disease", diseaseName)
        newEntry.put("date", currentDateAndTime)
        newEntry.put("imageUri", imageUri)

        // Retrieve the existing history list, or create a new one
        val historyJson = historyPrefs.getString("history_list", "[]")
        val historyArray = JSONArray(historyJson)

        // Add the new entry to the list
        historyArray.put(newEntry)

        // Save the updated list back to SharedPreferences
        editor.putString("history_list", historyArray.toString())
        editor.apply()

        Log.d("History", "Saved new detection: $diseaseName")
    }
}
