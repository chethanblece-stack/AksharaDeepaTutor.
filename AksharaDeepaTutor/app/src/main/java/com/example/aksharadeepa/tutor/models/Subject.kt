package com.example.aksharadeepa.tutor.models

data class Subject(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconUrl: String = "",
    val colorHex: String = "#4CAF50",
    val totalChapters: Int = 0,
    val grade: String = ""
)