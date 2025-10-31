package com.sih.apkaris.fragements

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.sih.apkaris.databinding.FragmentAddFamilyBinding
import com.sih.apkaris.network.AddFamilyRequest
import com.sih.apkaris.network.FamilyApiClient
import com.sih.apkaris.network.FamilyMember
import kotlinx.coroutines.launch

class AddFamilyFragment : Fragment() {

    private var _binding: FragmentAddFamilyBinding? = null
    private val binding get() = _binding!!

    // Store the full list of family members
    private var familyMembersList: List<FamilyMember> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddFamilyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadExistingFamilyMembers()
        setupListeners()
    }

    private fun setupListeners() {
        // Add member button
        binding.buttonAddMember.setOnClickListener {
            val name = binding.editTextName.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty()) {
                addFamilyMemberToServer(name, email)
            } else {
                Toast.makeText(requireContext(), "Please fill out all fields.", Toast.LENGTH_SHORT).show()
            }
        }

        // Handle item selection from dropdown - Show delete option
        binding.autoCompleteFamilyList.setOnItemClickListener { _, _, position, _ ->
            val selectedMember = familyMembersList[position]
            showDeleteConfirmationDialog(selectedMember)

            // Clear the selection after clicking
            binding.autoCompleteFamilyList.text.clear()
        }
    }

    private fun addFamilyMemberToServer(name: String, email: String) {
        lifecycleScope.launch {
            try {
                Log.d("AddFamilyFragment", "Adding family member: $name, $email")
                val request = AddFamilyRequest(name = name, email = email)
                val response = FamilyApiClient.instance.addFamilyMember(request)

                if (response.isSuccessful) {
                    val successMessage = response.body()?.message ?: "Member added successfully"
                    Toast.makeText(requireContext(), successMessage, Toast.LENGTH_LONG).show()

                    // Refresh the list
                    loadExistingFamilyMembers()

                    // Clear input fields
                    binding.editTextName.text?.clear()
                    binding.editTextEmail.text?.clear()
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "An error occurred"
                    Log.e("AddFamilyFragment", "Error adding member: $errorMessage")
                    Toast.makeText(requireContext(), "Error: $errorMessage", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("AddFamilyFragment", "Network error: ${e.message}", e)
                Toast.makeText(requireContext(), "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun deleteFamilyMember(member: FamilyMember) {
        lifecycleScope.launch {
            try {
                Log.d("AddFamilyFragment", "Deleting family member: ${member._id}")
                val response = FamilyApiClient.instance.deleteFamilyMember(member._id)

                if (response.isSuccessful) {
                    val successMessage = response.body()?.message ?: "Member deleted successfully"
                    Toast.makeText(requireContext(), successMessage, Toast.LENGTH_LONG).show()

                    // Refresh the list
                    loadExistingFamilyMembers()
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "An error occurred"
                    Log.e("AddFamilyFragment", "Error deleting member: $errorMessage")
                    Toast.makeText(requireContext(), "Error: $errorMessage", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("AddFamilyFragment", "Network error: ${e.message}", e)
                Toast.makeText(requireContext(), "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showDeleteConfirmationDialog(member: FamilyMember) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Family Member")
            .setMessage("Are you sure you want to delete ${member.name} (${member.email})?")
            .setPositiveButton("Delete") { _, _ ->
                deleteFamilyMember(member)
            }
            .setNegativeButton("Cancel", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun loadExistingFamilyMembers() {
        lifecycleScope.launch {
            try {
                Log.d("AddFamilyFragment", "Loading family members...")
                val response = FamilyApiClient.instance.getFamilyMembers()

                Log.d("AddFamilyFragment", "Response code: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val familyMembers = response.body()!!.family
                    Log.d("AddFamilyFragment", "Family members count: ${familyMembers?.size}")

                    if (familyMembers != null && familyMembers.isNotEmpty()) {
                        familyMembersList = familyMembers

                        // Create display names with email
                        val memberDisplayNames = familyMembers.map { "${it.name} (${it.email})" }

                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            memberDisplayNames
                        )
                        binding.autoCompleteFamilyList.setAdapter(adapter)

                        // Show count
                        binding.textViewMemberCount.text = "Total Members: ${familyMembers.size}"
                        binding.textViewMemberCount.visibility = View.VISIBLE
                    } else {
                        familyMembersList = emptyList()
                        binding.autoCompleteFamilyList.setAdapter(null)
                        binding.textViewMemberCount.visibility = View.GONE
                        Toast.makeText(requireContext(), "No family members found.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Could not load family list"
                    Log.e("AddFamilyFragment", "Error loading: $errorMessage")
                    Toast.makeText(requireContext(), "Error: $errorMessage", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("AddFamilyFragment", "Network error: ${e.message}", e)
                Toast.makeText(requireContext(), "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}