package com.example.sconn

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.sconn.data_class.Session
import com.example.sconn.databinding.ItemSessionBinding
import android.content.Context
import android.widget.Toast
import com.example.sconn.databaseLite.DatabaseHelper

class SessionAdapter(
    private var sessions: List<Session>,
    private val showJoinButton: Boolean = true
) :
    RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    class SessionViewHolder(val binding: ItemSessionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemSessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = sessions[position]

        if (showJoinButton) {
            holder.binding.btnJoin.visibility = View.VISIBLE
        } else {
            holder.binding.btnJoin.visibility = View.GONE
        }

        holder.binding.apply {
            tvItemTitle.text = session.title
            tvItemSubject.text = session.subject
            tvItemDate.text = session.date
            tvItemTime.text = session.time
            tvItemLocation.text = session.placeName

            btnJoin.setOnClickListener {

                val prefs = holder.itemView.context
                    .getSharedPreferences(
                        "sconn_prefs",
                        android.content.Context.MODE_PRIVATE
                    )

                val userId = prefs.getInt("user_id", -1)

                val dbHelper = DatabaseHelper.getInstance(
                    holder.itemView.context
                )

                if (dbHelper.isAlreadyJoined(userId, session.id)) {

                    android.widget.Toast.makeText(
                        holder.itemView.context,
                        "You already joined this session",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        holder.itemView.context,
                        "User ID = $userId",
                        Toast.LENGTH_LONG
                    ).show()

                    dbHelper.joinSession(
                        userId,
                        session.id
                    )

                    val result = dbHelper.addNotification(
                        userId,
                        "You joined ${session.title}",
                        "Just now"
                    )

                    Toast.makeText(
                        holder.itemView.context,
                        "Notif result = $result",
                        Toast.LENGTH_LONG
                    ).show()

                    android.widget.Toast.makeText(
                        holder.itemView.context,
                        "Successfully joined ${session.title}",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun getItemCount(): Int = sessions.size

    fun updateData(newSessions: List<Session>) {
        sessions = newSessions
        notifyDataSetChanged()
    }

}