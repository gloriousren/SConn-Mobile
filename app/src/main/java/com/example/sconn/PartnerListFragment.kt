package com.example.sconn

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.sconn.databinding.FragmentPartnerListBinding
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.sconn.databaseLite.DatabaseHelper
import android.net.Uri
import android.content.Context

class PartnerListFragment : Fragment() {
    private lateinit var dbHelper: DatabaseHelper
    private var _binding: FragmentPartnerListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentPartnerListBinding.inflate(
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
            android.content.Context.MODE_PRIVATE
        )

        val currentUserId = prefs.getInt("user_id", -1)

        val users = dbHelper.getAllUsers()
            .filter { it.id != currentUserId }

//        Partner 1
        if (users.size >= 1) {

            binding.tvName1.text = users[0].fullname
            binding.tvMajor1.text = users[0].major
            binding.tvSchool1.text = users[0].associate

            if (!users[0].photoPath.isNullOrEmpty()) {
                binding.ivAvatar1.setImageURI(
                    Uri.parse(users[0].photoPath)
                )
            } else {
                binding.ivAvatar1.setImageResource(
                    R.drawable.ic_profile
                )
            }
        }

        if (users.size >= 2) {

            binding.tvName2.text = users[1].fullname
            binding.tvMajor2.text = users[1].major
            binding.tvSchool2.text = users[1].associate

            if (!users[1].photoPath.isNullOrEmpty()) {
                binding.ivAvatar2.setImageURI(
                    Uri.parse(users[1].photoPath)
                )
            } else {
                binding.ivAvatar2.setImageResource(
                    R.drawable.ic_profile
                )
            }
        }

        if (users.size >= 3) {

            binding.tvName3.text = users[2].fullname
            binding.tvMajor3.text = users[2].major
            binding.tvSchool3.text = users[2].associate

            if (!users[2].photoPath.isNullOrEmpty()) {
                binding.ivAvatar3.setImageURI(
                    Uri.parse(users[2].photoPath)
                )
            } else {
                binding.ivAvatar3.setImageResource(
                    R.drawable.ic_profile
                )
            }
        }

        if (users.size < 1) {
            binding.cardPartner1.visibility = View.GONE
        }

        if (users.size < 2) {
            binding.cardPartner2.visibility = View.GONE
        }

        if (users.size < 3) {
            binding.cardPartner3.visibility = View.GONE
        }

        binding.navHome.setOnClickListener {
            findNavController().navigate(R.id.homeFragment)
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

        binding.btnRequestAlex.setOnClickListener {

            if (users.size >= 1) {

                if (
                    dbHelper.isRequestAlreadySent(
                        currentUserId,
                        users[0].id
                    )
                ) {

                    Toast.makeText(
                        requireContext(),
                        "Request already sent",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    dbHelper.sendFriendRequest(
                        currentUserId,
                        users[0].id
                    )

                    Toast.makeText(
                        requireContext(),
                        "Request sent to ${users[0].fullname}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Elena
        binding.btnRequestElena.setOnClickListener {

            if (users.size >= 2) {

                if (dbHelper.isRequestAlreadySent(currentUserId, users[1].id)) {

                    Toast.makeText(
                        requireContext(),
                        "Request already sent",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    dbHelper.sendFriendRequest(
                        currentUserId,
                        users[1].id
                    )

                    Toast.makeText(
                        requireContext(),
                        "Request sent to ${users[1].fullname}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Jordan
        binding.btnRequestJordan.setOnClickListener {

            if (users.size >= 3) {

                if (dbHelper.isRequestAlreadySent(currentUserId, users[2].id)) {

                    Toast.makeText(
                        requireContext(),
                        "Request already sent",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    dbHelper.sendFriendRequest(
                        currentUserId,
                        users[2].id
                    )

                    Toast.makeText(
                        requireContext(),
                        "Request sent to ${users[2].fullname}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

        override fun onDestroyView() {
            super.onDestroyView()
            _binding = null
        }
    }
