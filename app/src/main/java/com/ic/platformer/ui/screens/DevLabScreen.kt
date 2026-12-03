package com.ic.platformer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ic.platformer.ui.components.ComingSoonPanel
import com.ic.platformer.ui.components.MenuButton
import com.ic.platformer.ui.text.Strings
import com.ic.platformer.ui.theme.GameColors

@Composable
fun DevLabScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(GameColors.MenuBackground)) {
        Box(modifier = Modifier.weight(1f)) {
            ComingSoonPanel(
                title = Strings.DEV_LAB_TITLE,
                lines = listOf(
                    "A: MOVEMENT LAB (прыжки, рывок, стены, уступы)",
            "B: COMBAT LAB (атаки, парирование, пикирование, манекен для урона)",
            "C: ENEMY LAB (спавн, ИИ вкл и выкл, HP, скорость, фазы, хитбоксы)",
            "D: HAZARD LAB (лазеры, шипы, хрупкие платформы, двери на время)",
            "E: BOSS ARENA (скоро)",
            "F: OBJECT LAB (батуты, движущиеся платформы, тайники, механизмы)",
                ),
            )
        }
        MenuButton(text = Strings.BTN_BACK, onClick = onBack)
    }
}
