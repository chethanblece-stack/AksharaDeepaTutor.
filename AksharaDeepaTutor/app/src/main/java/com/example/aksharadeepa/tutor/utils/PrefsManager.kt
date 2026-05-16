package com.example.aksharadeepa.tutor.utils

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    var userId: String
        get() = prefs.getString(Constants.KEY_USER_ID, "") ?: ""
        set(value) = prefs.edit().putString(Constants.KEY_USER_ID, value).apply()

    var userName: String
        get() = prefs.getString(Constants.KEY_USER_NAME, "") ?: ""
        set(value) = prefs.edit().putString(Constants.KEY_USER_NAME, value).apply()

    var userEmail: String
        get() = prefs.getString(Constants.KEY_USER_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(Constants.KEY_USER_EMAIL, value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(Constants.KEY_IS_LOGGED_IN, value).apply()

    var selectedLanguage: String
        get() = prefs.getString(Constants.KEY_LANGUAGE, Constants.LANG_ENGLISH) ?: Constants.LANG_ENGLISH
        set(value) = prefs.edit().putString(Constants.KEY_LANGUAGE, value).apply()

    fun clearAll() = prefs.edit().clear().apply()
}