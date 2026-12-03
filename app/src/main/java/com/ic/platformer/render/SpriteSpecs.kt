package com.ic.platformer.render

// Файл создан скриптом tools/prep_sprites.py, руками не править.

import com.ic.platformer.logic.HeroKind

enum class AnimId { IDLE, WALK, JUMP, ATTACK, CLIMB }

class AnimSpec(val frameW: Int, val frameH: Int, val cols: Int, val frames: Int,
               val anchorX: Int, val anchorY: Int, val fps: Float, val loop: Boolean)

object SpriteSpecs {
    fun of(hero: HeroKind, anim: AnimId): AnimSpec = table.getValue(hero).getValue(anim)

    private val table: Map<HeroKind, Map<AnimId, AnimSpec>> = mapOf(
        HeroKind.BOY to mapOf(
            AnimId.IDLE to AnimSpec(37, 78, 5, 25, 18, 77, 12f, true),
            AnimId.WALK to AnimSpec(50, 74, 5, 25, 24, 73, 28f, true),
            AnimId.JUMP to AnimSpec(47, 87, 5, 25, 20, 86, 30f, false),
            AnimId.ATTACK to AnimSpec(119, 110, 5, 22, 39, 107, 40f, false),
            AnimId.CLIMB to AnimSpec(44, 83, 5, 32, 22, 80, 26f, true),
        ),
        HeroKind.GIRL to mapOf(
            AnimId.IDLE to AnimSpec(36, 78, 5, 25, 18, 77, 12f, true),
            AnimId.WALK to AnimSpec(49, 74, 5, 25, 24, 73, 28f, true),
            AnimId.JUMP to AnimSpec(41, 89, 5, 25, 19, 88, 30f, false),
            AnimId.ATTACK to AnimSpec(189, 110, 5, 22, 81, 108, 40f, false),
            AnimId.CLIMB to AnimSpec(54, 86, 5, 32, 27, 84, 26f, true),
        ),
    )
}
