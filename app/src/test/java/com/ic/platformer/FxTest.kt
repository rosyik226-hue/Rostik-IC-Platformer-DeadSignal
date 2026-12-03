package com.ic.platformer

import com.ic.platformer.fx.FxDirector
import com.ic.platformer.fx.ParticleSystem
import com.ic.platformer.fx.ScreenShake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FxTest {
    @Test
    fun eventsCreateParticlesThatDieOut() {
        val fx = FxDirector(1L)
        fx.onCommit(100f, 100f)
        fx.onBugKilled(100f, 100f)
        assertTrue(fx.particles.aliveCount() > 10)
        repeat(300) { fx.update(DT) }
        assertEquals(0, fx.particles.aliveCount())
    }

    @Test
    fun poolNeverOverflows() {
        val ps = ParticleSystem(50)
        repeat(500) { ps.emit(0f, 0f, 1f, 1f, 5f, 2f, -1) }
        assertTrue(ps.aliveCount() <= 50)
    }

    @Test
    fun shakeDecaysToZero() {
        val s = ScreenShake(3L)
        s.trigger(6f, 0.3f)
        var maxOffset = 0
        repeat(10) { s.update(DT); maxOffset = maxOf(maxOffset, Math.abs(s.offsetX), Math.abs(s.offsetY)) }
        assertTrue(maxOffset in 1..6)
        repeat(60) { s.update(DT) }
        assertEquals(0, s.offsetX)
        assertEquals(0, s.offsetY)
    }

    @Test
    fun hurtFlashFades() {
        val fx = FxDirector(2L)
        fx.onHurt(0f, 0f)
        assertTrue(fx.hurtFlash > 0.9f)
        repeat(120) { fx.update(DT) }
        assertEquals(0f, fx.hurtFlash, 0.001f)
    }
}
