package com.ic.platformer.ui.input

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.ic.platformer.logic.GameKey
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.KeyBindings

private fun gameKeyOf(key: Key): GameKey? = when (key) {
    Key.A, Key.DirectionLeft -> GameKey.LEFT
    Key.D, Key.DirectionRight -> GameKey.RIGHT
    Key.W, Key.DirectionUp, Key.Spacebar -> GameKey.JUMP
    Key.S, Key.DirectionDown -> GameKey.DOWN
    Key.J, Key.K, Key.Z -> GameKey.ATTACK
    Key.Escape, Key.P -> GameKey.PAUSE
    else -> null
}

fun handleGameKey(event: KeyEvent, input: InputState, onPause: () -> Unit): Boolean {
    val down = event.type == KeyEventType.KeyDown
    if (!down && event.type != KeyEventType.KeyUp) return false
    val key = gameKeyOf(event.key) ?: return false
    if (key == GameKey.PAUSE) {
        if (down && event.nativeKeyEvent.repeatCount == 0) onPause()
        return true
    }
    return KeyBindings.apply(input, key, down, isRepeat = event.nativeKeyEvent.repeatCount > 0)
}
