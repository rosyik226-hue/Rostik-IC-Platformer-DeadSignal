package com.ic.platformer.logic

class Arrow(x: Float, y: Float, val dir: Int) {
    val box = Box(x - 9f, y - 14f, 18f, 28f)
    var alive = true
    var travelled = 0f
}
