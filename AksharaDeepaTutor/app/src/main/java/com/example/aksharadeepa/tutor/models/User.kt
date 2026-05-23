package com.example.aksharadeepa.tutor.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val grade: String = "",
    val profileImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)