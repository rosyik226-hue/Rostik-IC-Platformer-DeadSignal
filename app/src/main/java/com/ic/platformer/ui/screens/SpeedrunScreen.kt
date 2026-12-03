package com.ic.platformer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.data.LevelRepository
import com.ic.platformer.data.RunRecord
import com.ic.platformer.data.RunStats
import com.ic.platformer.data.db.RunRepository
import com.ic.platformer.ui.components.MenuButton
import com.ic.platformer.ui.text.Strings
import com.ic.platformer.ui.theme.GameColors

@Composable
fun SpeedrunScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { RunRepository(context) }
    val levels = remember { runCatching { LevelRepository.loadAll(context) }.getOrDefault(emptyList()) }
    var runs by remember { mutableStateOf<List<RunRecord>>(emptyList()) }
    LaunchedEffect(Unit) { runs = repository.all() }

    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().background(GameColors.MenuBackground).padding(16.dp)) {
        Text(Strings.SPEEDRUN_TITLE, color = GameColors.TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            levels.forEachIndexed { index, level ->
                val s = RunStats.summary(runs, index)
                val best = s.bestTimeMs?.let { RunStats.formatTime(it) } ?: Strings.NO_BEST_TIME
                Text(
                    Strings.levelSummary(index + 1, level.name, best, s.attempts, s.wins, s.deaths, s.totalDamage),
                    color = GameColors.TextMain, fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 8.dp),
                )
            }
            Text(Strings.SPEEDRUN_SOON, color = GameColors.Magenta, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 16.dp))
        }
        MenuButton(text = Strings.BTN_BACK, onClick = onBack)
    }
}
