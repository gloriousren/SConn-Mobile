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

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil data dari SharedPreferences
        val prefs = requireContext().getSharedPreferences(
            "sconn_prefs",
            Context.MODE_PRIVATE
        )

        val fullname = prefs.getString("fullname", "User")
        val major = prefs.getString("major", "Information Systems")
        val associate = prefs.getString("associate", "Student")

        // Tampilkan ke profile
        binding.tvName.text = fullname
        binding.tvUniversity.text = associate
        binding.tvMajor.text = major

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
            // kalau sudah ada AlertsFragment
            // findNavController().navigate(R.id.alertsFragment)
        }

        binding.navProfile.setOnClickListener {
            // Sedang berada di halaman profile
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}