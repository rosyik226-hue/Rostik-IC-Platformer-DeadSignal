package com.ic.platformer.ui.screens.terminal

import androidx.compose.runtime.Composable
import com.ic.platformer.ui.components.ComingSoonPanel

/** Вкладка «ДОСТИЖЕНИЯ» терминала. Пока окно-заглушка: показывает, что здесь будет. */
@Composable
fun AchievementsTab() {
    ComingSoonPanel(
        title = "ДОСТИЖЕНИЯ",
        lines = listOf(
        "Секреты, быстрые прохождения, прохождение без урона",
        "Победы над элитными врагами и боссами",
        "Коллекция Data Chip (записи об устройстве мира)",
        ),
    )
}
