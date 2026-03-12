package com.example.eventosya.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val role: String = "user", // "admin", "staff" o "user"
    val name: String = ""
)
