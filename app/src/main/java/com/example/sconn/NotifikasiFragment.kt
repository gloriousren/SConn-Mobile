package com.example.sconn

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sconn.databaseLite.DatabaseHelper

class NotifikasiFragment : Fragment(R.layout.fragment_notifikasi) {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var adapter: NotificationAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inisialisasi RecyclerView
        rvNotifications = view.findViewById(R.id.rv_notifications)
        rvNotifications.layoutManager = LinearLayoutManager(requireContext())

        // Ambil notifikasi dari database
        val prefs = requireContext().getSharedPreferences(
            "sconn_prefs",
            Context.MODE_PRIVATE
        )

        val userId = prefs.getInt("user_id", -1)

        val dbHelper = DatabaseHelper.getInstance(requireContext())

        val notifications =
            dbHelper.getNotifications(userId)

        val requests =
            dbHelper.getPendingRequests(userId)

        val dataList =
            (notifications + requests).toMutableList()

        adapter = NotificationAdapter(dataList)
        rvNotifications.adapter = adapter

        // Bottom Navigation
        view.findViewById<LinearLayout>(R.id.nav_home).setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.homeFragment) {
                findNavController().navigate(R.id.homeFragment)
            }
        }

        view.findViewById<LinearLayout>(R.id.nav_partners).setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.partnerListFragment) {
                findNavController().navigate(R.id.partnerListFragment)
            }
        }

        view.findViewById<LinearLayout>(R.id.nav_places).setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.sessionPlaceFragment) {
                findNavController().navigate(R.id.sessionPlaceFragment)
            }
        }

        view.findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            if (findNavController().currentDestination?.id != R.id.profileFragment) {
                findNavController().navigate(R.id.profileFragment)
            }
        }
    }
}