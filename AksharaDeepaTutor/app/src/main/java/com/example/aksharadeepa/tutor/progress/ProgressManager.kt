package com.example.aksharadeepa.tutor.progress

import com.example.aksharadeepa.tutor.database.FirestoreHelper

object ProgressManager {

    data class ProgressData(
        val completedChapters: Int,
        val totalChapters: Int,
        val percent: Int
    )

    suspend fun getOverallProgress(userId: String): ProgressData {
        val subjects = FirestoreHelper.getAllSubjects()
        val allCompleted = FirestoreHelper.getCompletedChapters(userId)
        
        var totalChapters = 0
        subjects.forEach { totalChapters += it.totalChapters }
        
        val completedCount = allCompleted.size
        val percent = if (totalChapters > 0) (completedCount * 100) / totalChapters else 0
        
        return ProgressData(completedCount, totalChapters, percent)
    }

    suspend fun getSubjectProgress(userId: String, subjectId: String): Int {
        val subject = FirestoreHelper.getSubjectById(subjectId) ?: return 0
        val completed = FirestoreHelper.getCompletedChapters(userId, subjectId)
        return if (subject.totalChapters > 0) (completed.size * 100) / subject.totalChapters else 0
    }

    suspend fun getAllSubjectsProgress(userId: String): Map<String, Int> {
        val subjects = FirestoreHelper.getAllSubjects()
        val result = mutableMapOf<String, Int>()
        for (subject in subjects) {
            val completed = FirestoreHelper.getCompletedChapters(userId, subject.id)
            val percent = if (subject.totalChapters > 0) (completed.size * 100) / subject.totalChapters else 0
            result[subject.id] = percent
        }
        return result
    }
}
