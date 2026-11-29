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
 * Renders at 1.16x visual scale anchored cleanly at feet without expanding
 * the physics hitbox, supports smooth acrobatic backflip rotations, and renders
 * culturally authentic regional motifs across all 9 Iranian outfits and 8 states.
 */
class CharacterRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.9f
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
        dashActive: Boolean = false,
        backflipAngleDeg: Float = 0f,
        isBackflipping: Boolean = false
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
                legSwing = stride * 5.8f
                armSwing = -stride * 4.8f
                bodyOffsetY = -abs(stride) * 2.1f
                leanDeg = 3.8f
            }
            PlayerAnimState.RUNNING -> {
                val stride = sin((animTime * 16.5f).toDouble()).toFloat()
                legSwing = stride * 8.8f
                armSwing = -stride * 7.2f
                bodyOffsetY = -abs(stride) * 3.3f
                leanDeg = 9.5f
                scaleX = 1.03f
                scaleY = 0.97f
            }
            PlayerAnimState.JUMPING -> {
                scaleX = 0.93f
                scaleY = 1.08f
                legSwing = if (isBackflipping) 5.5f else 3.8f
                armRaise = if (isBackflipping) -6f else -10.5f
                leanDeg = -3f
            }
            PlayerAnimState.FALLING -> {
                scaleX = 0.95f
                scaleY = 1.05f
                legSwing = if (isBackflipping) 4.5f else -2.5f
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

        // Subtle tuck when executing acrobatic backflip
        val flipTuckScale = if (isBackflipping) 0.94f else 1f
        val visualScale = 1.16f

        canvas.save()
        canvas.translate(cx, bottomY + bodyOffsetY)
        if (!facingRight) {
            canvas.scale(-1f, 1f)
        }
        canvas.scale(visualScale, visualScale)
        canvas.rotate(leanDeg + backflipAngleDeg, 0f, -height * 0.46f)
        canvas.scale(scaleX * flipTuckScale, scaleY * flipTuckScale)

        // Subtle air-boost trail ring during backflip
        if (isBackflipping) {
            strokePaint.color = 0x774DD0E1
            strokePaint.strokeWidth = 2.4f
            canvas.drawCircle(0f, -height * 0.48f, 22f, strokePaint)
            strokePaint.color = 0xFF111D24.toInt()
            strokePaint.strokeWidth = 1.9f
        }

        // 1. Dynamic flowing multi-curve Iranian scarf / shawl tail
        val wave = sin((animTime * 11f).toDouble()).toFloat() * 3.4f
        val scarfLen = if (animState == PlayerAnimState.RUNNING || dashActive || isBackflipping) 18.5f else 12f
        scarfPath.reset()
        scarfPath.moveTo(-4f, -height * 0.62f)
        scarfPath.quadTo(-10f - scarfLen * 0.45f, -height * 0.67f + wave, -6f - scarfLen, -height * 0.51f - wave * 0.6f)
        scarfPath.lineTo(-4f - scarfLen * 0.85f, -height * 0.42f - wave * 0.4f)
        scarfPath.quadTo(-8f, -height * 0.54f, -3f, -height * 0.56f)
        scarfPath.close()
        fillPaint.color = skin.scarfColor
        canvas.drawPath(scarfPath, fillPaint)
        canvas.drawPath(scarfPath, strokePaint)

        // 2. Back Arm (shaded for 3D cartoon depth)
        drawArm(canvas, -6.2f - armSwing * 0.6f, -height * 0.56f + armRaise * 0.45f, darken(skin.jacketColor, 0.78f))

        // 3. Articulated Legs & Persian-accented Sneakers
        drawLeg(canvas, -4.4f - legSwing * 0.72f, -15.5f, darken(skin.pantsColor, 0.80f), darken(skin.shoeColor, 0.84f), skin.trimColor)
        drawLeg(canvas, 3.4f + legSwing, -15.5f, skin.pantsColor, skin.shoeColor, skin.trimColor)

        // 4. Torso with shading, shadow edge, and regional cultural motif
        rect.set(-9.8f, -height * 0.64f, 9.8f, -14.2f)
        fillPaint.color = darken(skin.jacketColor, 0.88f)
        canvas.drawRoundRect(rect, 7.2f, 7.2f, fillPaint)

        // Main lit chest area
        rect.set(-8.6f, -height * 0.63f, 8.8f, -15.2f)
        fillPaint.color = skin.jacketColor
        canvas.drawRoundRect(rect, 6.5f, 6.5f, fillPaint)

        // Warm rim highlight
        fillPaint.color = lighten(skin.jacketColor, 1.18f)
        rect.set(-3.5f, -height * 0.61f, 6.2f, -16.5f)
        canvas.drawRoundRect(rect, 4f, 4f, fillPaint)

        // Regional Motif Overlay on torso
        drawRegionalTorsoMotif(canvas, height, skin)

        rect.set(-9.8f, -height * 0.64f, 9.8f, -14.2f)
        canvas.drawRoundRect(rect, 7.2f, 7.2f, strokePaint)

        // 5. Scarf / Collar wrap with trim fold
        rect.set(-8.8f, -height * 0.68f, 8.8f, -height * 0.565f)
        fillPaint.color = skin.scarfColor
        canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
        fillPaint.color = lighten(skin.scarfColor, 1.14f)
        rect.set(-6f, -height * 0.67f, 6f, -height * 0.62f)
        canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
        rect.set(-8.8f, -height * 0.68f, 8.8f, -height * 0.565f)
        canvas.drawRoundRect(rect, 5f, 5f, strokePaint)

        // 6. Front Arm with cuff & hand
        drawArm(canvas, 4.8f + armSwing * 0.65f, -height * 0.55f + armRaise * 0.5f, skin.jacketColor, skin.trimColor)

        // 7. Neck & Expressive Cartoon Head
        fillPaint.color = 0xFFE2A475.toInt()
        canvas.drawRect(-3.2f, -height * 0.74f, 3.2f, -height * 0.65f, fillPaint)

        val headCy = -height * 0.835f
        // Ear (back side)
        fillPaint.color = 0xFFE6AC7E.toInt()
        canvas.drawCircle(-7.6f, headCy + 1.2f, 2.8f, fillPaint)
        canvas.drawCircle(-7.6f, headCy + 1.2f, 2.8f, strokePaint)

        // Head shadow base + warm skin lit front
        fillPaint.color = 0xFFE7AE80.toInt()
        canvas.drawCircle(0.8f, headCy, 10.6f, fillPaint)
        fillPaint.color = 0xFFF7C9A0.toInt()
        canvas.drawCircle(1.5f, headCy - 0.4f, 9.7f, fillPaint)

        // Warm cheek blush & subtle nose tip
        fillPaint.color = 0x4CE76F51
        canvas.drawCircle(5.6f, headCy + 3.0f, 2.4f, fillPaint)
        fillPaint.color = 0xFFE2A273.toInt()
        canvas.drawCircle(10.0f, headCy + 1.2f, 1.7f, fillPaint)

        // Head outline
        canvas.drawCircle(0.8f, headCy, 10.6f, strokePaint)

        // 8. Hair & Optional Regional Headwear
        drawHairAndHeadwear(canvas, headCy, skin)

        // 9. Expressive Eyes, Brow & Mouth
        if (animState == PlayerAnimState.DEATH) {
            strokePaint.strokeWidth = 2f
            canvas.drawLine(2.2f, headCy - 2.2f, 6.4f, headCy + 2.0f, strokePaint)
            canvas.drawLine(6.4f, headCy - 2.2f, 2.2f, headCy + 2.0f, strokePaint)
            strokePaint.strokeWidth = 1.9f
        } else {
            // Eye white
            fillPaint.color = Color.WHITE
            canvas.drawOval(2.4f, headCy - 3.8f, 8.8f, headCy + 2.2f, fillPaint)
            // Iris (deep Persian lapis blue-brown)
            fillPaint.color = 0xFF1D3557.toInt()
            canvas.drawCircle(6.2f, headCy - 0.7f, 2.4f, fillPaint)
            // Pupil + bright catchlight
            fillPaint.color = 0xFF0A1116.toInt()
            canvas.drawCircle(6.5f, headCy - 0.7f, 1.35f, fillPaint)
            fillPaint.color = Color.WHITE
            canvas.drawCircle(7.1f, headCy - 1.5f, 0.85f, fillPaint)

            // Determined or playful brow angle by state
            strokePaint.strokeWidth = 1.7f
            val browTilt = when {
                dashActive || animState == PlayerAnimState.RUNNING -> -1.1f
                animState == PlayerAnimState.JUMPING || isBackflipping -> 1.2f
                else -> 0f
            }
            canvas.drawLine(2.6f, headCy - 5.1f - browTilt * 0.5f, 8.5f, headCy - 5.4f + browTilt, strokePaint)
            strokePaint.strokeWidth = 1.9f
        }

        if (animState == PlayerAnimState.VICTORY || isBackflipping) {
            fillPaint.color = Color.WHITE
            canvas.drawArc(2.5f, headCy + 2.2f, 8.2f, headCy + 6.4f, 0f, 180f, true, fillPaint)
        } else if (animState != PlayerAnimState.DEATH) {
            strokePaint.strokeWidth = 1.3f
            canvas.drawLine(4.8f, headCy + 4.4f, 7.6f, headCy + 4.0f, strokePaint)
            strokePaint.strokeWidth = 1.9f
        }

        canvas.restore()
    }

    private fun drawRegionalTorsoMotif(canvas: Canvas, height: Float, skin: PlayerSkin) {
        when (skin.motif) {
            OutfitMotif.ISFAHAN_ROSETTE -> {
                fillPaint.color = skin.trimColor
                canvas.drawCircle(1.2f, -height * 0.44f, 3.8f, fillPaint)
                fillPaint.color = skin.scarfColor
                canvas.drawCircle(1.2f, -height * 0.44f, 1.9f, fillPaint)
                rect.set(-8f, -height * 0.28f, 8f, -height * 0.23f)
                fillPaint.color = skin.trimColor
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.GILAN_FLORAL_VEST, OutfitMotif.MAZANDARAN_HIGHLAND -> {
                fillPaint.color = skin.scarfColor
                rect.set(-8.6f, -height * 0.56f, -3.5f, -15.8f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                rect.set(3.5f, -height * 0.56f, 8.6f, -15.8f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                fillPaint.color = skin.trimColor
                canvas.drawCircle(6f, -height * 0.43f, 1.5f, fillPaint)
                canvas.drawCircle(6f, -height * 0.32f, 1.5f, fillPaint)
            }
            OutfitMotif.KHUZESTAN_KEFFIYEH, OutfitMotif.AZERBAIJAN_EMBROIDERED -> {
                fillPaint.color = skin.trimColor
                rect.set(-1.5f, -height * 0.58f, 2.5f, -15.8f)
                canvas.drawRoundRect(rect, 1.5f, 1.5f, fillPaint)
                rect.set(-8.5f, -height * 0.30f, 8.5f, -height * 0.23f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.HORMOZGAN_BANDARI -> {
                fillPaint.color = skin.trimColor
                rect.set(-8.5f, -height * 0.34f, 8.5f, -height * 0.29f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                fillPaint.color = skin.scarfColor
                rect.set(-8.5f, -height * 0.27f, 8.5f, -height * 0.22f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.BEHBAHAN_ARJAN -> {
                // Crimson Elamite/Persian ceremonial trim & Golden Arjan Ring chest emblem
                fillPaint.color = skin.trimColor
                rect.set(-8.5f, -height * 0.29f, 8.5f, -height * 0.22f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                strokePaint.color = 0xFFFFD166.toInt()
                strokePaint.strokeWidth = 2.0f
                canvas.drawArc(-3.0f, -height * 0.50f, 5.4f, -height * 0.34f, 45f, 270f, false, strokePaint)
                strokePaint.color = 0xFF111D24.toInt()
                strokePaint.strokeWidth = 1.9f
            }
            OutfitMotif.KERMAN_PATEH -> {
                // Kermani Pateh botteh paisley/diamond embroidery across torso
                fillPaint.color = skin.scarfColor
                detailPath.reset()
                detailPath.moveTo(1.2f, -height * 0.52f)
                detailPath.lineTo(5.6f, -height * 0.41f)
                detailPath.lineTo(1.2f, -height * 0.30f)
                detailPath.lineTo(-3.2f, -height * 0.41f)
                detailPath.close()
                canvas.drawPath(detailPath, fillPaint)
                fillPaint.color = skin.trimColor
                canvas.drawCircle(1.2f, -height * 0.41f, 2.0f, fillPaint)
                rect.set(-8.5f, -height * 0.27f, 8.5f, -height * 0.22f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            else -> {
                fillPaint.color = skin.trimColor
                rect.set(-8f, -height * 0.44f, 8f, -height * 0.37f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
        }
    }

    private fun drawHairAndHeadwear(canvas: Canvas, headCy: Float, skin: PlayerSkin) {
        when (skin.motif) {
            OutfitMotif.KHUZESTAN_KEFFIYEH -> {
                fillPaint.color = Color.WHITE
                detailPath.reset()
                detailPath.moveTo(-10.5f, headCy + 6.5f)
                detailPath.lineTo(-9.5f, headCy - 10.5f)
                detailPath.quadTo(1f, headCy - 13.5f, 8.5f, headCy - 7.5f)
                detailPath.lineTo(-4f, headCy - 2f)
                detailPath.lineTo(-6.2f, headCy + 8.5f)
                detailPath.close()
                canvas.drawPath(detailPath, fillPaint)
                canvas.drawPath(detailPath, strokePaint)
                fillPaint.color = 0xFF1A1A1A.toInt()
                rect.set(-9f, headCy - 10.8f, 7.8f, headCy - 7.6f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
            }
            OutfitMotif.YAZD_DESERT_WRAP -> {
                drawCurlyHair(canvas, headCy)
                fillPaint.color = skin.scarfColor
                rect.set(-9.8f, headCy - 9.2f, 8.8f, headCy - 5.2f)
                canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
                canvas.drawRoundRect(rect, 3f, 3f, strokePaint)
            }
            OutfitMotif.MAZANDARAN_HIGHLAND, OutfitMotif.AZERBAIJAN_EMBROIDERED -> {
                drawCurlyHair(canvas, headCy)
                fillPaint.color = skin.pantsColor
                rect.set(-9.2f, headCy - 13.8f, 7.8f, headCy - 6.6f)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                fillPaint.color = skin.trimColor
                rect.set(-8.6f, headCy - 8.4f, 7.2f, headCy - 6.4f)
                canvas.drawRoundRect(rect, 1.5f, 1.5f, fillPaint)
            }
            OutfitMotif.BEHBAHAN_ARJAN -> {
                drawCurlyHair(canvas, headCy)
                // Ancient Elamite-Persian golden headband circlet
                fillPaint.color = skin.trimColor
                rect.set(-9.6f, headCy - 9.0f, 8.8f, headCy - 6.0f)
                canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
                canvas.drawRoundRect(rect, 2f, 2f, strokePaint)
                fillPaint.color = skin.jacketColor
                canvas.drawCircle(2.5f, headCy - 7.5f, 1.6f, fillPaint)
            }
            OutfitMotif.KERMAN_PATEH -> {
                drawCurlyHair(canvas, headCy)
                // Kermani felt dome cap with turquoise-pateh band
                fillPaint.color = 0xFF4A3728.toInt()
                rect.set(-9.4f, headCy - 12.6f, 8.2f, headCy - 5.6f)
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
                fillPaint.color = skin.scarfColor
                rect.set(-8.8f, headCy - 7.8f, 7.6f, headCy - 5.6f)
                canvas.drawRoundRect(rect, 1.5f, 1.5f, fillPaint)
            }
            else -> drawCurlyHair(canvas, headCy)
        }
    }

    private fun drawCurlyHair(canvas: Canvas, headCy: Float) {
        fillPaint.color = 0xFF1B2229.toInt()
        canvas.drawCircle(-2.2f, headCy - 7.8f, 6.2f, fillPaint)
        canvas.drawCircle(3.8f, headCy - 8.1f, 5.4f, fillPaint)
        canvas.drawCircle(-7.0f, headCy - 3.6f, 4.5f, fillPaint)
        canvas.drawCircle(7.4f, headCy - 5.6f, 3.6f, fillPaint)
        // Subtle glossy hair highlight
        fillPaint.color = 0x44FFFFFF
        canvas.drawCircle(2.0f, headCy - 9.5f, 2.0f, fillPaint)
    }

    private fun drawArm(canvas: Canvas, centerX: Float, topY: Float, sleeveColor: Int, cuffColor: Int? = null) {
        rect.set(centerX - 3.4f, topY, centerX + 3.4f, topY + 11.5f)
        fillPaint.color = sleeveColor
        canvas.drawRoundRect(rect, 3.2f, 3.2f, fillPaint)
        if (cuffColor != null) {
            fillPaint.color = cuffColor
            canvas.drawRect(centerX - 3.1f, topY + 8.5f, centerX + 3.1f, topY + 11.0f, fillPaint)
        }
        canvas.drawRoundRect(rect, 3.2f, 3.2f, strokePaint)
        // Warm cartoon hand
        fillPaint.color = 0xFFF5C396.toInt()
        canvas.drawCircle(centerX, topY + 12.6f, 2.6f, fillPaint)
        canvas.drawCircle(centerX, topY + 12.6f, 2.6f, strokePaint)
    }

    private fun drawLeg(
        canvas: Canvas,
        centerX: Float,
        topY: Float,
        pantsColor: Int,
        shoeColor: Int,
        trimColor: Int
    ) {
        rect.set(centerX - 3.6f, topY, centerX + 3.6f, -4.6f)
        fillPaint.color = pantsColor
        canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
        canvas.drawRoundRect(rect, 3f, 3f, strokePaint)

        // Detailed sneaker with accent stripe & sole
        rect.set(centerX - 3.9f, -6.5f, centerX + 6.8f, 0f)
        fillPaint.color = shoeColor
        canvas.drawRoundRect(rect, 3.2f, 3.2f, fillPaint)
        fillPaint.color = trimColor
        canvas.drawRect(centerX - 1.5f, -4.4f, centerX + 4.5f, -2.6f, fillPaint)
        fillPaint.color = Color.WHITE
        canvas.drawRect(centerX - 3.3f, -1.9f, centerX + 6.1f, 0f, fillPaint)
        rect.set(centerX - 3.9f, -6.5f, centerX + 6.8f, 0f)
        canvas.drawRoundRect(rect, 3.2f, 3.2f, strokePaint)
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
