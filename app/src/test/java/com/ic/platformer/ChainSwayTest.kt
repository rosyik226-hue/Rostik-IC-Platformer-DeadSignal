package com.ic.platformer

import com.ic.platformer.logic.ChainSway
import com.ic.platformer.logic.Config
import com.ic.platformer.logic.HeroKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChainSwayTest {
    private fun level() = TestLevels.build(*(2..6).map { Triple(it, 9, 'H') }.toTypedArray())

    @Test
    fun findsChainsInTheMap() {
        val sway = ChainSway(level())
        assertEquals(1, sway.chains.size)
        assertEquals(2, sway.chains[0].topRow)
        assertEquals(5, sway.chains[0].length)
        assertTrue(sway.chainAt(9, 4) === sway.chains[0])
        assertEquals(null, sway.chainAt(5, 4))
    }

    @Test
    fun pushSwingsChainThenItSettles() {
        val sway = ChainSway(level())
        sway.push(9, 4, 80f)
        var maxSway = 0f
        repeat(60) { sway.update(DT); maxSway = maxOf(maxSway, Math.abs(sway.chains[0].sway)) }
        assertTrue("цепь должна раскачаться, а размах $maxSway", maxSway > 5f)
        repeat(60 * 8) { sway.update(DT) }
        assertTrue("через 8 секунд цепь почти успокоилась, а размах ${sway.chains[0].sway}", Math.abs(sway.chains[0].sway) < 3f)
    }

    @Test
    fun chainBendsMoreAtTheBottomThanAtTheTop() {
        val sway = ChainSway(level())
        sway.push(9, 4, 80f)
        repeat(10) { sway.update(DT) }
        val top = Math.abs(sway.offsetAt(9, 2.1f))
        val bottom = Math.abs(sway.offsetAt(9, 6.9f))
        assertTrue("низ ($bottom) качается сильнее верха ($top)", bottom > top * 3f)
    }

    @Test
    fun noChainMeansNoOffset() {
        assertEquals(0f, ChainSway(level()).offsetAt(5, 3f), 0.0001f)
    }

    @Test
    fun swayIsLimited() {
        val sway = ChainSway(level())
        repeat(30) { sway.push(9, 4, 10_000f); sway.update(DT) }
        assertTrue(Math.abs(sway.chains[0].sway) <= 18.001f)
    }

    @Test
    fun heroRunningThroughSwingsTheChain() {
        val edits = (4..6).map { Triple(it, 9, 'H') }.toTypedArray()
        val withHero = newGame(TestLevels.build(*edits))
        val withoutHero = newGame(TestLevels.build(*edits, start = 30))
        var a = 0f; var b = 0f
        val input = right()
        repeat(60 * 3) {
            withHero.update(DT, input); withoutHero.update(DT, com.ic.platformer.logic.InputState())
            a = maxOf(a, Math.abs(withHero.chains.chains[0].sway)); b = maxOf(b, Math.abs(withoutHero.chains.chains[0].sway))
        }
        assertTrue("с героем размах ($a) заметно больше, чем только от ветра ($b)", a > b + 1.5f)
    }

    @Test
    fun heroOnChainFollowsItsSway() {
        val game = newGame(TestLevels.build(*(2..6).map { Triple(it, 9, 'H') }.toTypedArray(), start = 5), HeroKind.BOY)
        game.player.box.x = 9.5f * Config.TILE - game.player.box.w / 2f
        val input = com.ic.platformer.logic.InputState().apply { jumpHeld = true }
        game.run(0.6f, input)
        assertTrue(game.player.climbing)
        game.chains.push(9, 4, 80f)
        var moved = false
        repeat(40) { game.update(DT, input); if (Math.abs(game.chainOffsetAtHero()) > 1f) moved = true }
        assertTrue("герой на цепи смещается вместе с ней", moved)
    }
}
