package com.example.plantdiseasedetection.network

import com.example.plantdiseasedetection.model.PredictionResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * This interface defines the API endpoints for Retrofit.
 */
interface ApiService {
    /**
     * Defines a multipart POST request to the "/predict" endpoint.
     * This is the path your Node.js server is listening on.
     * @param image The image file being uploaded.
     * @return A Retrofit Response wrapping the PredictionResponse.
     */
    @Multipart
    @POST("predict")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Response<PredictionResponse>
}
