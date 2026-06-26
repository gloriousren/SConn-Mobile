package com.example.sconn.data_class

data class User(
    val id: Int = 0,
    val fullname: String,
    val major: String,
    val associate: String,
    val email: String,
    val password: String,
    val photoPath: String? = null
)
