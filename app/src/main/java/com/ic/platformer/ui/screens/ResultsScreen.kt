package com.ic.platformer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ic.platformer.data.LevelRepository
import com.ic.platformer.data.RunRecord
import com.ic.platformer.data.RunStats
import com.ic.platformer.data.ScoreStorage
import com.ic.platformer.data.db.RunRepository
import com.ic.platformer.data.net.Network
import com.ic.platformer.data.net.RemoteState
import com.ic.platformer.data.net.ServerResult
import com.ic.platformer.ui.components.MenuButton
import com.ic.platformer.ui.text.Strings
import com.ic.platformer.ui.theme.GameColors

@Composable
fun ResultsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val storage = remember { ScoreStorage(context) }
    val repository = remember { RunRepository(context) }
    val levels = remember { runCatching { LevelRepository.loadAll(context) }.getOrDefault(emptyList()) }
    var runs by remember { mutableStateOf<List<RunRecord>>(emptyList()) }

    // Загружаем историю из базы в фоне, когда экран открылся
    LaunchedEffect(Unit) { runs = repository.latest(30) }

    // Сервер: имя игрока, состояние загрузки и счётчик «обновить». Flow из ResultsApi отдаёт Loading, затем Success/Error
    var playerName by remember { mutableStateOf(storage.playerName) }
    var reloadKey by remember { mutableStateOf(0) }
    var serverState by remember { mutableStateOf<RemoteState<List<ServerResult>>>(RemoteState.Loading) }
    LaunchedEffect(reloadKey) {
        Network.api.resultsFlow(storage.playerName).collect { serverState = it }
    }

    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().background(GameColors.MenuBackground).padding(16.dp)) {
        Text(Strings.RESULTS_TITLE, color = GameColors.TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(Strings.RESULTS_LOCAL, color = GameColors.Accent, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            levels.forEachIndexed { index, level ->
                val stars = storage.bestStars(index + 1)
                val line = if (stars == 0) Strings.resultsNotPlayed(index + 1, level.name)
                else Strings.resultsRow(index + 1, level.name, "★".repeat(stars) + "☆".repeat(3 - stars), storage.bestScore(index + 1))
                Text(line, color = GameColors.TextMain, fontSize = 14.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 6.dp))
            }
            // Секция сервера
            Text(Strings.SERVER_TITLE, color = GameColors.Acid, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it.take(24) },
                    label = { Text(Strings.SERVER_NAME_LABEL, fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                    singleLine = true,
                    textStyle = TextStyle(color = GameColors.TextMain, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GameColors.Accent, unfocusedBorderColor = GameColors.PanelBorder,
                        focusedLabelColor = GameColors.Accent, unfocusedLabelColor = GameColors.TextDim,
                        cursorColor = GameColors.Accent,
                    ),
                    modifier = Modifier.width(220.dp),
                )
                Spacer(Modifier.width(10.dp))
                MenuButton(text = Strings.BTN_REFRESH, onClick = {
                    storage.playerName = playerName            // имя сохраняем: оно же уходит с результатами после забегов
                    playerName = storage.playerName            // пустое имя заменится на имя по умолчанию
                    reloadKey++
                })
            }
            when (val state = serverState) {
                RemoteState.Loading -> Text(Strings.SERVER_LOADING, color = GameColors.TextDim, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 4.dp))
                is RemoteState.Error -> Text(Strings.serverError(state.message), color = GameColors.Magenta, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 4.dp))
                is RemoteState.Success -> {
                    if (state.data.isEmpty()) Text(Strings.SERVER_EMPTY, color = GameColors.TextDim, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 4.dp))
                    state.data.forEachIndexed { i, row ->
                        Text(
                            Strings.serverRow(i + 1, row.result, row.date),
                            color = GameColors.TextMain, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            Text(Strings.HISTORY_TITLE, color = GameColors.Acid, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 14.dp))
            if (runs.isEmpty()) Text(Strings.HISTORY_EMPTY, color = GameColors.TextDim, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            runs.forEach { run ->
                val name = levels.getOrNull(run.levelIndex)?.name ?: "?"
                Text(
                    Strings.runRow(name, run.hero, run.won, RunStats.formatTime(run.timeMs), run.score, run.damageTaken),
                    color = if (run.won) GameColors.TextMain else GameColors.TextDim,
                    fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        MenuButton(text = Strings.BTN_MENU, onClick = onBack)
    }
}
