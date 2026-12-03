package com.ic.platformer.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import java.util.Random
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class TextureFactory(private val theme: Theme) {
    private val paint = Paint()
    private val stoneCache = HashMap<Int, Bitmap>()
    private val lightCache = HashMap<Int, Bitmap>()

    //  небольшие помощники
    private fun fill(c: Canvas, l: Int, t: Int, r: Int, b: Int, color: Int) {
        paint.color = color
        c.drawRect(l.toFloat(), t.toFloat(), r.toFloat(), b.toFloat(), paint)
    }

    private fun alpha(color: Int, a: Int) = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))

    private fun mix(a: Int, b: Int, k: Float) = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * k).toInt().coerceIn(0, 255),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * k).toInt().coerceIn(0, 255),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * k).toInt().coerceIn(0, 255),
    )

    private fun shade(color: Int, k: Float) = Color.rgb(
        (Color.red(color) * k).toInt().coerceIn(0, 255),
        (Color.green(color) * k).toInt().coerceIn(0, 255),
        (Color.blue(color) * k).toInt().coerceIn(0, 255),
    )

    private fun newBitmap(w: Int, h: Int) = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)

    fun warmUp() {
        for (mask in 0 until 16) for (variant in 0 until 3) stoneTile(mask, variant)
    }

    //  камень платформ

    fun stoneTile(mask: Int, variant: Int): Bitmap = stoneCache.getOrPut(mask * 8 + variant) { buildStone(mask, variant) }

    private fun buildStone(mask: Int, variant: Int): Bitmap {
        val bmp = newBitmap(40, 40)
        val c = Canvas(bmp)
        val rnd = Random(1000L * variant + mask * 31L + theme.name.hashCode())
        for (row in 0 until 4) {
            val y = row * 10
            var bx = if (row % 2 == 0) 0 else -10
            while (bx < 40) {
                val x0 = max(bx, 0)
                val x1 = min(bx + 20, 40)
                fill(c, x0, y, x1, y + 10, shade(theme.stone, 1f + rnd.nextFloat() * 0.2f - 0.1f))
                fill(c, x0, y, x1, y + 1, alpha(theme.stoneLight, 80))
                fill(c, x0, y + 9, x1, y + 10, alpha(theme.stoneDark, 170))
                if (bx >= 0) fill(c, bx, y, bx + 1, y + 10, theme.stoneDark)
                bx += 20
            }
        }
        repeat(18) {
            val x = rnd.nextInt(40); val y = rnd.nextInt(40)
            fill(c, x, y, x + 1, y + 1, if (rnd.nextBoolean()) alpha(theme.stoneLight, 90) else alpha(theme.stoneDark, 170))
        }
        if (variant == 1) {          // трещина
            var x = 9; var y = 5
            repeat(9) { fill(c, x, y, x + 1, y + 2, theme.stoneDark); x += if (it % 3 == 2) 0 else 1; y += 3 }
        }
        if (mask and 4 != 0) { fill(c, 0, 0, 2, 40, theme.stoneDark); fill(c, 2, 0, 3, 40, alpha(theme.stoneLight, 50)) }
        if (mask and 8 != 0) { fill(c, 38, 0, 40, 40, theme.stoneDark); fill(c, 37, 0, 38, 40, alpha(theme.stoneLight, 40)) }
        if (mask and 2 != 0) { fill(c, 0, 36, 40, 40, theme.stoneDark); fill(c, 0, 35, 40, 36, alpha(theme.stoneLight, 30)) }
        if (mask and 1 != 0) {
            fill(c, 0, 0, 40, 2, mix(theme.stoneLight, Color.WHITE, 0.18f))
            fill(c, 0, 2, 40, 4, alpha(Color.BLACK, 70))
            when (theme.name) {
                "citadel" -> {                       // голубая «схема» по краю
                    fill(c, 0, 3, 40, 4, alpha(theme.accent, 150))
                    var x = 3 + rnd.nextInt(5)
                    while (x < 38) { fill(c, x, 3, x + 2, 6, theme.accent); x += 8 + rnd.nextInt(6) }
                }
                "crypt" -> {                         // тлеющие трещины
                    repeat(4) { val x = rnd.nextInt(36); fill(c, x, 2, x + 2 + rnd.nextInt(3), 4, alpha(theme.accent, 200)) }
                }
                else -> {                            // мох
                    var x = 0
                    while (x < 40) {
                        val h = rnd.nextInt(4) + 1
                        if (rnd.nextInt(4) > 0) fill(c, x, 0, x + 3, h + 1, mix(theme.accent, Color.BLACK, rnd.nextFloat() * 0.45f))
                        x += 3
                    }
                    repeat(3) { val x = rnd.nextInt(38); fill(c, x, 3, x + 1, 3 + rnd.nextInt(6) + 3, alpha(theme.accent, 140)) }
                }
            }
        }
        return bmp
    }

    //  разрушаемый ящик
    fun crate(variant: Int): Bitmap {
        val bmp = newBitmap(40, 40)
        val c = Canvas(bmp)
        val rnd = Random(77L + variant)
        val wood = Color.rgb(150, 98, 46)
        for (i in 0 until 5) {
            fill(c, i * 8, 0, i * 8 + 8, 40, shade(wood, 0.9f + rnd.nextFloat() * 0.2f))
            fill(c, i * 8, 0, i * 8 + 1, 40, Color.rgb(78, 46, 20))
        }
        repeat(20) { val x = rnd.nextInt(40); val y = rnd.nextInt(40); fill(c, x, y, x + 1, y + 2, Color.rgb(100, 62, 28)) }
        val iron = Color.rgb(54, 56, 66)
        val ironLight = Color.rgb(112, 116, 130)
        fill(c, 0, 0, 40, 4, iron); fill(c, 0, 36, 40, 40, iron)
        fill(c, 0, 0, 4, 40, iron); fill(c, 36, 0, 40, 40, iron)
        fill(c, 0, 0, 40, 1, ironLight)
        for ((x, y) in listOf(5 to 5, 32 to 5, 5 to 32, 32 to 32)) fill(c, x, y, x + 3, y + 3, ironLight)
        // диагональная перекладина
        for (i in 0 until 28) fill(c, 5 + i, 5 + i, 8 + i, 7 + i, Color.rgb(96, 58, 26))
        if (variant == 1) for (i in 0 until 8) fill(c, 20 + i, 10 + i * 2, 22 + i, 12 + i * 2, Color.rgb(30, 18, 10))
        // тёплая «подсветка», чтобы ящик читался в темноте
        fill(c, 4, 4, 36, 5, alpha(Color.rgb(255, 190, 110), 90))
        return bmp
    }

    //  шипы
    fun spikes(): Bitmap {
        val bmp = newBitmap(40, 40)
        val c = Canvas(bmp)
        fill(c, 0, 34, 40, 40, Color.rgb(44, 46, 56))
        fill(c, 0, 34, 40, 35, Color.rgb(100, 104, 118))
        val path = Path()
        for (k in 0 until 3) {
            val x0 = 1f + k * 13f
            paint.style = Paint.Style.FILL
            path.reset(); path.moveTo(x0, 34f); path.lineTo(x0 + 6.5f, 6f); path.lineTo(x0 + 6.5f, 34f); path.close()
            paint.color = Color.rgb(200, 208, 222); c.drawPath(path, paint)
            path.reset(); path.moveTo(x0 + 6.5f, 6f); path.lineTo(x0 + 13f, 34f); path.lineTo(x0 + 6.5f, 34f); path.close()
            paint.color = Color.rgb(104, 112, 132); c.drawPath(path, paint)
            fill(c, (x0 + 6f).toInt(), 6, (x0 + 8f).toInt(), 9, Color.WHITE)
            fill(c, (x0 + 5f).toInt(), 30, (x0 + 8f).toInt(), 34, alpha(theme.accent, 110))
        }
        return bmp
    }

    //  цепи для лазания
    fun chain(): Bitmap {
        val bmp = newBitmap(40, 40)
        val c = Canvas(bmp)
        val steel = Color.rgb(112, 120, 138)
        val dark = Color.rgb(36, 40, 52)
        for (x in intArrayOf(13, 25)) {
            fill(c, x, 0, x + 3, 40, dark)
            fill(c, x, 0, x + 1, 40, steel)
            fill(c, x + 2, 0, x + 3, 40, alpha(theme.accent, 90))
        }
        for (y in intArrayOf(4, 14, 24, 34)) {
            fill(c, 13, y, 28, y + 3, dark)
            fill(c, 13, y, 28, y + 1, steel)
        }
        return bmp
    }

    //  фон

    fun gradient(): Bitmap {
        val bmp = newBitmap(4, 360)
        val px = IntArray(4 * 360)
        for (y in 0 until 360) {
            val col = mix(theme.bgTop, theme.bgBottom, y / 359f)
            for (x in 0 until 4) px[y * 4 + x] = col
        }
        bmp.setPixels(px, 0, 4, 0, 0, 4, 360)
        return bmp
    }

    fun wallLayer(): Bitmap {
        val w = 320
        val bmp = newBitmap(w, 360)
        val c = Canvas(bmp)
        val rnd = Random(5L + theme.name.hashCode())
        val brickW = 32; val brickH = 16
        for (row in 0 until 360 / brickH + 1) {
            var bx = if (row % 2 == 0) 0 else -brickW / 2
            while (bx < w) {
                val x0 = max(bx, 0); val x1 = min(bx + brickW, w)
                val k = 1f + rnd.nextFloat() * 0.22f - 0.11f
                fill(c, x0, row * brickH, x1, row * brickH + brickH, shade(theme.wall, k))
                fill(c, x0, row * brickH, x1, row * brickH + 1, alpha(Color.WHITE, 14))
                fill(c, x0, row * brickH + brickH - 1, x1, row * brickH + brickH, alpha(Color.BLACK, 70))
                if (bx >= 0) fill(c, bx, row * brickH, bx + 1, row * brickH + brickH, alpha(Color.BLACK, 70))
                bx += brickW
            }
        }
        // тёмные потёки сверху
        for (i in 0 until 12) {
            val x = rnd.nextInt(w); val len = 30 + rnd.nextInt(90)
            fill(c, x, 0, x + 2 + rnd.nextInt(3), len, alpha(Color.BLACK, 28))
        }
        // арочные проёмы: сначала светлая рамка, потом вырез
        val clear = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
        for (ax in intArrayOf(56, 200)) {
            val aw = 64
            fill(c, ax - 5, 128, ax + aw + 5, 300, alpha(theme.stoneLight, 60))
            paint.color = alpha(theme.stoneLight, 60); c.drawOval((ax - 5).toFloat(), 96f, (ax + aw + 5).toFloat(), 160f, paint)
            c.drawRect(ax.toFloat(), 128f, (ax + aw).toFloat(), 300f, clear)
            c.drawOval(ax.toFloat(), 100f, (ax + aw).toFloat(), 156f, clear)
        }
        return bmp
    }

    fun pillarLayer(): Bitmap {
        val w = 360
        val bmp = newBitmap(w, 360)
        val c = Canvas(bmp)
        val rnd = Random(11L + theme.name.hashCode())
        for ((px, pw) in listOf(30 to 44, 214 to 38)) {
            fill(c, px, 0, px + pw, 360, theme.pillar)
            fill(c, px, 0, px + 3, 360, alpha(Color.WHITE, 16))
            fill(c, px + pw - 4, 0, px + pw, 360, alpha(Color.BLACK, 90))
            var y = 6
            while (y < 360) { fill(c, px, y, px + pw, y + 1, alpha(Color.BLACK, 70)); y += 16 + rnd.nextInt(8) }
            fill(c, px - 6, 0, px + pw + 6, 22, shade(theme.pillar, 1.25f))
            fill(c, px - 6, 20, px + pw + 6, 24, alpha(Color.BLACK, 110))
            fill(c, px - 6, 270, px + pw + 6, 292, shade(theme.pillar, 1.25f))
        }
        // цепи
        for ((cx, len) in listOf(142 to 130, 300 to 96, 118 to 60)) {
            var y = 0
            while (y < len) {
                fill(c, cx, y, cx + 4, y + 6, Color.rgb(64, 70, 84))
                fill(c, cx + 1, y + 1, cx + 3, y + 5, theme.pillar)
                fill(c, cx, y, cx + 4, y + 1, Color.rgb(130, 138, 156))
                y += 7
            }
        }
        return bmp
    }

    fun fogBand(): Bitmap {
        val w = 256; val h = 72
        val acc = FloatArray(w * h)
        val rnd = Random(3L + theme.name.hashCode())
        repeat(26) {
            val cx = rnd.nextFloat() * w; val cy = 18f + rnd.nextFloat() * (h - 36f); val r = 14f + rnd.nextFloat() * 22f
            for (shift in intArrayOf(-w, 0, w)) for (y in 0 until h) for (x in 0 until w) {
                val dx = x - cx - shift; val dy = (y - cy) * 1.8f
                val d2 = (dx * dx + dy * dy) / (r * r)
                if (d2 < 1f) acc[y * w + x] += (1f - d2) * 0.35f
            }
        }
        val px = IntArray(w * h)
        for (y in 0 until h) {
            val vfade = sqrt(sin01(y / (h - 1f)))
            for (x in 0 until w) {
                val a = (acc[y * w + x].coerceAtMost(1f) * vfade * 255f).toInt().coerceIn(0, 255)
                px[y * w + x] = Color.argb(a, Color.red(theme.fog), Color.green(theme.fog), Color.blue(theme.fog))
            }
        }
        val bmp = newBitmap(w, h)
        bmp.setPixels(px, 0, w, 0, 0, w, h)
        return bmp
    }

    private fun sin01(t: Float) = Math.sin(t * Math.PI).toFloat().coerceAtLeast(0f)

    // свет и виньетка
    fun light(color: Int): Bitmap = lightCache.getOrPut(color and 0xFFFFFF) {
        val s = 128
        val px = IntArray(s * s)
        for (y in 0 until s) for (x in 0 until s) {
            val dx = (x + 0.5f - s / 2f) / (s / 2f); val dy = (y + 0.5f - s / 2f) / (s / 2f)
            val d = sqrt(dx * dx + dy * dy)
            val a = if (d >= 1f) 0f else Math.pow((1f - d).toDouble(), 1.5).toFloat()
            px[y * s + x] = Color.argb((a * 255f).toInt(), Color.red(color), Color.green(color), Color.blue(color))
        }
        val bmp = newBitmap(s, s)
        bmp.setPixels(px, 0, s, 0, 0, s, s)
        bmp
    }

    fun vignette(w: Int, h: Int): Bitmap {
        val px = IntArray(w * h)
        for (y in 0 until h) for (x in 0 until w) {
            val dx = (x + 0.5f - w / 2f) / (w / 2f); val dy = (y + 0.5f - h / 2f) / (h / 2f)
            val d = sqrt(dx * dx * 0.62f + dy * dy * 0.95f)
            val a = ((d - 0.55f) / 0.55f).coerceIn(0f, 1f)
            px[y * w + x] = Color.argb((a * a * 215f).toInt(), 4, 2, 10)
        }
        val bmp = newBitmap(w, h)
        bmp.setPixels(px, 0, w, 0, 0, w, h)
        return bmp
    }
}
