package com.example.aksharadeepa.tutor.models

import com.google.firebase.firestore.PropertyName

data class QuizQuestion(
    val id: String = "",
    
    @get:PropertyName("subjectId") @set:PropertyName("subjectId")
    var subjectId: String = "",
    
    @get:PropertyName("chapterId") @set:PropertyName("chapterId")
    var chapterId: String = "",
    
    val question: String = "",
    val options: List<String> = emptyList(),
    
    @get:PropertyName("correctAnswer") @set:PropertyName("correctAnswer")
    var correctAnswer: Int = 0,

    val explanation: String = "",
    val difficulty: String = "medium"
)