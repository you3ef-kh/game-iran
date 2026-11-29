package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkin
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable modern-cartoon procedural renderer for Arash (آرش).
 * Used both in the 60 FPS SurfaceView gameplay and in the Character Sheet preview.
 */
class CharacterRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        color = 0xFF111D24.toInt()
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val scarfPath = Path()
    private val rect = RectF()

    fun drawCharacter(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        facingRight: Boolean,
        animState: PlayerAnimState,
        animTime: Float,
        skin: PlayerSkin,
        dashActive: Boolean = false
    ) {
        val cx = x + width * 0.5f
        val bottomY = y + height

        // Squash & stretch per animation state
        var scaleX = 1f
        var scaleY = 1f
        var bodyOffsetY = 0f
        var leanDeg = 0f
        var legSwing = 0f
        var armRaise = 0f

        when (animState) {
            PlayerAnimState.IDLE -> {
                val breath = sin((animTime * 3.5f).toDouble()).toFloat()
                scaleY = 1f + breath * 0.025f
                scaleX = 1f - breath * 0.015f
                bodyOffsetY = breath * 1.2f
            }
            PlayerAnimState.WALKING -> {
                legSwing = sin((animTime * 11f).toDouble()).toFloat() * 6f
                bodyOffsetY = -kotlin.math.abs(sin((animTime * 11f).toDouble()).toFloat()) * 2.2f
                leanDeg = 4f
            }
            PlayerAnimState.RUNNING -> {
                legSwing = sin((animTime * 17f).toDouble()).toFloat() * 9.5f
                bodyOffsetY = -kotlin.math.abs(sin((animTime * 17f).toDouble()).toFloat()) * 3.5f
                leanDeg = 10f
                scaleX = 1.04f
                scaleY = 0.96f
            }
            PlayerAnimState.JUMPING -> {
                scaleX = 0.90f
                scaleY = 1.12f
                armRaise = -12f
                leanDeg = -4f
            }
            PlayerAnimState.FALLING -> {
                scaleX = 0.94f
                scaleY = 1.06f
                armRaise = -7f
                leanDeg = 5f
            }
            PlayerAnimState.LANDING -> {
                scaleX = 1.16f
                scaleY = 0.84f
                bodyOffsetY = 2.5f
            }
            PlayerAnimState.DEATH -> {
                val spin = animTime * 720f
                leanDeg = spin
                scaleX = (1f - animTime * 1.6f).coerceAtLeast(0.25f)
                scaleY = scaleX
            }
            PlayerAnimState.VICTORY -> {
                val hop = kotlin.math.abs(sin((animTime * 6f).toDouble()).toFloat())
                bodyOffsetY = -hop * 10f
                armRaise = -16f
                scaleX = 1.03f
                scaleY = 1.03f
            }
        }

        if (dashActive) {
            scaleX = 1.22f
            scaleY = 0.82f
            leanDeg = 14f
        }

        canvas.save()
        canvas.translate(cx, bottomY + bodyOffsetY)
        if (!facingRight) {
            canvas.scale(-1f, 1f)
        }
        canvas.rotate(leanDeg, 0f, -height * 0.45f)
        canvas.scale(scaleX, scaleY)

        // Trailing modern scarf
        val wave = sin((animTime * 12f).toDouble()).toFloat() * 3.5f
        val scarfLen = if (animState == PlayerAnimState.RUNNING || dashActive) 18f else 11f
        scarfPath.reset()
        scarfPath.moveTo(-4f, -height * 0.62f)
        scarfPath.quadTo(-10f - scarfLen * 0.4f, -height * 0.66f + wave, -6f - scarfLen, -height * 0.52f - wave * 0.6f)
        scarfPath.lineTo(-4f - scarfLen * 0.85f, -height * 0.44f - wave * 0.4f)
        scarfPath.quadTo(-8f, -height * 0.54f, -3f, -height * 0.56f)
        scarfPath.close()
        fillPaint.color = skin.scarfColor
        canvas.drawPath(scarfPath, fillPaint)
        canvas.drawPath(scarfPath, strokePaint)

        // Back leg & shoe
        drawLeg(canvas, -4f - legSwing * 0.7f, -15f, skin.pantsColor, skin.shoeColor, darken(skin.pantsColor, 0.82f))

        // Front leg & shoe
        drawLeg(canvas, 3f + legSwing, -15f, skin.pantsColor, skin.shoeColor, skin.pantsColor)

        // Torso (modern hoodie with Iranian geometric chest stripe)
        rect.set(-10f, -height * 0.64f, 10f, -14f)
        fillPaint.color = skin.jacketColor
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint)

        // Golden geometric chest trim
        fillPaint.color = skin.trimColor
        rect.set(-8f, -height * 0.44f, 8f, -height * 0.37f)
        canvas.drawRoundRect(rect, 2f, 2f, fillPaint)

        // Scarf collar
        rect.set(-9f, -height * 0.67f, 9f, -height * 0.57f)
        fillPaint.color = skin.scarfColor
        canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
        canvas.drawRoundRect(rect, 5f, 5f, strokePaint)

        // Front arm
        val armX = 5f - legSwing * 0.4f
        val armY = -height * 0.54f + armRaise * 0.5f
        rect.set(armX - 3.5f, armY, armX + 3.5f, armY + 13f)
        fillPaint.color = skin.jacketColor
        canvas.drawRoundRect(rect, 3.5f, 3.5f, fillPaint)
        canvas.drawRoundRect(rect, 3.5f, 3.5f, strokePaint)

        // Head
        val headCy = -height * 0.82f
        fillPaint.color = 0xFFF5C396.toInt()
        canvas.drawCircle(1f, headCy, 10.5f, fillPaint)
        canvas.drawCircle(1f, headCy, 10.5f, strokePaint)

        // Curly modern dark hair
        fillPaint.color = 0xFF1D232A.toInt()
        canvas.drawCircle(-2f, headCy - 7.5f, 6.2f, fillPaint)
        canvas.drawCircle(4f, headCy - 8f, 5.5f, fillPaint)
        canvas.drawCircle(-7f, headCy - 3.5f, 4.5f, fillPaint)
        canvas.drawCircle(7.5f, headCy - 5.5f, 3.6f, fillPaint)

        // Expressive cartoon eyes
        if (animState == PlayerAnimState.DEATH) {
            strokePaint.strokeWidth = 2f
            canvas.drawLine(2f, headCy - 2f, 6f, headCy + 2f, strokePaint)
            canvas.drawLine(6f, headCy - 2f, 2f, headCy + 2f, strokePaint)
            strokePaint.strokeWidth = 2.4f
        } else {
            fillPaint.color = Color.WHITE
            canvas.drawOval(2.5f, headCy - 3.5f, 8.5f, headCy + 2.2f, fillPaint)
            fillPaint.color = 0xFF111D24.toInt()
            canvas.drawCircle(6.2f, headCy - 0.5f, 2.1f, fillPaint)
            fillPaint.color = Color.WHITE
            canvas.drawCircle(6.8f, headCy - 1.3f, 0.8f, fillPaint)
        }

        // Smile / determined mouth
        if (animState == PlayerAnimState.VICTORY) {
            fillPaint.color = Color.WHITE
            canvas.drawArc(2f, headCy + 2f, 8f, headCy + 7f, 0f, 180f, true, fillPaint)
        }

        canvas.restore()
    }

    private fun drawLeg(
        canvas: Canvas,
        centerX: Float,
        topY: Float,
        pantsColor: Int,
        shoeColor: Int,
        overridePantsColor: Int
    ) {
        rect.set(centerX - 3.6f, topY, centerX + 3.6f, -4f)
        fillPaint.color = overridePantsColor
        canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
        canvas.drawRoundRect(rect, 3f, 3f, strokePaint)

        // Sneaker
        rect.set(centerX - 4f, -6f, centerX + 6.5f, 0f)
        fillPaint.color = shoeColor
        canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
        canvas.drawRoundRect(rect, 3f, 3f, strokePaint)
    }

    private fun darken(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
