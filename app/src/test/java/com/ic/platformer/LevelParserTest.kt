package com.ic.platformer

import com.ic.platformer.logic.Cell
import com.ic.platformer.logic.LevelFormatException
import com.ic.platformer.logic.LevelParser
import com.ic.platformer.logic.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class LevelParserTest {

    // Мини-уровень 20×9 из документа
    private val mini = listOf(
        "....................",
        "....................",
        "....................",
        "........ccc.........",
        "....................",
        "............cc......",
        "..P...b..^^......xF.",
        "############..######",
        "############..######",
    )

    private fun expectError(rows: List<String>, part: String) {
        try {
            LevelParser.parse(1, "t", rows)
            fail("Ожидалась ошибка с текстом «$part»")
        } catch (e: LevelFormatException) {
            assertTrue("Сообщение «${e.message}» не содержит «$part»", e.message!!.contains(part))
        }
    }

    /** Копия мини-уровня с заменой отдельных клеток: Triple(строка, столбец, символ). */
    private fun edit(vararg changes: Triple<Int, Int, Char>): List<String> {
        val grid = mini.map { it.toCharArray() }
        for ((r, c, ch) in changes) grid[r][c] = ch
        return grid.map { String(it) }
    }

    private fun withCell(row: Int, col: Int, ch: Char) = edit(Triple(row, col, ch))

    @Test
    fun parsesSizeAndEntities() {
        val level = LevelParser.parse(1, "mini", mini)
        assertEquals(20, level.width)
        assertEquals(9, level.height)
        assertEquals(Cell(2, 6), level.playerStart)
        assertEquals(Cell(18, 6), level.finish)
        assertEquals(5, level.commits.size)
        assertEquals(listOf(Cell(6, 6)), level.bugs)
    }

    @Test
    fun parsesTiles() {
        val level = LevelParser.parse(1, "mini", mini)
        assertEquals(Tile.SOLID, level.tileAt(0, 7))
        assertEquals(Tile.SPIKES, level.tileAt(9, 6))
        assertEquals(Tile.BREAKABLE, level.tileAt(17, 6))
        assertEquals(Tile.EMPTY, level.tileAt(12, 7))   // пропасть
        assertEquals(Tile.EMPTY, level.tileAt(2, 6))    // на месте P тайл пустой
    }

    @Test
    fun outsideBordersBehaveCorrectly() {
        val level = LevelParser.parse(1, "mini", mini)
        assertTrue(level.isSolid(-1, 3))     // слева стена
        assertTrue(level.isSolid(20, 3))     // справа стена
        assertTrue(level.isSolid(5, -1))     // сверху тоже стена: из уровня не вылететь
        assertFalse(level.isSolid(5, 9))     // снизу пропасть
    }

    @Test
    fun solidnessOfTiles() {
        assertTrue(Tile.SOLID.isSolid)
        assertTrue(Tile.BREAKABLE.isSolid)
        assertFalse(Tile.SPIKES.isSolid)
        assertFalse(Tile.EMPTY.isSolid)
    }

    @Test
    fun parsesChainsAndTallLevels() {
        val tall = List(6) { ".".repeat(20) } + mini.map { row -> row.replace('c', 'H') }
        val level = LevelParser.parse(1, "tall", tall)
        assertEquals(15, level.height)
        assertEquals(Tile.CLIMB, level.tileAt(8, 9))
        assertFalse(Tile.CLIMB.isSolid)
        assertTrue(level.isSolid(5, -1))      // верх уровня закрыт
    }

    @Test
    fun rejectsWrongRowCount() = expectError(mini.dropLast(1), "9 строк")

    @Test
    fun rejectsRowOfDifferentLength() =
        expectError(mini.mapIndexed { i, s -> if (i == 3) s + "." else s }, "Строка 4")

    @Test
    fun rejectsUnknownSymbol() = expectError(withCell(2, 5, 'z'), "неизвестный символ 'z'")

    @Test
    fun rejectsMissingStart() = expectError(withCell(6, 2, '.'), "нет старта")

    @Test
    fun rejectsMissingFinish() = expectError(withCell(6, 18, '.'), "нет финиша")

    @Test
    fun rejectsSecondStart() = expectError(withCell(6, 4, 'P'), "второй старт")

    @Test
    fun rejectsFloatingStart() =
        expectError(edit(Triple(6, 2, '.'), Triple(4, 2, 'P')), "висит в воздухе")

    @Test
    fun rejectsFloatingBug() =
        expectError(edit(Triple(6, 6, '.'), Triple(4, 6, 'b')), "висит в воздухе")

    @Test
    fun rejectsFloatingSpikes() = expectError(withCell(3, 3, '^'), "шипы")
}
