package com.ic.platformer.ui.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ic.platformer.ui.screens.DevLabScreen
import com.ic.platformer.ui.screens.GameScreen
import com.ic.platformer.ui.screens.MenuScreen
import com.ic.platformer.ui.screens.ResultsScreen
import com.ic.platformer.ui.screens.SpeedrunScreen
import com.ic.platformer.ui.screens.TerminalScreen

@Composable
fun IcApp() {
    var screen by remember { mutableStateOf<Screen>(Screen.Menu) }
    val toMenu = { screen = Screen.Menu }

    when (val current = screen) {
        Screen.Menu -> MenuScreen(
            onPlay = { levelIndex, hero -> screen = Screen.Play(levelIndex, hero) },
            onResults = { screen = Screen.Results },
            onTerminal = { screen = Screen.Terminal },
            onSpeedrun = { screen = Screen.Speedrun },
            onDevLab = { screen = Screen.DevLab },
        )
        is Screen.Play -> GameScreen(
            levelIndex = current.levelIndex,
            hero = current.hero,
            onExit = toMenu,
            onNextLevel = { screen = Screen.Play(current.levelIndex + 1, current.hero) },
        )
        Screen.Results -> ResultsScreen(onBack = toMenu)
        Screen.Terminal -> TerminalScreen(onBack = toMenu)
        Screen.Speedrun -> SpeedrunScreen(onBack = toMenu)
        Screen.DevLab -> DevLabScreen(onBack = toMenu)
    }
}
