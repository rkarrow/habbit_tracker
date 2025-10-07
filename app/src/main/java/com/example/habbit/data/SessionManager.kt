package com.example.habbit.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("habbit_prefs", Context.MODE_PRIVATE)

    var accountCreated: Boolean
        get() = prefs.getBoolean(KEY_ACCOUNT_CREATED, false)
        set(value) { prefs.edit().putBoolean(KEY_ACCOUNT_CREATED, value).apply() }

    var selectedGender: String?
        get() = prefs.getString(KEY_SELECTED_GENDER, null)
        set(value) { prefs.edit().putString(KEY_SELECTED_GENDER, value).apply() }

    var selectedFirstHabit: String?
        get() = prefs.getString(KEY_SELECTED_HABIT, null)
        set(value) { prefs.edit().putString(KEY_SELECTED_HABIT, value).apply() }

    var firstName: String?
        get() = prefs.getString(KEY_FIRST_NAME, null)
        set(value) { prefs.edit().putString(KEY_FIRST_NAME, value).apply() }

    var lastName: String?
        get() = prefs.getString(KEY_LAST_NAME, null)
        set(value) { prefs.edit().putString(KEY_LAST_NAME, value).apply() }

    var email: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) { prefs.edit().putString(KEY_EMAIL, value).apply() }

    var password: String?
        get() = prefs.getString(KEY_PASSWORD, null)
        set(value) { prefs.edit().putString(KEY_PASSWORD, value).apply() }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) { prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply() }

    val fullName: String?
        get() = listOfNotNull(firstName, lastName)
            .joinToString(" ")
            .ifBlank { null }

    fun login(email: String, password: String): Boolean {
        val storedEmail = this.email
        val storedPassword = this.password
        
        return if (storedEmail == email && storedPassword == password) {
            isLoggedIn = true
            accountCreated = true  // Set accountCreated to true when login is successful
            true
        } else {
            false
        }
    }

    fun logout() {
        isLoggedIn = false
    }

    fun clearUserData() {
        prefs.edit().clear().apply()
    }

    fun clearSession() {
        isLoggedIn = false
        accountCreated = false
        // Keep user data but clear login status
        // If you want to clear all data, use clearUserData() instead
    }

    companion object {
        private const val KEY_ACCOUNT_CREATED = "account_created"
        private const val KEY_SELECTED_GENDER = "selected_gender"
        private const val KEY_SELECTED_HABIT = "selected_habit"
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
}


