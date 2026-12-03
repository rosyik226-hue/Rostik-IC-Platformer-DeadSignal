package com.ic.platformer.data.db

import android.content.ContentValues
import android.content.Context
import com.ic.platformer.data.RunRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RunRepository(context: Context) {
    private val helper = RunDatabase(context.applicationContext)

    suspend fun insert(record: RunRecord): Long = withContext(Dispatchers.IO) {
        val values = ContentValues().apply {
            put("level_index", record.levelIndex)
            put("hero", record.hero)
            put("won", if (record.won) 1 else 0)
            put("time_ms", record.timeMs)
            put("score", record.score)
            put("commits", record.commits)
            put("commits_total", record.commitsTotal)
            put("damage_taken", record.damageTaken)
            put("hp_left", record.hpLeft)
            put("created_at", record.createdAt)
        }
        helper.writableDatabase.insert(RunDatabase.TABLE, null, values)
    }

    suspend fun latest(limit: Int): List<RunRecord> = withContext(Dispatchers.IO) {
        read(limit.toString())
    }

    suspend fun all(): List<RunRecord> = withContext(Dispatchers.IO) { read(null) }

    private fun read(limit: String?): List<RunRecord> {
        val result = ArrayList<RunRecord>()
        helper.readableDatabase.query(RunDatabase.TABLE, null, null, null, null, null, "id DESC", limit).use { c ->
            while (c.moveToNext()) {
                result.add(
                    RunRecord(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        levelIndex = c.getInt(c.getColumnIndexOrThrow("level_index")),
                        hero = c.getString(c.getColumnIndexOrThrow("hero")),
                        won = c.getInt(c.getColumnIndexOrThrow("won")) == 1,
                        timeMs = c.getLong(c.getColumnIndexOrThrow("time_ms")),
                        score = c.getInt(c.getColumnIndexOrThrow("score")),
                        commits = c.getInt(c.getColumnIndexOrThrow("commits")),
                        commitsTotal = c.getInt(c.getColumnIndexOrThrow("commits_total")),
                        damageTaken = c.getInt(c.getColumnIndexOrThrow("damage_taken")),
                        hpLeft = c.getInt(c.getColumnIndexOrThrow("hp_left")),
                        createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                    ),
                )
            }
        }
        return result
    }
}
