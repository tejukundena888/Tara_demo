package storage

import android.content.Context
import android.content.SharedPreferences

/**
 * SharedPrefsHelper
 * -----------------
 * Handles storing and retrieving lightweight user session data
 * like username, password, account type, and login state.
 */
object SharedPrefsHelper {

    private const val PREF_NAME = "tara_prefs"
    private const val KEY_HAS_ACCOUNT = "has_account"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD = "password"
    private const val KEY_IS_ANONYMOUS = "is_anonymous"

    // Get SharedPreferences instance
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // Save user credentials & account type
    fun saveCredentials(context: Context, username: String, password: String, isAnonymous: Boolean) {
        getPrefs(context).edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_PASSWORD, password)
            .putBoolean(KEY_IS_ANONYMOUS, isAnonymous)
            .putBoolean(KEY_HAS_ACCOUNT, true)
            .apply()
    }

    // Retrieve stored username
    fun getUsername(context: Context): String {
        return getPrefs(context).getString(KEY_USERNAME, "") ?: ""
    }

    // Check if user has an account
    fun hasAccount(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_HAS_ACCOUNT, false)
    }

    // Check if account is anonymous
    fun isUserAnonymous(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_ANONYMOUS, false)
    }

    // Clear stored session
    fun clearCredentials(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

}
