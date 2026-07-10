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
import android.widget.Toast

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

        // setup layout manager
        rvCreated.layoutManager =
            LinearLayoutManager(requireContext())
        rvJoined.layoutManager =
            LinearLayoutManager(requireContext())

        // setup adapter
        rvCreated.adapter =
            SessionAdapter(
                sessions = dbHelper.getCreatedSessions(userId),
                sessionType = "CREATED",
                onEditClicked = { session ->
                    // tambah navigasi ke halaman form edit
                    Toast.makeText(requireContext(), "Edit ditekan: ${session.title}", Toast.LENGTH_SHORT).show()
                },
                onDeleteClicked = { session ->

                    dbHelper.deleteSession(session.id)

                    refreshData(rvCreated, dbHelper, userId, "CREATED")

                    Toast.makeText(
                        requireContext(),
                        "Sesi berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

        //joined adapter
        // 2. Adapter Joined Sessions (Tombol Details & Leave)
        rvJoined.adapter = SessionAdapter(
            sessions = dbHelper.getJoinedSessions(userId),
            sessionType = "JOINED",
            onDetailsClicked = { session ->
                val bundle = Bundle()
                bundle.putInt("sessionId", session.id)

                findNavController().navigate(
                    R.id.action_myStudySessionFragment_to_studyPlaceDetailFragment,
                    bundle)
                // Nanti tambahkan navigasi ke halaman detail
                Toast.makeText(requireContext(), "Lihat Detail: ${session.title}", Toast.LENGTH_SHORT).show()
            },
            onLeaveClicked = { session ->

                dbHelper.leaveSession(
                    userId,
                    session.id
                )

                refreshData(rvJoined, dbHelper, userId, "JOINED")

                Toast.makeText(
                    requireContext(),
                    "Berhasil keluar dari sesi",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    // Fungsi tambahan untuk memuat ulang list RecyclerView secara instan
    private fun refreshData(recyclerView: RecyclerView, dbHelper: DatabaseHelper, userId: Int, type: String) {
        val newData = if (type == "CREATED") {
            dbHelper.getCreatedSessions(userId)
        } else {
            dbHelper.getJoinedSessions(userId)
        }

        // Panggil fungsi updateData yang ada di SessionAdapter
        (recyclerView.adapter as? SessionAdapter)?.updateData(newData)
    }
}
