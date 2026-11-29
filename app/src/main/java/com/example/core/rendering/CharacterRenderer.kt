package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.features.player.OutfitMotif
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerSkin
import kotlin.math.abs
import kotlin.math.sin

/**
 * Upgraded modern-cartoon procedural character renderer for Arash (آرش).
 * Maintains unified proportions across all 8 animation states and renders
 * culturally authentic regional motifs for each Iranian outfit.
 */
class CharacterRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.0f
        color = 0xFF111D24.toInt()
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val scarfPath = Path()
    private val detailPath = Path()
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

        var scaleX = 1f
        var scaleY = 1f
        var bodyOffsetY = 0f
        var leanDeg = 0f
        var legSwing = 0f
        var armSwing = 0f
        var armRaise = 0f

        when (animState) {
            PlayerAnimState.IDLE -> {
                val breath = sin((animTime * 3.4f).toDouble()).toFloat()
                scaleY = 1f + breath * 0.022f
                scaleX = 1f - breath * 0.014f
                bodyOffsetY = breath * 0.9f
            }
            PlayerAnimState.WALKING -> {
                val stride = sin((animTime * 10.5f).toDouble()).toFloat()
                legSwing = stride * 5.5f
                armSwing = -stride * 4.5f
                bodyOffsetY = -abs(stride) * 2.0f
                leanDeg = 3.5f
            }
            PlayerAnimState.RUNNING -> {
                val stride = sin((animTime * 16.5f).toDouble()).toFloat()
                legSwing = stride * 8.5f
                armSwing = -stride * 7.0f
                bodyOffsetY = -abs(stride) * 3.2f
                leanDeg = 9f
                scaleX = 1.03f
                scaleY = 0.97f
            }
            PlayerAnimState.JUMPING -> {
                scaleX = 0.92f
                scaleY = 1.09f
                legSwing = 3.5f
                armRaise = -10f
                leanDeg = -3f
            }
            PlayerAnimState.FALLING -> {
                scaleX = 0.95f
                scaleY = 1.05f
                legSwing = -2.5f
                armRaise = -6f
                leanDeg = 4.5f
            }
            PlayerAnimState.LANDING -> {
                scaleX = 1.13f
                scaleY = 0.87f
                bodyOffsetY = 2.0f
            }
            PlayerAnimState.DEATH -> {
                leanDeg = animTime * 680f
                scaleX = (1f - animTime * 1.45f).coerceAtLeast(0.28f)
                scaleY = scaleX
            }
            PlayerAnimState.VICTORY -> {
                val hop = abs(sin((animTime * 5.5f).toDouble()).toFloat())
                bodyOffsetY = -hop * 9f
                armRaise = -14f
            }
        }

        if (dashActive) {
            scaleX = 1.18f
            scaleY = 0.85f
            leanDeg = 13f
        }

        canvas.save()
        canvas.translate(cx, bottomY + bodyOffsetY)
        if (!facingRight) {
            canvas.scale(-1f, 1f)
        }
        canvas.rotate(leanDeg, 0f, -height * 0.45f)
        canvas.scale(scaleX, scaleY)

        // 1. Dynamic flowing scarf / shawl tail
        val wave = sin((animTime * 11f).toDouble()).toFloat() * 3.2f
        val scarfLen = if (animState == PlayerAnimState.RUNNING || dashActive) 17f else 11f
        scarfPath.reset()
        scarfPath.moveTo(-4f, -height * 0.62f)
        scarfPath.quadTo(-10f - scarfLen * 0.45f, -height * 0.66f + wave, -6f - scarfLen, -height * 0.51f - wave * 0.6f)
        scarfPath.lineTo(-4f - scarfLen * 0.85f, -height * 0.43f - wave * 0.4f)
        scarfPath.quadTo(-8f, -height * 0.54f, -3f, -height * 0.56f)
        scarfPath.close()
        fillPaint.color = skin.scarfColor
        canvas.drawPath(scarfPath, fillPaint)
        canvas.drawPath(scarfPath, strokePaint)

        // 2. Back Arm (for depth)
        drawArm(canvas, -6f - armSwing * 0.6f, -height * 0.56f + armRaise * 0.45f, darken(skin.jacketColor, 0.80f))

        // 3. Legs & Sneakers (unified proportions)
        drawLeg(canvas, -4.2f - legSwing * 0.72f, -15.5f, darken(skin.pantsColor, 0.82f), darken(skin.shoeColor, 0.85f))
        drawLeg(canvas, 3.2f + legSwing, -15.5f, skin.pantsColor, skin.shoeColor)

        // 4. Torso with shading & regional cultural motif
        rect.set(-9.5f, -height * 0.64f, 9.5f, -14.5f)
        fillPaint.color = skin.jacketColor
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint)

        // Subtle vertical torso highlight
        fillPaint.color = lighten(skin.jacketColor, 1.16f)
        rect.set(-4f, -height * 0.62f, 6f, -16f)
        canvas.drawRoundRect(rect, 4f, 4f, fillPaint)

        // Regional Motif Overlay on torso
        drawRegionalTorsoMotif(canvas, height, skin)

        rect.set(-9.5f, -height * 0.64f, 9.5f, -14.5f)
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint)

        // 5. Scarf / Collar wrap
        rect.set(-8.5f, -height * 0.68f, 8.5f, -height * 0.57f)
        fillPaint.color = skin.scarfColor
        canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
        canvas.drawRoundRect(rect, 5f, 5f, strokePaint)

        // 6. Front Arm with cuff
        drawArm(canvas, 4.5f + armSwing * 0.65f, -height * 0.55f + armRaise * 0.5f, skin.jacketColor, skin.trimColor)

        // 7. Neck & Head (refined cartoon proportions)
        fillPaint.color = 0xFFE6AD7E.toInt()
        canvas.drawRect(-3f, -height * 0.74f, 3f, -height * 0.65f, fillPaint)

        val headCy = -height * 0.83f
        fillPaint.color = 0xFFF5C396.toInt()
        canvas.drawCircle(1f, headCy, 10.2f, fillPaint)
        // Warm cheek blush
        fillPaint.color = 0x44E76F51
        canvas.drawCircle(5.5f, headCy + 2.8f, 2.4f, fillPaint)

        fillPaint.color = 0xFFF5C396.toInt()
        canvas.drawCircle(1f, headCy, 10.2f, strokePaint)

        // 8. Hair & Optional Regional Headwear (respectful cultural touches)
        drawHairAndHeadwear(canvas, headCy, skin)

        // 9. Expressive Eyes & Eyebrow
        if (animState == PlayerAnimState.DEATH) {
            strokePaint.strokeWidth = 2f
            canvas.drawLine(2f, headCy - 2f, 6f, headCy + 2f, strokePaint)
            canvas.drawLine(6f, headCy - 2f, 2f, headCy + 2f, strokePaint)
            strokePaint.strokeWidth = 2.0f
        } else {
            // Eye white
            fillPaint.color = Color.WHITE
            canvas.drawOval(2.2f, headCy - 3.4f, 8.6f, headCy + 2.2f, fillPaint)
            // Iris
            fillPaint.color = 0xFF1D3557.toInt()
            canvas.drawCircle(6.1f, headCy - 0.5f, 2.3f, fillPaint)
            // Pupil + catchlight
            fillPaint.color = 0xFF0A1116.toInt()
            canvas.drawCircle(6.3f, headCy - 0.5f, 1.3f, fillPaint)
            fillPaint.color = Color.WHITE
            canvas.drawCircle(7.0f, headCy - 1.3f, 0.8f, fillPaint)

            // Eyebrow
            strokePaint.strokeWidth = 1.6f
            canvas.drawLine(2.8f, headCy - 4.8f, 8.4f, headCy - 5.4f, strokePaint)
            strokePaint.strokeWidth = 2.0f
        }

        if (animState == PlayerAnimState.VICTORY) {
            fillPaint.color = Color.WHITE
            canvas.drawArc(2f, headCy + 2f, 8f, headCy + 6.5f, 0f, 180f, true, fillPaint)
        }

        canvas.restore()
    }

    private fun drawRegionalTorsoMotif(canvas: Canvas, height: Float, skin: PlayerSkin) {
        when (skin.motif) {
            OutfitMotif.ISFAHAN_ROSETTE -> {
                // Turquoise Shamsa rosette badge + gold waist trim
                fillPaint.color = skin.trimColor
                canvas.drawCircle(1f, -height * 0.44f, 3.6f, fillPaint)
                fillPaint.color = skin.scarfColor
                canvas.drawCircle(1f, -height * 0.44f, 1.8f, fillPaint)
                rect.set(-8f, -height * 0.28f, 8f, -height * 0.23f)
                fillPaint.color = skin.trimColor
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.GILAN_FLORAL_VEST, OutfitMotif.MAZANDARAN_HIGHLAND -> {
                // Open patterned vest strip
                fillPaint.color = skin.scarfColor
                rect.set(-8.5f, -height * 0.56f, -3.5f, -16f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                rect.set(3.5f, -height * 0.56f, 8.5f, -16f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                fillPaint.color = skin.trimColor
                canvas.drawCircle(6f, -height * 0.43f, 1.5f, fillPaint)
                canvas.drawCircle(6f, -height * 0.32f, 1.5f, fillPaint)
            }
            OutfitMotif.KHUZESTAN_KEFFIYEH, OutfitMotif.AZERBAIJAN_EMBROIDERED -> {
                // Vertical embroidered front placket & golden sash
                fillPaint.color = skin.trimColor
                rect.set(-1.5f, -height * 0.58f, 2.5f, -16f)
                canvas.drawRoundRect(rect, 1.5f, 1.5f, fillPaint)
                rect.set(-8.5f, -height * 0.30f, 8.5f, -height * 0.23f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.HORMOZGAN_BANDARI -> {
                // Vibrant double diagonal Bandari hem stripes
                fillPaint.color = skin.trimColor
                rect.set(-8.5f, -height * 0.34f, 8.5f, -height * 0.29f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                fillPaint.color = skin.scarfColor
                rect.set(-8.5f, -height * 0.27f, 8.5f, -height * 0.22f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            else -> {
                // Classic / Yazd / Shiraz geometric chest stripe
                fillPaint.color = skin.trimColor
                rect.set(-8f, -height * 0.44f, 8f, -height * 0.37f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
        }
    }

    private fun drawHairAndHeadwear(canvas: Canvas, headCy: Float, skin: PlayerSkin) {
        when (skin.motif) {
            OutfitMotif.KHUZESTAN_KEFFIYEH -> {
                // Flowing Chafiyeh with neat dark Agal ring
                fillPaint.color = Color.WHITE
                detailPath.reset()
                detailPath.moveTo(-10f, headCy + 6f)
                detailPath.lineTo(-9f, headCy - 10f)
                detailPath.quadTo(1f, headCy - 13f, 8f, headCy - 7f)
                detailPath.lineTo(-4f, headCy - 2f)
                detailPath.lineTo(-6f, headCy + 8f)
                detailPath.close()
                canvas.drawPath(detailPath, fillPaint)
                canvas.drawPath(detailPath, strokePaint)
                // Agal band
                fillPaint.color = 0xFF1A1A1A.toInt()
                rect.set(-8.5f, headCy - 10.5f, 7.5f, headCy - 7.5f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.YAZD_DESERT_WRAP -> {
                // Lightweight desert headband wrap + curls peeking out
                drawCurlyHair(canvas, headCy)
                fillPaint.color = skin.scarfColor
                rect.set(-9.5f, headCy - 9f, 8.5f, headCy - 5.2f)
                canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
                canvas.drawRoundRect(rect, 3f, 3f, strokePaint)
            }
            OutfitMotif.MAZANDARAN_HIGHLAND, OutfitMotif.AZERBAIJAN_EMBROIDERED -> {
                // Styled wool / embroidered cap over dark hair
                drawCurlyHair(canvas, headCy)
                fillPaint.color = skin.pantsColor
                rect.set(-9f, headCy - 13.5f, 7.5f, headCy - 6.5f)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                fillPaint.color = skin.trimColor
                rect.set(-8.5f, headCy - 8.2f, 7f, headCy - 6.2f)
                canvas.drawRoundRect(rect, 1.5f, 1.5f, fillPaint)
            }
            else -> drawCurlyHair(canvas, headCy)
        }
    }

    private fun drawCurlyHair(canvas: Canvas, headCy: Float) {
        fillPaint.color = 0xFF1D232A.toInt()
        canvas.drawCircle(-2f, headCy - 7.5f, 6.0f, fillPaint)
        canvas.drawCircle(3.8f, headCy - 7.8f, 5.2f, fillPaint)
        canvas.drawCircle(-6.8f, headCy - 3.5f, 4.4f, fillPaint)
        canvas.drawCircle(7.2f, headCy - 5.5f, 3.4f, fillPaint)
    }

    private fun drawArm(canvas: Canvas, centerX: Float, topY: Float, sleeveColor: Int, cuffColor: Int? = null) {
        rect.set(centerX - 3.3f, topY, centerX + 3.3f, topY + 12.5f)
        fillPaint.color = sleeveColor
        canvas.drawRoundRect(rect, 3.2f, 3.2f, fillPaint)
        if (cuffColor != null) {
            fillPaint.color = cuffColor
            canvas.drawRect(centerX - 3.1f, topY + 9f, centerX + 3.1f, topY + 11.5f, fillPaint)
        }
        canvas.drawRoundRect(rect, 3.2f, 3.2f, strokePaint)
    }

    private fun drawLeg(
        canvas: Canvas,
        centerX: Float,
        topY: Float,
        pantsColor: Int,
        shoeColor: Int
    ) {
        rect.set(centerX - 3.5f, topY, centerX + 3.5f, -4.5f)
        fillPaint.color = pantsColor
        canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
        canvas.drawRoundRect(rect, 3f, 3f, strokePaint)

        // Modern sneaker with white sole
        rect.set(centerX - 3.8f, -6.2f, centerX + 6.4f, 0f)
        fillPaint.color = shoeColor
        canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
        fillPaint.color = Color.WHITE
        canvas.drawRect(centerX - 3.2f, -1.8f, centerX + 5.8f, 0f, fillPaint)
        rect.set(centerX - 3.8f, -6.2f, centerX + 6.4f, 0f)
        canvas.drawRoundRect(rect, 3f, 3f, strokePaint)
    }

    private fun darken(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun lighten(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
