package com.ic.platformer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ic.platformer.ui.theme.GameColors

@Composable
fun HoldButton(
    onDown: () -> Unit,
    onUp: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    content: @Composable () -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    // Всегда вызываем САМЫЕ НОВЫЕ обработчики. Раньше pointerInput(Unit) запоминал первые лямбды,
    // и после «Ещё раз» или «Дальше» (новая партия, новый InputState) кнопки писали в старый InputState.
    val currentOnDown by rememberUpdatedState(onDown)
    val currentOnUp by rememberUpdatedState(onUp)
    Box(
        modifier = modifier
            .padding(6.dp)
            .size(size)
            .clip(CircleShape)
            .background(if (pressed) GameColors.ControlFillPressed else GameColors.ControlFill)
            .border(2.dp, GameColors.ControlBorder, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()          // палец коснулся кнопки
                    pressed = true
                    currentOnDown()
                    waitForUpOrCancellation() // ждём, пока палец поднимут
                    pressed = false
                    currentOnUp()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
