package com.ic.platformer

import com.ic.platformer.logic.Config
import com.ic.platformer.logic.GameListener
import com.ic.platformer.logic.GameState
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    @Test
    fun collectsCommitAndScores() {
        val game = newGame(TestLevels.build(Triple(6, 5, 'c')))
        game.run(0.8f, right())
        assertEquals(1, game.commitsTaken)
        assertEquals(Config.COMMIT_SCORE, game.score)
    }

    @Test
    fun spikesHurtOnceDuringInvulnerability() {
        val game = newGame(TestLevels.build(Triple(6, 6, '^')))
        game.run(1.0f, right())
        assertEquals(Config.MAX_HP - Config.SPIKE_DAMAGE, game.hp)
        assertTrue(game.player.invuln > 0f)
        game.run(0.6f, right())    // снова лезем на шипы, пока неуязвим: урона нет
        assertEquals(Config.MAX_HP - Config.SPIKE_DAMAGE, game.hp)
    }

    @Test
    fun bugContactHurtsHero() {
        val game = newGame(TestLevels.build(Triple(6, 8, 'b')))
        game.run(1.5f, right())
        assertEquals(Config.MAX_HP - Config.BUG_DAMAGE, game.hp)
    }

    @Test
    fun stompKillsBugAndBounces() {
        val game = newGame(TestLevels.build(Triple(6, 8, 'b')))
        val bug = game.bugs[0]
        game.player.box.x = bug.box.x
        game.player.box.y = bug.box.y - Config.HERO_H - 6f
        game.player.vy = 300f
        game.run(0.1f)
        assertFalse(bug.alive)
        assertEquals(Config.MAX_HP, game.hp)
        assertEquals(Config.BUG_SCORE, game.score)
    }

    @Test
    fun swordKillsBugAndBreaksWall() {
        val level = TestLevels.build(Triple(4, 10, 'x'), Triple(5, 10, 'x'), Triple(6, 10, 'x'), Triple(6, 5, 'b'))
        val game = newGame(level, HeroKind.BOY)
        val bug = game.bugs[0]
        bug.box.x = game.player.box.right + 12f     // баг прямо перед героем
        val input = InputState()
        input.pressAttack()
        game.run(0.6f, input)
        assertTrue("баг жив после первого удара", bug.alive)
        assertEquals("один взмах отнимает ровно 1 HP", Config.BUG_HP - Config.SWORD_DAMAGE, bug.hp)
        bug.box.x = game.player.box.right + 12f             // второй взмах
        val second = InputState(); second.pressAttack()
        game.run(0.7f, second)
        assertFalse("баг должен погибнуть от второго удара", bug.alive)
        // дошли до стены и ударили
        game.player.box.x = 10 * Config.TILE - Config.HERO_W - 4f
        val again = InputState(); again.pressAttack()
        game.run(0.7f, again)
        assertEquals(Tile.EMPTY, game.level.tileAt(10, 4))
        assertEquals(Tile.EMPTY, game.level.tileAt(10, 5))
        assertEquals(Tile.EMPTY, game.level.tileAt(10, 6))
    }

    @Test
    fun arrowKillsFarBugAndBreaksCrate() {
        val level = TestLevels.build(Triple(6, 9, 'b'), Triple(6, 16, 'x'))
        val game = newGame(level, HeroKind.GIRL)
        val bug = game.bugs[0]
        bug.box.x = game.player.box.cx + 170f
        val input = InputState(); input.pressAttack()
        game.run(1.2f, input)
        assertEquals("стрела отнимает 1 HP", Config.BUG_HP - Config.ARROW_DAMAGE, bug.hp)
        assertTrue(game.arrows.isEmpty())
        bug.box.x = game.player.box.cx + 170f               // вторая стрела
        val second = InputState(); second.pressAttack()
        game.run(1.2f, second)
        assertFalse("две стрелы должны убить бага", bug.alive)
        // выстрел по ящику
        game.player.box.x = 13 * Config.TILE
        val again = InputState(); again.pressAttack()
        game.run(1.0f, again)
        assertEquals(Tile.EMPTY, game.level.tileAt(16, 6))
    }

    @Test
    fun hitStopFreezesWorldBriefly() {
        val game = newGame(TestLevels.build(Triple(6, 5, 'b')))
        val bug = game.bugs[0]
        bug.box.x = game.player.box.right + 12f
        val input = InputState(); input.pressAttack()
        assertTrue(game.runUntil(1f, input) { bug.hp < bug.maxHp })
        assertTrue(game.hitStop > 0f)
        val x = bug.box.x
        val t = game.time
        game.update(DT, input)
        assertEquals(t, game.time, 0.0001f)
        assertEquals(x, bug.box.x, 0.0001f)
    }

    @Test
    fun fallingIntoPitCostsLifeAndRespawnsOnSafeGround() {
        val game = newGame(TestLevels.build(*TestLevels.pit(12, 13)))
        val input = right()
        assertTrue(game.runUntil(6f, input) { game.hp < Config.MAX_HP })
        assertEquals(Config.MAX_HP - Config.FALL_DAMAGE, game.hp)
        assertEquals(GameState.PLAYING, game.state)
        val none = InputState()
        game.run(0.6f, none)
        assertTrue(game.player.onGround)
        assertTrue("герой возвращён до пропасти", game.player.box.right <= 12 * Config.TILE + 0.5f)
        assertTrue(game.player.invuln > 0f)
    }

    @Test
    fun reachingFlagWinsAndAddsLifeBonus() {
        val game = newGame(TestLevels.build(Triple(6, 5, 'c'), finish = 12))
        assertTrue(game.runUntil(6f, right()) { game.state == GameState.WON })
        assertEquals(Config.COMMIT_SCORE + Config.HP_SCORE_MAX, game.score)
        assertEquals(3, game.stars())
    }

    @Test
    fun starsDependOnCommits() {
        val level = TestLevels.build(Triple(6, 5, 'c'), Triple(1, 20, 'c'), Triple(1, 22, 'c'), finish = 12)
        val game = newGame(level)
        game.runUntil(6f, right()) { game.state == GameState.WON }
        assertEquals(1, game.stars())      // подобран 1 из 3 (33%)
    }

    @Test
    fun deathAfterLastLifeAndResultDelay() {
        val game = newGame(TestLevels.build(*TestLevels.pit(8, 35)))
        assertTrue(game.runUntil(30f, right()) { game.state == GameState.DEAD })
        assertEquals(0, game.hp)
        assertFalse(game.resultReady)
        game.run(1.3f)
        assertTrue(game.resultReady)
    }

    @Test
    fun eventsReachListener() {
        val events = ArrayList<String>()
        val listener = object : GameListener {
            override fun onJump(x: Float, y: Float) { events.add("jump") }
            override fun onLand(x: Float, y: Float, impact: Float) { events.add("land") }
            override fun onCommit(x: Float, y: Float) { events.add("commit") }
        }
        val game = newGame(TestLevels.build(Triple(6, 5, 'c')), listener = listener)
        game.run(0.3f)
        val input = right(); input.pressJump()
        game.run(1.2f, input)
        assertTrue(events.contains("jump"))
        assertTrue(events.contains("land"))
        assertTrue(events.contains("commit") || game.commitsTaken == 0)
    }

    @Test
    fun levelCopyKeepsOriginalIntact() {
        val level = TestLevels.build(Triple(6, 10, 'x'))
        val game = newGame(level.copy())
        game.level.breakTile(10, 6)
        assertEquals(Tile.EMPTY, game.level.tileAt(10, 6))
        assertEquals(Tile.BREAKABLE, level.tileAt(10, 6))
    }

    @Test
    fun cameraFollowsAndStaysInsideLevel() {
        val game = newGame(TestLevels.build())
        game.run(8f, right())
        assertTrue(game.camera.x > 0f)
        assertTrue(game.camera.x <= game.level.pixelWidth - game.camera.viewWidth + 0.01f)
    }
}
