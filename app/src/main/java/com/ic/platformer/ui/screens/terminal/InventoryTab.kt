package com.ic.platformer.ui.screens.terminal

import androidx.compose.runtime.Composable
import com.ic.platformer.ui.components.ComingSoonPanel

/** Вкладка «ИНВЕНТАРЬ» терминала. Пока окно-заглушка: показывает, что здесь будет. */
@Composable
fun InventoryTab() {
    ComingSoonPanel(
        title = "ИНВЕНТАРЬ",
        lines = listOf(
        "Основные предметы: Health Fragment, Corruption Shard, Energy Cell, Access Key, Data Chip",
        "Модули (3 слота, потом до 5): Void Capacitor, Blood Circuit, Static Echo, Redline Protocol, Parry Matrix, Gravity Anchor, Ghost Circuit, Hunter Protocol, Overclock, Corruption Sink",
        "Расходники (одновременно два вида): Emergency Injector, Overcharge Cell, Phase Capsule, EMP Grenade, Disruption Bomb, Echo Beacon, Repair Nanites, Red Surge",
        "Оружие: NULL BLADE (базовое), BREACHER (тяжёлое), VOID TWIN (парные клинки), GLITCH WHIP (дальний бой)",
        ),
    )
}
