package com.ic.platformer.fx

import java.util.Random

class ScreenShake(seed: Long = 7L) {
    private val rnd = Random(seed)
    private var amplitude = 0f
    private var duration = 0.0001f
    private var left = 0f
    var offsetX = 0
        private set
    var offsetY = 0
        private set

    fun trigger(power: Float, seconds: Float) {
        // новая тряска не должна ослаблять уже идущую более сильную
        val currentPower = if (left > 0f) amplitude * (left / duration) else 0f
        if (power >= currentPower) { amplitude = power; duration = seconds; left = seconds }
    }

    fun update(dt: Float) {
        if (left <= 0f) { offsetX = 0; offsetY = 0; return }
        left -= dt
        if (left <= 0f) { offsetX = 0; offsetY = 0; return }
        val p = amplitude * (left / duration)
        offsetX = Math.round((rnd.nextFloat() * 2f - 1f) * p)
        offsetY = Math.round((rnd.nextFloat() * 2f - 1f) * p)
    }
}
