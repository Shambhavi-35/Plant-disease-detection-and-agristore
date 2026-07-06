package com.example.plantdiseasedetection.model

import com.google.gson.annotations.SerializedName

// This data class now perfectly matches the JSON response from your server.
data class PredictionResponse(

    @SerializedName("status")
    val status: String,

    @SerializedName("label")       // Must match the key "label" from the server
    val label: String,

    @SerializedName("confidence") // Must match the key "confidence" from the server
    val confidence: String,      // The server sends this as a String, so we receive it as a String

    @SerializedName("solution")   // Must match the key "solution" from the server
    val solution: String,

    @SerializedName("pesticide")  // Must match the key "pesticide" from the server
    val pesticide: String,

    @SerializedName("message")
    val message: String
)