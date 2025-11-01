package com.sih.apkaris.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * This data class matches the "PredictResponse" Pydantic model in your Python code.
 */
data class RiskResponse(
    val lat: Double,
    val lon: Double,
    val risk: Double,
    val model: String,
    val k: Int
)

/**
 * This is the Retrofit interface for your FastAPI risk prediction server.
 */
interface RiskApiService {

    @GET("predict")
    suspend fun getRiskScore(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("model") model: String = "rf", // Use your 'rf' model by default
        @Query("k") k: Int = 10
    ): Response<RiskResponse> // Use suspend for coroutines

    companion object {
        // IMPORTANT: This is your deployed FastAPI server URL
        private const val BASE_URL = "https://ai-model-ue6w.onrender.com/"

        /**
         * Creates an instance of the RiskApiService.
         */
        fun create(): RiskApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return retrofit.create(RiskApiService::class.java)
        }
    }
}