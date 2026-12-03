package com.ic.platformer.ui.components

import androidx.compose.runtime.Composable
import com.ic.platformer.ui.text.Strings

/** Пауза: продолжить, начать заново или выйти в меню. */
@Composable
fun PauseOverlay(onResume: () -> Unit, onRetry: () -> Unit, onMenu: () -> Unit) {
    OverlayPanel(title = Strings.PAUSE_TITLE, stars = "", stats = "") {
        PanelButton(Strings.BTN_RESUME, onResume)
        PanelButton(Strings.BTN_RETRY, onRetry)
        PanelButton(Strings.BTN_MENU, onMenu)
    }
}
