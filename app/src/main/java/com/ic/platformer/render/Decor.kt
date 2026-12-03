package com.ic.platformer.render

import com.ic.platformer.logic.Config
import com.ic.platformer.logic.Level

class Decor(level: Level, theme: Theme) {
    class Torch(val x: Float, val y: Float, val phase: Float)

    val torches: List<Torch>

    init {
        val list = ArrayList<Torch>()
        val t = Config.TILE
        var n = 0
        // ряды факелов: у самой земли уровня и (в высоких уровнях) выше, через каждые 9 строк
        var band = level.height - 6
        while (band >= 3) {
            var col = 6 + (n % 3) * 2
            while (col < level.width - 2) {
                // ищем рядом место, где на высоте факела пусто (иначе его закроет стена)
                var found = -1
                for (d in 0..3) {
                    for (cand in intArrayOf(col + d, col - d)) {
                        if (cand in 1 until level.width - 1 && !level.isSolid(cand, band) && !level.isSolid(cand, band + 1)) { found = cand; break }
                    }
                    if (found >= 0) break
                }
                if (found >= 0) list.add(Torch((found + 0.5f) * t, (band + 0.2f) * t, (n * 1.7f)))
                n++
                col += theme.torchSpacing + (n * 5 % 3)
            }
            band -= 9
        }
        torches = list
    }
}
