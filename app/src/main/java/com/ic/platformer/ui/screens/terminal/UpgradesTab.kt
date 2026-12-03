package com.ic.platformer.ui.screens.terminal

import androidx.compose.runtime.Composable
import com.ic.platformer.ui.components.ComingSoonPanel

/** Вкладка «ПРОКАЧКА» терминала. Пока окно-заглушка: показывает, что здесь будет. */
@Composable
fun UpgradesTab() {
    ComingSoonPanel(
        title = "ПРОКАЧКА",
        lines = listOf(
        "Mobility: Extended Dash, Second Pulse, Air Control, Wall Grip, Wall Launch, Magnetic Ledge, Momentum Core",
        "Combat: Critical Strike, Parry Mastery, Counter Pulse, Dive Impact, Break Force, Combo Chain, Execution",
        "Survival: Core Reinforcement, Emergency Recovery, Last Signal, Damage Resistance, Recovery Module, Second Chance",
        "Exploration: Scanner, Signal Detection, Data Recovery, Cache Finder, Access Override, Corruption Sense",
        ),
    )
}
