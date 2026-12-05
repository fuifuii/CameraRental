package com.example.camerarental

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun saveLogin(user: User, rememberMe: Boolean) {
        val e = prefs.edit()
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.fullName)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.phone)
            .putBoolean(KEY_REMEMBER, rememberMe)
        if (rememberMe) {
            e.putString(KEY_SAVED_EMAIL, user.email)   // pre-fills the login form
        } else {
            e.remove(KEY_SAVED_EMAIL)
        }
        e.apply()
    }

    fun isLoggedIn(): Boolean = prefs.getInt(KEY_USER_ID, -1) != -1
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""
    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""
    fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""
    fun isRememberMe(): Boolean = prefs.getBoolean(KEY_REMEMBER, false)
    fun getSavedEmail(): String = prefs.getString(KEY_SAVED_EMAIL, "") ?: ""

    // Used after EDIT PROFILE
    fun updateProfile(name: String, phone: String) {
        prefs.edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_PHONE, phone)
            .apply()
    }

    // Selected display currency (shared by every screen)
    fun getCurrency(): String = prefs.getString(KEY_CURRENCY, "MYR") ?: "MYR"
    fun setCurrency(code: String) {
        prefs.edit().putString(KEY_CURRENCY, code).apply()
    }

    // Called when the app starts: if Remember Me was NOT ticked, force a fresh login
    fun clearIfNotRemembered() {
        if (!isRememberMe()) {
            logout()
        }
    }

    // Clears the login session (the saved email for Remember Me stays)
    fun logout() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_PHONE)
            .remove(KEY_REMEMBER)
            .apply()
    }

    // Pre-fills the Login email after a successful sign-up
    fun setSavedEmailForLogin(email: String) {
        prefs.edit().putString(KEY_SAVED_EMAIL, email).apply()
    }

    companion object {
        private const val PREFS = "camera_rental_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_REMEMBER = "remember_me"
        private const val KEY_SAVED_EMAIL = "saved_email"
        private const val KEY_CURRENCY = "currency"
    }
}