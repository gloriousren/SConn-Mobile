package com.example.sconn

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sconn.databaseLite.DatabaseHelper
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class MyStudySessionFragment : Fragment(R.layout.fragment_my_study_session) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvCreated =
            view.findViewById<RecyclerView>(R.id.rvCreatedSessions)

        val rvJoined =
            view.findViewById<RecyclerView>(R.id.rvJoinedSessions)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBack)

        val prefs = requireContext().getSharedPreferences(
            "sconn_prefs",
            Context.MODE_PRIVATE
        )

        val userId = prefs.getInt("user_id", -1)

        val dbHelper =
            DatabaseHelper.getInstance(requireContext())

        rvCreated.layoutManager =
            LinearLayoutManager(requireContext())

        rvCreated.adapter =
            SessionAdapter(
                dbHelper.getCreatedSessions(userId),
                false
            )

        rvJoined.layoutManager =
            LinearLayoutManager(requireContext())

        rvJoined.adapter =
            SessionAdapter(
                dbHelper.getJoinedSessions(userId),
                false
            )

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}