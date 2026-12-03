package com.ic.platformer.fx

class ParticleSystem(val capacity: Int = 600) {
    val x = FloatArray(capacity)
    val y = FloatArray(capacity)
    val vx = FloatArray(capacity)
    val vy = FloatArray(capacity)
    val life = FloatArray(capacity)      // оставшееся время; <= 0 значит «свободна»
    val maxLife = FloatArray(capacity)
    val size = FloatArray(capacity)
    val color = IntArray(capacity)       // ARGB, прозрачность задаёт рендер по возрасту
    val gravity = FloatArray(capacity)
    val drag = FloatArray(capacity)
    val glow = BooleanArray(capacity)    // true: рисовать светящейся (складывать цвета)
    private var next = 0

    fun emit(px: Float, py: Float, pvx: Float, pvy: Float, lifeTime: Float, pixelSize: Float, argb: Int,
             g: Float = 0f, d: Float = 0f, isGlow: Boolean = false) {
        val i = next
        next = (next + 1) % capacity
        x[i] = px; y[i] = py; vx[i] = pvx; vy[i] = pvy
        life[i] = lifeTime; maxLife[i] = lifeTime; size[i] = pixelSize; color[i] = argb
        gravity[i] = g; drag[i] = d; glow[i] = isGlow
    }

    fun update(dt: Float) {
        for (i in 0 until capacity) {
            if (life[i] <= 0f) continue
            life[i] -= dt
            if (life[i] <= 0f) continue
            vy[i] += gravity[i] * dt
            if (drag[i] > 0f) {
                val k = (1f - drag[i] * dt).coerceAtLeast(0f)
                vx[i] *= k; vy[i] *= k
            }
            x[i] += vx[i] * dt
            y[i] += vy[i] * dt
        }
    }

    fun aliveCount(): Int {
        var n = 0
        for (i in 0 until capacity) if (life[i] > 0f) n++
        return n
    }

    fun clear() { for (i in 0 until capacity) life[i] = 0f }
}
