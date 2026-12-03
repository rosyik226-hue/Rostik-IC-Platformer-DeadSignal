package com.ic.platformer.render

import android.graphics.Color

/**
 * Оформление уровня: цвета стен, камня, света, тумана и жидкости в пропастях.
 * Каждый уровень («биом») получает свою атмосферу, как в Dead Cells.
 */
class Theme(
    val name: String,
    val title: String,          // подзаголовок на заставке
    val bgTop: Int, val bgBottom: Int,        // градиент глубины
    val wall: Int,                            // кирпичная стена за уровнем
    val pillar: Int,                          // колонны ближнего плана
    val stone: Int, val stoneDark: Int, val stoneLight: Int,   // камень платформ
    val accent: Int,                          // мох, кристаллы, схемы
    val ambient: Int,                         // общий свет (чем темнее, тем мрачнее)
    val torch: Int,                           // цвет факелов
    val liquidDeep: Int, val liquidTop: Int, val liquidGlow: Int,
    val fog: Int, val dust: Int, val ray: Int,
    val torchSpacing: Int,
) {
    companion object {
        private fun c(r: Int, g: Int, b: Int) = Color.rgb(r, g, b)

        val PRISON = Theme(
            name = "prison", title = "КАЗЕМАТЫ",
            bgTop = c(8, 14, 26), bgBottom = c(24, 40, 56),
            wall = c(46, 60, 80), pillar = c(24, 33, 46),
            stone = c(66, 82, 98), stoneDark = c(34, 44, 58), stoneLight = c(120, 150, 165),
            accent = c(86, 170, 110), ambient = c(96, 116, 156),
            torch = c(255, 150, 60),
            liquidDeep = c(8, 24, 30), liquidTop = c(30, 110, 110), liquidGlow = c(40, 160, 150),
            fog = c(70, 110, 130), dust = c(120, 130, 140), ray = c(150, 190, 230),
            torchSpacing = 11,
        )

        val CRYPT = Theme(
            name = "crypt", title = "СКЛЕП КОНФЛИКТОВ",
            bgTop = c(20, 6, 10), bgBottom = c(66, 24, 22),
            wall = c(74, 40, 42), pillar = c(38, 18, 22),
            stone = c(102, 62, 58), stoneDark = c(50, 26, 28), stoneLight = c(170, 112, 90),
            accent = c(255, 110, 40), ambient = c(120, 86, 96),
            torch = c(255, 120, 40),
            liquidDeep = c(100, 20, 6), liquidTop = c(255, 130, 30), liquidGlow = c(255, 100, 30),
            fog = c(140, 60, 40), dust = c(150, 100, 90), ray = c(255, 170, 110),
            torchSpacing = 9,
        )

        val CITADEL = Theme(
            name = "citadel", title = "ЦИТАДЕЛЬ ДЕПЛОЯ",
            bgTop = c(10, 8, 28), bgBottom = c(40, 30, 84),
            wall = c(54, 46, 96), pillar = c(26, 22, 56),
            stone = c(82, 74, 130), stoneDark = c(40, 34, 78), stoneLight = c(150, 140, 210),
            accent = c(80, 230, 255), ambient = c(104, 98, 168),
            torch = c(110, 210, 255),
            liquidDeep = c(8, 10, 40), liquidTop = c(60, 190, 255), liquidGlow = c(60, 190, 255),
            fog = c(90, 80, 170), dust = c(130, 140, 200), ray = c(170, 160, 255),
            torchSpacing = 10,
        )

        fun of(name: String): Theme = when (name) {
            "crypt" -> CRYPT
            "citadel" -> CITADEL
            else -> PRISON
        }
    }
}
