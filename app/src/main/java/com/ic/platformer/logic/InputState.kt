package com.ic.platformer.logic


class InputState {
    @Volatile var left = false
    @Volatile var right = false
    @Volatile var jumpHeld = false
    @Volatile var down = false           // вниз: спуск по цепям
    @Volatile private var jumpQueued = false
    @Volatile private var attackQueued = false

    fun pressJump() { jumpHeld = true; jumpQueued = true }
    fun releaseJump() { jumpHeld = false }
    fun pressAttack() { attackQueued = true }

    fun takeJump(): Boolean { val r = jumpQueued; jumpQueued = false; return r }
    fun takeAttack(): Boolean { val r = attackQueued; attackQueued = false; return r }

    fun clear() {
        left = false; right = false; jumpHeld = false; down = false
        jumpQueued = false; attackQueued = false
    }
}
