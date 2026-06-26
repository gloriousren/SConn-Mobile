package com.example.sconn

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sconn.data_class.User
import com.example.sconn.databaseLite.DatabaseHelper
import com.example.sconn.databinding.FragmentSettingProfileBinding
import android.net.Uri
import androidx.appcompat.app.AlertDialog

class SettingProfileFragment : Fragment() {

    private var _binding: FragmentSettingProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentSettingProfileBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper.getInstance(requireContext())

        val prefs = requireContext().getSharedPreferences(
            "sconn_prefs",
            Context.MODE_PRIVATE
        )

        val userId = prefs.getInt("user_id", -1)

        val user = dbHelper.getUserById(userId)

        user?.let {

            val photoUri =
                prefs.getString("profile_photo", null)

            if (photoUri != null) {
                binding.ivProfile.setImageURI(
                    Uri.parse(photoUri)
                )
            }

            // Profile summary card
            binding.tvName.text = it.fullname
            binding.tvMajor.text = it.major
            binding.tvEmail.text = it.email

            // Form edit
            binding.etFullName.setText(it.fullname)
            binding.etMajor.setText(it.major)
            binding.etAssociate.setText(it.associate)
        }

        binding.btnSave.setOnClickListener {

            val updatedUser = User(
                id = userId,
                fullname = binding.etFullName.text.toString(),
                major = binding.etMajor.text.toString(),
                associate = binding.etAssociate.text.toString(),
                email = user!!.email,
                password = user.password,
                photoPath = prefs.getString(
                    "profile_photo",
                    null
                )
            )

            dbHelper.updateUser(updatedUser)

            // Update SharedPreferences
            prefs.edit()
                .putString("fullname", updatedUser.fullname)
                .putString("major", updatedUser.major)
                .putString("associate", updatedUser.associate)
                .apply()

            // Update tampilan langsung
            binding.tvName.text = updatedUser.fullname
            binding.tvMajor.text = updatedUser.major

            Toast.makeText(
                requireContext(),
                "Profile updated successfully",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnLogout.setOnClickListener {

            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out") { _, _ ->

                    prefs.edit().clear().apply()

                    findNavController().navigate(
                        R.id.loginFragment
                    )
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}