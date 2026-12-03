package com.ic.platformer.ui.session

import android.content.res.Resources
import android.graphics.Canvas
import com.ic.platformer.fx.FxDirector
import com.ic.platformer.logic.Game
import com.ic.platformer.logic.HeroKind
import com.ic.platformer.logic.InputState
import com.ic.platformer.logic.Level
import com.ic.platformer.render.GameRenderer
import com.ic.platformer.render.Theme

class GameSession(resources: Resources, level: Level, hero: HeroKind) {
    val input = InputState()
    private val theme = Theme.of(level.theme)
    private val fx = FxDirector(level.id.toLong(), theme.dust, theme.accent)
    val game = Game(level.copy(), hero, fx)
    private val renderer = GameRenderer(resources, hero)
    private var clock = 0f

    /** Шаг игры; dt: секунды с прошлого кадра. */
    fun update(dt: Float) {
        clock += dt
        game.update(dt, input)
        fx.update(dt)
        fx.updateAmbient(dt, game.camera.x, game.camera.y, game.camera.viewWidth, game.level.theme)
    }

    /** Нарисовать кадр на холсте экрана размером width × height. */
    fun draw(canvas: Canvas, width: Int, height: Int) {
        renderer.draw(canvas, width, height, game, fx, clock)
    }
}
