package com.example.aksharadeepa.tutor.models

data class Progress(
    val userId: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val completedAt: Long = 0L,
    val timeSpentMinutes: Int = 0
)

data class SubjectProgress(
    val subjectId: String = "",
    val subjectName: String = "",
    val totalChapters: Int = 0,
    val completedChapters: Int = 0
) {
    val percentage: Int get() =
        if (totalChapters == 0) 0 else (completedChapters * 100) / totalChapters
}

data class QuizScore(
    val userId: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val takenAt: Long = System.currentTimeMillis()
)