package com.example.sconn

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.sconn.databinding.FragmentHomeBinding
import com.example.sconn.databaseLite.DatabaseHelper
import android.net.Uri

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper.getInstance(requireContext())

        // Ambil Nama User dari SharedPreferences
        val sharedPref = requireContext().getSharedPreferences(
            "sconn_prefs",
            Context.MODE_PRIVATE
        )

        val currentUserId =
            sharedPref.getInt("user_id", -1)

        val currentUser =
            dbHelper.getUserById(currentUserId)

        currentUser?.let {

            binding.tvHello.text =
                "Hello, ${it.fullname}!"

            if (!it.photoPath.isNullOrEmpty()) {
                binding.ivProfile.setImageURI(
                    Uri.parse(it.photoPath)
                )
            } else {
                binding.ivProfile.setImageResource(
                    R.drawable.ic_profile
                )
            }
        }

        val partners =
            dbHelper.getRecommendedPartners(currentUserId)

        if (partners.size >= 1) {

            binding.cardPartner1.visibility = View.VISIBLE

            binding.tvPartnerName1.text =
                partners[0].fullname

            binding.tvPartnerMajor1.text =
                partners[0].major

            if (!partners[0].photoPath.isNullOrEmpty()) {

                binding.ivPartner1.setImageURI(
                    Uri.parse(partners[0].photoPath)
                )

            } else {

                binding.ivPartner1.setImageResource(
                    R.drawable.ic_profile
                )
            }

        } else {
            binding.cardPartner1.visibility = View.GONE
        }

        if (partners.size >= 2) {

            binding.cardPartner2.visibility = View.VISIBLE

            binding.tvPartnerName2.text =
                partners[1].fullname

            binding.tvPartnerMajor2.text =
                partners[1].major

            if (!partners[1].photoPath.isNullOrEmpty()) {

                binding.ivPartner2.setImageURI(
                    Uri.parse(partners[1].photoPath)
                )

            } else {

                binding.ivPartner2.setImageResource(
                    R.drawable.ic_profile
                )
            }

        } else {
            binding.cardPartner2.visibility = View.INVISIBLE
        }

        // Recommended Places
        val places =
            dbHelper.getRecommendedPlaces()

        if (places.size >= 1) {

            binding.cardPlace1.visibility = View.VISIBLE

            binding.tvPlace1Name.text =
                places[0].placeName

            binding.tvPlace1Desc.text =
                "${places[0].subject} • ${places[0].date}"

            if (!places[0].photoPath.isNullOrEmpty()) {

                binding.ivPlace1.setImageURI(
                    Uri.parse(places[0].photoPath)
                )

            } else {

                binding.ivPlace1.setImageResource(
                    R.drawable.ic_places
                )
            }

        } else {
            binding.cardPlace1.visibility = View.GONE
        }

        if (places.size >= 2) {

            binding.cardPlace2.visibility = View.VISIBLE

            binding.tvPlace2Name.text =
                places[1].placeName

            binding.tvPlace2Desc.text =
                "${places[1].subject} • ${places[1].date}"

            if (!places[1].photoPath.isNullOrEmpty()) {

                binding.ivPlace2.setImageURI(
                    Uri.parse(places[1].photoPath)
                )

            } else {

                binding.ivPlace1.setImageResource(
                    R.drawable.ic_places
                )
            }

        } else {
            binding.cardPlace2.visibility = View.GONE
        }

        // Navigation manual jika diperlukan (opsional, karena setupWithNavController sudah menangani menu)
        binding.cardBrowsePlaces.setOnClickListener {
            findNavController().navigate(R.id.sessionPlaceFragment)
        }

        binding.cardFindPartners.setOnClickListener {
            findNavController().navigate(R.id.partnerListFragment)
        }

        // Bottom Navigation
        binding.navHome.setOnClickListener {
            // Sedang berada di halaman Home
        }

        binding.navPartners.setOnClickListener {
            findNavController().navigate(R.id.partnerListFragment)
        }

        binding.navPlaces.setOnClickListener {
            findNavController().navigate(R.id.sessionPlaceFragment)
        }

        binding.navAlerts.setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.notifikasiFragment) {
                findNavController().navigate(R.id.notifikasiFragment)
            }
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
