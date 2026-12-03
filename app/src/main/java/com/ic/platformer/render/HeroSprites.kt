package com.ic.platformer.render

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import com.ic.platformer.R
import com.ic.platformer.logic.HeroKind

class HeroSprites(res: Resources, private val hero: HeroKind) {
    private val sheets = HashMap<AnimId, Bitmap>()
    private val src = Rect()
    private val dst = Rect()

    init {
        val opts = BitmapFactory.Options().apply { inScaled = false }   // не растягивать под плотность экрана
        for (anim in AnimId.values()) {
            sheets[anim] = BitmapFactory.decodeResource(res, resId(hero, anim), opts)
        }
    }

    fun spec(anim: AnimId): AnimSpec = SpriteSpecs.of(hero, anim)

    fun draw(canvas: Canvas, anim: AnimId, frame: Int, footX: Int, footY: Int, facing: Int, paint: Paint?) {
        val s = SpriteSpecs.of(hero, anim)
        val f = frame.coerceIn(0, s.frames - 1)
        val col = f % s.cols
        val row = f / s.cols
        src.set(col * s.frameW, row * s.frameH, (col + 1) * s.frameW, (row + 1) * s.frameH)
        val bmp = sheets.getValue(anim)
        if (facing >= 0) {
            dst.set(footX - s.anchorX, footY - s.anchorY, footX - s.anchorX + s.frameW, footY - s.anchorY + s.frameH)
            canvas.drawBitmap(bmp, src, dst, paint)
        } else {
            canvas.save()
            canvas.translate(footX.toFloat(), 0f)
            canvas.scale(-1f, 1f)
            dst.set(-s.anchorX, footY - s.anchorY, -s.anchorX + s.frameW, footY - s.anchorY + s.frameH)
            canvas.drawBitmap(bmp, src, dst, paint)
            canvas.restore()
        }
    }

    private fun resId(hero: HeroKind, anim: AnimId): Int = when (hero) {
        HeroKind.BOY -> when (anim) {
            AnimId.IDLE -> R.drawable.boy_idle
            AnimId.WALK -> R.drawable.boy_walk
            AnimId.JUMP -> R.drawable.boy_jump
            AnimId.ATTACK -> R.drawable.boy_attack
            AnimId.CLIMB -> R.drawable.boy_climb
        }
        HeroKind.GIRL -> when (anim) {
            AnimId.IDLE -> R.drawable.girl_idle
            AnimId.WALK -> R.drawable.girl_walk
            AnimId.JUMP -> R.drawable.girl_jump
            AnimId.ATTACK -> R.drawable.girl_attack
            AnimId.CLIMB -> R.drawable.girl_climb
        }
    }
}
