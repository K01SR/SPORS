package com.sih.apkaris.fragments

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.sih.apkaris.MainActivity
import com.sih.apkaris.R
import com.sih.apkaris.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mainActivity = activity as? MainActivity

        updateThemeIcon()

        binding.apply {
            buttonThemeSwitcher.setOnClickListener { toggleTheme() }
            ivProfileIcon.setOnClickListener { mainActivity?.showProfileFragment() }
            buttonReportLost.setOnClickListener { mainActivity?.showReportLostFragment() }
            buttonFindMyDevice.setOnClickListener { mainActivity?.showFindMyDeviceFragment() }
            buttonHelpFind.setOnClickListener { mainActivity?.showHelpFindFragment() }
            buttonReportFound.setOnClickListener { mainActivity?.showReportFoundFragment() }
            addFamily.setOnClickListener { mainActivity?.showAddFamilyFragment() }
        }
    }

    private fun toggleTheme() {
        val decorView = requireActivity().window.decorView as ViewGroup
        val overlay = View(requireContext()).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            alpha = 0f
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        decorView.addView(overlay)

        overlay.animate().alpha(1f).setDuration(150).withEndAction {
            val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }

            overlay.animate().alpha(0f).setDuration(150).withEndAction {
                decorView.removeView(overlay)
            }.start()
        }.start()
    }

    private fun updateThemeIcon() {
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            binding.buttonThemeSwitcher.setImageResource(R.drawable.ic_sun)
        } else {
            binding.buttonThemeSwitcher.setImageResource(R.drawable.ic_moon)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
