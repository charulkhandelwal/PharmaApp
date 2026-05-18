package com.example.pharmaapp.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("pharma_app", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_TEMP_TOKEN = "tempToken" // ✅ Added Temp Token
        private const val KEY_REFRESH_TOKEN = "refresh_token" // ✅ Added Refresh Token
        private const val KEY_PROFILE_PIC = "profile_pic"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_IS_DOCS_UPLOADED = "is_docs_uploaded" // ✅ Added Docs flag
    }

    // ---------------------------------------------------------
    // MAIN TOKEN MANAGEMENT (For Logged-in Users)
    // ---------------------------------------------------------
    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveRefreshToken(token: String) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply()
    }

    // ---------------------------------------------------------
    // TEMP TOKEN MANAGEMENT (For Registration/Set Password step)
    // ---------------------------------------------------------
    fun saveTempToken(token: String) {
        prefs.edit().putString(KEY_TEMP_TOKEN, token).apply()
    }

    fun getTempToken(): String? {
        return prefs.getString(KEY_TEMP_TOKEN, null)
    }

    fun clearTempToken() {
        prefs.edit().remove(KEY_TEMP_TOKEN).apply()
    }

    // ---------------------------------------------------------
    // APP STATE MANAGEMENT (Professional Flow Flags)
    // ---------------------------------------------------------
    fun setDocsUploaded(status: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DOCS_UPLOADED, status).apply()
    }

    fun isDocsUploaded(): Boolean {
        return prefs.getBoolean(KEY_IS_DOCS_UPLOADED, false)
    }

    // ---------------------------------------------------------
    // USER PROFILE MANAGEMENT
    // ---------------------------------------------------------
    // ✅ Nullable safety profile pic ke liye
    fun saveUserProfile(name: String, profilePicUrl: String?) {
        prefs.edit().apply {
            putString(KEY_USER_NAME, name)
            // Agar profilePicUrl null aata hai, toh usko khali string "" se save kardo taaki app crash na ho
            putString(KEY_PROFILE_PIC, profilePicUrl ?: "")
            apply()
        }
    }

    fun getProfilePic(): String? {
        return prefs.getString(KEY_PROFILE_PIC, null)
    }

    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, "Pharmacy Panel")
    }

    // ---------------------------------------------------------
    // LOGOUT / CLEAR DATA
    // ---------------------------------------------------------
    fun clearSession() {
        prefs.edit().clear().apply() // Ye saare tokens aur flags ko clear kar dega
    }
}