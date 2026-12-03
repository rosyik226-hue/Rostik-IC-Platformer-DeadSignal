package com.ic.platformer.logic

import kotlin.math.sin

class Chain(val col: Int, val topRow: Int, val bottomRow: Int, private val phase: Float) {
    val length: Int get() = bottomRow - topRow + 1

    var sway = 0f
        private set
    private var velocity = 0f
    private var time = 0f

    fun push(speed: Float) { velocity += speed }

    fun update(dt: Float) {
        time += dt
        val wind = WIND * sin(time * 0.9f + phase)
        val acceleration = -STIFFNESS * (sway - wind) - DAMPING * velocity
        velocity += acceleration * dt
        sway = (sway + velocity * dt).coerceIn(-MAX_SWAY, MAX_SWAY)
    }

    fun offsetAtRow(row: Float): Float {
        val t = ((row - topRow) / length).coerceIn(0f, 1f)
        return sway * t * t
    }

    private companion object {
        const val STIFFNESS = 45f     // чем больше, тем быстрее качается (около 1 колебания в секунду)
        const val DAMPING = 2.4f      // чем больше, тем быстрее затухает
        const val WIND = 1.5f         // амплитуда лёгкого ветра
        const val MAX_SWAY = 18f      // дальше не отклоняется
    }
}
