package com.sih.apkaris.services

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.le.ScanFilter // Import ScanFilter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.gms.location.*
import com.sih.apkaris.R
import com.sih.apkaris.bluetooth.BluetoothScanner
import com.sih.apkaris.bluetooth.ScannedDevice
import com.sih.apkaris.network.* // Import new network classes
import com.sih.apkaris.utils.Logger
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class LocationService : Service() {

    companion object {
        const val ACTION_DEVICES_UPDATE = "com.sih.apkaris.services.ACTION_DEVICES_UPDATE"
        const val EXTRA_DEVICES = "com.sih.apkaris.services.EXTRA_DEVICES"

        const val CHANNEL_ID = "LocationServiceChannel"
        private const val NOTIFICATION_ID = 1001

        // --- NEW: Constants for Risk Alert ---
        const val RISK_CHANNEL_ID = "RiskAlertChannel"
        private const val RISK_NOTIFICATION_ID = 1002
        // --- End NEW ---
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var fused: FusedLocationProviderClient
    private var lastLocation: Location? = null

    private lateinit var scanner: BluetoothScanner
    private val sendIntervalMs = 5000L

    // --- NEW: Properties for Risk Alert ---
    private lateinit var riskApiService: RiskApiService
    private val HIGH_RISK_THRESHOLD = 4.0 // Notify if risk is 4.0 or higher
    private var lastNotificationTimeMs: Long = 0
    // Cooldown: 10 minutes
    private val NOTIFICATION_COOLDOWN_MS = TimeUnit.MINUTES.toMillis(10)
    // --- End NEW ---


    override fun onCreate() {
        super.onCreate()
        fused = LocationServices.getFusedLocationProviderClient(this)
        scanner = BluetoothScanner(this)

        // --- NEW: Initialize Risk API Service ---
        riskApiService = RiskApiService.create()
        // --- End NEW ---

        createChannelAndForeground()

        // --- NEW: Create the new notification channel for alerts ---
        createRiskChannel()
        // --- End NEW ---

        startLocationUpdates()

        // FIX: Create a hardware filter to scan only for our app's Service UUID.
        val scanFilter = ScanFilter.Builder()
            .setServiceUuid(BeaconService.SERVICE_UUID)
            .build()
        scanner.startScanning(listOf(scanFilter)) // Pass the filter to the scanner

        startSendLoop()
    }

    private fun startSendLoop() {
        scope.launch {
            while (isActive) {
                try {
                    // 1. Get a snapshot of devices that are ALREADY filtered by hardware.
                    val filteredDevices = scanner.snapshotNearby()

                    // 2. The old manual filtering logic is no longer needed and has been removed.

                    // 3. Send the filtered list to the UI
                    broadcastDevices(ArrayList(filteredDevices))

                    // 4. Map filtered list into NearbyDevice objects
                    val nearbyPayload = filteredDevices.map { device ->
                        // FIX: Send the customId from the beacon, not its MAC address.
                        NearbyDevice(id = device.customId, rssi = device.rssi)
                    }

                    val loc = lastLocation

                    // --- NEW: Check risk score from FastAPI server ---
                    // We only check if we have a valid location
                    if (loc != null) {
                        checkRiskForLocation(loc.latitude, loc.longitude)
                    }
                    // --- End NEW ---

                    val request = LocationUpdateRequest(
                        deviceId = getDeviceUniqueId(),
                        latitude = loc?.latitude,
                        longitude = loc?.longitude,
                        timestamp = getTimestampISO8DOT1(),
                        nearby = nearbyPayload
                    )

                    // Log if we found devices
                    if (nearbyPayload.isNotEmpty()) {
                        Logger.d("Found ${nearbyPayload.size} nearby SPORS device(s).")
                    }

                    // This is your *existing* API call, it remains unchanged
                    val response = RetrofitClient.instance.updateLocation(request)
                    if (response.isSuccessful) {
                        if (nearbyPayload.isNotEmpty()) {
                            Logger.d("Location and ${nearbyPayload.size} nearby devices updated successfully")
                        }
                    } else {
                        Logger.e("Location update failed: ${response.errorBody()?.string()}")
                    }
                } catch (e: Exception) {
                    Logger.e("Location update exception", e)
                }
                delay(sendIntervalMs)
            }
        }
    }

    // --- NEW: Function to check risk from FastAPI ---
    /**
     * Launches a separate coroutine to check the location risk
     * without blocking the main 5-second send loop.
     */
    private fun checkRiskForLocation(lat: Double, lon: Double) {
        // Launch in the existing IO scope
        scope.launch {
            try {
                // Call your FastAPI /predict endpoint
                val response = riskApiService.getRiskScore(latitude = lat, longitude = lon, model = "rf")

                if (response.isSuccessful) {
                    val riskData = response.body()
                    val currentRisk = riskData?.risk ?: 0.0
                    Logger.d("Risk check successful: $currentRisk")

                    // Check if risk is high AND if cooldown has passed
                    val currentTimeMs = System.currentTimeMillis()
                    if (currentRisk >= HIGH_RISK_THRESHOLD &&
                        (currentTimeMs - lastNotificationTimeMs > NOTIFICATION_COOLDOWN_MS)
                    ) {
                        lastNotificationTimeMs = currentTimeMs // Reset cooldown timer
                        sendRiskNotification(currentRisk)
                    }
                } else {
                    // Log the error (e.g., risk server is down)
                    Logger.e("Risk API Error: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                // Log the exception (e.g., no internet)
                Logger.e("Risk Network Failure: ${e.message}")
            }
        }
    }
    // --- End NEW ---

    // --- NEW: Function to send the high-risk alert notification ---
    private fun sendRiskNotification(risk: Double) {
        // Use the new channel ID
        val builder = NotificationCompat.Builder(this, RISK_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_warning) // You already have this icon
            .setContentTitle(getString(R.string.risk_alert_title))
            .setContentText(getString(R.string.risk_alert_body, "%.1f".format(risk)))
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Make it pop up
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(this)) {
            // Use the new notification ID
            notify(RISK_NOTIFICATION_ID, builder.build())
        }
    }
    // --- End NEW ---

    // --- NEW: Function to create the Risk Alert Channel ---
    private fun createRiskChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                RISK_CHANNEL_ID,
                getString(R.string.risk_channel_name),
                NotificationManager.IMPORTANCE_HIGH // High importance for alerts
            ).apply {
                description = getString(R.string.risk_channel_desc)
            }
            nm.createNotificationChannel(channel)
        }
    }
    // --- End NEW ---

    private fun createChannelAndForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Location Service",
                NotificationManager.IMPORTANCE_LOW
            )
            nm.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SPORS")
            .setContentText("Location service is active for device safety.")
            .setSmallIcon(R.drawable.ic_location) // ensure ic_location exists in res/drawable
            .setOngoing(true)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val req = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            3000L // Location is updated every 3 seconds
        ).build()
        fused.requestLocationUpdates(req, object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                lastLocation = result.lastLocation
            }
        }, null)
    }

    private fun getTimestampISO8DOT1(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    @SuppressLint("HardwareIds")
    private fun getDeviceUniqueId(): String {
        return Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            ?: UUID.randomUUID().toString()
    }

    private fun broadcastDevices(devices: ArrayList<ScannedDevice>) {
        val intent = Intent(ACTION_DEVICES_UPDATE)
        intent.putParcelableArrayListExtra(EXTRA_DEVICES, devices)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    override fun onDestroy() {
        scope.cancel()
        scanner.stopScanning()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}