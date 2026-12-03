package com.ic.platformer.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ic.platformer.logic.InputState
import com.ic.platformer.ui.icons.ArrowDownIcon
import com.ic.platformer.ui.icons.ArrowLeftIcon
import com.ic.platformer.ui.icons.ArrowRightIcon
import com.ic.platformer.ui.icons.AttackIcon
import com.ic.platformer.ui.icons.JumpIcon
import com.ic.platformer.ui.icons.PauseIcon

/** Экранные кнопки управления поверх игры. Читают и пишут только InputState. */
@Composable
fun GameControls(input: InputState, onPause: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Слева внизу: влево и вправо
        Row(modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)) {
            HoldButton(onDown = { input.left = true }, onUp = { input.left = false }) { ArrowLeftIcon(Modifier.size(38.dp)) }
            HoldButton(onDown = { input.right = true }, onUp = { input.right = false }) { ArrowRightIcon(Modifier.size(38.dp)) }
        }
        // Справа внизу: «вниз» над прыжком, ниже удар и прыжок
        Column(modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp), horizontalAlignment = Alignment.End) {
            HoldButton(onDown = { input.down = true }, onUp = { input.down = false }, size = 56.dp) { ArrowDownIcon(Modifier.size(28.dp)) }
            Row {
                HoldButton(onDown = { input.pressAttack() }, onUp = { }) { AttackIcon(Modifier.size(38.dp)) }
                HoldButton(onDown = { input.pressJump() }, onUp = { input.releaseJump() }) { JumpIcon(Modifier.size(38.dp)) }
            }
        }
        // Сверху по центру: пауза
        HoldButton(onDown = onPause, onUp = { }, modifier = Modifier.align(Alignment.TopCenter), size = 48.dp) { PauseIcon(Modifier.size(24.dp)) }
    }
}
