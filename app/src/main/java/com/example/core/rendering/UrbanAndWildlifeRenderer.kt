package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.features.levels.UrbanPropKind
import com.example.features.levels.WildlifeSpecies
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.UrbanPropRuntime
import com.example.features.obstacles.WildlifeRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.abs
import kotlin.math.sin

/**
 * Modular, allocation-free Canvas renderer for:
 * 1. Iranian urban props & traffic atmosphere (skyscrapers, streetlights, traffic lights,
 *    taxis, buses, metro totems, Mehrabad passenger aircrafts, construction cranes).
 * 2. Custom interactive platform/obstacle skins (rideable city bus/taxi/train/telecabin roofs,
 *    asphalt roads, avoiding vehicle hazards, Zagros rolling rocks).
 * 3. Ecologically authentic Iranian wildlife & domestic animals with gentle life behaviors.
 */
class UrbanAndWildlifeRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val rect = RectF()
    private val path = Path()

    fun drawUrbanProp(canvas: Canvas, prop: UrbanPropRuntime, worldTime: Float) {
        val x = prop.x
        val y = prop.y
        val w = prop.def.width
        val h = prop.def.height
        when (prop.def.kind) {
            UrbanPropKind.SKY_TOWER -> {
                fillPaint.color = 0xFF2B3E52.toInt()
                canvas.drawRect(x, y, x + w, y + h, fillPaint)
                fillPaint.color = 0xFF48CAE4.toInt()
                fillPaint.alpha = 115
                var wy = y + 12f
                while (wy < y + h - 14f) {
                    canvas.drawRect(x + 8f, wy, x + w - 8f, wy + 7f, fillPaint)
                    wy += 16f
                }
                fillPaint.alpha = 255
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawRect(x + w * 0.48f, y - 16f, x + w * 0.52f, y, fillPaint)
            }
            UrbanPropKind.APARTMENT_BLOCK -> {
                fillPaint.color = 0xFFA67C5B.toInt()
                canvas.drawRect(x, y, x + w, y + h, fillPaint)
                fillPaint.color = 0xFF5D4635.toInt()
                canvas.drawRect(x - 3f, y - 5f, x + w + 3f, y + 4f, fillPaint)
                fillPaint.color = 0xFFFDF0D5.toInt()
                var wy = y + 12f
                while (wy < y + h - 18f) {
                    canvas.drawRect(x + 10f, wy, x + w * 0.42f, wy + 12f, fillPaint)
                    canvas.drawRect(x + w * 0.58f, wy, x + w - 10f, wy + 12f, fillPaint)
                    wy += 22f
                }
            }
            UrbanPropKind.TRAFFIC_LIGHT -> {
                fillPaint.color = 0xFF2B2D42.toInt()
                canvas.drawRect(x + 9f, y + 26f, x + 15f, y + h, fillPaint)
                rect.set(x, y, x + 24f, y + 48f)
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                val cycle = (worldTime % 4.5f)
                val redOn = cycle < 1.8f
                val amberOn = cycle in 1.8f..2.5f
                val greenOn = cycle > 2.5f
                fillPaint.color = if (redOn) 0xFFE63946.toInt() else 0xFF4A181C.toInt()
                canvas.drawCircle(x + 12f, y + 10f, 5f, fillPaint)
                fillPaint.color = if (amberOn) 0xFFFFCA3A.toInt() else 0xFF4F3E14.toInt()
                canvas.drawCircle(x + 12f, y + 24f, 5f, fillPaint)
                fillPaint.color = if (greenOn) 0xFF2EC4B6.toInt() else 0xFF13403A.toInt()
                canvas.drawCircle(x + 12f, y + 38f, 5f, fillPaint)
            }
            UrbanPropKind.STREET_LAMP -> {
                fillPaint.color = 0xFF343A40.toInt()
                canvas.drawRect(x + 5f, y + 8f, x + 10f, y + h, fillPaint)
                canvas.drawRect(x + 5f, y + 6f, x + 26f, y + 10f, fillPaint)
                fillPaint.color = Color.argb(65, 255, 224, 130)
                canvas.drawCircle(x + 24f, y + 14f, 20f, fillPaint)
                fillPaint.color = 0xFFFFE599.toInt()
                canvas.drawCircle(x + 24f, y + 12f, 5f, fillPaint)
            }
            UrbanPropKind.OVERPASS_PILLAR -> {
                fillPaint.color = 0xFF6C757D.toInt()
                canvas.drawRect(x + 8f, y, x + w - 8f, y + h, fillPaint)
                fillPaint.color = 0xFF495057.toInt()
                canvas.drawRect(x, y, x + w, y + 12f, fillPaint)
            }
            UrbanPropKind.PARK_BENCH -> {
                fillPaint.color = 0xFF8D5B34.toInt()
                canvas.drawRect(x, y, x + w, y + 10f, fillPaint)
                canvas.drawRect(x, y + 13f, x + w, y + 20f, fillPaint)
                fillPaint.color = 0xFF212529.toInt()
                canvas.drawRect(x + 6f, y + 20f, x + 10f, y + 30f, fillPaint)
                canvas.drawRect(x + w - 10f, y + 20f, x + w - 6f, y + 30f, fillPaint)
            }
            UrbanPropKind.CONSTRUCTION_CRANE -> {
                strokePaint.color = 0xFFFFB703.toInt()
                strokePaint.strokeWidth = 4f
                canvas.drawRect(x + 8f, y + 14f, x + 22f, y + h, strokePaint)
                canvas.drawLine(x - 20f, y + 14f, x + w, y + 14f, strokePaint)
                strokePaint.color = 0xFF495057.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(x + w - 14f, y + 14f, x + w - 14f, y + 54f, strokePaint)
                fillPaint.color = 0xFFE63946.toInt()
                canvas.drawRect(x - 22f, y + 8f, x - 4f, y + 20f, fillPaint)
            }
            UrbanPropKind.BILLBOARD -> {
                fillPaint.color = 0xFF2B2D42.toInt()
                canvas.drawRect(x + w * 0.45f, y + h * 0.55f, x + w * 0.55f, y + h, fillPaint)
                rect.set(x, y, x + w, y + h * 0.58f)
                fillPaint.color = 0xFF0096C7.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawRect(x + 8f, y + 8f, x + w - 8f, y + 16f, fillPaint)
            }
            UrbanPropKind.TAXI_DECOR -> drawVehicleSprite(canvas, x, y, w, h, isBus = false, isGreenTaxi = false, facingRight = prop.def.moveDx >= 0f)
            UrbanPropKind.CITY_BUS_DECOR -> drawVehicleSprite(canvas, x, y, w, h, isBus = true, isGreenTaxi = false, facingRight = prop.def.moveDx >= 0f)
            UrbanPropKind.AIRPLANE_FLYOVER -> drawAirplaneSprite(canvas, x, y, w, h, facingRight = prop.def.moveDx >= 0f)
            UrbanPropKind.RUNWAY_LIGHTS -> {
                val pulse = if (sin((worldTime * 6f + x * 0.05f).toDouble()) > 0.0) 230 else 80
                fillPaint.color = Color.argb(pulse, 255, 214, 102)
                canvas.drawCircle(x + 8f, y + 6f, 5f, fillPaint)
                fillPaint.color = 0xFF343A40.toInt()
                canvas.drawRect(x + 4f, y + 8f, x + 12f, y + 16f, fillPaint)
            }
            UrbanPropKind.METRO_SIGN -> {
                fillPaint.color = 0xFF1D3557.toInt()
                canvas.drawRect(x + 12f, y + 24f, x + 18f, y + h, fillPaint)
                fillPaint.color = 0xFF0077B6.toInt()
                canvas.drawCircle(x + 15f, y + 15f, 15f, fillPaint)
                fillPaint.color = 0xFFE63946.toInt()
                canvas.drawCircle(x + 15f, y + 15f, 9f, fillPaint)
                fillPaint.color = Color.WHITE
                canvas.drawRect(x + 10f, y + 12f, x + 20f, y + 18f, fillPaint)
            }
        }
    }

    fun drawCustomPlatform(canvas: Canvas, p: PlatformRuntime, worldTime: Float): Boolean {
        return when (p.def.visualStyle) {
            "city_bus" -> {
                drawVehicleSprite(canvas, p.x, p.y, p.width, p.height, isBus = true, isGreenTaxi = false, facingRight = p.vx >= -1f)
                true
            }
            "taxi_roof" -> {
                drawVehicleSprite(canvas, p.x, p.y, p.width, p.height, isBus = false, isGreenTaxi = false, facingRight = p.vx >= -1f)
                true
            }
            "green_taxi_roof" -> {
                drawVehicleSprite(canvas, p.x, p.y, p.width, p.height, isBus = false, isGreenTaxi = true, facingRight = p.vx >= -1f)
                true
            }
            "train_car" -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height - 6f)
                fillPaint.color = 0xFF1D4E89.toInt()
                canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
                fillPaint.color = 0xFFE63946.toInt()
                canvas.drawRect(p.x + 2f, p.y + 4f, p.x + p.width - 2f, p.y + 10f, fillPaint)
                fillPaint.color = 0xFFBDE0FE.toInt()
                var wx = p.x + 14f
                while (wx < p.x + p.width - 20f) {
                    canvas.drawRect(wx, p.y + 13f, wx + 16f, p.y + 23f, fillPaint)
                    wx += 24f
                }
                fillPaint.color = 0xFF111D24.toInt()
                canvas.drawCircle(p.x + 22f, p.y + p.height - 4f, 6f, fillPaint)
                canvas.drawCircle(p.x + p.width - 22f, p.y + p.height - 4f, 6f, fillPaint)
                true
            }
            "telecabin" -> {
                // Overhead ski-lift cabin deck (player rides roof/deck cleanly)
                strokePaint.color = 0xFF1D3557.toInt()
                strokePaint.strokeWidth = 2.5f
                canvas.drawLine(p.x + p.width * 0.5f, p.y - 34f, p.x + p.width * 0.5f, p.y, strokePaint)
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFFE63946.toInt()
                canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
                fillPaint.color = 0xFFFFF8EE.toInt()
                canvas.drawRect(p.x + 8f, p.y + 6f, p.x + p.width - 8f, p.y + p.height - 8f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
                true
            }
            "construction_lift" -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF495057.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFFFFB703.toInt()
                canvas.drawRect(p.x + 2f, p.y, p.x + p.width - 2f, p.y + 8f, fillPaint)
                strokePaint.color = 0xFF111D24.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
                true
            }
            "urban_road" -> {
                fillPaint.color = 0xFF2B303A.toInt()
                canvas.drawRect(p.x, p.y, p.x + p.width, p.y + p.height, fillPaint)
                fillPaint.color = 0xFFADB5BD.toInt()
                canvas.drawRect(p.x, p.y, p.x + p.width, p.y + 8f, fillPaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                var lx = p.x + 16f
                while (lx < p.x + p.width - 24f) {
                    canvas.drawRect(lx, p.y + 14f, lx + 20f, p.y + 18f, fillPaint)
                    lx += 38f
                }
                true
            }
            "rooftop" -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF4A5568.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFF90A4AE.toInt()
                canvas.drawRect(p.x, p.y, p.x + p.width, p.y + 9f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
                true
            }
            "pedestrian_bridge" -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF334E68.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFF48CAE4.toInt()
                canvas.drawRect(p.x + 4f, p.y + 2f, p.x + p.width - 4f, p.y + 7f, fillPaint)
                true
            }
            else -> false
        }
    }

    fun drawCustomMovingHazard(canvas: Canvas, t: TrapRuntime, drawX: Float, worldTime: Float): Boolean {
        val style = t.def.visualStyle
        if (style.isEmpty()) return false
        val facingRight = if (t.def.moveDx != 0f) {
            val period = if (t.def.cycleSec > 0f) t.def.cycleSec else 2.8f
            kotlin.math.cos((t.stateTimer * (2f * Math.PI.toFloat() / period)).toDouble()) * t.def.moveDx >= 0.0
        } else true

        return when (style) {
            "taxi_hazard" -> {
                drawVehicleSprite(canvas, drawX, t.y, t.width, t.height, isBus = false, isGreenTaxi = false, facingRight = facingRight)
                true
            }
            "green_taxi_hazard" -> {
                drawVehicleSprite(canvas, drawX, t.y, t.width, t.height, isBus = false, isGreenTaxi = true, facingRight = facingRight)
                true
            }
            "bus_hazard" -> {
                drawVehicleSprite(canvas, drawX, t.y, t.width, t.height, isBus = true, isGreenTaxi = false, facingRight = facingRight)
                true
            }
            "airplane" -> {
                drawAirplaneSprite(canvas, drawX, t.y, t.width, t.height, facingRight = facingRight)
                true
            }
            "rock_hazard" -> {
                val cx = drawX + t.width * 0.5f
                val cy = t.y + t.height * 0.5f
                val r = minOf(t.width, t.height) * 0.48f
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(worldTime * 190f)
                fillPaint.color = 0xFF6C6258.toInt()
                canvas.drawCircle(0f, 0f, r, fillPaint)
                fillPaint.color = 0xFF4A423A.toInt()
                canvas.drawCircle(-r * 0.3f, -r * 0.2f, r * 0.28f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                canvas.drawCircle(0f, 0f, r, strokePaint)
                canvas.restore()
                true
            }
            else -> false
        }
    }

    private fun drawVehicleSprite(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        isBus: Boolean,
        isGreenTaxi: Boolean,
        facingRight: Boolean
    ) {
        val bodyColor = when {
            isBus -> 0xFF1D6FA5.toInt()
            isGreenTaxi -> 0xFF2A9D8F.toInt()
            else -> 0xFFFFB703.toInt()
        }
        val trimColor = if (isBus) 0xFFE63946.toInt() else 0xFF212529.toInt()

        fillPaint.color = bodyColor
        rect.set(x, y + (if (isBus) 0f else 6f), x + w, y + h - 6f)
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint)

        if (!isBus) {
            // Sedan roof cabin & taxi sign
            rect.set(x + w * 0.22f, y, x + w * 0.78f, y + 11f)
            canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
            fillPaint.color = 0xFFFFCA3A.toInt()
            canvas.drawRect(x + w * 0.44f, y - 4f, x + w * 0.56f, y + 1f, fillPaint)
        } else {
            // City bus stripe
            fillPaint.color = trimColor
            canvas.drawRect(x + 2f, y + h * 0.52f, x + w - 2f, y + h * 0.62f, fillPaint)
        }

        // Windows
        fillPaint.color = 0xFFCAF0F8.toInt()
        if (isBus) {
            var wx = x + 10f
            while (wx < x + w - 16f) {
                canvas.drawRect(wx, y + 5f, wx + 16f, y + h * 0.45f, fillPaint)
                wx += 22f
            }
        } else {
            canvas.drawRect(x + w * 0.27f, y + 3f, x + w * 0.47f, y + 10f, fillPaint)
            canvas.drawRect(x + w * 0.53f, y + 3f, x + w * 0.73f, y + 10f, fillPaint)
        }

        // Headlight
        fillPaint.color = 0xFFFFF3B0.toInt()
        val hx = if (facingRight) x + w - 4f else x
        canvas.drawRect(hx, y + h * 0.55f, hx + 4f, y + h * 0.72f, fillPaint)

        // Wheels
        fillPaint.color = 0xFF111D24.toInt()
        canvas.drawCircle(x + w * 0.22f, y + h - 5f, 6f, fillPaint)
        canvas.drawCircle(x + w * 0.78f, y + h - 5f, 6f, fillPaint)
        fillPaint.color = 0xFFADB5BD.toInt()
        canvas.drawCircle(x + w * 0.22f, y + h - 5f, 2.5f, fillPaint)
        canvas.drawCircle(x + w * 0.78f, y + h - 5f, 2.5f, fillPaint)

        strokePaint.color = 0xFF111D24.toInt()
        strokePaint.strokeWidth = 1.8f
        rect.set(x, y + (if (isBus) 0f else 6f), x + w, y + h - 6f)
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint)
    }

    private fun drawAirplaneSprite(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, facingRight: Boolean) {
        val dir = if (facingRight) 1f else -1f
        val cx = x + w * 0.5f
        val cy = y + h * 0.55f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(dir, 1f)
        // Wing
        fillPaint.color = 0xFFCBD5E1.toInt()
        path.reset()
        path.moveTo(-6f, 0f)
        path.lineTo(-24f, -h * 0.45f)
        path.lineTo(10f, 0f)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Fuselage
        fillPaint.color = 0xFFF8FAFC.toInt()
        rect.set(-w * 0.48f, -7f, w * 0.48f, 7f)
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
        // Tail fin
        fillPaint.color = 0xFF0077B6.toInt()
        path.reset()
        path.moveTo(-w * 0.46f, -4f)
        path.lineTo(-w * 0.48f, -18f)
        path.lineTo(-w * 0.28f, -4f)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Cockpit & cabin windows
        fillPaint.color = 0xFF1D3557.toInt()
        canvas.drawRect(w * 0.24f, -4f, w * 0.39f, 0f, fillPaint)
        canvas.restore()
    }

    // --- WILDLIFE & DOMESTIC ANIMALS ---

    fun drawWildlife(canvas: Canvas, w: WildlifeRuntime, worldTime: Float) {
        val count = w.def.count.coerceIn(1, 5)
        for (i in 0 until count) {
            val offsetX = -i * 28f * if (w.facingRight) 1f else -1f
            val offsetY = if (w.def.species == WildlifeSpecies.EAGLE) -i * 12f else 0f
            drawSingleAnimal(
                canvas = canvas,
                species = w.def.species,
                x = w.x + offsetX,
                y = w.y + offsetY,
                facingRight = w.facingRight,
                animTime = w.animTime + i * 0.7f,
                isMoving = abs(w.vx) > 2f,
                grazeDip = w.grazeDip,
                scale = w.def.scale
            )
        }
    }

    private fun drawSingleAnimal(
        canvas: Canvas,
        species: WildlifeSpecies,
        x: Float,
        y: Float,
        facingRight: Boolean,
        animTime: Float,
        isMoving: Boolean,
        grazeDip: Float,
        scale: Float
    ) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(if (facingRight) scale else -scale, scale)

        if (species == WildlifeSpecies.EAGLE) {
            val flap = sin((animTime * 7.5f).toDouble()).toFloat() * 10f
            strokePaint.color = 0xFF4A2E1B.toInt()
            strokePaint.strokeWidth = 3.2f
            path.reset()
            path.moveTo(-18f, flap)
            path.quadTo(-8f, -8f, 0f, 0f)
            path.quadTo(8f, -8f, 18f, flap)
            canvas.drawPath(path, strokePaint)
            fillPaint.color = 0xFF5C4033.toInt()
            canvas.drawOval(-6f, -3f, 8f, 4f, fillPaint)
            fillPaint.color = 0xFFFFCA3A.toInt()
            canvas.drawCircle(9f, -1f, 2f, fillPaint)
            canvas.restore()
            return
        }

        val stride = if (isMoving) sin((animTime * 9.5f).toDouble()).toFloat() * 4.5f else 0f
        val headYOffset = grazeDip * 5.5f

        when (species) {
            WildlifeSpecies.MOUNTAIN_GOAT, WildlifeSpecies.WILD_RAM, WildlifeSpecies.DOMESTIC_GOAT -> {
                val coat = when (species) {
                    WildlifeSpecies.MOUNTAIN_GOAT -> 0xFFA68A64.toInt()
                    WildlifeSpecies.WILD_RAM -> 0xFF9C6644.toInt()
                    else -> 0xFFE9ECEF.toInt()
                }
                // Legs
                strokePaint.color = 0xFF3E2723.toInt()
                strokePaint.strokeWidth = 2.6f
                canvas.drawLine(-8f, -8f, -9f - stride, 0f, strokePaint)
                canvas.drawLine(8f, -8f, 9f + stride, 0f, strokePaint)
                // Body
                fillPaint.color = coat
                canvas.drawOval(-13f, -20f, 13f, -6f, fillPaint)
                // Head
                canvas.drawCircle(13f, -20f + headYOffset, 5.2f, fillPaint)
                // Horns (long curved scimitar horns for Ibex, spiral for Wild Ram, short for Goat)
                strokePaint.color = 0xFF3D2B1F.toInt()
                strokePaint.strokeWidth = 2.2f
                path.reset()
                path.moveTo(12f, -24f + headYOffset)
                if (species == WildlifeSpecies.MOUNTAIN_GOAT) {
                    path.quadTo(4f, -36f + headYOffset, -4f, -27f + headYOffset)
                } else if (species == WildlifeSpecies.WILD_RAM) {
                    path.quadTo(18f, -34f + headYOffset, 7f, -28f + headYOffset)
                } else {
                    path.lineTo(9f, -29f + headYOffset)
                }
                canvas.drawPath(path, strokePaint)
            }

            WildlifeSpecies.SHEEP -> {
                strokePaint.color = 0xFF2B2D42.toInt()
                strokePaint.strokeWidth = 2.5f
                canvas.drawLine(-7f, -7f, -8f - stride, 0f, strokePaint)
                canvas.drawLine(7f, -7f, 8f + stride, 0f, strokePaint)
                // Fluffy fleece puffs
                fillPaint.color = 0xFFFFF8EE.toInt()
                canvas.drawCircle(-6f, -13f, 8f, fillPaint)
                canvas.drawCircle(2f, -15f, 9f, fillPaint)
                canvas.drawCircle(8f, -12f, 7f, fillPaint)
                // Dark face
                fillPaint.color = 0xFF2B2D42.toInt()
                canvas.drawCircle(13f, -13f + headYOffset, 4.5f, fillPaint)
            }

            WildlifeSpecies.COW -> {
                strokePaint.color = 0xFF3E2723.toInt()
                strokePaint.strokeWidth = 3.2f
                canvas.drawLine(-11f, -9f, -12f - stride, 0f, strokePaint)
                canvas.drawLine(11f, -9f, 12f + stride, 0f, strokePaint)
                fillPaint.color = 0xFFF8F9FA.toInt()
                rect.set(-16f, -24f, 16f, -8f)
                canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
                fillPaint.color = 0xFF4A3728.toInt()
                canvas.drawCircle(-4f, -16f, 5f, fillPaint)
                canvas.drawCircle(17f, -19f + headYOffset, 6f, fillPaint)
            }

            WildlifeSpecies.HORSE, WildlifeSpecies.DONKEY -> {
                val isHorse = species == WildlifeSpecies.HORSE
                val bodyCol = if (isHorse) 0xFF7F4F24.toInt() else 0xFF8D99AE.toInt()
                strokePaint.color = darkenColor(bodyCol)
                strokePaint.strokeWidth = 2.8f
                canvas.drawLine(-11f, -10f, -12f - stride, 0f, strokePaint)
                canvas.drawLine(11f, -10f, 12f + stride, 0f, strokePaint)
                fillPaint.color = bodyCol
                rect.set(-15f, -24f, 14f, -9f)
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                // Neck & head
                canvas.drawRect(8f, -31f + headYOffset * 0.5f, 15f, -18f, fillPaint)
                canvas.drawOval(11f, -33f + headYOffset * 0.5f, 22f, -24f + headYOffset * 0.5f, fillPaint)
                // Tail & ears/mane
                fillPaint.color = 0xFF2B2D42.toInt()
                canvas.drawLine(-15f, -21f, -19f, -10f, strokePaint)
                if (!isHorse) {
                    canvas.drawRect(12f, -39f, 14.5f, -32f, fillPaint)
                }
            }

            WildlifeSpecies.FOX, WildlifeSpecies.WOLF, WildlifeSpecies.PASTORAL_DOG -> {
                val coat = when (species) {
                    WildlifeSpecies.FOX -> 0xFFE76F51.toInt()
                    WildlifeSpecies.WOLF -> 0xFF6C757D.toInt()
                    else -> 0xFFD4A373.toInt()
                }
                strokePaint.color = darkenColor(coat)
                strokePaint.strokeWidth = 2.4f
                canvas.drawLine(-8f, -7f, -9f - stride, 0f, strokePaint)
                canvas.drawLine(8f, -7f, 9f + stride, 0f, strokePaint)
                fillPaint.color = coat
                canvas.drawOval(-12f, -16f, 11f, -6f, fillPaint)
                canvas.drawCircle(12f, -16f, 4.8f, fillPaint)
                // Bushy tail
                canvas.drawOval(-20f, -17f, -9f, -10f, fillPaint)
                if (species == WildlifeSpecies.FOX) {
                    fillPaint.color = Color.WHITE
                    canvas.drawCircle(-19f, -14f, 2.5f, fillPaint)
                }
            }

            WildlifeSpecies.BROWN_BEAR -> {
                fillPaint.color = 0xFF5C3A21.toInt()
                canvas.drawRect(-14f, -9f, -8f, 0f, fillPaint)
                canvas.drawRect(7f, -9f, 13f, 0f, fillPaint)
                canvas.drawOval(-17f, -26f, 16f, -6f, fillPaint)
                canvas.drawCircle(16f, -21f, 6.5f, fillPaint)
                canvas.drawCircle(14f, -27f, 2.5f, fillPaint)
            }

            WildlifeSpecies.WILD_BOAR -> {
                fillPaint.color = 0xFF3D312A.toInt()
                canvas.drawRect(-10f, -6f, -6f, 0f, fillPaint)
                canvas.drawRect(6f, -6f, 10f, 0f, fillPaint)
                canvas.drawOval(-13f, -18f, 13f, -5f, fillPaint)
                fillPaint.color = 0xFFFFF8EE.toInt()
                canvas.drawCircle(14f, -10f, 1.8f, fillPaint)
            }

            WildlifeSpecies.DEER -> {
                strokePaint.color = 0xFF8D5B34.toInt()
                strokePaint.strokeWidth = 2.2f
                canvas.drawLine(-8f, -11f, -9f - stride, 0f, strokePaint)
                canvas.drawLine(8f, -11f, 9f + stride, 0f, strokePaint)
                fillPaint.color = 0xFFB07848.toInt()
                canvas.drawOval(-12f, -21f, 11f, -10f, fillPaint)
                canvas.drawRect(7f, -29f, 12f, -17f, fillPaint)
                canvas.drawCircle(11f, -30f, 4.2f, fillPaint)
                // Antlers
                strokePaint.color = 0xFF4A2E1B.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawLine(10f, -34f, 6f, -41f, strokePaint)
                canvas.drawLine(10f, -34f, 13f, -40f, strokePaint)
            }

            else -> Unit
        }
        canvas.restore()
    }

    private fun darkenColor(color: Int): Int {
        val r = (Color.red(color) * 0.72f).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * 0.72f).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * 0.72f).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
