package com.example.aksharadeepa.tutor.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.example.aksharadeepa.tutor.models.User
import com.example.aksharadeepa.tutor.utils.Constants
import kotlinx.coroutines.tasks.await

object FirebaseManager {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = currentUser != null

    // ─── AUTH ────────────────────────────────────────────────────────────────

    suspend fun registerUser(email: String, password: String) =
        auth.createUserWithEmailAndPassword(email, password).await()

    suspend fun loginUser(email: String, password: String) =
        auth.signInWithEmailAndPassword(email, password).await()

    fun logout() = auth.signOut()

    // ─── USER PROFILE ────────────────────────────────────────────────────────

    suspend fun saveUserProfile(user: User) = try {
        firestore.collection(Constants.COLLECTION_USERS)
            .document(user.uid)
            .set(user)
            .await()
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

    suspend fun getUserProfile(uid: String): User? {
        return try {
            firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()
                .toObject(User::class.java)
        } catch (e: Exception) { null }
    }

    suspend fun updateUserProfile(uid: String, updates: Map<String, Any>) = try {
        firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .update(updates)
            .await()
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}