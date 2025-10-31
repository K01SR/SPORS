package com.sih.apkaris.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface FamilyApiService {
    @POST("/api/device/addFamily")
    suspend fun addFamilyMember(@Body request: AddFamilyRequest): Response<GenericResponse>
}

object FamilyApiClient {
    private const val BASE_URL = "https://spors1.onrender.com/"

    val instance: FamilyApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FamilyApiService::class.java)
    }
}