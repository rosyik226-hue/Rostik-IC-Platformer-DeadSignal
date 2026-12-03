package com.ic.platformer.logic

class Camera(viewWidth: Float, worldWidth: Float, worldHeight: Float = Config.VIEW_HEIGHT) {
    var viewWidth: Float = viewWidth
        private set
    var viewHeight: Float = Config.VIEW_HEIGHT
        private set
    var worldWidth: Float = worldWidth
        private set
    var worldHeight: Float = worldHeight
        private set
    var x: Float = 0f
        private set
    var y: Float = 0f
        private set

    fun resize(viewWidth: Float, worldWidth: Float, worldHeight: Float = this.worldHeight) {
        this.viewWidth = viewWidth
        this.worldWidth = worldWidth
        this.worldHeight = worldHeight
        clamp()
    }

    fun scrollBy(dx: Float, dy: Float = 0f) { x += dx; y += dy; clamp() }
    fun scrollTo(newX: Float, newY: Float = y) { x = newX; y = newY; clamp() }

    fun snapTo(targetCenterX: Float, targetCenterY: Float = y + viewHeight / 2f) =
        scrollTo(targetCenterX - viewWidth / 2f, targetCenterY - viewHeight / 2f)

    fun follow(targetCenterX: Float, targetCenterY: Float, dt: Float) {
        val goalX = targetCenterX - viewWidth / 2f
        val goalY = targetCenterY - viewHeight / 2f
        x += (goalX - x) * (Config.CAMERA_SMOOTHING * dt).coerceAtMost(1f)
        y += (goalY - y) * (Config.CAMERA_SMOOTHING_Y * dt).coerceAtMost(1f)
        clamp()
    }

    private fun clamp() {
        x = x.coerceIn(0f, (worldWidth - viewWidth).coerceAtLeast(0f))
        y = y.coerceIn(0f, (worldHeight - viewHeight).coerceAtLeast(0f))
    }
}
