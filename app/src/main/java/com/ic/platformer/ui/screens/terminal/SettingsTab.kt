package com.ic.platformer.ui.screens.terminal

import androidx.compose.runtime.Composable
import com.ic.platformer.ui.components.ComingSoonPanel

/** Вкладка «НАСТРОЙКИ» терминала. Пока окно-заглушка: показывает, что здесь будет. */
@Composable
fun SettingsTab() {
    ComingSoonPanel(
        title = "НАСТРОЙКИ",
        lines = listOf(
        "Звук и музыка",
        "Вибрация",
        "Автоспринт по умолчанию",
        "Размер и расположение экранных кнопок",
        "Показ хитбоксов (для разработчика)",
        ),
    )
}
