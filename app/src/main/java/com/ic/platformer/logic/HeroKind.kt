package com.ic.platformer.logic

enum class AttackStyle { MELEE, RANGED }

enum class HeroKind(
    val prefix: String,
    val style: AttackStyle,
    val attackDuration: Float,
    val strikeStart: Float,
    val strikeEnd: Float,
) {
    BOY("boy", AttackStyle.MELEE, 0.46f, 0.21f, 0.34f),
    GIRL("girl", AttackStyle.RANGED, 0.37f, 0.28f, 0.28f);

    companion object {
        fun fromName(name: String?): HeroKind = values().firstOrNull { it.prefix == name } ?: BOY
    }
}
