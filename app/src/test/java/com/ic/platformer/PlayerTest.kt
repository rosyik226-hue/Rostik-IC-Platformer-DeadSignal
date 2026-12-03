package com.ic.platformer

import com.ic.platformer.logic.Config
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerTest {
    private val ground = 7 * Config.TILE   // верх земли: 280

    private fun newPlayer(level: com.ic.platformer.logic.Level, col: Int = 2, feet: Float = ground) =
        Player((col + 0.5f) * Config.TILE, feet, HeroKind.BOY)

    private fun Player.run(level: com.ic.platformer.logic.Level, seconds: Float, input: InputState = InputState()) {
        var t = 0f
        while (t < seconds) { update(DT, input, level); t += DT }
    }

    @Test
    fun fallsAndLandsOnGround() {
        val level = TestLevels.build()
        val p = newPlayer(level, feet = ground - 150f)
        p.run(level, 1f)
        assertTrue(p.onGround)
        assertEquals(ground, p.box.bottom, 0.01f)
    }

    @Test
    fun heldJumpReachesDesignedHeight() {
        val level = TestLevels.build()
        val p = newPlayer(level)
        p.run(level, 0.2f)
        val input = InputState().apply { pressJump() }
        var minY = p.box.bottom
        var t = 0f
        while (t < 0.8f) { p.update(DT, input, level); minY = minOf(minY, p.box.bottom); t += DT }
        // формула v²/(2g) даёт 107, но при шаге 1/60 с высота чуть меньше (≈ 102)
        assertTrue("высота прыжка ${ground - minY}", ground - minY in 97f..110f)
    }

    @Test
    fun releasingJumpEarlyMakesLowerJump() {
        val level = TestLevels.build()
        val p = newPlayer(level)
        p.run(level, 0.2f)
        val input = InputState().apply { pressJump() }
        p.update(DT, input, level)
        input.releaseJump()
        var minY = p.box.bottom
        var t = 0f
        while (t < 0.8f) { p.update(DT, input, level); minY = minOf(minY, p.box.bottom); t += DT }
        assertTrue("прыжок должен быть ниже полного, а он ${ground - minY}", ground - minY < 50f)
        assertTrue("но и не нулевой", ground - minY > 8f)
    }

    @Test
    fun noDoubleJumpInAir() {
        val level = TestLevels.build()
        val p = newPlayer(level)
        p.run(level, 0.2f)
        val input = InputState().apply { pressJump() }
        p.update(DT, input, level)
        // в воздухе нажимаем прыжок снова, высота не должна вырасти
        var minY = p.box.bottom
        var t = 0f
        while (t < 0.45f) {
            if (t > 0.15f && t < 0.2f) input.pressJump()
            p.update(DT, input, level); minY = minOf(minY, p.box.bottom); t += DT
        }
        assertTrue("второй прыжок в воздухе: поднялся на ${ground - minY}", ground - minY < 112f)
    }

    @Test
    fun coyoteTimeAllowsLatePress() {
        // земля только до столбца 9; уходим вправо с края
        val level = TestLevels.build(*TestLevels.pit(10, 30))
        val p = newPlayer(level, col = 8)
        val input = right()
        while (p.onGround || p.box.bottom <= ground) { p.update(DT, input, level); if (!p.onGround) break }
        p.update(DT, input, level)          // ещё один кадр падения
        input.pressJump()
        p.update(DT, input, level)
        assertTrue("прыжок сразу после схода с края должен сработать", p.vy < 0f)
    }

    @Test
    fun jumpTooLateAfterLedgeDoesNothing() {
        val level = TestLevels.build(*TestLevels.pit(10, 30))
        val p = newPlayer(level, col = 8)
        p.run(level, 0.1f)                  // сначала встали на землю
        val input = right()
        while (p.onGround) p.update(DT, input, level)
        p.run(level, 0.25f, input)
        input.pressJump()
        p.update(DT, input, level)
        assertTrue("через 0,25 с после края прыжка быть не должно", p.vy > 0f)
    }

    @Test
    fun jumpBufferJumpsOnLanding() {
        val level = TestLevels.build()
        val p = newPlayer(level, feet = ground - 10f)
        val input = InputState()
        p.update(DT, input, level)          // падаем
        input.pressJump()                   // нажали чуть раньше приземления
        var jumped = false
        var t = 0f
        while (t < 0.3f) { p.update(DT, input, level); if (p.evJumped) jumped = true; t += DT }
        assertTrue("буфер прыжка должен сработать при приземлении", jumped)
    }

    @Test
    fun wallStopsHero() {
        val level = TestLevels.build(Triple(4, 10, '#'), Triple(5, 10, '#'), Triple(6, 10, '#'))
        val p = newPlayer(level)
        p.run(level, 3f, right())
        assertEquals(10 * Config.TILE - Config.HERO_W, p.box.x, 0.1f)
    }

    @Test
    fun ceilingStopsJump() {
        val level = TestLevels.build(Triple(4, 2, '#'))      // потолок над стартом: его низ на 200, голова героя на 212
        val p = newPlayer(level)
        p.run(level, 0.2f)
        assertTrue(p.box.y >= 200f - 0.01f)
        val input = InputState().apply { pressJump() }
        p.run(level, 0.3f, input)
        assertTrue("голова не должна пройти потолок, а y = ${p.box.y}", p.box.y >= 200f - 0.01f)
    }

    @Test
    fun cannotLeaveLevelOnTheLeft() {
        val level = TestLevels.build()
        val p = newPlayer(level)
        p.run(level, 3f, left())
        assertTrue(p.box.x >= 0f)
        assertFalse(p.box.x < -0.01f)
    }

    @Test
    fun attackCannotBeSpammed() {
        val level = TestLevels.build()
        val p = newPlayer(level)
        p.run(level, 0.2f)
        val input = InputState()
        var starts = 0
        var t = 0f
        while (t < 0.4f) { input.pressAttack(); p.update(DT, input, level); if (p.evAttackStart) starts++; t += DT }
        assertEquals(1, starts)
    }
}
