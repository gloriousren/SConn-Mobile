package com.example.sconn

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sconn.databinding.FragmentProfileBinding
import android.widget.Toast
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import com.example.sconn.databaseLite.DatabaseHelper

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var selectedPhotoUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    private val pickImageLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri?.let {

                selectedPhotoUri = it

                _binding?.ivProfile?.setImageURI(it)

                val prefs = requireContext()
                    .getSharedPreferences(
                        "sconn_prefs",
                        Context.MODE_PRIVATE
                    )

                val userId = prefs.getInt("user_id", -1)

                val dbHelper =
                    DatabaseHelper.getInstance(requireContext())

                val user = dbHelper.getUserById(userId)

                if (user != null) {

                    val updatedUser = user.copy(
                        photoPath = it.toString()
                    )

                    dbHelper.updateUser(updatedUser)
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil data dari SharedPreferences
        val prefs = requireContext().getSharedPreferences(
            "sconn_prefs",
            Context.MODE_PRIVATE
        )

        val userId = prefs.getInt("user_id", -1)

        val dbHelper =
            DatabaseHelper.getInstance(requireContext())

        val user = dbHelper.getUserById(userId)

        user?.let {

            binding.tvName.text = it.fullname
            binding.tvUniversity.text = it.associate
            binding.tvMajor.text = it.major

            if (!it.photoPath.isNullOrEmpty()) {
                binding.ivProfile.setImageURI(
                    Uri.parse(it.photoPath)
                )
            }
        }

        binding.btnEditPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Bottom Navigation
        binding.navHome.setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.homeFragment) {
                findNavController().navigate(R.id.homeFragment)
            }
        }

        binding.navPartners.setOnClickListener {
            Toast.makeText(requireContext(), "Partners clicked", Toast.LENGTH_SHORT).show()

            if (findNavController().currentDestination?.id != R.id.partnerListFragment) {
                findNavController().navigate(R.id.partnerListFragment)
            }
        }

        binding.navPlaces.setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.sessionPlaceFragment) {
                findNavController().navigate(R.id.sessionPlaceFragment)
            }
        }

        binding.navAlerts.setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.notifikasiFragment) {
                findNavController().navigate(R.id.notifikasiFragment)
            }
        }

        binding.navProfile.setOnClickListener {
            // Sedang berada di halaman profile
        }

        binding.itemSettings.setOnClickListener {
            findNavController().navigate(R.id.settingProfileFragment)
        }

        binding.cardStudySession.setOnClickListener {
            findNavController().navigate(
                R.id.myStudySessionFragment
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}