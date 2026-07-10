package com.example.sconn

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class StudyPlaceDetail : Fragment(R.layout.fragment_study_place_detail) {
    private lateinit var binding: FragmentStudyPlaceDetailBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentStudyPlaceDetailBinding.bind(view)
        val sessionId = arguments?.getInt("sessionId") ?: -1
        val dbHelper = DatabaseHelper.getInstance(requireContext())
        val session = dbHelper.getSessionById(sessionId)
    }
}
