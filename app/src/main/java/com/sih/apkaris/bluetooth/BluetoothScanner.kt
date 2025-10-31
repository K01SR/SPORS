package com.sih.apkaris.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.le.*
import android.content.Context
import android.os.Parcelable
import com.sih.apkaris.services.BeaconService // Import to access MANUFACTURER_ID
import com.sih.apkaris.utils.Logger
import kotlinx.parcelize.Parcelize
import java.nio.charset.Charset
import java.util.concurrent.ConcurrentHashMap

// FIX: Renamed 'name' to 'customId' for clarity. This now holds the ID from the beacon.
@Parcelize
data class ScannedDevice(val address: String, val customId: String, val rssi: Int) : Parcelable

class BluetoothScanner(private val ctx: Context) {

    private var scanner: BluetoothLeScanner? = null
    private var callback: ScanCallback? = null

    private val devices = ConcurrentHashMap<String, ScannedDevice>()

    @SuppressLint("MissingPermission")
    // FIX: Modified to accept hardware filters for efficient scanning.
    fun startScanning(filters: List<ScanFilter>) {
        try {
            val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter()
            if (adapter == null || !adapter.isEnabled) {
                Logger.e("BluetoothAdapter null or disabled")
                return
            }
            scanner = adapter.bluetoothLeScanner
            if (scanner == null) {
                Logger.e("BluetoothLeScanner null")
                return
            }

            callback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    val device = result.device ?: return
                    val address = device.address ?: return

                    // FIX: Extract the custom device ID from the manufacturer data field.
                    val manufacturerData = result.scanRecord?.getManufacturerSpecificData(BeaconService.MANUFACTURER_ID)
                    if (manufacturerData != null) {
                        try {
                            val customId = String(manufacturerData, Charset.forName("UTF-8"))
                            devices[address] = ScannedDevice(address, customId, result.rssi)
                        } catch (e: Exception) {
                            Logger.e("Error decoding manufacturer data", e)
                        }
                    }
                }

                override fun onScanFailed(errorCode: Int) {
                    Logger.e("Scan failed code=$errorCode")
                }
            }

            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()

            // FIX: Use the provided filters to scan only for our app's beacons.
            scanner?.startScan(filters, settings, callback)
            Logger.d("BLE scan started with hardware filter.")
        } catch (t: Throwable) {
            Logger.e("startScanning error", t)
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScanning() {
        try {
            scanner?.stopScan(callback)
            callback = null
            scanner = null
            devices.clear()
            Logger.d("BLE scan stopped")
        } catch (t: Throwable) {
            Logger.e("stopScanning error", t)
        }
    }

    fun snapshotNearby(): List<ScannedDevice> {
        return devices.values.toList()
    }
}