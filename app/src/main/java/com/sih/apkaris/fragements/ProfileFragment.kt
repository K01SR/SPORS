package com.sih.apkaris.fragements

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.sih.apkaris.databinding.FragmentProfileBinding
import com.sih.apkaris.services.BeaconService
import java.io.File

class ProfileFragment : Fragment() {

    // Use view binding to safely access views
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Populate all device information
        loadDeviceInfo()

        // Set up click listener for editing the device ID
        setupEditDeviceIdListener()

        // Set up click listener for the logout button
        binding.btnLogout.setOnClickListener {
            handleLogout()
        }
    }

    private fun loadDeviceInfo() {
        // --- NEW: Fetch and display User Name ---
        // This assumes you save the user's name to SharedPreferences after login
        val prefs = requireActivity().getSharedPreferences("com.sih.apkaris.prefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("USER_FIRST_NAME", "User Name") // Default to "User Name"
        binding.tvUserName.text = userName

        // Device Model and Manufacturer
        binding.tvDeviceModel.text = "Model: ${Build.MODEL}"
        binding.tvDeviceManufacturer.text = "Manufacturer: ${Build.MANUFACTURER}"

        // Android Version
        binding.tvAndroidVersion.text = "Android Version: ${Build.VERSION.RELEASE}"

        // Load and display the current Device ID (Custom or Default)
        updateDeviceIdDisplay()

        // --- NEW: Fetch and display Battery Level ---
        binding.tvBatteryLevel.text = "Battery: ${getBatteryPercentage()}%"

        // --- NEW: Fetch and display Storage Info ---
        binding.tvStorageInfo.text = getStorageInfo()
    }

    private fun updateDeviceIdDisplay() {
        val currentDeviceId = getDeviceUniqueId()
        binding.tvIMEI.text = "Device ID: $currentDeviceId"
    }

    private fun getDeviceUniqueId(): String {
        val prefs = requireActivity().getSharedPreferences("com.sih.apkaris.prefs", Context.MODE_PRIVATE)
        return prefs.getString("CUSTOM_DEVICE_ID", null) // Try to get custom ID
            ?: Settings.Secure.getString(requireActivity().contentResolver, Settings.Secure.ANDROID_ID) // Fallback to Android ID
            ?: "UNKNOWN_DEVICE" // Final fallback
    }

    // --- NEW: Function to get Battery Percentage ---
    private fun getBatteryPercentage(): Int {
        val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent? = requireContext().registerReceiver(null, iFilter)

        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1

        val batteryPct = level / scale.toFloat()
        return (batteryPct * 100).toInt()
    }

    // --- NEW: Function to get Storage Information ---
    private fun getStorageInfo(): String {
        val path: File = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong

        val totalSize = totalBlocks * blockSize
        val freeSize = availableBlocks * blockSize

        val totalGB = totalSize / (1024 * 1024 * 1024).toDouble()
        val freeGB = freeSize / (1024 * 1024 * 1024).toDouble()

        return "Storage: ${String.format("%.1f", freeGB)} GB free / ${String.format("%.1f", totalGB)} GB"
    }


    private fun setupEditDeviceIdListener() {
        binding.ivEditDeviceId.setOnClickListener {
            showEditDeviceIdDialog()
        }
    }

    private fun showEditDeviceIdDialog() {
        val currentDeviceId = getDeviceUniqueId()

        // Create an EditText for the dialog
        val editText = EditText(requireContext()).apply {
            setText(currentDeviceId)
            setHint("Enter a unique device ID")
        }

        // Show an AlertDialog to get user input
        AlertDialog.Builder(requireContext())
            .setTitle("Set Custom Device ID")
            .setMessage("This ID will be used to broadcast your device's presence.")
            .setView(editText)
            .setPositiveButton("Save") { dialog, _ ->
                val newDeviceId = editText.text.toString().trim()
                if (newDeviceId.isNotEmpty() && newDeviceId != currentDeviceId) {
                    saveCustomDeviceId(newDeviceId)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveCustomDeviceId(newDeviceId: String) {
        // Save the new ID to SharedPreferences
        val prefs = requireActivity().getSharedPreferences("com.sih.apkaris.prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("CUSTOM_DEVICE_ID", newDeviceId).apply()

        // Update the display immediately
        updateDeviceIdDisplay()

        // IMPORTANT: Restart the BeaconService for the change to take effect
        Toast.makeText(requireContext(), "Device ID updated. Restarting beacon...", Toast.LENGTH_SHORT).show()
        restartBeaconService()
    }

    private fun restartBeaconService() {
        val serviceIntent = Intent(requireContext(), BeaconService::class.java)
        // Stop the service if it's running
        requireActivity().stopService(serviceIntent)
        // Start the service again with the new ID
        requireActivity().startService(serviceIntent)
    }

    private fun handleLogout() {
        // Implement your logout logic here
        // For example, clearing user session, navigating to login screen, etc.
        Toast.makeText(context, "Logout Clicked", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Clean up the binding instance to prevent memory leaks
        _binding = null
    }
}