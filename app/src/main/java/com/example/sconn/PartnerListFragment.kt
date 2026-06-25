package com.example.sconn

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.sconn.databinding.FragmentPartnerListBinding
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController

class PartnerListFragment : Fragment() {

    private var _binding: FragmentPartnerListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        Toast.makeText(
            requireContext(),
            "Partner Fragment Dibuka",
            Toast.LENGTH_SHORT
        ).show()

        _binding = FragmentPartnerListBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.navHome.setOnClickListener {
            findNavController().navigate(R.id.homeFragment)
        }

        binding.navPlaces.setOnClickListener {
            findNavController().navigate(R.id.sessionPlaceFragment)
        }

        binding.navProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}