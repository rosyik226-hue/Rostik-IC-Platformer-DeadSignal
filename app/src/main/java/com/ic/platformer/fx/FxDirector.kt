package com.ic.platformer.fx

import com.ic.platformer.logic.Config
import com.ic.platformer.logic.GameListener
import java.util.Random

private fun rgb(r: Int, g: Int, b: Int) = (255 shl 24) or (r shl 16) or (g shl 8) or b

class FxDirector(seed: Long = 1L, private val dustColor: Int = rgb(150, 150, 165), private val accent: Int = rgb(90, 220, 200)) : GameListener {
    private val rnd = Random(seed)
    val particles = ParticleSystem()
    val shake = ScreenShake(seed + 1)

    var hurtFlash = 0f          // красная вспышка по краям при уроне (0..1)
        private set
    var whiteFlash = 0f         // белая вспышка при ударе
        private set
    var arrowTrail = 0f
        private set

    private var ambientTimer = 0f

    fun update(dt: Float) {
        particles.update(dt)
        shake.update(dt)
        hurtFlash = (hurtFlash - dt * 2.2f).coerceAtLeast(0f)
        whiteFlash = (whiteFlash - dt * 6f).coerceAtLeast(0f)
    }

    private fun r(a: Float, b: Float) = a + rnd.nextFloat() * (b - a)

    private fun burst(x: Float, y: Float, n: Int, speed: Float, life: Float, size: Float, argb: Int, g: Float, glow: Boolean = false, up: Float = 0f) {
        repeat(n) {
            val a = rnd.nextFloat() * 6.2832f
            val s = r(0.3f, 1f) * speed
            particles.emit(x, y, Math.cos(a.toDouble()).toFloat() * s, Math.sin(a.toDouble()).toFloat() * s - up,
                r(0.6f, 1f) * life, size, argb, g, 1.5f, glow)
        }
    }

    //  события игры
    override fun onJump(x: Float, y: Float) = dust(x, y, 5, 1f)

    override fun onLand(x: Float, y: Float, impact: Float) {
        if (impact < Config.LAND_FX_SPEED) return
        dust(x, y, if (impact > 600f) 10 else 6, 1.4f)
        if (impact > 650f) shake.trigger(2f, 0.12f)
    }

    override fun onStep(x: Float, y: Float) = dust(x, y, 1, 0.6f)

    override fun onClimbStart(x: Float, y: Float) = burst(x, y, 6, 70f, 0.3f, 2f, accent, 0f, true)

    override fun onArrowShot(x: Float, y: Float, dir: Int) {
        repeat(6) { particles.emit(x, y, dir * r(80f, 200f), r(-50f, 50f), r(0.15f, 0.3f), 2f, rgb(255, 120, 180), 0f, 3f, true) }
    }

    override fun onArrowHit(x: Float, y: Float) {
        burst(x, y, 10, 150f, 0.35f, 2f, rgb(255, 150, 200), 400f, true)
        shake.trigger(1.5f, 0.08f)
    }

    override fun onSwordHit(x: Float, y: Float) {
        burst(x, y, 14, 220f, 0.4f, 2f, rgb(210, 250, 255), 300f, true)
        shake.trigger(3.5f, 0.16f)
        whiteFlash = 0.35f
    }

    override fun onBugKilled(x: Float, y: Float) {
        // «глитч»: зелёные и красные квадраты, как рассыпавшийся код
        burst(x, y, 12, 170f, 0.6f, 3f, rgb(90, 255, 140), 500f, true, 60f)
        burst(x, y, 8, 130f, 0.5f, 3f, rgb(230, 70, 70), 500f, false, 40f)
        burst(x, y, 6, 90f, 0.7f, 2f, rgb(20, 20, 26), 600f, false, 30f)
    }

    override fun onBlockBroken(col: Int, row: Int) {
        val cx = (col + 0.5f) * Config.TILE
        val cy = (row + 0.5f) * Config.TILE
        burst(cx, cy, 14, 160f, 0.8f, 3f, rgb(176, 112, 52), 700f, false, 80f)
        burst(cx, cy, 8, 120f, 0.7f, 2f, rgb(92, 56, 28), 700f, false, 60f)
        dust(cx, cy + 14f, 6, 1.2f)
        shake.trigger(3f, 0.14f)
    }

    override fun onCommit(x: Float, y: Float) {
        burst(x, y, 12, 110f, 0.55f, 2f, rgb(255, 214, 80), -30f, true, 40f)
        particles.emit(x, y, 0f, -55f, 0.45f, 3f, rgb(255, 240, 160), 0f, 2f, true)
    }

    override fun onHurt(x: Float, y: Float) {
        burst(x, y, 18, 240f, 0.55f, 3f, rgb(255, 70, 70), 600f, true, 50f)
        shake.trigger(6f, 0.28f)
        hurtFlash = 1f
    }

    override fun onFall(x: Float, y: Float) {
        burst(x, y - 6f, 18, 200f, 0.8f, 2f, accent, 500f, true, 160f)
        shake.trigger(4f, 0.2f)
        hurtFlash = 0.8f
    }

    override fun onWin(x: Float, y: Float) {
        repeat(40) {
            val c = if (it % 2 == 0) rgb(90, 255, 160) else rgb(255, 230, 120)
            particles.emit(x + r(-16f, 16f), y - r(10f, 70f), r(-80f, 80f), r(-170f, -40f), r(0.9f, 1.6f), 2f, c, 200f, 0.8f, true)
        }
    }

    override fun onDeath(x: Float, y: Float) {
        burst(x, y, 30, 280f, 0.9f, 3f, rgb(255, 80, 80), 500f, true, 60f)
        shake.trigger(9f, 0.45f)
        hurtFlash = 1f
    }

    private fun dust(x: Float, y: Float, n: Int, power: Float) {
        repeat(n) {
            val dir = if (rnd.nextBoolean()) 1f else -1f
            particles.emit(x + r(-6f, 6f), y - 1f, dir * r(15f, 60f) * power, r(-35f, -8f) * power, r(0.25f, 0.5f), if (rnd.nextInt(3) == 0) 3f else 2f,
                dustColor, 20f, 4f)
        }
    }

    // ---------- фоновые частицы ----------
    /** Пылинки, угольки или «биты» в зависимости от темы. Вызывать каждый кадр. */
    fun updateAmbient(dt: Float, camX: Float, camY: Float, viewW: Float, theme: String) {
        ambientTimer += dt
        val interval = 0.11f
        while (ambientTimer >= interval) {
            ambientTimer -= interval
            val x = camX + r(-10f, viewW + 10f)
            when (theme) {
                "crypt" -> particles.emit(x, camY + r(200f, 360f), r(-8f, 8f), r(-38f, -14f), r(2.5f, 4.5f), 2f, rgb(255, r(110f, 170f).toInt(), 40), 0f, 0f, true)
                "citadel" -> particles.emit(x, camY + r(220f, 360f), r(-4f, 4f), r(-34f, -12f), r(2.5f, 4.5f), 2f, rgb(90, r(200f, 255f).toInt(), 255), 0f, 0f, true)
                else -> particles.emit(x, camY + r(40f, 300f), r(-6f, 6f), r(-3f, 4f), r(3f, 6f), 1f, rgb(170, 190, 210), 0f, 0f, true)
            }
        }
    }
}
