package com.ic.platformer

import com.ic.platformer.data.RunRecord
import com.ic.platformer.data.RunStats
import org.junit.Assert.assertEquals
import org.junit.Test

class RunStatsTest {
    private fun run(level: Int, won: Boolean, timeMs: Long, score: Int, damage: Int) =
        RunRecord(0, level, "boy", won, timeMs, score, 3, 10, damage, 50, 0L)

    private val runs = listOf(
        run(0, true, 30_000, 200, 20),
        run(0, false, 5_000, 40, 100),     // смерть: время не считается лучшим
        run(0, true, 25_500, 250, 0),
        run(1, true, 99_000, 100, 10),
    )

    @Test
    fun summaryCountsAttemptsWinsAndDeaths() {
        val s = RunStats.summary(runs, 0)
        assertEquals(3, s.attempts)
        assertEquals(2, s.wins)
        assertEquals(1, s.deaths)
        assertEquals(120, s.totalDamage)
        assertEquals(250, s.bestScore)
    }

    @Test
    fun bestTimeIgnoresDeaths() {
        assertEquals(25_500L, RunStats.summary(runs, 0).bestTimeMs)
    }

    @Test
    fun levelWithoutWinsHasNoBestTime() {
        assertEquals(null, RunStats.summary(runs, 2).bestTimeMs)
        assertEquals(0, RunStats.summary(runs, 2).attempts)
    }

    @Test
    fun formatsTime() {
        assertEquals("12.3 с", RunStats.formatTime(12_345))
        assertEquals("1:05.4", RunStats.formatTime(65_400))
        assertEquals("0.0 с", RunStats.formatTime(0))
    }
}
