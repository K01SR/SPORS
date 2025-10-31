package com.sih.apkaris.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface FamilyApiService {

    @POST("/api/device/addFamily")
    suspend fun addFamilyMember(@Body request: AddFamilyRequest): Response<GenericResponse>

    @GET("/api/device/family")
    suspend fun getFamilyMembers(): Response<FamilyListResponse>

    @DELETE("/api/device/family/{id}")
    suspend fun deleteFamilyMember(@Path("id") id: String): Response<GenericResponse>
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