package com.ic.platformer.data

data class LevelSummary(
    val levelIndex: Int,
    val attempts: Int,
    val wins: Int,
    val deaths: Int,
    val bestTimeMs: Long?,      // лучшее время среди побед; null, если побед не было
    val bestScore: Int,
    val totalDamage: Int,
)
