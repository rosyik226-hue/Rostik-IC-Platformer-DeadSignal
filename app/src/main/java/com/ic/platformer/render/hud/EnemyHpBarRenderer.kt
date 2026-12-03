package com.ic.platformer.render.hud

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

object EnemyHpBarRenderer {
    private const val WIDTH = 26
    private const val HEIGHT = 3

    fun draw(c: Canvas, p: Paint, centerX: Float, bottomY: Float, hp: Int, maxHp: Int) {
        if (hp <= 0 || maxHp <= 0) return
        val x = Math.round(centerX) - WIDTH / 2
        val y = Math.round(bottomY) - HEIGHT
        p.style = Paint.Style.FILL
        p.color = Color.argb(220, 10, 6, 14)
        c.drawRect((x - 1).toFloat(), (y - 1).toFloat(), (x + WIDTH + 1).toFloat(), (y + HEIGHT + 1).toFloat(), p)
        p.color = Color.rgb(255, 60, 70)
        c.drawRect(x.toFloat(), y.toFloat(), (x + WIDTH * hp / maxHp).toFloat(), (y + HEIGHT).toFloat(), p)
    }
}
