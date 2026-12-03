package com.ic.platformer.ui.components

import androidx.compose.runtime.Composable
import com.ic.platformer.logic.Game
import com.ic.platformer.logic.GameState
import com.ic.platformer.ui.text.Strings

/** Итог уровня: победа (со звёздами и кнопкой «Дальше») или поражение. */
@Composable
fun ResultOverlay(game: Game, hasNext: Boolean, onNext: () -> Unit, onRetry: () -> Unit, onMenu: () -> Unit) {
    val won = game.state == GameState.WON
    val stars = if (won) "★".repeat(game.stars()) + "☆".repeat(3 - game.stars()) else ""
    val stats = if (won) Strings.statsWon(game.commitsTaken, game.commitsTotal, game.score, game.time.toInt())
    else Strings.statsDead(game.commitsTaken, game.commitsTotal, game.score)
    OverlayPanel(title = if (won) Strings.WON_TITLE else Strings.DEAD_TITLE, stars = stars, stats = stats) {
        if (won && hasNext) PanelButton(Strings.BTN_NEXT, onNext)
        PanelButton(Strings.BTN_RETRY, onRetry)
        PanelButton(Strings.BTN_MENU, onMenu)
    }
}
