package com.ic.platformer.data

object RunStats {
    fun summary(runs: List<RunRecord>, levelIndex: Int): LevelSummary {
        val mine = runs.filter { it.levelIndex == levelIndex }
        val wins = mine.filter { it.won }
        return LevelSummary(
            levelIndex = levelIndex,
            attempts = mine.size,
            wins = wins.size,
            deaths = mine.size - wins.size,
            bestTimeMs = wins.minOfOrNull { it.timeMs },
            bestScore = mine.maxOfOrNull { it.score } ?: 0,
            totalDamage = mine.sumOf { it.damageTaken },
        )
    }

    fun formatTime(ms: Long): String {
        val tenths = ms / 100
        val minutes = tenths / 600
        val seconds = (tenths % 600) / 10.0
        return if (minutes == 0L) "%.1f с".format(seconds) else "%d:%04.1f".format(minutes, seconds)
    }
}
