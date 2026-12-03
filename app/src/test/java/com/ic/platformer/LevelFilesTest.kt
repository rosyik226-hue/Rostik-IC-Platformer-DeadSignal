package com.ic.platformer

import com.ic.platformer.logic.LevelParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Проверяет настоящие файлы res/raw/level*.json.
 * org.json в локальных тестах недоступен, поэтому строки уровня достаём простым поиском.
 */
class LevelFilesTest {
    private val rowPattern = Regex("\"([.#x^HPFcb]{8,})\"")

    private fun rowsOf(n: Int): List<String> {
        val file = File("src/main/res/raw/level$n.json")
        assertTrue("Нет файла ${file.path}", file.exists())
        return rowPattern.findAll(file.readText()).map { it.groupValues[1] }.toList()
    }

    @Test
    fun allThreeLevelsParse() {
        for (n in 1..3) {
            val level = LevelParser.parse(n, "level$n", rowsOf(n))
            assertTrue("в уровне $n меньше 9 строк", level.height >= 9)
            assertTrue("уровень $n слишком короткий", level.width >= 60)
            assertTrue("в уровне $n мало коммитов", level.commits.size >= 10)
        }
    }

    @Test
    fun levelsGetLongerAndRicher() {
        val levels = (1..3).map { LevelParser.parse(it, "l$it", rowsOf(it)) }
        assertTrue(levels[0].width < levels[1].width)
        assertTrue(levels[1].width < levels[2].width)
        assertTrue(levels[0].commits.size < levels[2].commits.size)
    }
}
