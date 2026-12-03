package com.ic.platformer.logic

import kotlin.math.floor

object Collision {
    private const val EPS = 0.001f

    fun moveX(level: Level, b: Box, dx: Float): Boolean {
        if (dx == 0f) return false
        b.x += dx
        val t = Config.TILE
        val r0 = floor(b.y / t).toInt()
        val r1 = floor((b.bottom - EPS) / t).toInt()
        val c0 = floor(b.x / t).toInt()
        val c1 = floor((b.right - EPS) / t).toInt()
        if (dx > 0f) {
            for (c in c0..c1) if (columnSolid(level, c, r0, r1)) { b.x = c * t - b.w; return true }
        } else {
            for (c in c1 downTo c0) if (columnSolid(level, c, r0, r1)) { b.x = (c + 1) * t; return true }
        }
        return false
    }

    fun moveY(level: Level, b: Box, dy: Float): Int {
        if (dy == 0f) return 0
        b.y += dy
        val t = Config.TILE
        val c0 = floor(b.x / t).toInt()
        val c1 = floor((b.right - EPS) / t).toInt()
        val r0 = floor(b.y / t).toInt()
        val r1 = floor((b.bottom - EPS) / t).toInt()
        if (dy > 0f) {
            for (r in r0..r1) if (rowSolid(level, r, c0, c1)) { b.y = r * t - b.h; return 1 }
        } else {
            for (r in r1 downTo r0) if (rowSolid(level, r, c0, c1)) { b.y = (r + 1) * t; return -1 }
        }
        return 0
    }

    fun overlaps(level: Level, b: Box, kind: Tile): Boolean {
        val t = Config.TILE
        for (c in floor(b.x / t).toInt()..floor((b.right - EPS) / t).toInt())
            for (r in floor(b.y / t).toInt()..floor((b.bottom - EPS) / t).toInt())
                if (level.tileAt(c, r) == kind) return true
        return false
    }

    private fun columnSolid(level: Level, c: Int, r0: Int, r1: Int): Boolean {
        for (r in r0..r1) if (level.isSolid(c, r)) return true
        return false
    }

    private fun rowSolid(level: Level, r: Int, c0: Int, c1: Int): Boolean {
        for (c in c0..c1) if (level.isSolid(c, r)) return true
        return false
    }
}
