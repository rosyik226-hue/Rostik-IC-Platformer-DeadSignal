package com.ic.platformer.logic

enum class Tile(val symbol: Char) {
    EMPTY('.'),
    SOLID('#'),        // стена и земля
    BREAKABLE('x'),    // ящик: ломается ударом
    SPIKES('^'),
    CLIMB('H');        // цепи на стене: по ним можно лазать вверх и вниз

    val isSolid: Boolean get() = this == SOLID || this == BREAKABLE
}
