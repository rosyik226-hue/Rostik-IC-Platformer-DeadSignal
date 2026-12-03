package com.ic.platformer.logic

enum class PlayerState { IDLE, RUN, JUMP, FALL, ATTACK, HURT, CLIMB }

class Player(centerX: Float, feetY: Float, private val hero: HeroKind) {
    val box = Box(centerX - Config.HERO_W / 2f, feetY - Config.HERO_H, Config.HERO_W, Config.HERO_H)
    var vx = 0f
    var vy = 0f
    var onGround = false
        private set
    var facing = 1
        private set
    var state = PlayerState.IDLE
        private set
    var stateTime = 0f
        private set
    var invuln = 0f
        private set
    var hurtTime = 0f
        private set
    var attackTime = -1f          // < 0: не бьёт; иначе секунды от начала удара
        private set
    var landTimer = 0f            // короткая анимация «приземлился»
        private set
    var swingId = 0               // номер взмаха: один взмах не ранит одного врага дважды
        private set

    /** Висит на цепях. */
    var climbing = false
        private set
    /** Куда лезет: -1 вверх, 1 вниз, 0 висит на месте. Нужен анимации. */
    var climbDir = 0
        private set

    /** Сколько секунд длится движение по цепям (для анимации; на месте не растёт). */
    var climbAnim = 0f
        private set

    private var attackCooldown = 0f
    private var attackBuffer = 0f
    private var attackReleased = false
    private var coyote = 0f
    private var jumpBuffer = 0f
    private var jumping = false
    private var runDistance = 0f
    private var climbCooldown = 0f
    private var hopTime = 0f          // после прыжка с цепей горизонтальный толчок не гасится сразу

    // события кадра
    var evJumped = false; private set
    var evLanded = 0f; private set          // скорость падения при приземлении (0, если не приземлялся)
    var evAttackStart = false; private set
    var evRelease = false; private set      //  выпустила стрелу
    var evStep = false; private set
    var evClimbStart = false; private set   // схватился за цепи

    val attacking: Boolean get() = attackTime >= 0f

    /** Сейчас «горячее» окно удара мечом. */
    val strikeActive: Boolean
        get() = hero.style == AttackStyle.MELEE && attackTime >= hero.strikeStart && attackTime <= hero.strikeEnd

    fun update(dt: Float, input: InputState, level: Level) {
        evJumped = false; evLanded = 0f; evAttackStart = false; evRelease = false; evStep = false; evClimbStart = false
        invuln = (invuln - dt).coerceAtLeast(0f)
        hurtTime = (hurtTime - dt).coerceAtLeast(0f)
        attackCooldown = (attackCooldown - dt).coerceAtLeast(0f)
        landTimer = (landTimer - dt).coerceAtLeast(0f)
        climbCooldown = (climbCooldown - dt).coerceAtLeast(0f)
        hopTime = (hopTime - dt).coerceAtLeast(0f)
        val controllable = hurtTime <= 0f

        val wantJump = input.takeJump()
        val wantAttack = input.takeAttack()
        val dir = if (controllable) (if (input.right) 1 else 0) - (if (input.left) 1 else 0) else 0

        // --- лазание по цепям ---
        if (!controllable) climbing = false
        val inZone = inClimbZone(level)
        if (!climbing && controllable && inZone && climbCooldown <= 0f && (!onGround || input.jumpHeld || input.down)) {
            // схватились за цепи: встаём ровно на цепь
            climbing = true
            vx = 0f; vy = 0f; jumping = false; attackTime = -1f
            val col = Math.floor((box.cx / Config.TILE).toDouble()).toInt()
            box.x = (col + 0.5f) * Config.TILE - box.w / 2f
            evClimbStart = true
        }
        if (climbing) {
            if (wantJump && dir != 0) {
                // прыжок со стены в сторону
                climbing = false
                climbCooldown = 0.3f
                facing = dir
                vx = dir * Config.RUN_SPEED
                vy = -Config.JUMP_SPEED * Config.WALL_JUMP_FACTOR
                hopTime = Config.HOP_TIME
                jumping = true
                evJumped = true
            } else {
                climbDir = if (input.jumpHeld) -1 else if (input.down) 1 else 0
                if (climbDir != 0) climbAnim += dt
                vx = 0f
                vy = climbDir * Config.CLIMB_SPEED
                val hit = Collision.moveY(level, box, vy * dt)
                onGround = hit > 0
                if (hit > 0 && climbDir > 0) {
                    climbing = false; climbCooldown = 0.2f                    // спустились на землю
                } else if (!inClimbZone(level)) {
                    climbing = false; climbCooldown = 0.25f                   // вылезли за край цепей
                    if (climbDir < 0) {                                       // вверх: выпрыгиваем на площадку
                        vy = -Config.CLIMB_HOP
                        vx = wallSide(level) * Config.CLIMB_HOP_SIDE
                        hopTime = Config.HOP_TIME
                        if (vx != 0f) facing = if (vx > 0f) 1 else -1
                    }
                }
                finishFrame(dt)
                return
            }
        }

        // --- удар ---
        attackBuffer = if (wantAttack && controllable) Config.ATTACK_BUFFER else (attackBuffer - dt).coerceAtLeast(0f)
        if (controllable && attackBuffer > 0f && attackTime < 0f && attackCooldown <= 0f) {
            attackBuffer = 0f
            attackTime = 0f
            attackReleased = false
            swingId++
            evAttackStart = true
        } else if (attackTime >= 0f) {
            attackTime += dt
            if (attackTime >= hero.attackDuration) {
                attackTime = -1f
                attackCooldown = Config.ATTACK_COOLDOWN
            }
        }
        if (hero.style == AttackStyle.RANGED && attackTime >= hero.strikeStart && !attackReleased) {
            attackReleased = true
            evRelease = true
        }

        // --- бег ---
        if (!attacking && dir != 0) facing = dir
        val speedFactor = if (attacking) Config.ATTACK_MOVE_FACTOR else 1f
        vx = when {
            hurtTime > 0f -> vx * (1f - (6f * dt).coerceAtMost(1f))
            hopTime > 0f && dir == 0 -> vx                       // толчок после цепей: пока не гасим
            else -> dir * Config.RUN_SPEED * speedFactor         // иначе мгновенный разгон и остановка
        }

        // --- прыжок: coyote time + буфер нажатия ---
        jumpBuffer = if (wantJump && controllable) Config.JUMP_BUFFER else (jumpBuffer - dt).coerceAtLeast(0f)
        coyote = if (onGround) Config.COYOTE_TIME else (coyote - dt).coerceAtLeast(0f)
        if (controllable && jumpBuffer > 0f && coyote > 0f) {
            vy = -Config.JUMP_SPEED
            coyote = 0f
            jumpBuffer = 0f
            onGround = false
            jumping = true
            evJumped = true
        }
        if (jumping && vy < 0f && !input.jumpHeld && controllable) {
            vy = maxOf(vy, -Config.JUMP_CUT_SPEED)
            jumping = false
        }
        if (vy >= 0f) jumping = false

        // --- физика ---
        vy = minOf(vy + Config.GRAVITY * dt, Config.MAX_FALL_SPEED)
        val wasOnGround = onGround
        if (Collision.moveX(level, box, vx * dt)) vx = 0f
        val impact = vy
        val result = Collision.moveY(level, box, vy * dt)
        onGround = false
        if (result > 0) {
            if (!wasOnGround) {
                evLanded = impact
                if (impact > Config.LAND_FX_SPEED) landTimer = 0.14f
            }
            vy = 0f
            onGround = true
        } else if (result < 0) {
            vy = 0f
        }

        if (onGround && kotlin.math.abs(vx) > 1f) {
            runDistance += kotlin.math.abs(vx) * dt
            if (runDistance >= 36f) { runDistance -= 36f; evStep = true }
        }
        finishFrame(dt)
    }

    /** Узкая «зона рук»: нужна, чтобы цепь цеплялась, только когда герой стоит прямо на ней. */
    private fun inClimbZone(level: Level): Boolean =
        Collision.overlaps(level, Box(box.cx - 4f, box.y + 8f, 8f, box.h - 16f), Tile.CLIMB)

    /** С какой стороны от героя стена наверху цепей: 1 справа, -1 слева, 0 нет (тогда прыгаем в сторону взгляда). */
    private fun wallSide(level: Level): Int {
        val col = Math.floor((box.cx / Config.TILE).toDouble()).toInt()
        val row = Math.floor(((box.bottom - 2f) / Config.TILE).toDouble()).toInt()
        val right = level.isSolid(col + 1, row + 1) || level.isSolid(col + 1, row)
        val left = level.isSolid(col - 1, row + 1) || level.isSolid(col - 1, row)
        return when {
            right && !left -> 1
            left && !right -> -1
            else -> facing
        }
    }

    private fun finishFrame(dt: Float) {
        val newState = when {
            hurtTime > 0f -> PlayerState.HURT
            climbing -> PlayerState.CLIMB
            attacking -> PlayerState.ATTACK
            !onGround -> if (vy < 0f) PlayerState.JUMP else PlayerState.FALL
            kotlin.math.abs(vx) > 1f -> PlayerState.RUN
            else -> PlayerState.IDLE
        }
        stateTime = if (newState == state) stateTime + dt else 0f
        state = newState
    }

    /** Получил урон: отброс от источника и неуязвимость. */
    fun hurt(fromDir: Int) {
        vx = fromDir * Config.KNOCK_X
        vy = -Config.KNOCK_Y
        hurtTime = Config.HURT_TIME
        invuln = Config.INVULN_TIME
        attackTime = -1f
        climbing = false
        onGround = false
        jumping = false
    }

    /** Подпрыгнул, раздавив бага. */
    fun bounce() {
        vy = -Config.STOMP_BOUNCE
        onGround = false
        jumping = false
    }

    /** Вернуть героя на точку (центр по X, ноги по Y) после падения. */
    fun respawn(centerX: Float, feetY: Float) {
        box.x = centerX - box.w / 2f
        box.y = feetY - box.h
        vx = 0f; vy = 0f
        invuln = Config.INVULN_TIME
        hurtTime = 0f
        attackTime = -1f
        climbing = false
        onGround = false
    }
}
