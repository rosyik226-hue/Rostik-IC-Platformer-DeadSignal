package com.ic.platformer

import com.ic.platformer.logic.Config
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.Level
import com.ic.platformer.logic.Player
import com.ic.platformer.logic.PlayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверки лазания по цепям. Уровень: столб справа (столбцы 10–12, строки 3–6), цепи слева от него (столбец 9, строки 2–6). */
class ClimbTest {
    private val ground = 7 * Config.TILE   // 280

    private fun level(): Level {
        val edits = ArrayList<Triple<Int, Int, Char>>()
        for (r in 3..6) for (c in 10..12) edits.add(Triple(r, c, '#'))
        for (r in 2..6) edits.add(Triple(r, 9, 'H'))
        return TestLevels.build(*edits.toTypedArray())
    }

    private fun heroAtChain(level: Level): Player {
        val p = Player(9.5f * Config.TILE, ground, HeroKind.BOY)
        var t = 0f
        while (t < 0.2f) { p.update(DT, InputState(), level); t += DT }   // встал на землю
        return p
    }

    private fun Player.run(level: Level, seconds: Float, input: InputState) {
        var t = 0f
        while (t < seconds) { update(DT, input, level); t += DT }
    }

    @Test
    fun holdingJumpAtChainClimbsAndLandsOnPillar() {
        val lv = level()
        val p = heroAtChain(lv)
        val input = InputState().apply { jumpHeld = true }
        p.run(lv, 0.3f, input)
        assertTrue("герой должен схватиться за цепи", p.climbing)
        assertEquals(PlayerState.CLIMB, p.state)
        p.run(lv, 3.5f, input)
        assertFalse(p.climbing)
        assertEquals("герой стоит на верху столба", 3 * Config.TILE, p.box.bottom, 0.5f)
        assertTrue("герой правее края столба", p.box.cx > 10 * Config.TILE)
    }

    @Test
    fun climbSpeedIsAsConfigured() {
        val lv = level()
        val p = heroAtChain(lv)
        val input = InputState().apply { jumpHeld = true }
        p.run(lv, 0.1f, input)
        val y0 = p.box.y
        p.run(lv, 0.5f, input)
        assertEquals(Config.CLIMB_SPEED * 0.5f, y0 - p.box.y, 4f)
    }

    @Test
    fun hangsStillWithoutInput() {
        val lv = level()
        val p = heroAtChain(lv)
        val up = InputState().apply { jumpHeld = true }
        p.run(lv, 0.6f, up)
        val still = InputState()
        val y0 = p.box.y
        val anim0 = p.climbAnim
        p.run(lv, 0.5f, still)
        assertTrue(p.climbing)
        assertEquals(y0, p.box.y, 0.01f)
        assertEquals("анимация не идёт, пока висит", anim0, p.climbAnim, 0.0001f)
    }

    @Test
    fun downButtonDescendsToGround() {
        val lv = level()
        val p = heroAtChain(lv)
        p.run(lv, 0.6f, InputState().apply { jumpHeld = true })
        val down = InputState().apply { this.down = true }
        p.run(lv, 3f, down)
        assertFalse(p.climbing)
        assertTrue(p.onGround)
        assertEquals(ground, p.box.bottom, 0.5f)
    }

    @Test
    fun jumpWithDirectionLeavesChain() {
        val lv = level()
        val p = heroAtChain(lv)
        p.run(lv, 0.6f, InputState().apply { jumpHeld = true })
        val off = InputState().apply { left = true; pressJump() }
        p.update(DT, off, lv)
        assertFalse(p.climbing)
        assertTrue("после прыжка со стены летит влево", p.vx < 0f)
        assertTrue(p.vy < 0f)
    }

    @Test
    fun walkingThroughChainOnGroundDoesNotLatch() {
        val lv = TestLevels.build(Triple(6, 9, 'H'), Triple(5, 9, 'H'))
        val p = Player(7.5f * Config.TILE, ground, HeroKind.BOY)
        p.run(lv, 1.0f, right())
        assertFalse("по земле можно пройти сквозь цепи", p.climbing)
        assertTrue(p.box.cx > 10 * Config.TILE)
    }

    @Test
    fun fallingIntoChainCatchesHero() {
        val lv = level()
        val p = Player(9.5f * Config.TILE, ground - 150f, HeroKind.BOY)
        p.run(lv, 0.6f, InputState())
        assertTrue("падая сквозь цепи, герой цепляется", p.climbing)
    }

    @Test
    fun cannotClimbWithoutChains() {
        val lv = TestLevels.build()
        val p = Player(9.5f * Config.TILE, ground, HeroKind.BOY)
        p.run(lv, 0.5f, InputState().apply { jumpHeld = true })
        assertFalse(p.climbing)
    }
}
