package com.ic.platformer.logic

class Box(var x: Float, var y: Float, var w: Float, var h: Float) {
    val right: Float get() = x + w
    val bottom: Float get() = y + h
    val cx: Float get() = x + w / 2f
    val cy: Float get() = y + h / 2f

    fun intersects(o: Box): Boolean = x < o.right && right > o.x && y < o.bottom && bottom > o.y

    fun intersects(ox: Float, oy: Float, ow: Float, oh: Float): Boolean =
        x < ox + ow && right > ox && y < oy + oh && bottom > oy
}
