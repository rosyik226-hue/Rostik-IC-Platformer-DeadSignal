package com.ic.platformer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ic.platformer.ui.components.MenuButton
import com.ic.platformer.ui.components.TabBar
import com.ic.platformer.ui.screens.terminal.AchievementsTab
import com.ic.platformer.ui.screens.terminal.InventoryTab
import com.ic.platformer.ui.screens.terminal.SettingsTab
import com.ic.platformer.ui.screens.terminal.TerminalTab
import com.ic.platformer.ui.screens.terminal.UpgradesTab
import com.ic.platformer.ui.screens.terminal.WorldMapTab
import com.ic.platformer.ui.text.Strings
import com.ic.platformer.ui.theme.GameColors

@Composable
fun TerminalScreen(onBack: () -> Unit) {
    var tab by remember { mutableStateOf(TerminalTab.MAP) }
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().background(GameColors.MenuBackground)) {
        TabBar(
            titles = TerminalTab.values().map { it.title },
            selected = tab.ordinal,
            onSelect = { tab = TerminalTab.values()[it] },
        )
        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                TerminalTab.MAP -> WorldMapTab()
                TerminalTab.INVENTORY -> InventoryTab()
                TerminalTab.UPGRADES -> UpgradesTab()
                TerminalTab.ACHIEVEMENTS -> AchievementsTab()
                TerminalTab.SETTINGS -> SettingsTab()
            }
        }
        MenuButton(text = Strings.BTN_BACK, onClick = onBack)
    }
}
