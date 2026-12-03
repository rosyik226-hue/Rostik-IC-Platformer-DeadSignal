package com.ic.platformer.render.hud

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

object HpBarRenderer {
    const val WIDTH = 120
    const val HEIGHT = 9

    private val frameBg = Color.argb(210, 8, 10, 18)
    private val frameLine = Color.rgb(70, 220, 230)
    private val lime = Color.rgb(150, 255, 60)
    private val yellow = Color.rgb(255, 210, 50)
    private val red = Color.rgb(255, 50, 70)

    fun draw(c: Canvas, p: Paint, x: Int, y: Int, hp: Int, maxHp: Int, time: Float) {
        val ratio = if (maxHp > 0) (hp.toFloat() / maxHp).coerceIn(0f, 1f) else 0f
        p.style = Paint.Style.FILL
        // рамка и фон
        p.color = frameLine
        c.drawRect((x - 2).toFloat(), (y - 2).toFloat(), (x + WIDTH + 2).toFloat(), (y + HEIGHT + 2).toFloat(), p)
        p.color = frameBg
        c.drawRect((x - 1).toFloat(), (y - 1).toFloat(), (x + WIDTH + 1).toFloat(), (y + HEIGHT + 1).toFloat(), p)
        // заливка по остатку здоровья
        val low = ratio <= 0.25f
        val blinkOff = low && ((time * 6f).toInt() and 1) == 0
        val base = if (ratio > 0.5f) lime else if (ratio > 0.25f) yellow else red
        val fillW = (WIDTH * ratio).toInt()
        if (fillW > 0 && !blinkOff) {
            p.color = base
            c.drawRect(x.toFloat(), y.toFloat(), (x + fillW).toFloat(), (y + HEIGHT).toFloat(), p)
            p.color = Color.argb(110, 255, 255, 255)         // блик сверху
            c.drawRect(x.toFloat(), y.toFloat(), (x + fillW).toFloat(), (y + 2).toFloat(), p)
        }
        // деления через каждые 12 пикселей
        p.color = Color.argb(160, 8, 10, 18)
        var sx = x + 12
        while (sx < x + WIDTH) {
            c.drawRect(sx.toFloat(), y.toFloat(), (sx + 1).toFloat(), (y + HEIGHT).toFloat(), p)
            sx += 12
        }
    }
}
