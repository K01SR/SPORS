package com.sih.apkaris.fragements

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.sih.apkaris.databinding.FragmentAddFamilyBinding // Assuming you have this binding file
import com.sih.apkaris.network.AddFamilyRequest
import com.sih.apkaris.network.FamilyApiClient
//import com.sih.apkaris.network.FamilyApiClient
//import com.sih.apkaris.network.AddFamilyRequest // <-- FIX: Import the data class
//import com.sih.apkaris.network.FamilyApiClient // <-- FIX: Import the new API client
import kotlinx.coroutines.launch

class AddFamilyFragment : Fragment() {

    private var _binding: FragmentAddFamilyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddFamilyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonAddMember.setOnClickListener {
            val name = binding.editTextName.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty()) {
                addFamilyMemberToServer(name, email)
            } else {
                Toast.makeText(requireContext(), "Please fill out all fields.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addFamilyMemberToServer(name: String, email: String) {
        // FIX: Now lifecycleScope will be resolved because of the added dependency
        lifecycleScope.launch {
            try {
                // FIX: AddFamilyRequest is now imported correctly
                val request = AddFamilyRequest(name = name, email = email)

                // FIX: Calling the correct instance and function
                val response = FamilyApiClient.instance.addFamilyMember(request)

                if (response.isSuccessful) {
                    // FIX: Correctly access the message from the response body
                    val successMessage = response.body()?.message ?: "Member added successfully"
                    Toast.makeText(requireContext(), "Success: $successMessage", Toast.LENGTH_LONG).show()
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "An error occurred"
                    Toast.makeText(requireContext(), "Error: $errorMessage", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}