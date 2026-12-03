package com.ic.platformer.logic

import kotlin.math.floor

class ChainSway(level: Level) {
    private val width = level.width
    private val height = level.height
    val chains: List<Chain>
    private val byCell: Array<Chain?> = arrayOfNulls(width * height)

    init {
        val list = ArrayList<Chain>()
        for (col in 0 until width) {
            var row = 0
            while (row < height) {
                if (level.tileAt(col, row) == Tile.CLIMB) {
                    val start = row
                    while (row + 1 < height && level.tileAt(col, row + 1) == Tile.CLIMB) row++
                    val chain = Chain(col, start, row, phase = col * 0.73f)
                    list.add(chain)
                    for (r in start..row) byCell[r * width + col] = chain
                }
                row++
            }
        }
        chains = list
    }

    fun chainAt(col: Int, row: Int): Chain? =
        if (col in 0 until width && row in 0 until height) byCell[row * width + col] else null

    fun update(dt: Float) { for (c in chains) c.update(dt) }

    /** Толкнуть цепь в клетке (col, row), если она там есть. */
    fun push(col: Int, row: Int, speed: Float) { chainAt(col, row)?.push(speed) }

    /** Горизонтальное смещение цепи в колонке col на высоте row (дробный номер строки). Нет цепи: 0. */
    fun offsetAt(col: Int, row: Float): Float {
        val chain = chainAt(col, floor(row).toInt()) ?: return 0f
        return chain.offsetAtRow(row)
    }
}
