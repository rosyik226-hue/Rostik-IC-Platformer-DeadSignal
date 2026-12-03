package com.ic.platformer

import com.ic.platformer.logic.GameKey
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.KeyBindings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyBindingsTest {
    @Test
    fun movementKeysFollowPressAndRelease() {
        val input = InputState()
        KeyBindings.apply(input, GameKey.LEFT, down = true, isRepeat = false)
        assertTrue(input.left)
        KeyBindings.apply(input, GameKey.LEFT, down = false, isRepeat = false)
        assertFalse(input.left)
        KeyBindings.apply(input, GameKey.RIGHT, down = true, isRepeat = false)
        KeyBindings.apply(input, GameKey.DOWN, down = true, isRepeat = false)
        assertTrue(input.right)
        assertTrue(input.down)
    }

    @Test
    fun jumpIsQueuedOnceEvenWithKeyRepeat() {
        val input = InputState()
        KeyBindings.apply(input, GameKey.JUMP, down = true, isRepeat = false)
        assertTrue(input.jumpHeld)
        assertTrue(input.takeJump())
        repeat(5) { KeyBindings.apply(input, GameKey.JUMP, down = true, isRepeat = true) }   // автоповтор удерживаемой клавиши
        assertFalse("автоповтор не должен ставить прыжок снова", input.takeJump())
        KeyBindings.apply(input, GameKey.JUMP, down = false, isRepeat = false)
        assertFalse(input.jumpHeld)
    }

    @Test
    fun attackIgnoresRepeatAndRelease() {
        val input = InputState()
        KeyBindings.apply(input, GameKey.ATTACK, down = true, isRepeat = false)
        assertTrue(input.takeAttack())
        KeyBindings.apply(input, GameKey.ATTACK, down = true, isRepeat = true)
        KeyBindings.apply(input, GameKey.ATTACK, down = false, isRepeat = false)
        assertFalse(input.takeAttack())
    }

    @Test
    fun pauseIsLeftToTheScreen() {
        assertFalse(KeyBindings.apply(InputState(), GameKey.PAUSE, down = true, isRepeat = false))
    }

    @Test
    fun clearReleasesEverything() {
        val input = InputState()
        KeyBindings.apply(input, GameKey.LEFT, true, false)
        KeyBindings.apply(input, GameKey.JUMP, true, false)
        input.clear()
        assertFalse(input.left)
        assertFalse(input.jumpHeld)
        assertEquals(false, input.takeJump())
    }
}
