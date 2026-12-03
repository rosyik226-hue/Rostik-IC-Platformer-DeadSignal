package com.ic.platformer.data

import android.content.Context
import com.ic.platformer.data.net.ApiConfig

class ScoreStorage(context: Context) {
    private val prefs = context.getSharedPreferences("ic_platformer", Context.MODE_PRIVATE)

    fun unlockedLevels(): Int = prefs.getInt("unlocked", 1)

    fun bestStars(level: Int): Int = prefs.getInt("stars_$level", 0)

    fun bestScore(level: Int): Int = prefs.getInt("score_$level", 0)

    fun saveResult(levelNumber: Int, stars: Int, score: Int) {
        val e = prefs.edit()
        if (stars > bestStars(levelNumber)) e.putInt("stars_$levelNumber", stars)
        if (score > bestScore(levelNumber)) e.putInt("score_$levelNumber", score)
        if (levelNumber + 1 > unlockedLevels()) e.putInt("unlocked", levelNumber + 1)
        e.apply()
    }

    var playerName: String
        get() = prefs.getString("player_name", null)?.takeIf { it.isNotBlank() } ?: ApiConfig.DEFAULT_USER
        set(value) { prefs.edit().putString("player_name", value.trim()).apply() }

    var hero: String
        get() = prefs.getString("hero", "boy") ?: "boy"
        set(value) { prefs.edit().putString("hero", value).apply() }
}
