package com.Baxmimo4.Tollid.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun removeKeys(keys: List<String>) {
        val editor = prefs.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    companion object {
        const val STORE_NAME = "winter_plinko_prefs"
        const val KEY_LEVEL_STARS = "level_stars"
        const val KEY_UNLOCKED_CARDS = "unlocked_cards"
        const val KEY_CARD_PROGRESS = "card_progress"
        const val KEY_SNOWFLAKES = "snowflakes"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_MISSIONS = "missions"
        const val KEY_TUTORIAL_SEEN = "tutorial_seen"
        const val KEY_SNOWFALL = "snowfall"
        const val KEY_AIM_GUIDE = "aim_guide"
        const val KEY_DROP_SIDE = "drop_side"
    }
}
