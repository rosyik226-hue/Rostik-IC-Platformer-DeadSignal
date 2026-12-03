package com.ic.platformer.ui.app

import com.ic.platformer.logic.HeroKind

sealed interface Screen {
    data object Menu : Screen

    data class Play(val levelIndex: Int, val hero: HeroKind) : Screen

    data object Results : Screen

    data object Terminal : Screen

    data object Speedrun : Screen

    data object DevLab : Screen
}
