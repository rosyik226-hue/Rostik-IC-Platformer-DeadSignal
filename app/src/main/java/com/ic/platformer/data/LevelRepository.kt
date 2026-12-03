package com.ic.platformer.data

import android.content.Context
import com.ic.platformer.R
import com.ic.platformer.logic.Level
import com.ic.platformer.logic.LevelParser
import org.json.JSONObject

object LevelRepository {
    private val rawIds = listOf(R.raw.level1, R.raw.level2, R.raw.level3)

    fun loadAll(context: Context): List<Level> = rawIds.map { load(context, it) }

    fun load(context: Context, rawId: Int): Level {
        val text = context.resources.openRawResource(rawId).bufferedReader().use { it.readText() }
        return fromJson(text)
    }

    fun fromJson(text: String): Level {
        val obj = JSONObject(text)
        val arr = obj.getJSONArray("rows")
        val rows = List(arr.length()) { arr.getString(it) }
        return LevelParser.parse(
            id = obj.getInt("id"),
            name = obj.getString("name"),
            rows = rows,
            background = obj.optString("background", "#101a2b"),
            theme = obj.optString("theme", "prison"),
        )
    }
}
