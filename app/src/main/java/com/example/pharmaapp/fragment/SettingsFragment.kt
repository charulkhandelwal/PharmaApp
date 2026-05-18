package com.example.pharmaapp.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.pharmaapp.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//
//        binding.ivBack.setOnClickListener {
//            parentFragmentManager.popBackStack()
//        }


        binding.llNotifications.setOnClickListener {
            Toast.makeText(requireContext(), "Notifications Settings", Toast.LENGTH_SHORT).show()
        }

        binding.llAppearance.setOnClickListener {
            Toast.makeText(requireContext(), "Appearance Settings", Toast.LENGTH_SHORT).show()
        }

        binding.llPrivacy.setOnClickListener {
            Toast.makeText(requireContext(), "Privacy & Security", Toast.LENGTH_SHORT).show()
        }

        binding.btnContactSupport.setOnClickListener {
            Toast.makeText(requireContext(), "Opening Support...", Toast.LENGTH_SHORT).show()
        }


        binding.btnUpdatePassword.setOnClickListener {
            validateAndUpdatePassword()
        }
    }

    private fun validateAndUpdatePassword() {
        val currentPass = binding.etCurrentPassword.text.toString().trim()
        val newPass = binding.etNewPassword.text.toString().trim()
        val confirmPass = binding.etConfirmPassword.text.toString().trim()

        if (currentPass.isEmpty()) {
            binding.etCurrentPassword.error = "Enter current password"
            return
        }
        if (newPass.isEmpty() || newPass.length < 8) {
            binding.etNewPassword.error = "New password must be at least 8 characters"
            return
        }
        if (confirmPass != newPass) {
            binding.etConfirmPassword.error = "Passwords do not match"
            return
        }


        binding.etCurrentPassword.error = null
        binding.etNewPassword.error = null
        binding.etConfirmPassword.error = null



        Toast.makeText(requireContext(), "Password Updated Successfully!", Toast.LENGTH_SHORT).show()

        binding.etCurrentPassword.setText("")
        binding.etNewPassword.setText("")
        binding.etConfirmPassword.setText("")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}