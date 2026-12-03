package com.ic.platformer.logic

object Config {
    //  Мир
    const val TILE = 40f
    const val VIEW_HEIGHT = 360f     // видимая высота мира = 9 тайлов
    const val MIN_ROWS = 9           // уровень может быть выше экрана, но не ниже 9 строк

    //  Герой
    const val HERO_W = 28f
    const val HERO_H = 68f
    const val RUN_SPEED = 200f
    const val JUMP_SPEED = 620f
    const val GRAVITY = 1800f
    const val MAX_FALL_SPEED = 900f
    const val MAX_DT = 0.033f

    // Ощущение управления
    const val COYOTE_TIME = 0.10f
    const val JUMP_BUFFER = 0.12f
    const val ATTACK_BUFFER = 0.15f
    const val JUMP_CUT_SPEED = 280f
    const val LAND_FX_SPEED = 250f

    // Лазание по цепям
    const val CLIMB_SPEED = 120f       // скорость подъёма и спуска
    const val CLIMB_HOP = 300f         // выпрыгивание на площадку с верха цепи
    const val CLIMB_HOP_SIDE = 150f    // и в сторону стены, чтобы встать на неё
    const val CHAIN_PUSH = 1.0f        // насколько сильно герой раскачивает цепь, пробегая сквозь неё
    const val WALL_JUMP_FACTOR = 0.92f
    const val HOP_TIME = 0.30f         // сколько держится толчок после схода с цепей

    //  Бой и урон
    const val MAX_HP = 100             // здоровье героя (полоска HP)
    const val SPIKE_DAMAGE = 25
    const val BUG_DAMAGE = 20
    const val FALL_DAMAGE = 30         // падение в пропасть: урон, затем возврат на безопасное место
    const val INVULN_TIME = 1.5f
    const val HURT_TIME = 0.28f
    const val KNOCK_X = 170f
    const val KNOCK_Y = 280f
    const val STOMP_BOUNCE = 360f
    const val ATTACK_MOVE_FACTOR = 0.35f
    const val ATTACK_COOLDOWN = 0.12f
    const val SWORD_REACH = 66f
    const val SWORD_UP = 56f
    const val HIT_STOP_HIT = 0.06f
    const val HIT_STOP_HURT = 0.08f
    const val ARROW_SPEED = 480f
    const val ARROW_RANGE = 420f

    // --- Враги, очки ---
    const val BUG_W = 32f
    const val BUG_H = 24f
    const val BUG_SPEED = 55f
    const val BUG_HP = 2
    const val SWORD_DAMAGE = 1
    const val ARROW_DAMAGE = 1
    const val STOMP_DAMAGE = 2
    const val COMMIT_SCORE = 10
    const val BUG_SCORE = 20
    const val HP_SCORE_MAX = 50        // бонус за остаток здоровья при победе (при полном HP)

    // --- Камера ---
    const val CAMERA_SMOOTHING = 8f
    const val CAMERA_SMOOTHING_Y = 5f
}
