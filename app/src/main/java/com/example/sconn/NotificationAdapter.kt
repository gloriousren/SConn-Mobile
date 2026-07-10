package com.example.sconn

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import android.content.Context
import com.example.sconn.databaseLite.DatabaseHelper
import android.net.Uri

class NotificationAdapter(
    private val notifications: MutableList<NotificationModel>
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val ivAvatar: ImageView =
            itemView.findViewById(R.id.iv_avatar)

        val tvTitle: TextView =
            itemView.findViewById(R.id.tv_title)

        val tvTime: TextView =
            itemView.findViewById(R.id.tv_time)

        val layoutActions: LinearLayout =
            itemView.findViewById(R.id.layout_actions)

        val btnAccept: Button =
            itemView.findViewById(R.id.btn_accept)

        val btnDecline: Button =
            itemView.findViewById(R.id.btn_decline)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_notification,
                parent,
                false
            )

        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: NotificationViewHolder,
        position: Int
    ) {

        val notification = notifications[position]

        if (!notification.photoPath.isNullOrEmpty()) {

            holder.ivAvatar.setImageURI(
                Uri.parse(notification.photoPath)
            )

        } else {

            holder.ivAvatar.setImageResource(
                notification.imageRes
            )
        }

        holder.tvTitle.text = notification.message
        holder.tvTime.text = notification.time

        // Jika notifikasi berupa request partner
        if (notification.isRequest) {

            holder.layoutActions.visibility = View.VISIBLE

            holder.btnAccept.setOnClickListener {

                val context = holder.itemView.context

                val prefs = context.getSharedPreferences(
                    "sconn_prefs",
                    Context.MODE_PRIVATE
                )

                val currentUserId =
                    prefs.getInt("user_id", -1)

                val currentUserName =
                    prefs.getString("fullname", "Someone")

                val dbHelper =
                    DatabaseHelper.getInstance(context)

                dbHelper.acceptRequest(
                    notification.senderId,
                    currentUserId
                )

                dbHelper.addNotification(
                    notification.senderId,
                    "$currentUserName accepted your request",
                    "Just now"
                )

                Toast.makeText(
                    context,
                    "Request accepted",
                    Toast.LENGTH_SHORT
                ).show()

                val currentPosition = holder.adapterPosition

                if (currentPosition != RecyclerView.NO_POSITION) {
                    notifications.removeAt(currentPosition)
                    notifyItemRemoved(currentPosition)
                }
            }

            holder.btnDecline.setOnClickListener {

                val context = holder.itemView.context

                val prefs = context.getSharedPreferences(
                    "sconn_prefs",
                    Context.MODE_PRIVATE
                )

                val currentUserId =
                    prefs.getInt("user_id", -1)

                val currentUserName =
                    prefs.getString("fullname", "Someone")

                val dbHelper =
                    DatabaseHelper.getInstance(context)

                dbHelper.declineRequest(
                    notification.senderId,
                    currentUserId
                )

                dbHelper.addNotification(
                    notification.senderId,
                    "$currentUserName declined your request",
                    "Just now"
                )

                Toast.makeText(
                    context,
                    "Request declined",
                    Toast.LENGTH_SHORT
                ).show()

                val currentPosition = holder.adapterPosition

                if (currentPosition != RecyclerView.NO_POSITION) {
                    notifications.removeAt(currentPosition)
                    notifyItemRemoved(currentPosition)
                }
            }

        } else {
            holder.layoutActions.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return notifications.size
    }
}