package com.ic.platformer.render

import android.graphics.Bitmap
import android.graphics.Color

object PixelArt {
    fun build(rows: List<String>, palette: Map<Char, Int>): Bitmap {
        val w = rows[0].length
        require(rows.all { it.length == w }) { "Строки пиксель-арта разной длины" }
        val bmp = Bitmap.createBitmap(w, rows.size, Bitmap.Config.ARGB_8888)
        for (y in rows.indices) for (x in 0 until w) {
            val ch = rows[y][x]
            if (ch != '.') bmp.setPixel(x, y, palette[ch] ?: error("В палитре нет цвета для '$ch'"))
        }
        return bmp
    }

    private val BUG_PALETTE = mapOf(
        'k' to Color.rgb(16, 8, 20), 'd' to Color.rgb(112, 24, 44), 'r' to Color.rgb(196, 48, 58),
        'R' to Color.rgb(240, 100, 92), 'e' to Color.rgb(255, 240, 150), 'w' to Color.rgb(255, 255, 255),
    )

    // Баг-жук, 16×12, смотрит вправо. Два кадра отличаются положением лап.
    private val BUG_A = listOf(
        "..............k.",
        ".............k..",
        "......kkkkk.k...",
        "....kkrrRRrrkk..",
        "...krrrRRRrrrrk.",
        "..krrrrrrrrrrewk",
        "..krrdrrrrrrrrek",
        "..kdrrdrrrrrrkk.",
        "...kdddddddddk..",
        "....kkkkkkkkk...",
        "...k..k..k..k...",
        "..k..k....k..k..",
    )
    private val BUG_B = listOf(
        "..............k.",
        ".............k..",
        "......kkkkk.k...",
        "....kkrrRRrrkk..",
        "...krrrRRRrrrrk.",
        "..krrrrrrrrrrewk",
        "..krrdrrrrrrrrek",
        "..kdrrdrrrrrrkk.",
        "...kdddddddddk..",
        "....kkkkkkkkk...",
        "....k.k..k..k...",
        "...k...kk..k.k..",
    )

    fun bugFrames(): List<Bitmap> = listOf(build(BUG_A, BUG_PALETTE), build(BUG_B, BUG_PALETTE))

    private val COIN = listOf(
        "..kkkk..",
        ".kYYYYk.",
        "kYyyyYYk",
        "kYyYYyYk",
        "kYyYYyYk",
        "kYyyyYYk",
        ".kYYYYk.",
        "..kkkk..",
    )

    fun coinIcon(): Bitmap = build(COIN, mapOf('k' to Color.rgb(110, 70, 0), 'Y' to Color.rgb(255, 210, 60), 'y' to Color.rgb(255, 245, 170)))
}
