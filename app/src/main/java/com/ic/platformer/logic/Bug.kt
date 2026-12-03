package com.ic.platformer.logic

import kotlin.math.floor

class Bug(col: Int, row: Int) {
    val box = Box(col * Config.TILE + (Config.TILE - Config.BUG_W) / 2f, (row + 1) * Config.TILE - Config.BUG_H, Config.BUG_W, Config.BUG_H)
    val maxHp = Config.BUG_HP
    var hp = maxHp
        private set
    var dir = 1
    val alive: Boolean get() = hp > 0
    var deadTime = 0f            // сколько секунд прошло после смерти (для анимации)
        private set
    var walkTime = 0f
        private set
    var lastSwing = -1           // номер взмаха, который уже ранил этого бага (один взмах = один удар)
    private var vy = 0f

    fun damage(amount: Int): Boolean {
        if (!alive) return false
        hp = (hp - amount).coerceAtLeast(0)
        return hp == 0
    }

    fun update(dt: Float, level: Level) {
        if (!alive) { deadTime += dt; return }
        walkTime += dt
        val t = Config.TILE
        // повернуть, если впереди обрыв, шипы или стена
        val aheadX = if (dir > 0) box.right + 2f else box.x - 2f
        val aheadCol = floor(aheadX / t).toInt()
        val bodyRow = floor((box.bottom - 2f) / t).toInt()
        val belowRow = floor((box.bottom + 2f) / t).toInt()
        if (!level.isSolid(aheadCol, belowRow) || level.tileAt(aheadCol, bodyRow) == Tile.SPIKES) dir = -dir
        if (Collision.moveX(level, box, dir * Config.BUG_SPEED * dt)) dir = -dir
        vy = minOf(vy + Config.GRAVITY * dt, Config.MAX_FALL_SPEED)
        if (Collision.moveY(level, box, vy * dt) != 0) vy = 0f
    }
}
