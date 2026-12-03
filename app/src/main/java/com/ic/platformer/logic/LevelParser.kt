package com.ic.platformer.logic

class LevelFormatException(message: String) : IllegalArgumentException(message)

object LevelParser {
    private const val ALLOWED = ".#x^HPFcb"
    private const val MIN_WIDTH = 8

    fun parse(id: Int, name: String, rows: List<String>, background: String = "#101a2b", theme: String = "prison"): Level {
        if (rows.size < Config.MIN_ROWS) {
            throw LevelFormatException("В уровне должно быть минимум ${Config.MIN_ROWS} строк, а сейчас ${rows.size}")
        }
        val width = rows[0].length
        if (width < MIN_WIDTH) throw LevelFormatException("Уровень слишком узкий: $width столбцов, нужно хотя бы $MIN_WIDTH")
        rows.forEachIndexed { r, line ->
            if (line.length != width) throw LevelFormatException("Строка ${r + 1}: длина ${line.length}, а в первой строке $width")
        }

        val height = rows.size
        val tiles = Array(width * height) { Tile.EMPTY }
        var start: Cell? = null
        var finish: Cell? = null
        val commits = mutableListOf<Cell>()
        val bugs = mutableListOf<Cell>()

        for (r in 0 until height) for (c in 0 until width) {
            val ch = rows[r][c]
            if (ch !in ALLOWED) throw LevelFormatException("${where(r, c)}: неизвестный символ '$ch'")
            when (ch) {
                '#' -> tiles[r * width + c] = Tile.SOLID
                'x' -> tiles[r * width + c] = Tile.BREAKABLE
                '^' -> tiles[r * width + c] = Tile.SPIKES
                'H' -> tiles[r * width + c] = Tile.CLIMB
                'P' -> { if (start != null) throw LevelFormatException("${where(r, c)}: второй старт P, должен быть один"); start = Cell(c, r) }
                'F' -> { if (finish != null) throw LevelFormatException("${where(r, c)}: второй финиш F, должен быть один"); finish = Cell(c, r) }
                'c' -> commits.add(Cell(c, r))
                'b' -> bugs.add(Cell(c, r))
                else -> Unit
            }
        }
        val s = start ?: throw LevelFormatException("В уровне нет старта P")
        val f = finish ?: throw LevelFormatException("В уровне нет финиша F")

        fun supported(c: Int, r: Int): Boolean = r + 1 < height && tiles[(r + 1) * width + c].isSolid
        fun requireSupport(cell: Cell, what: String) {
            if (!supported(cell.col, cell.row)) throw LevelFormatException("${where(cell.row, cell.col)}: $what висит в воздухе, под ним нет земли")
        }
        requireSupport(s, "старт P"); requireSupport(f, "финиш F")
        bugs.forEach { requireSupport(it, "баг b") }
        for (r in 0 until height) for (c in 0 until width) if (tiles[r * width + c] == Tile.SPIKES) requireSupport(Cell(c, r), "шипы ^")

        return Level(id, name, background, theme, width, height, tiles, s, f, commits, bugs)
    }

    private fun where(row: Int, col: Int) = "Строка ${row + 1}, столбец ${col + 1}"
}
