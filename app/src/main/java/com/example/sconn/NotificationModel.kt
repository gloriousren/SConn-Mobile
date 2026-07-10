package com.example.sconn

data class NotificationModel(
    val message: String,
    val time: String,
    val isRequest: Boolean,
    val imageRes: Int,
    val senderId: Int = -1,
    val photoPath: String? = null
)