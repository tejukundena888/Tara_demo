package storage

import android.content.Context
import android.content.SharedPreferences

// 🔐 SharedPrefsHelper is a singleton object used to manage local app preferences (key-value storage)
object SharedPrefsHelper {

    // 🗂️ Name of the SharedPreferences file
    private const val PREF_NAME = "tara_prefs"

    // 🔑 Key used to store whether the user has created an account
    private const val KEY_HAS_ACCOUNT = "has_account"

    /**
     * ✅ Save whether the user has an account or not
     * @param context - the context from activity or application
     * @param hasAccount - true if user has created an account, false otherwise
     */
    fun setHasAccount(context: Context, hasAccount: Boolean) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_HAS_ACCOUNT, hasAccount).apply() // save value asynchronously
    }

    /**
     * 🔍 Check whether an account exists in SharedPreferences
     * @param context - the context from activity or application
     * @return true if user has an account, false otherwise
     */
    fun hasAccount(context: Context): Boolean {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_HAS_ACCOUNT, false) // return saved value or false by default
    }
}
