package com.ic.platformer

import com.ic.platformer.logic.Game
import com.ic.platformer.logic.GameListener
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.Level
import com.ic.platformer.logic.LevelParser

/** Маленькие уровни для тестов: земля на строках 7 и 8, старт в столбце 2 (P), финиш далеко справа (F). */
object TestLevels {
    const val WIDTH = 40

    /** edits: (строка, столбец, символ). Чтобы вырезать пропасть, ставим '.' в строки 7 и 8. */
    fun build(vararg edits: Triple<Int, Int, Char>, start: Int = 2, finish: Int = 38, height: Int = 9): Level {
        val grid = Array(height) { r -> CharArray(WIDTH) { if (r >= height - 2) '#' else '.' } }
        grid[height - 3][start] = 'P'
        grid[height - 3][finish] = 'F'
        for ((r, c, ch) in edits) grid[r][c] = ch
        return LevelParser.parse(1, "test", grid.map { String(it) })
    }

    fun pit(from: Int, to: Int): Array<Triple<Int, Int, Char>> =
        (from..to).flatMap { c -> listOf(Triple(7, c, '.'), Triple(8, c, '.')) }.toTypedArray()
}

const val DT = 1f / 60f

/** Прокрутить игру заданное число секунд кадрами по 1/60 с. */
fun Game.run(seconds: Float, input: InputState = InputState()) {
    var t = 0f
    while (t < seconds) { update(DT, input); t += DT }
}

fun Game.runUntil(maxSeconds: Float, input: InputState = InputState(), condition: () -> Boolean): Boolean {
    var t = 0f
    while (t < maxSeconds) { if (condition()) return true; update(DT, input); t += DT }
    return condition()
}

fun newGame(level: Level, hero: HeroKind = HeroKind.BOY, listener: GameListener? = null) = Game(level, hero, listener)

fun right() = InputState().apply { this.right = true }
fun left() = InputState().apply { this.left = true }
