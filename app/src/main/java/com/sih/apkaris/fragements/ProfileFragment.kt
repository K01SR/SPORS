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
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.sih.apkaris.databinding.FragmentProfileBinding
import java.io.File

class ProfileFragment : Fragment() {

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

        loadDeviceInfo()

        // The feature to edit the device ID has been removed as the icon is not in the layout.
        // setupEditDeviceIdListener() // This line is removed to prevent a crash.

        binding.btnLogout.setOnClickListener {
            handleLogout()
        }
    }

    private fun loadDeviceInfo() {
        val prefs = requireActivity().getSharedPreferences("com.sih.apkaris.prefs", Context.MODE_PRIVATE)
        binding.tvUserName.text = prefs.getString("USER_FIRST_NAME", "User Name")
        binding.tvDeviceModel.text = "Model: ${Build.MODEL}"
        binding.tvDeviceManufacturer.text = "Manufacturer: ${Build.MANUFACTURER}"
        binding.tvAndroidVersion.text = "Android Version: ${Build.VERSION.RELEASE}"
        updateDeviceIdDisplay()
        binding.tvBatteryLevel.text = "Battery: ${getBatteryPercentage()}%"
        binding.tvStorageInfo.text = getStorageInfo()
    }

    private fun updateDeviceIdDisplay() {
        binding.tvIMEI.text = "Device ID: ${getDeviceUniqueId()}"
    }

    private fun getDeviceUniqueId(): String {
        val prefs = requireActivity().getSharedPreferences("com.sih.apkaris.prefs", Context.MODE_PRIVATE)
        return prefs.getString("CUSTOM_DEVICE_ID", null)
            ?: Settings.Secure.getString(requireActivity().contentResolver, Settings.Secure.ANDROID_ID)
            ?: "UNKNOWN_DEVICE"
    }

    private fun getBatteryPercentage(): Int {
        val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent? = requireContext().registerReceiver(null, iFilter)
        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level == -1 || scale == -1) {
            return 0
        }
        val batteryPct = level / scale.toFloat()
        return (batteryPct * 100).toInt()
    }

    private fun getStorageInfo(): String {
        try {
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
        } catch (e: Exception) {
            return "Storage: N/A"
        }
    }

    private fun handleLogout() {
        // Implement your logout logic here
        Toast.makeText(context, "Logout Clicked", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}