package com.example.aksharadeepa.tutor.utils

object Constants {

    // Firestore Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_SUBJECTS = "subjects"
    const val COLLECTION_CHAPTERS = "chapters"
    const val COLLECTION_QUIZ = "quiz_questions"
    const val COLLECTION_PROGRESS = "progress"
    const val COLLECTION_SCORES = "scores"

    // SharedPreferences
    const val PREFS_NAME = "aksharadeepa_prefs"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_IS_LOGGED_IN = "is_logged_in"
    const val KEY_LANGUAGE = "selected_language"

    // Intent Keys
    const val KEY_SUBJECT_ID = "subject_id"
    const val KEY_SUBJECT_NAME = "subject_name"
    const val KEY_CHAPTER_ID = "chapter_id"
    const val KEY_CHAPTER_TITLE = "chapter_title"
    const val KEY_QUIZ_SCORE = "quiz_score"
    const val KEY_TOTAL_QUESTIONS = "total_questions"

    // Gemini API
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"
    const val GEMINI_MODEL = "gemini-2.5-flash"

    // Languages
    const val LANG_ENGLISH = "en"
    const val LANG_TAMIL = "ta"
    const val LANG_HINDI = "hi"
    const val LANG_KANNADA = "kn"

    // Quiz
    const val QUIZ_TIME_SECONDS = 30L
}