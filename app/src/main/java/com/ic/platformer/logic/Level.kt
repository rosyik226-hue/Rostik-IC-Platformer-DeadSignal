package com.ic.platformer.logic

data class Cell(val col: Int, val row: Int)

class Level(
    val id: Int,
    val name: String,
    val background: String,      // основной цвет фона, например "#101a2b"
    val theme: String,           // оформление: prison, crypt, citadel
    val width: Int,
    val height: Int,
    private val tiles: Array<Tile>,
    val playerStart: Cell,
    val finish: Cell,
    val commits: List<Cell>,
    val bugs: List<Cell>,
) {
    val pixelWidth: Float get() = width * Config.TILE
    val pixelHeight: Float get() = height * Config.TILE

    fun tileAt(col: Int, row: Int): Tile {
        if (col < 0 || col >= width || row < 0) return Tile.SOLID
        if (row >= height) return Tile.EMPTY
        return tiles[row * width + col]
    }

    fun isSolid(col: Int, row: Int): Boolean = tileAt(col, row).isSolid

    fun breakTile(col: Int, row: Int): Boolean {
        if (col < 0 || col >= width || row < 0 || row >= height) return false
        if (tiles[row * width + col] != Tile.BREAKABLE) return false
        tiles[row * width + col] = Tile.EMPTY
        return true
    }

    fun copy(): Level = Level(id, name, background, theme, width, height, tiles.copyOf(), playerStart, finish, commits, bugs)
}
