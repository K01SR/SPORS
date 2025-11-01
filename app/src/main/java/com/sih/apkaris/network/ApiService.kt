package com.sih.apkaris.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// --- Data Models ---

data class TrackPoint(
    val latitude: String,
    val longitude: String,
    val timestamp: String
)

data class DeviceHistoryResponse(
    val success: Boolean,
    val data: List<TrackPoint>?,
    val message: String?
)

data class RegisterRequest(
    val username: String,
    val contact: String?,
    val address: String?,
    val password: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class LocationUpdateRequest(
    val deviceId: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: String,
    val nearby: List<NearbyDevice>? = null
)

data class LoginResponse(
    val success: Boolean,
    val token: String?,
    val user: User?,
    val message: String?
)

data class AddFamilyRequest(
    val name: String,
    val email: String
)

data class User(val devices: List<Device>)

data class Device(
    val deviceid: String,
    val devicename: String,
    val lat: Double?,
    val lon: Double?
)

data class GenericResponse(
    val success: Boolean,
    val message: String
)

data class NearbyDevice(
    val id: String,
    val rssi: Int
)

// Family member with MongoDB ID
data class FamilyMember(
    val _id: String,
    val name: String,
    val email: String
)

// Response model for the list of family members
data class FamilyListResponse(
    val success: Boolean,
    val family: List<FamilyMember>?,
    val message: String?,
    val count: Int? = null
)

// --- API Interface ---
interface ApiService {
    @POST("api/auth/register")
    suspend fun registerUser(@Body request: RegisterRequest): Response<GenericResponse>

    @POST("api/auth/login")
    suspend fun loginUser(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/location/setlocation")
    suspend fun updateLocation(@Body request: LocationUpdateRequest): Response<GenericResponse>

    @POST("api/location/reportlost/{deviceId}")
    suspend fun reportLostDevice(@Path("deviceId") deviceId: String): Response<GenericResponse>

    @GET("api/location/getlocation/{deviceId}")
    suspend fun getDeviceLocationHistory(@Path("deviceId") deviceId: String): Response<DeviceHistoryResponse>
}

// --- Retrofit Singleton Client ---
object RetrofitClient {
    private const val BASE_URL = "https://spors1.onrender.com/"
    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}