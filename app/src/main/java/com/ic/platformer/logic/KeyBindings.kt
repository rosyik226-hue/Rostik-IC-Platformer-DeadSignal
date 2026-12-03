package com.ic.platformer.logic
object KeyBindings {

    fun apply(input: InputState, key: GameKey, down: Boolean, isRepeat: Boolean): Boolean {
        when (key) {
            GameKey.LEFT -> input.left = down
            GameKey.RIGHT -> input.right = down
            GameKey.DOWN -> input.down = down
            GameKey.JUMP -> if (down) { if (!isRepeat && !input.jumpHeld) input.pressJump() } else input.releaseJump()
            GameKey.ATTACK -> if (down && !isRepeat) input.pressAttack()
            GameKey.PAUSE -> return false
        }
        return true
    }
}
