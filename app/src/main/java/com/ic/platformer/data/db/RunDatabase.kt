
package com.ic.platformer.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class RunDatabase(context: Context) :
    SQLiteOpenHelper(context, NAME, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        createRunsTable(db)
    }

    private fun createRunsTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                level_index INTEGER NOT NULL,
                hero TEXT NOT NULL,
                won INTEGER NOT NULL,
                time_ms INTEGER NOT NULL,
                score INTEGER NOT NULL,
                commits INTEGER NOT NULL,
                commits_total INTEGER NOT NULL,
                damage_taken INTEGER NOT NULL,
                hp_left INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            migrateToVersion2(db)
        }
    }

    private fun migrateToVersion2(db: SQLiteDatabase) {
        // Проверяем существование старой таблицы
        val exists = db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(TABLE)
        ).use { it.moveToFirst() }

        if (!exists) {
            createRunsTable(db)
            return
        }

        // Запоминаем существующие столбцы
        val oldTable = "${TABLE}_old"

        db.execSQL("DROP TABLE IF EXISTS $oldTable")
        db.execSQL("ALTER TABLE $TABLE RENAME TO $oldTable")

        val columns = mutableSetOf<String>()

        db.rawQuery("PRAGMA table_info($oldTable)", null).use { cursor ->
            val index = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                columns.add(cursor.getString(index))
            }
        }

        // Выбираем старое название столбца или значение по умолчанию
        fun column(
            names: List<String>,
            fallback: String
        ): String {
            val found = names.firstOrNull { it in columns }
            return if (found != null) {
                "COALESCE($found, $fallback)"
            } else {
                fallback
            }
        }

        createRunsTable(db)

        val id = column(listOf("id"), "NULL")
        val level = column(
            listOf("level_index", "level_number"), "0"
        )
        val hero = column(listOf("hero"), "'unknown'")
        val won = column(listOf("won"), "0")
        val time = column(listOf("time_ms"), "0")
        val score = column(listOf("score"), "0")
        val commits = column(
            listOf("commits", "commits_taken"), "0"
        )
        val commitsTotal = column(
            listOf("commits_total"), "0"
        )
        val damage = column(
            listOf("damage_taken"), "0"
        )
        val hp = column(listOf("hp_left"), "0")
        val created = column(
            listOf("created_at"), "0"
        )

        // Переносим старые результаты в новую таблицу
        db.execSQL(
            """
            INSERT INTO $TABLE (
                id, level_index, hero, won,
                time_ms, score, commits, commits_total,
                damage_taken, hp_left, created_at
            )
            SELECT
                $id, $level, $hero, $won,
                $time, $score, $commits, $commitsTotal,
                $damage, $hp, $created
            FROM $oldTable
            """.trimIndent()
        )

        // Удаляем старую таблицу только после переноса
        db.execSQL("DROP TABLE $oldTable")
    }

    companion object {
        const val NAME = "dead_signal.db"
        const val VERSION = 2
        const val TABLE = "runs"
    }
}
