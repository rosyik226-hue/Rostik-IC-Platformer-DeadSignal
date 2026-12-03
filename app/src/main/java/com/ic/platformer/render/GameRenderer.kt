package com.ic.platformer.render

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.Typeface
import com.ic.platformer.fx.FxDirector
import com.ic.platformer.logic.ChainSway
import com.ic.platformer.logic.Config
import com.ic.platformer.logic.Game
import com.ic.platformer.logic.GameState
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.logic.Level
import com.ic.platformer.logic.Player
import com.ic.platformer.logic.PlayerState
import com.ic.platformer.logic.Tile
import com.ic.platformer.render.hud.EnemyHpBarRenderer
import com.ic.platformer.render.hud.HpBarRenderer
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

class GameRenderer(private val res: Resources, private val hero: HeroKind) {
    private val sprites = HeroSprites(res, hero)

    private var level: Level? = null
    private var theme = Theme.PRISON
    private lateinit var tex: TextureFactory
    private lateinit var decor: Decor
    private lateinit var gradient: Bitmap
    private lateinit var wallLayer: Bitmap
    private lateinit var pillarLayer: Bitmap
    private lateinit var fogBand: Bitmap
    private lateinit var spikesTex: Bitmap
    private lateinit var chainTex: Bitmap
    private lateinit var crateTex: List<Bitmap>
    private lateinit var bugFrames: List<Bitmap>
    private lateinit var coinIcon: Bitmap

    // буферы
    private var bufW = 0
    private var buffer: Bitmap? = null
    private var sceneCanvas: Canvas? = null
    private var lightmap: Bitmap? = null
    private var lightCanvas: Canvas? = null
    private var vignette: Bitmap? = null

    private val paint = Paint()
    private val textPaint = Paint().apply {
        isAntiAlias = false
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    private val addPaint = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD) }
    private val mulPaint = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY) }
    private val blitPaint = Paint().apply { isFilterBitmap = false }       // без сглаживания: крупные пиксели
    private val flashPaint = Paint().apply { colorFilter = PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP) }
    private val ghostPaint = Paint().apply { alpha = 110 }
    private val path = Path()
    private val rect = Rect()
    private val dst = Rect()

    // источники света этого кадра
    private val maxLights = 96
    private val lightX = FloatArray(maxLights)
    private val lightY = FloatArray(maxLights)
    private val lightR = FloatArray(maxLights)
    private val lightC = IntArray(maxLights)
    private val lightA = IntArray(maxLights)
    private var lightCount = 0

    private var camX = 0
    private var camY = 0
    private var shakeX = 0
    private var shakeY = 0

    /** Подготовка под уровень: текстуры рисуются один раз. */
    private fun prepare(l: Level) {
        level = l
        theme = Theme.of(l.theme)
        tex = TextureFactory(theme)
        tex.warmUp()
        decor = Decor(l, theme)
        gradient = tex.gradient()
        wallLayer = tex.wallLayer()
        pillarLayer = tex.pillarLayer()
        fogBand = tex.fogBand()
        spikesTex = tex.spikes()
        chainTex = tex.chain()
        crateTex = listOf(tex.crate(0), tex.crate(1))
        bugFrames = PixelArt.bugFrames()
        coinIcon = PixelArt.coinIcon()
    }

    private fun ensureBuffers(targetW: Int, targetH: Int, game: Game) {
        val w = (Math.round(Config.VIEW_HEIGHT * targetW / targetH.toFloat()) / 2 * 2).coerceIn(560, 860)
        if (w == bufW && buffer != null) return
        bufW = w
        val b = Bitmap.createBitmap(w, 360, Bitmap.Config.ARGB_8888)
        buffer = b; sceneCanvas = Canvas(b)
        val lm = Bitmap.createBitmap(w, 360, Bitmap.Config.ARGB_8888)
        lightmap = lm; lightCanvas = Canvas(lm)
        vignette = tex.vignette(w, 360)
        game.setViewWidth(w.toFloat())
    }

    //  главный метод
    fun draw(target: Canvas, targetW: Int, targetH: Int, game: Game, fx: FxDirector, time: Float) {
        if (level !== game.level) prepare(game.level)
        ensureBuffers(targetW, targetH, game)
        val c = sceneCanvas ?: return
        camX = Math.round(game.camera.x)
        camY = Math.round(game.camera.y)
        shakeX = fx.shake.offsetX
        shakeY = fx.shake.offsetY
        lightCount = 0

        drawBackdrop(c, time)

        c.save()
        c.translate((-camX + shakeX).toFloat(), (-camY + shakeY).toFloat())
        drawLiquid(c, game.level, time)
        drawTorchBrackets(c)
        drawTiles(c, game.level, game.chains)
        drawFlagPole(c, game.level)
        drawBugs(c, game, time)
        drawHero(c, game, time)
        c.restore()

        collectLights(game, time)
        applyLighting(c)

        c.save()
        c.translate((-camX + shakeX).toFloat(), (-camY + shakeY).toFloat())
        drawEmissive(c, game, fx, time)
        c.restore()

        drawAtmosphere(c, time)
        vignette?.let { c.drawBitmap(it, 0f, 0f, null) }
        drawFlashes(c, game, fx)
        drawHud(c, game, time)

        dst.set(0, 0, targetW, targetH)
        target.drawBitmap(buffer!!, null, dst, blitPaint)
    }

    private fun mixColor(a: Int, b: Int, k: Float) = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * k).toInt(),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * k).toInt(),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * k).toInt(),
    )

    //  фон
    private fun parallax(c: Canvas, bmp: Bitmap, factor: Float, p: Paint? = null) {
        val bw = bmp.width
        val bh = bmp.height
        var x0 = -((camX * factor).toInt() % bw) + shakeX
        if (x0 > 0) x0 -= bw
        var y0 = -((camY * factor).toInt() % bh) + shakeY
        if (y0 > 0) y0 -= bh
        var y = y0
        while (y < 360) {
            var x = x0
            while (x < bufW) {
                c.drawBitmap(bmp, x.toFloat(), y.toFloat(), p)
                x += bw
            }
            y += bh
        }
    }

    private fun drawBackdrop(c: Canvas, time: Float) {
        dst.set(0, 0, bufW, 360)
        c.drawBitmap(gradient, null, dst, null)
        // далёкое свечение за стеной
        val glowX = bufW * 0.72f - camX * 0.08f
        glow(c, glowX, 120f - camY * 0.08f, 240f, theme.ray, 70)
        parallax(c, wallLayer, 0.3f)
        parallax(c, pillarLayer, 0.55f)
    }

    private fun glow(c: Canvas, x: Float, y: Float, r: Float, color: Int, a: Int) {
        addPaint.alpha = a
        dst.set((x - r).toInt(), (y - r).toInt(), (x + r).toInt(), (y + r).toInt())
        c.drawBitmap(tex.light(color), null, dst, addPaint)
    }

    // - мир
    private fun isPit(l: Level, col: Int) = !l.isSolid(col, l.height - 2) && !l.isSolid(col, l.height - 1)

    private fun drawLiquid(c: Canvas, l: Level, time: Float) {
        val t = Config.TILE
        val first = ((camX / t).toInt() - 1).coerceAtLeast(0)
        val last = (((camX + bufW) / t).toInt() + 1).coerceAtMost(l.width - 1)
        val top = (l.height - 2) * t + 14f
        for (col in first..last) {
            if (!isPit(l, col)) continue
            val x = col * t
            paint.color = theme.liquidDeep
            c.drawRect(x, top, x + t, 360f, paint)
            // слои глубины: чем ближе к поверхности, тем ярче
            paint.color = mixColor(theme.liquidDeep, theme.liquidTop, 0.32f)
            c.drawRect(x, top, x + t, top + 26f, paint)
            paint.color = mixColor(theme.liquidDeep, theme.liquidTop, 0.6f)
            c.drawRect(x, top, x + t, top + 10f, paint)
            // волнистая поверхность
            for (k in 0 until 8) {
                val wx = x + k * 5f
                val off = sin(time * 2.2f + wx * 0.16f) * 2f
                paint.color = theme.liquidTop
                c.drawRect(wx, top + off, wx + 5f, top + off + 3f, paint)
                paint.color = Color.argb(120, 255, 255, 255)
                if ((k + col) % 3 == 0) c.drawRect(wx, top + off, wx + 5f, top + off + 1f, paint)
            }
        }
    }

    private fun drawTorchBrackets(c: Canvas) {
        for (tc in decor.torches) {
            if (tc.x < camX - 20 || tc.x > camX + bufW + 20) continue
            val x = tc.x.toInt(); val y = tc.y.toInt()
            paint.color = Color.rgb(58, 52, 60)
            c.drawRect((x - 2).toFloat(), (y + 2).toFloat(), (x + 2).toFloat(), (y + 14).toFloat(), paint)
            c.drawRect((x - 5).toFloat(), y.toFloat(), (x + 5).toFloat(), (y + 3).toFloat(), paint)
            paint.color = Color.rgb(110, 100, 104)
            c.drawRect((x - 5).toFloat(), y.toFloat(), (x + 5).toFloat(), (y + 1).toFloat(), paint)
            paint.color = Color.rgb(40, 30, 28)
            c.drawRect((x - 4).toFloat(), (y - 6).toFloat(), (x + 4).toFloat(), y.toFloat(), paint)
        }
    }

    private fun drawTiles(c: Canvas, l: Level, chains: ChainSway) {
        val t = Config.TILE
        val first = ((camX / t).toInt() - 1).coerceAtLeast(0)
        val last = (((camX + bufW) / t).toInt() + 1).coerceAtMost(l.width - 1)
        val firstRow = ((camY / t).toInt() - 1).coerceAtLeast(0)
        val lastRow = (((camY + 360) / t).toInt() + 1).coerceAtMost(l.height - 1)
        for (row in firstRow..lastRow) {
            for (col in first..last) {
                when (l.tileAt(col, row)) {
                    Tile.CLIMB -> drawChain(c, chains, col, row)
                    Tile.SOLID -> {
                        var mask = 0
                        if (!l.isSolid(col, row - 1)) mask = mask or 1
                        if (row + 1 < l.height && !l.isSolid(col, row + 1)) mask = mask or 2
                        if (col > 0 && !l.isSolid(col - 1, row)) mask = mask or 4
                        if (col < l.width - 1 && !l.isSolid(col + 1, row)) mask = mask or 8
                        val v = (col * 7 + row * 13) % 3
                        c.drawBitmap(tex.stoneTile(mask, v), col * t, row * t, null)
                    }
                    Tile.BREAKABLE -> c.drawBitmap(crateTex[(col + row) and 1], col * t, row * t, null)
                    Tile.SPIKES -> c.drawBitmap(spikesTex, col * t, row * t, null)
                    Tile.EMPTY -> Unit
                }
            }
        }
    }

    private fun drawChain(c: Canvas, chains: ChainSway, col: Int, row: Int) {
        val t = Config.TILE.toInt()
        for (k in 0 until 4) {
            val off = Math.round(chains.offsetAt(col, row + (k + 0.5f) / 4f))
            rect.set(0, k * 10, 40, k * 10 + 10)
            dst.set(col * t + off, row * t + k * 10, col * t + off + 40, row * t + k * 10 + 10)
            c.drawBitmap(chainTex, rect, dst, null)
        }
    }

    private fun drawFlagPole(c: Canvas, l: Level) {
        val f = l.finish
        val x = ((f.col + 0.5f) * Config.TILE).toInt()
        val bottom = ((f.row + 1) * Config.TILE).toInt()
        paint.color = Color.rgb(60, 66, 80)
        c.drawRect((x - 8).toFloat(), (bottom - 6).toFloat(), (x + 8).toFloat(), bottom.toFloat(), paint)
        paint.color = Color.rgb(190, 198, 214)
        c.drawRect((x - 1).toFloat(), (bottom - 78).toFloat(), (x + 1).toFloat(), (bottom - 6).toFloat(), paint)
        paint.color = Color.rgb(255, 255, 255)
        c.drawRect((x - 2).toFloat(), (bottom - 80).toFloat(), (x + 2).toFloat(), (bottom - 77).toFloat(), paint)
    }

    private fun drawBugs(c: Canvas, game: Game, time: Float) {
        for (b in game.bugs) {
            val bx = b.box
            if (bx.right < camX - 20 || bx.x > camX + bufW + 20) continue
            if (!b.alive && b.deadTime > 0.35f) continue
            val frame = bugFrames[((b.walkTime * 6f).toInt()) and 1]
            val squash = if (b.alive) 0f else min(1f, b.deadTime / 0.25f)
            val h = (Config.BUG_H * (1f - squash * 0.8f)).toInt()
            val left = bx.x.toInt()
            val bottom = bx.bottom.toInt()
            paint.alpha = if (b.alive) 255 else ((1f - b.deadTime / 0.35f) * 255f).toInt().coerceIn(0, 255)
            if (b.dir >= 0) {
                dst.set(left, bottom - h, left + Config.BUG_W.toInt(), bottom)
                c.drawBitmap(frame, null, dst, paint)
            } else {
                c.save()
                c.translate(bx.cx, 0f)
                c.scale(-1f, 1f)
                dst.set(-(Config.BUG_W / 2).toInt(), bottom - h, (Config.BUG_W / 2).toInt(), bottom)
                c.drawBitmap(frame, null, dst, paint)
                c.restore()
            }
            paint.alpha = 255
            if (b.alive) EnemyHpBarRenderer.draw(c, paint, bx.cx, bx.y - 8f, b.hp, b.maxHp)
        }
    }

    //  герой
    private fun drawHero(c: Canvas, game: Game, time: Float) {
        val p = game.player
        var anim = AnimId.IDLE
        var frame = 0
        when (p.state) {
            PlayerState.IDLE -> { anim = AnimId.IDLE; frame = (p.stateTime * sprites.spec(AnimId.IDLE).fps).toInt() % sprites.spec(AnimId.IDLE).frames }
            PlayerState.RUN -> { anim = AnimId.WALK; frame = (p.stateTime * sprites.spec(AnimId.WALK).fps).toInt() % sprites.spec(AnimId.WALK).frames }
            PlayerState.JUMP -> { anim = AnimId.JUMP; frame = 6 + ((1f - (-p.vy / Config.JUMP_SPEED).coerceIn(0f, 1f)) * 3.99f).toInt() }
            PlayerState.FALL -> { anim = AnimId.JUMP; frame = 10 + (p.vy / 520f * 4.99f).toInt().coerceIn(0, 4) }
            PlayerState.ATTACK -> {
                anim = AnimId.ATTACK
                val s = sprites.spec(AnimId.ATTACK)
                frame = (p.attackTime / hero.attackDuration * s.frames).toInt().coerceIn(0, s.frames - 1)
            }
            PlayerState.HURT -> { anim = AnimId.JUMP; frame = 11 }
            PlayerState.CLIMB -> {
                anim = AnimId.CLIMB
                val s = sprites.spec(AnimId.CLIMB)
                val idx = (p.climbAnim * s.fps).toInt() % s.frames
                frame = if (p.climbDir > 0) s.frames - 1 - idx else idx      // вниз: те же кадры в обратную сторону
            }
        }
        if ((p.state == PlayerState.IDLE || p.state == PlayerState.RUN) && p.landTimer > 0f) {
            anim = AnimId.JUMP
            frame = 15 + ((0.14f - p.landTimer) / 0.14f * 2.99f).toInt().coerceIn(0, 2)
        }
        val flash = p.hurtTime > Config.HURT_TIME - 0.12f || (game.state == GameState.DEAD && p.hurtTime > 0f)
        val ghost = p.invuln > 0f && p.hurtTime <= 0f && ((time * 18f).toInt() and 1) == 0
        val pnt: Paint? = if (flash) flashPaint else if (ghost) ghostPaint else null
        // небольшая тень под ногами
        paint.color = Color.argb(70, 0, 0, 0)
        c.drawRect(p.box.cx - 12f, p.box.bottom - 1f, p.box.cx + 12f, p.box.bottom + 1f, paint)
        sprites.draw(c, anim, frame, Math.round(p.box.cx + game.chainOffsetAtHero()), Math.round(p.box.bottom), if (anim == AnimId.CLIMB) 1 else p.facing, pnt)
    }

    //  свет
    private fun addLight(wx: Float, wy: Float, r: Float, color: Int, a: Int) {
        if (lightCount >= maxLights) return
        val bx = wx - camX + shakeX
        val by = wy - camY + shakeY
        if (bx < -r || bx > bufW + r || by < -r || by > 360 + r) return
        lightX[lightCount] = bx; lightY[lightCount] = by; lightR[lightCount] = r; lightC[lightCount] = color; lightA[lightCount] = a
        lightCount++
    }

    private fun collectLights(game: Game, time: Float) {
        val l = game.level
        val p = game.player
        // факелы с мерцанием
        for (tc in decor.torches) {
            val flick = sin(time * 9f + tc.phase) * 5f + sin(time * 23f + tc.phase * 2f) * 3f
            addLight(tc.x, tc.y - 4f, 215f + flick, theme.torch, 255)
        }
        // фонарь героя
        addLight(p.box.cx, p.box.cy - 6f, 115f, Color.rgb(255, 232, 190), 150)
        if (p.strikeActive) addLight(p.box.cx + p.facing * 34f, p.box.cy - 20f, 120f, Color.rgb(120, 240, 255), 235)
        if (p.evRelease || (hero.style.name == "RANGED" && p.attackTime > hero.strikeStart - 0.05f && p.attackTime < hero.strikeStart + 0.15f))
            addLight(p.box.cx + p.facing * 24f, p.box.cy - 10f, 70f, Color.rgb(255, 120, 180), 200)
        // коммиты, баги, финиш, стрелы
        for (cm in game.commits) if (!cm.taken) addLight(cm.cx, cm.cy, 30f, Color.rgb(255, 200, 70), 190)
        for (b in game.bugs) if (b.alive) addLight(b.box.cx + b.dir * 8f, b.box.cy - 4f, 28f, Color.rgb(255, 60, 60), 150)
        val f = l.finish
        addLight((f.col + 0.5f) * Config.TILE + 10f, f.row * Config.TILE - 10f, 130f, Color.rgb(90, 255, 160), 235)
        for (a in game.arrows) addLight(a.box.cx, a.box.cy, 40f, Color.rgb(255, 120, 180), 200)
        // лава и вода в пропастях
        val t = Config.TILE
        val first = ((camX / t).toInt() - 1).coerceAtLeast(0)
        val last = (((camX + bufW) / t).toInt() + 1).coerceAtMost(l.width - 1)
        for (col in first..last) if (isPit(l, col) && col % 2 == 0) addLight((col + 1) * t, (l.height - 2) * t + 16f, 125f, theme.liquidGlow, 240)
    }

    private fun applyLighting(c: Canvas) {
        val lc = lightCanvas ?: return
        lc.drawColor(theme.ambient)
        for (i in 0 until lightCount) {
            addPaint.alpha = lightA[i]
            val r = lightR[i]
            dst.set((lightX[i] - r).toInt(), (lightY[i] - r).toInt(), (lightX[i] + r).toInt(), (lightY[i] + r).toInt())
            lc.drawBitmap(tex.light(lightC[i]), null, dst, addPaint)
        }
        c.drawBitmap(lightmap!!, 0f, 0f, mulPaint)
    }

    //  светящееся поверх света
    private fun drawEmissive(c: Canvas, game: Game, fx: FxDirector, time: Float) {
        val l = game.level
        val t = Config.TILE

        // лава и вода светятся
        val first = ((camX / t).toInt() - 1).coerceAtLeast(0)
        val last = (((camX + bufW) / t).toInt() + 1).coerceAtMost(l.width - 1)
        for (col in first..last) if (isPit(l, col)) {
            val top = (l.height - 2) * t + 14f
            addPaint.color = Color.argb(if (theme.name == "crypt") 150 else 70, Color.red(theme.liquidTop), Color.green(theme.liquidTop), Color.blue(theme.liquidTop))
            c.drawRect(col * t, top, col * t + t, top + 30f, addPaint)
            for (k in 0 until 8) {
                val wx = col * t + k * 5f
                val off = sin(time * 2.2f + wx * 0.16f) * 2f
                paint.color = Color.argb(if (theme.name == "crypt") 230 else 150, Color.red(theme.liquidTop), Color.green(theme.liquidTop), Color.blue(theme.liquidTop))
                c.drawRect(wx, top + off, wx + 5f, top + off + 2f, paint)
            }
        }

        // пламя факелов
        for (tc in decor.torches) {
            if (tc.x < camX - 20 || tc.x > camX + bufW + 20) continue
            val x = tc.x; val y = tc.y
            val fl = sin(time * 14f + tc.phase) * 1.5f
            paint.color = Color.argb(255, Color.red(theme.torch), Color.green(theme.torch), Color.blue(theme.torch))
            c.drawRect(x - 3f, y - 12f + fl, x + 3f, y - 5f, paint)
            c.drawRect(x - 2f, y - 15f + fl, x + 2f, y - 11f, paint)
            paint.color = Color.rgb(255, 245, 190)
            c.drawRect(x - 1f, y - 11f + fl, x + 1f, y - 6f, paint)
            glow(c, x, y - 8f, 36f, theme.torch, 170)
        }

        // монеты-коммиты: вращаются и светятся
        for (cm in game.commits) {
            if (cm.taken || cm.cx < camX - 20 || cm.cx > camX + bufW + 20) continue
            val bob = sin(time * 3f + cm.cx * 0.05f) * 2f
            val spin = Math.abs(Math.cos((time * 2.6f + cm.cx * 0.03f).toDouble())).toFloat()
            val w = 3f + 7f * spin
            val cy = cm.cy + bob
            paint.color = Color.rgb(120, 76, 0)
            c.drawRect(cm.cx - w - 1f, cy - 11f, cm.cx + w + 1f, cy + 11f, paint)
            paint.color = Color.rgb(255, 205, 60)
            c.drawRect(cm.cx - w, cy - 10f, cm.cx + w, cy + 10f, paint)
            paint.color = Color.rgb(255, 245, 170)
            c.drawRect(cm.cx - w + 1f, cy - 8f, cm.cx - w + 1f + min(w, 3f), cy + 4f, paint)
            glow(c, cm.cx, cy, 18f, Color.rgb(255, 190, 60), 150)
        }

        // глаза багов
        for (b in game.bugs) if (b.alive) {
            val ex = b.box.cx + b.dir * 10f
            glow(c, ex, b.box.cy - 3f, 9f, Color.rgb(255, 80, 60), 220)
        }

        // флаг Deploy
        val f = l.finish
        val fx0 = (f.col + 0.5f) * t + 2f
        val fy0 = (f.row + 1) * t - 78f
        for (i in 0 until 14) {
            val off = sin(time * 5f + i * 0.45f) * 2.2f * (i / 14f + 0.2f)
            paint.color = if (i % 5 == 0) Color.rgb(160, 255, 200) else Color.rgb(60, 220, 130)
            c.drawRect(fx0 + i * 2f, fy0 + off, fx0 + i * 2f + 2f, fy0 + off + 22f, paint)
        }
        glow(c, fx0 + 14f, fy0 + 12f, 56f, Color.rgb(90, 255, 160), 130)

        // стрелы девочки
        for (a in game.arrows) {
            val dirx = a.dir.toFloat()
            for (k in 0 until 8) {
                paint.color = Color.argb(255 - k * 28, 255, 120, 190)
                c.drawRect(a.box.cx - dirx * k * 4f - 2f, a.box.cy - 1f, a.box.cx - dirx * k * 4f + 2f, a.box.cy + 1f, paint)
            }
            paint.color = Color.WHITE
            c.drawRect(a.box.cx + dirx * 6f - 2f, a.box.cy - 1f, a.box.cx + dirx * 6f + 2f, a.box.cy + 1f, paint)
            glow(c, a.box.cx, a.box.cy, 20f, Color.rgb(255, 110, 180), 200)
        }

        // частицы
        val ps = fx.particles
        for (i in 0 until ps.capacity) {
            if (ps.life[i] <= 0f) continue
            val k = ps.life[i] / ps.maxLife[i]
            val a = (min(1f, k * 2f) * Color.alpha(ps.color[i])).toInt()
            val sz = ps.size[i] * (if (ps.glow[i]) 0.6f + 0.4f * k else 1f)
            if (ps.x[i] < camX - 8 || ps.x[i] > camX + bufW + 8) continue
            val px = Math.round(ps.x[i]).toFloat(); val py = Math.round(ps.y[i]).toFloat()
            if (ps.glow[i]) {
                addPaint.color = Color.argb(a, Color.red(ps.color[i]), Color.green(ps.color[i]), Color.blue(ps.color[i]))
                c.drawRect(px, py, px + sz, py + sz, addPaint)
            } else {
                paint.color = Color.argb(a, Color.red(ps.color[i]), Color.green(ps.color[i]), Color.blue(ps.color[i]))
                c.drawRect(px, py, px + sz, py + sz, paint)
            }
        }
    }

    //  туман и лучи
    private fun drawAtmosphere(c: Canvas, time: Float) {
        // световые лучи из арок
        for (i in 0 until 3) {
            val bx = ((i * 330 + 120) - (camX * 0.5f).toInt() % 990 + 990) % 990 - 150
            path.reset()
            path.moveTo(bx.toFloat(), 0f)
            path.lineTo(bx + 46f, 0f)
            path.lineTo(bx - 70f, 290f)
            path.lineTo(bx - 150f, 290f)
            path.close()
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(20, Color.red(theme.ray), Color.green(theme.ray), Color.blue(theme.ray))
            c.drawPath(path, paint)
        }
        // два слоя тумана, плывущих с разной скоростью
        val groundY = level!!.height * Config.TILE.toInt() - camY
        ghostFog(c, 0.35f, groundY - 64 + shakeY, 7f, time, 70)
        ghostFog(c, 0.7f, groundY - 92 + shakeY, 13f, time, 42)
    }

    private val fogPaint = Paint()
    private fun ghostFog(c: Canvas, factor: Float, y: Int, speed: Float, time: Float, a: Int) {
        fogPaint.alpha = a
        val bw = fogBand.width
        var x = -(((camX * factor) + time * speed).toInt() % bw)
        while (x < bufW) {
            c.drawBitmap(fogBand, x.toFloat(), y.toFloat(), fogPaint)
            x += bw
        }
    }

    //  вспышки, интерфейс
    private fun drawFlashes(c: Canvas, game: Game, fx: FxDirector) {
        if (fx.hurtFlash > 0f) {
            paint.color = Color.argb((fx.hurtFlash * 70f).toInt(), 200, 16, 30)
            c.drawRect(0f, 0f, bufW.toFloat(), 360f, paint)
        }
        if (fx.whiteFlash > 0f) {
            paint.color = Color.argb((fx.whiteFlash * 60f).toInt(), 255, 255, 255)
            c.drawRect(0f, 0f, bufW.toFloat(), 360f, paint)
        }
        // появление уровня из темноты и затемнение при гибели
        val fadeIn = (1f - game.time / 0.9f).coerceIn(0f, 1f)
        val fadeOut = if (game.state == GameState.DEAD) (game.endTimer * 0.9f).coerceIn(0f, 0.75f) else 0f
        val black = maxOf(fadeIn, fadeOut)
        if (black > 0f) {
            paint.color = Color.argb((black * 255f).toInt(), 0, 0, 0)
            c.drawRect(0f, 0f, bufW.toFloat(), 360f, paint)
        }
    }

    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, align: Paint.Align = Paint.Align.LEFT, a: Int = 255) {
        textPaint.textSize = size
        textPaint.textAlign = align
        textPaint.color = Color.argb(a * 160 / 255, 0, 0, 0)
        c.drawText(s, x + 1f, y + 1f, textPaint)
        textPaint.color = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        c.drawText(s, x, y, textPaint)
    }

    private fun drawHud(c: Canvas, game: Game, time: Float) {
        // полоска здоровья
        HpBarRenderer.draw(c, paint, 12, 12, game.hp, game.maxHp, time)
        text(c, "HP ${game.hp}", 12f + HpBarRenderer.WIDTH + 8f, 21f, 11f, Color.rgb(200, 235, 240))
        // коммиты и очки
        dst.set(10, 32, 26, 48)
        c.drawBitmap(coinIcon, null, dst, null)
        text(c, "${game.commitsTaken}/${game.commitsTotal}", 31f, 45f, 13f, Color.rgb(255, 224, 120))
        text(c, "${game.score}", bufW - 12f, 22f, 15f, Color.rgb(230, 235, 245), Paint.Align.RIGHT)

        // заставка «биома» в начале уровня
        val t = game.time
        if (t < 3.4f) {
            val a = (if (t < 0.7f) t / 0.7f else if (t > 2.6f) (3.4f - t) / 0.8f else 1f).coerceIn(0f, 1f)
            val ai = (a * 255f).toInt()
            val lvl = level!!
            text(c, "УРОВЕНЬ ${lvl.id}", bufW / 2f, 96f, 11f, Color.rgb(170, 180, 200), Paint.Align.CENTER, ai)
            text(c, lvl.name.uppercase(), bufW / 2f, 124f, 28f, Color.rgb(245, 245, 250), Paint.Align.CENTER, ai)
            text(c, theme.title, bufW / 2f, 146f, 12f, theme.accent, Paint.Align.CENTER, ai)
        }
    }
}
