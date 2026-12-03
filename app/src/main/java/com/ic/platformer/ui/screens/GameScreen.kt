package com.ic.platformer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import com.ic.platformer.data.LevelRepository
import com.ic.platformer.data.RunRecord
import com.ic.platformer.data.db.RunRepository
import com.ic.platformer.data.ScoreStorage
import com.ic.platformer.data.net.Network
import com.ic.platformer.logic.Config
import com.ic.platformer.logic.GameState
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.ui.app.AppEvents
import com.ic.platformer.ui.components.GameControls
import com.ic.platformer.ui.input.handleGameKey
import com.ic.platformer.ui.components.PauseOverlay
import com.ic.platformer.ui.components.ResultOverlay
import com.ic.platformer.ui.session.GameSession
import com.ic.platformer.ui.text.Strings
import kotlinx.coroutines.launch

@Composable
fun GameScreen(levelIndex: Int, hero: HeroKind, onExit: () -> Unit, onNextLevel: () -> Unit) {
    val context = LocalContext.current
    val storage = remember { ScoreStorage(context) }
    val runRepository = remember { RunRepository(context) }
    val loaded = remember { runCatching { LevelRepository.loadAll(context) } }
    val levels = loaded.getOrNull()

    if (levels == null) {
        // В файле уровня ошибка: показываем понятное сообщение вместо вылета
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Text(Strings.levelError(loaded.exceptionOrNull()?.message ?: ""), color = Color.White)
        }
        return
    }

    var attempt by remember { mutableStateOf(0) }                       // растёт при «Ещё раз» и создаёт партию заново
    val session = remember(levelIndex, hero, attempt) { GameSession(context.resources, levels[levelIndex], hero) }
    var paused by remember { mutableStateOf(false) }
    var finished by remember(session) { mutableStateOf(false) }
    var frame by remember { mutableStateOf(0L) }                        // счётчик кадров: его изменение перерисовывает Canvas

    // Приложение свернули: ставим игру на паузу
    val appPaused by AppEvents.appPaused
    LaunchedEffect(appPaused) {
        if (appPaused) { paused = true; AppEvents.appPaused.value = false }
    }

    BackHandler(enabled = !finished) { paused = true }

    // Клавиатура (для проверки на эмуляторе): фокус нужен, чтобы экран получал нажатия клавиш
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(session) {
        withFrameNanos { it }
        runCatching { focusRequester.requestFocus() }
    }

    // Пауза и продолжение: сбрасываем все нажатия, чтобы герой не «застрял» с зажатой кнопкой
    LaunchedEffect(paused, session) { session.input.clear() }

    // Игровой цикл: withFrameNanos ждёт следующий кадр экрана (около 60 раз в секунду)
    LaunchedEffect(session) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceAtMost(Config.MAX_DT)   // после паузы не «прыгаем» вперёд
            last = now
            if (!paused && !finished) {
                session.update(dt)
                if (session.game.resultReady) {
                    finished = true
                    val game = session.game
                    // Записываем попытку в базу данных (в фоне, игра не подвисает)
                    launch {
                        runRepository.insert(
                            RunRecord(
                                id = 0, levelIndex = levelIndex, hero = hero.prefix, won = game.state == GameState.WON,
                                timeMs = (game.time * 1000).toLong(), score = game.score,
                                commits = game.commitsTaken, commitsTotal = game.commitsTotal,
                                damageTaken = game.damageTaken, hpLeft = game.hp, createdAt = System.currentTimeMillis(),
                            ),
                        )
                    }
                    // Отправляем результат на сервер (POST sendResult из Postman). Ошибка сети игру не задевает
                    Network.sendResultAsync(storage.playerName, game.score)
                    if (session.game.state == GameState.WON) {
                        storage.saveResult(levelIndex + 1, session.game.stars(), session.game.score)
                    }
                }
            }
            frame++
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event -> handleGameKey(event, session.input) { if (!finished) paused = !paused } },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (frame < 0L) return@Canvas                                // только чтобы Canvas зависел от frame
            drawIntoCanvas { canvas -> session.draw(canvas.nativeCanvas, size.width.toInt(), size.height.toInt()) }
        }
        // key(...) пересоздаёт кнопки при новой партии и при паузе: они не держат старые обработчики
        key(session, paused) { GameControls(input = session.input, onPause = { paused = true }) }

        if (finished) {
            ResultOverlay(
                game = session.game,
                hasNext = levelIndex + 1 < levels.size,
                onNext = onNextLevel,
                onRetry = { attempt++ },
                onMenu = onExit,
            )
        } else if (paused) {
            PauseOverlay(onResume = { paused = false }, onRetry = { attempt++; paused = false }, onMenu = onExit)
        }
    }
}
