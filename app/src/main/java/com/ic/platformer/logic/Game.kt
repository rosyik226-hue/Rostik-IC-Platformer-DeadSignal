package com.ic.platformer.logic

import kotlin.math.abs
import kotlin.math.floor

enum class GameState { PLAYING, WON, DEAD }

interface GameListener {
    fun onJump(x: Float, y: Float) {}
    fun onLand(x: Float, y: Float, impact: Float) {}
    fun onStep(x: Float, y: Float) {}
    fun onAttackStart(facing: Int) {}
    fun onArrowShot(x: Float, y: Float, dir: Int) {}
    fun onArrowHit(x: Float, y: Float) {}
    fun onSwordHit(x: Float, y: Float) {}
    fun onBugKilled(x: Float, y: Float) {}
    fun onBlockBroken(col: Int, row: Int) {}
    fun onClimbStart(x: Float, y: Float) {}
    fun onCommit(x: Float, y: Float) {}
    fun onHurt(x: Float, y: Float) {}
    fun onFall(x: Float, y: Float) {}
    fun onWin(x: Float, y: Float) {}
    fun onDeath(x: Float, y: Float) {}
}

class Game(val level: Level, val hero: HeroKind, private val listener: GameListener? = null) {
    val player: Player
    val bugs: List<Bug> = level.bugs.map { Bug(it.col, it.row) }
    val commits: List<Commit> = level.commits.map { Commit((it.col + 0.5f) * Config.TILE, (it.row + 0.5f) * Config.TILE) }
    val arrows = ArrayList<Arrow>()
    val chains = ChainSway(level)       // цепи: качаются сами и от героя
    val camera = Camera(640f, level.pixelWidth, level.pixelHeight)

    var state = GameState.PLAYING
        private set
    val maxHp = Config.MAX_HP
    var hp = Config.MAX_HP          // здоровье героя; 0 = смерть
        private set
    var score = 0
        private set
    var commitsTaken = 0
        private set
    var damageTaken = 0
        private set
    var time = 0f                 // секунд на уровне
        private set
    var endTimer = 0f             // секунд с момента победы или смерти
        private set
    var hitStop = 0f              // пока > 0, мир «заморожен» (весомый удар)
        private set

    val commitsTotal: Int get() = commits.size

    val resultReady: Boolean get() = state != GameState.PLAYING && endTimer >= 1.1f

    private val finishBox: Box
    private val killY = (level.height - 2) * Config.TILE + 24f   // ниже этой линии ног герой упал в пропасть (над дном уровня)
    private var safeX: Float
    private var safeFeetY: Float

    init {
        val s = level.playerStart
        val cx = (s.col + 0.5f) * Config.TILE
        val feet = (s.row + 1) * Config.TILE
        player = Player(cx, feet, hero)
        safeX = cx
        safeFeetY = feet
        val f = level.finish
        finishBox = Box(f.col * Config.TILE + 8f, (f.row - 1) * Config.TILE, Config.TILE - 16f, 2 * Config.TILE)
        camera.snapTo(cx, feet - 60f)
    }

    /** 1 звезда за прохождение, 2 за 70% коммитов, 3 за все. */
    fun stars(): Int {
        if (state != GameState.WON) return 0
        if (commitsTotal == 0 || commitsTaken >= commitsTotal) return 3
        return if (commitsTaken * 100 >= commitsTotal * 70) 2 else 1
    }

    fun setViewWidth(w: Float) = camera.resize(w, level.pixelWidth, level.pixelHeight)

    fun update(dt: Float, input: InputState) {
        if (hitStop > 0f) { hitStop -= dt; return }
        if (state != GameState.PLAYING) endTimer += dt else time += dt

        val control = if (state == GameState.PLAYING) input else IDLE_INPUT
        player.update(dt, control, level)
        val p = player.box
        if (player.evJumped) listener?.onJump(p.cx, p.bottom)
        if (player.evLanded > 0f) listener?.onLand(p.cx, p.bottom, player.evLanded)
        if (player.evStep) listener?.onStep(p.cx, p.bottom)
        if (player.evAttackStart) listener?.onAttackStart(player.facing)
        if (player.evClimbStart) listener?.onClimbStart(p.cx, p.cy)
        updateChains(dt)

        if (state == GameState.PLAYING) {
            if (p.bottom > killY) { fallIntoPit(); return }
            updateAttacks(dt)
            checkSpikes()
            updateBugs(dt)
            collectCommits()
            checkFinish()
            updateSafeSpot()
        } else {
            bugs.forEach { it.update(dt, level) }
        }
        camera.follow(p.cx + player.facing * 36f, p.cy, dt)
    }

    private fun updateChains(dt: Float) {
        val p = player.box
        val col = Math.floor((p.cx / Config.TILE).toDouble()).toInt()
        val row = Math.floor((p.cy / Config.TILE).toDouble()).toInt()
        if (Collision.overlaps(level, Box(p.cx - 4f, p.y + 8f, 8f, p.h - 16f), Tile.CLIMB)) {
            chains.push(col, row, player.vx * Config.CHAIN_PUSH * dt)
            if (player.evClimbStart) chains.push(col, row, player.facing * 25f)   // схватился: качнуло
        }
        if (player.evJumped && player.vx != 0f) chains.push(col, row, player.vx * 0.15f)   // оттолкнулся от цепи
        chains.update(dt)
    }

    fun chainOffsetAtHero(): Float {
        if (!player.climbing) return 0f
        val col = Math.floor((player.box.cx / Config.TILE).toDouble()).toInt()
        return chains.offsetAt(col, player.box.cy / Config.TILE)
    }

    //  удары и стрелы
    private fun updateAttacks(dt: Float) {
        val p = player.box
        if (player.strikeActive) {
            val reachX = if (player.facing > 0) p.cx else p.cx - Config.SWORD_REACH
            val sword = Box(reachX, p.y - Config.SWORD_UP, Config.SWORD_REACH, p.h + Config.SWORD_UP)
            for (b in bugs) if (b.alive && b.lastSwing != player.swingId && sword.intersects(b.box)) {
                b.lastSwing = player.swingId                    // один взмах ранит одного бага один раз
                hitBug(b, Config.SWORD_DAMAGE)
                listener?.onSwordHit(b.box.cx, b.box.cy); hitStop = Config.HIT_STOP_HIT
            }
            breakBlocksIn(sword, true)
        }
        if (player.evRelease) {
            val ax = p.cx + player.facing * 20f
            val ay = p.bottom - 30f
            arrows.add(Arrow(ax, ay, player.facing))
            listener?.onArrowShot(ax, ay, player.facing)
        }
        val it = arrows.iterator()
        while (it.hasNext()) {
            val a = it.next()
            val step = Config.ARROW_SPEED * dt
            a.box.x += a.dir * step
            a.travelled += step
            var stop = a.travelled >= Config.ARROW_RANGE
            for (b in bugs) if (b.alive && a.box.intersects(b.box)) {
                hitBug(b, Config.ARROW_DAMAGE); listener?.onArrowHit(b.box.cx, b.box.cy); stop = true
            }
            if (breakBlocksIn(a.box, false)) stop = true
            else if (touchesSolid(a.box)) { listener?.onArrowHit(a.box.cx + a.dir * 9f, a.box.cy); stop = true }
            if (stop) { a.alive = false; it.remove() }
        }
    }

    private fun touchesSolid(b: Box): Boolean {
        val t = Config.TILE
        for (c in floor(b.x / t).toInt()..floor((b.right - 0.01f) / t).toInt())
            for (r in floor(b.y / t).toInt()..floor((b.bottom - 0.01f) / t).toInt())
                if (level.isSolid(c, r)) return true
        return false
    }

    private fun breakBlocksIn(b: Box, sword: Boolean): Boolean {
        val t = Config.TILE
        var broken = false
        for (c in floor(b.x / t).toInt()..floor((b.right - 0.01f) / t).toInt())
            for (r in floor(b.y / t).toInt()..floor((b.bottom - 0.01f) / t).toInt())
                if (level.breakTile(c, r)) {
                    broken = true
                    listener?.onBlockBroken(c, r)
                    hitStop = maxOf(hitStop, Config.HIT_STOP_HIT)
                }
        return broken
    }

    private fun hitBug(b: Bug, amount: Int) {
        if (b.damage(amount)) {
            score += Config.BUG_SCORE
            listener?.onBugKilled(b.box.cx, b.box.cy)
        }
    }

    //  опасности
    private fun checkSpikes() {
        if (player.invuln > 0f) return
        val p = player.box
        val t = Config.TILE
        for (c in floor(p.x / t).toInt()..floor((p.right - 0.01f) / t).toInt())
            for (r in floor(p.y / t).toInt()..floor((p.bottom - 0.01f) / t).toInt())
                if (level.tileAt(c, r) == Tile.SPIKES && p.intersects(c * t + 4f, r * t + 20f, t - 8f, 20f)) {
                    damage(0, Config.SPIKE_DAMAGE); return
                }
    }

    private fun updateBugs(dt: Float) {
        for (b in bugs) {
            b.update(dt, level)
            if (!b.alive || player.invuln > 0f || !player.box.intersects(b.box)) continue
            val p = player.box
            if (player.vy > 60f && p.bottom - b.box.y < 22f) {
                hitBug(b, Config.STOMP_DAMAGE); player.bounce(); hitStop = Config.HIT_STOP_HIT   // прыжок на голову
            } else {
                damage(if (p.cx >= b.box.cx) 1 else -1, Config.BUG_DAMAGE)
            }
            if (state != GameState.PLAYING) return
        }
    }

    private fun damage(fromDir: Int, amount: Int) {
        hp = (hp - amount).coerceAtLeast(0)
        damageTaken++
        val p = player.box
        listener?.onHurt(p.cx, p.cy)
        hitStop = Config.HIT_STOP_HURT
        if (hp <= 0) {
            state = GameState.DEAD
            player.hurt(fromDir)
            listener?.onDeath(p.cx, p.cy)
        } else {
            player.hurt(if (fromDir == 0) -player.facing else fromDir)
        }
    }

    private fun fallIntoPit() {
        hp = (hp - Config.FALL_DAMAGE).coerceAtLeast(0)
        damageTaken++
        val p = player.box
        listener?.onFall(p.cx, p.bottom)
        if (hp <= 0) {
            state = GameState.DEAD
            listener?.onDeath(p.cx, p.cy)
            return
        }
        player.respawn(safeX, safeFeetY)
        camera.snapTo(safeX, safeFeetY - 60f)
        hitStop = Config.HIT_STOP_HURT
    }

    //  предметы, финиш
    private fun collectCommits() {
        for (c in commits) if (!c.taken && player.box.intersects(c.box)) {
            c.taken = true
            commitsTaken++
            score += Config.COMMIT_SCORE
            listener?.onCommit(c.cx, c.cy)
        }
    }

    private fun checkFinish() {
        if (!player.box.intersects(finishBox)) return
        state = GameState.WON
        score += hp * Config.HP_SCORE_MAX / Config.MAX_HP
        listener?.onWin(finishBox.cx, finishBox.bottom)
    }

    private fun updateSafeSpot() {
        if (!player.onGround || player.invuln > 0f) return
        val p = player.box
        val t = Config.TILE
        val col = floor(p.cx / t).toInt()
        val below = floor((p.bottom + 1f) / t).toInt()
        val row = below - 1
        for (c in col - 1..col + 1) {
            if (!level.isSolid(c, below) || level.tileAt(c, row) == Tile.SPIKES) return
        }
        if (bugs.any { it.alive && abs(it.box.cx - p.cx) < 90f && abs(it.box.cy - p.cy) < 60f }) return
        safeX = p.cx
        safeFeetY = p.bottom
    }

    private companion object {
        val IDLE_INPUT = InputState()
    }
}
