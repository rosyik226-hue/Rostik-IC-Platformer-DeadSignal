package com.ic.platformer.logic

class Commit(val cx: Float, val cy: Float) {
    var taken = false
    val box = Box(cx - 10f, cy - 10f, 20f, 20f)
}
