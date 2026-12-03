package com.ic.platformer

import com.ic.platformer.logic.Camera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraTest {
    @Test
    fun cannotScrollLeftOfLevel() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f)
        cam.scrollBy(-500f)
        assertEquals(0f, cam.x, 0.001f)
    }

    @Test
    fun cannotScrollRightOfLevel() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f)
        cam.scrollBy(99999f)
        assertEquals(2400f - 640f, cam.x, 0.001f)
    }

    @Test
    fun smallLevelStaysAtZero() {
        val cam = Camera(viewWidth = 800f, worldWidth = 400f)
        cam.scrollBy(100f)
        assertEquals(0f, cam.x, 0.001f)
    }

    @Test
    fun snapCentersTarget() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f)
        cam.snapTo(1000f)
        assertEquals(680f, cam.x, 0.001f)
    }

    @Test
    fun followMovesTowardTargetWithoutOvershoot() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f)
        val goal = 1000f - 320f
        var prev = cam.x
        repeat(200) {
            cam.follow(1000f, 180f, 0.016f)
            assertTrue(cam.x >= prev)
            assertTrue(cam.x <= goal + 0.001f)
            prev = cam.x
        }
        assertEquals(goal, cam.x, 1f)
    }

    @Test
    fun scrollsVerticallyInsideTallLevel() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f, worldHeight = 720f)
        cam.scrollBy(0f, 5000f)
        assertEquals(720f - 360f, cam.y, 0.001f)
        cam.scrollBy(0f, -9999f)
        assertEquals(0f, cam.y, 0.001f)
    }

    @Test
    fun followsHeroUpwardInTallLevel() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f, worldHeight = 1000f)
        cam.snapTo(500f, 900f)                 // герой внизу уровня
        val low = cam.y
        repeat(200) { cam.follow(500f, 300f, 0.016f) }   // герой залез наверх
        assertTrue(cam.y < low - 300f)
        assertTrue(cam.y >= 0f)
    }

    @Test
    fun shortLevelHasNoVerticalScroll() {
        val cam = Camera(viewWidth = 640f, worldWidth = 2400f)
        cam.follow(500f, 5000f, 0.5f)
        assertEquals(0f, cam.y, 0.001f)
    }

    @Test
    fun resizeKeepsCameraInsideLevel() {
        val cam = Camera(viewWidth = 640f, worldWidth = 1000f)
        cam.scrollTo(360f)
        cam.resize(viewWidth = 800f, worldWidth = 1000f)
        assertEquals(200f, cam.x, 0.001f)
    }
}
