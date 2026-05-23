package com.example.aksharadeepa.tutor.models

data class Chapter(
    val id: String = "",
    val subjectId: String = "",
    val title: String = "",
    val content: String = "",
    val duration: String = "",
    val orderIndex: Int = 0,
    val videoUrl: String = "",
    val pdfUrl: String = "",
    val isCompleted: Boolean = false
)