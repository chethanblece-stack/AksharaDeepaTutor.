package com.example.aksharadeepa.tutor.database

import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.models.*
import com.example.aksharadeepa.tutor.utils.Constants
import kotlinx.coroutines.tasks.await

object FirestoreHelper {

    private val db = FirebaseManager.firestore

    // ─── SUBJECTS ────────────────────────────────────────────────────────────

    suspend fun getAllSubjects(): List<Subject> = try {
        val result = db.collection(Constants.COLLECTION_SUBJECTS).get().await()
        android.util.Log.d("FirestoreHelper", "Found ${result.size()} subjects in collection ${Constants.COLLECTION_SUBJECTS}")
        result.documents.mapNotNull { doc ->
            try {
                doc.toObject(Subject::class.java)?.copy(id = doc.id)
            } catch (e: Exception) {
                android.util.Log.e("FirestoreHelper", "Error mapping subject: ${doc.id}", e)
                null
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("FirestoreHelper", "Error getting subjects", e)
        emptyList()
    }

    suspend fun getSubjectById(subjectId: String): Subject? = try {
        db.collection(Constants.COLLECTION_SUBJECTS)
            .document(subjectId)
            .get().await()
            .let { it.toObject(Subject::class.java)?.copy(id = it.id) }
    } catch (e: Exception) { null }

    // ─── CHAPTERS ────────────────────────────────────────────────────────────

    suspend fun getChaptersBySubject(subjectId: String): List<Chapter> = try {
        db.collection(Constants.COLLECTION_CHAPTERS)
            .whereEqualTo("subjectId", subjectId)
            .get().await()
            .documents.mapNotNull { it.toObject(Chapter::class.java)?.copy(id = it.id) }
            .sortedBy { it.orderIndex }
    } catch (e: Exception) { emptyList() }

    // ─── QUIZ ────────────────────────────────────────────────────────────────

    suspend fun getQuizBySubject(subjectId: String, limit: Long = 10): List<QuizQuestion> = try {
        val result = db.collection(Constants.COLLECTION_QUIZ)
            .whereEqualTo("subjectId", subjectId)
            .limit(limit)
            .get().await()
        
        android.util.Log.d("FirestoreHelper", "getQuizBySubject: Query for $subjectId returned ${result.size()} docs")
        
        result.documents.mapNotNull { doc ->
            try {
                doc.toObject(QuizQuestion::class.java)?.copy(id = doc.id)
            } catch (e: Exception) {
                android.util.Log.e("FirestoreHelper", "Error mapping quiz doc ${doc.id}", e)
                null
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("FirestoreHelper", "Error getting quiz by subject: $subjectId", e)
        emptyList()
    }

    suspend fun getQuizByChapter(chapterId: String): List<QuizQuestion> = try {
        val result = db.collection(Constants.COLLECTION_QUIZ)
            .whereEqualTo("chapterId", chapterId)
            .get().await()
        
        android.util.Log.d("FirestoreHelper", "getQuizByChapter: Query for $chapterId returned ${result.size()} docs")
        
        result.documents.mapNotNull { doc ->
            try {
                doc.toObject(QuizQuestion::class.java)?.copy(id = doc.id)
            } catch (e: Exception) {
                android.util.Log.e("FirestoreHelper", "Error mapping quiz doc ${doc.id}", e)
                null
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("FirestoreHelper", "Error getting quiz by chapter: $chapterId", e)
        emptyList()
    }

    // ─── PROGRESS ────────────────────────────────────────────────────────────

    suspend fun markChapterCompleted(userId: String, subjectId: String, chapterId: String) = try {
        val progress = Progress(
            userId = userId,
            subjectId = subjectId,
            chapterId = chapterId,
            completedAt = System.currentTimeMillis()
        )
        db.collection(Constants.COLLECTION_PROGRESS)
            .document("${userId}_${chapterId}")
            .set(progress).await()
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

    suspend fun getCompletedChapters(userId: String, subjectId: String? = null): List<String> = try {
        var query = db.collection(Constants.COLLECTION_PROGRESS)
            .whereEqualTo("userId", userId)
        
        if (subjectId != null) {
            query = query.whereEqualTo("subjectId", subjectId)
        }
        
        query.get().await()
            .documents.mapNotNull { it.getString("chapterId") }
    } catch (e: Exception) { emptyList() }

    suspend fun saveQuizScore(score: QuizScore) = try {
        db.collection(Constants.COLLECTION_SCORES)
            .add(score).await()
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

    suspend fun getUserScores(userId: String): List<QuizScore> = try {
        db.collection(Constants.COLLECTION_SCORES)
            .whereEqualTo("userId", userId)
            .get().await()
            .toObjects(QuizScore::class.java)
            .sortedByDescending { it.takenAt }
    } catch (e: Exception) { emptyList() }
}