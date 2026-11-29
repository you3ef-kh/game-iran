package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.features.levels.LevelDefinition
import com.example.features.levels.PlatformStyle
import com.example.features.levels.TrapType
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkin
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.features.regions.RegionInfo
import com.example.features.traps.ExitRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Particle(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var life: Float = 0f,
    var maxLife: Float = 0.5f,
    var size: Float = 4f,
    var color: Int = Color.WHITE
)

class GameRenderer {
    private val characterRenderer = CharacterRenderer()
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 22f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val rect = RectF()
    private val path = Path()

    private var cachedSkyRegionId: RegionId? = null
    private var cachedSkyShader: LinearGradient? = null

    fun render(
        canvas: Canvas,
        viewWidth: Int,
        viewHeight: Int,
        level: LevelDefinition,
        player: PlayerEntity,
        skin: PlayerSkin,
        platforms: List<PlatformRuntime>,
        traps: List<TrapRuntime>,
        collectibles: List<CollectibleRuntime>,
        exit: ExitRuntime,
        particles: List<Particle>,
        cameraX: Float,
        cameraShake: Float,
        windForceX: Float,
        worldTime: Float,
        isDying: Boolean,
        isVictory: Boolean
    ) {
        if (viewWidth <= 0 || viewHeight <= 0) return

        val region = RegionCatalog.getById(level.regionId)
        val scale = viewHeight.toFloat() / level.worldHeight
        val visibleWorldWidth = viewWidth.toFloat() / scale

        // 1. Sky Gradient Background (full canvas)
        if (cachedSkyRegionId != region.id || cachedSkyShader == null) {
            cachedSkyRegionId = region.id
            cachedSkyShader = LinearGradient(
                0f, 0f, 0f, viewHeight.toFloat(),
                region.palette.skyTopColor,
                region.palette.skyBottomColor,
                Shader.TileMode.CLAMP
            )
        }
        fillPaint.shader = cachedSkyShader
        canvas.drawRect(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat(), fillPaint)
        fillPaint.shader = null

        canvas.save()
        canvas.scale(scale, scale)

        // 2. Parallax Cultural Background Layers
        drawParallaxLayers(canvas, region, cameraX, visibleWorldWidth, level.worldHeight, worldTime)

        // 3. Apply Camera + Shake for World Space
        val shakeX = if (cameraShake > 0f) sin((worldTime * 90f).toDouble()).toFloat() * cameraShake else 0f
        val shakeY = if (cameraShake > 0f) cos((worldTime * 75f).toDouble()).toFloat() * cameraShake else 0f
        canvas.translate(-cameraX + shakeX, shakeY)

        // 4. Platforms
        for (p in platforms) {
            drawPlatform(canvas, p, region)
        }

        // 5. Real Exit Portal
        drawPortal(canvas, exit.x, exit.y, exit.width, exit.height, exit.pulsePhase, isFake = false, label = "خروج", region = region)

        // 6. Traps & Surprises
        for (t in traps) {
            drawTrap(canvas, t, region, worldTime)
        }

        // 7. Collectibles (Turquoise Gems)
        for (c in collectibles) {
            if (!c.collected) {
                drawGem(canvas, c.def.x, c.currentY(), worldTime)
            }
        }

        // 8. Player Character (Arash)
        val animState = when {
            isDying -> PlayerAnimState.DEATH
            isVictory -> PlayerAnimState.VICTORY
            else -> player.animState
        }
        characterRenderer.drawCharacter(
            canvas = canvas,
            x = player.x,
            y = player.y,
            width = player.width,
            height = player.height,
            facingRight = player.facingRight,
            animState = animState,
            animTime = player.animTime,
            skin = skin,
            dashActive = player.dashTimer > 0f
        )

        // 9. Particles
        for (pt in particles) {
            if (pt.life > 0f) {
                val alpha = ((pt.life / pt.maxLife) * 255).toInt().coerceIn(0, 255)
                fillPaint.color = pt.color
                fillPaint.alpha = alpha
                canvas.drawCircle(pt.x, pt.y, pt.size, fillPaint)
                fillPaint.alpha = 255
            }
        }

        // 10. Wind Gust Visual Streaks (for Yazd / dynamic wind)
        if (kotlin.math.abs(windForceX) > 20f) {
            drawWindStreaks(canvas, cameraX, visibleWorldWidth, level.worldHeight, windForceX, worldTime)
        }

        canvas.restore()
    }

    private fun drawParallaxLayers(
        canvas: Canvas,
        region: RegionInfo,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float
    ) {
        // Sun / Moon orb
        fillPaint.color = Color.argb(65, 255, 232, 163)
        canvas.drawCircle(viewWorldW * 0.78f - cameraX * 0.04f, 110f, 52f, fillPaint)
        fillPaint.color = Color.argb(140, 255, 240, 190)
        canvas.drawCircle(viewWorldW * 0.78f - cameraX * 0.04f, 110f, 34f, fillPaint)

        // Far mountains (0.15x parallax)
        val mountainShift = -(cameraX * 0.15f) % 420f
        fillPaint.color = region.palette.farMountainColor
        var mx = mountainShift - 420f
        while (mx < viewWorldW + 420f) {
            path.reset()
            path.moveTo(mx, worldH)
            path.lineTo(mx + 140f, worldH - 185f)
            path.lineTo(mx + 290f, worldH - 110f)
            path.lineTo(mx + 420f, worldH - 210f)
            path.lineTo(mx + 420f, worldH)
            path.close()
            canvas.drawPath(path, fillPaint)
            mx += 420f
        }

        // Mid Cultural Landmarks (0.35x parallax)
        val midShift = -(cameraX * 0.35f) % 480f
        fillPaint.color = region.palette.midLandmarkColor
        var lx = midShift - 480f
        while (lx < viewWorldW + 480f) {
            when (region.id) {
                RegionId.ISFAHAN -> drawIsfahanSilhouette(canvas, lx, worldH, region.palette.nearAccentColor)
                RegionId.YAZD -> drawYazdSilhouette(canvas, lx, worldH, region.palette.nearAccentColor)
                else -> drawShirazSilhouette(canvas, lx, worldH, region.palette.nearAccentColor)
            }
            lx += 480f
        }

        // Subtle floating dust / light motes
        fillPaint.color = Color.argb(55, 255, 248, 220)
        for (i in 0..8) {
            val px = ((i * 137f + worldTime * 24f) % (viewWorldW + 80f)) - 40f
            val py = 70f + (i * 53f) % (worldH - 120f) + sin((worldTime * 2f + i).toDouble()).toFloat() * 8f
            canvas.drawCircle(px, py, 2.4f, fillPaint)
        }
    }

    private fun drawIsfahanSilhouette(canvas: Canvas, x: Float, worldH: Float, accentColor: Int) {
        val baseY = worldH - 30f
        // Si-o-se-pol arches
        fillPaint.color = Color.argb(170, 12, 47, 63)
        canvas.drawRect(x + 20f, baseY - 90f, x + 260f, baseY, fillPaint)
        fillPaint.color = Color.argb(120, 40, 125, 147)
        for (a in 0..3) {
            val ax = x + 42f + a * 54f
            rect.set(ax, baseY - 62f, ax + 34f, baseY)
            canvas.drawRoundRect(rect, 17f, 17f, fillPaint)
        }
        // Naqsh-e Jahan Turquoise Dome + Minarets
        fillPaint.color = accentColor
        fillPaint.alpha = 110
        canvas.drawCircle(x + 355f, baseY - 125f, 44f, fillPaint)
        fillPaint.alpha = 255
        fillPaint.color = Color.argb(180, 15, 58, 76)
        canvas.drawRect(x + 312f, baseY - 125f, x + 398f, baseY, fillPaint)
        canvas.drawRect(x + 292f, baseY - 175f, x + 306f, baseY, fillPaint)
        canvas.drawRect(x + 404f, baseY - 175f, x + 418f, baseY, fillPaint)
    }

    private fun drawYazdSilhouette(canvas: Canvas, x: Float, worldH: Float, accentColor: Int) {
        val baseY = worldH - 25f
        fillPaint.color = Color.argb(170, 92, 42, 26)
        // Adobe houses
        canvas.drawRect(x + 30f, baseY - 85f, x + 210f, baseY, fillPaint)
        canvas.drawRect(x + 230f, baseY - 105f, x + 430f, baseY, fillPaint)
        // Iconic Badgir (Windcatchers)
        canvas.drawRect(x + 75f, baseY - 175f, x + 135f, baseY - 85f, fillPaint)
        canvas.drawRect(x + 290f, baseY - 195f, x + 355f, baseY - 105f, fillPaint)
        fillPaint.color = accentColor
        fillPaint.alpha = 120
        for (slot in 0..2) {
            canvas.drawRect(x + 84f + slot * 16f, baseY - 165f, x + 92f + slot * 16f, baseY - 105f, fillPaint)
            canvas.drawRect(x + 300f + slot * 18f, baseY - 185f, x + 310f + slot * 18f, baseY - 120f, fillPaint)
        }
        fillPaint.alpha = 255
    }

    private fun drawShirazSilhouette(canvas: Canvas, x: Float, worldH: Float, accentColor: Int) {
        val baseY = worldH - 25f
        // Persepolis Columns
        fillPaint.color = Color.argb(165, 51, 29, 64)
        for (c in 0..2) {
            val cx = x + 55f + c * 58f
            canvas.drawRect(cx, baseY - 165f, cx + 22f, baseY, fillPaint)
            canvas.drawRect(cx - 8f, baseY - 177f, cx + 30f, baseY - 163f, fillPaint)
        }
        // Bagh-e Eram Cypress Trees (Sarv)
        fillPaint.color = accentColor
        fillPaint.alpha = 130
        for (t in 0..1) {
            val tx = x + 300f + t * 80f
            path.reset()
            path.moveTo(tx, baseY - 165f)
            path.quadTo(tx + 28f, baseY - 95f, tx + 18f, baseY)
            path.lineTo(tx - 18f, baseY)
            path.quadTo(tx - 28f, baseY - 95f, tx, baseY - 165f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
        fillPaint.alpha = 255
    }

    private fun drawPlatform(canvas: Canvas, p: PlatformRuntime, region: RegionInfo) {
        rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
        val bodyColor = when (p.style) {
            PlatformStyle.BRIDGE_WOOD -> Color.parseColor("#8D5B34")
            PlatformStyle.MUD_SLOW -> Color.parseColor("#5A4230")
            PlatformStyle.STONE_PILLAR -> Color.parseColor("#7D7466")
            else -> region.palette.platformBodyColor
        }
        val topColor = when (p.style) {
            PlatformStyle.BRIDGE_WOOD -> Color.parseColor("#C68B59")
            PlatformStyle.MUD_SLOW -> Color.parseColor("#3E6B48")
            else -> region.palette.platformTopColor
        }

        fillPaint.color = bodyColor
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint)

        // Top decorative Persian tile / surface trim
        rect.set(p.x, p.y, p.x + p.width, p.y + minOf(11f, p.height))
        fillPaint.color = topColor
        canvas.drawRoundRect(rect, 6f, 6f, fillPaint)

        // Diamond tile inlays along top edge
        fillPaint.color = region.palette.platformTrimColor
        var tx = p.x + 14f
        while (tx < p.x + p.width - 12f) {
            canvas.drawCircle(tx, p.y + 5.5f, 2.3f, fillPaint)
            tx += 24f
        }

        // Outline
        rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
        strokePaint.color = Color.parseColor("#18252D")
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint)
    }

    private fun drawTrap(canvas: Canvas, t: TrapRuntime, region: RegionInfo, worldTime: Float) {
        if (!t.isVisible && t.def.type != TrapType.INVISIBLE_PLATFORM) return

        val drawX = t.x + t.shakeOffset
        when (t.def.type) {
            TrapType.DISAPPEARING_GROUND,
            TrapType.FALLING_PLATFORM,
            TrapType.SUDDEN_PIT -> {
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                fillPaint.color = region.palette.platformBodyColor
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                rect.set(drawX, t.y, drawX + t.width, t.y + 9f)
                fillPaint.color = region.palette.platformTopColor
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                // Subtle crack lines if triggered
                if (t.triggered) {
                    strokePaint.color = Color.parseColor("#FFF8EE")
                    strokePaint.strokeWidth = 1.8f
                    canvas.drawLine(drawX + t.width * 0.35f, t.y + 2f, drawX + t.width * 0.45f, t.y + t.height * 0.7f, strokePaint)
                    canvas.drawLine(drawX + t.width * 0.65f, t.y + 4f, drawX + t.width * 0.55f, t.y + t.height * 0.8f, strokePaint)
                }
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                strokePaint.color = Color.parseColor("#18252D")
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
            }

            TrapType.INVISIBLE_PLATFORM -> {
                if (t.isVisible) {
                    rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                    fillPaint.color = Color.argb(175, 0, 180, 197)
                    canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                    strokePaint.color = Color.argb(230, 255, 248, 238)
                    strokePaint.strokeWidth = 2f
                    canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                }
            }

            TrapType.HIDDEN_SPIKE,
            TrapType.TRIGGERED_TRAP -> {
                val rise = if (t.def.type == TrapType.HIDDEN_SPIKE) t.animProgress else 1f
                if (rise > 0.05f) {
                    drawSpikes(canvas, drawX, t.y + t.height * (1f - rise), t.width, t.height * rise, region.palette.hazardColor)
                }
            }

            TrapType.MOVING_WALL,
            TrapType.FALLING_CEILING,
            TrapType.DYNAMIC_ENVIRONMENT -> {
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                fillPaint.color = if (t.def.type == TrapType.DYNAMIC_ENVIRONMENT) {
                    region.palette.platformBodyColor
                } else {
                    Color.parseColor("#9B2226")
                }
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                strokePaint.color = Color.parseColor("#FFCA3A")
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                if (t.isDeadly) {
                    drawSpikes(canvas, drawX + 2f, t.y + t.height - 10f, t.width - 4f, 10f, Color.parseColor("#FFCA3A"))
                }
            }

            TrapType.MOVING_OBSTACLE -> {
                val cx = drawX + t.width * 0.5f
                val cy = t.y + t.height * 0.5f
                val radius = minOf(t.width, t.height) * 0.5f
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(worldTime * 220f)
                fillPaint.color = region.palette.hazardColor
                for (i in 0..7) {
                    canvas.rotate(45f)
                    path.reset()
                    path.moveTo(-4f, -radius * 0.55f)
                    path.lineTo(0f, -radius)
                    path.lineTo(4f, -radius * 0.55f)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                }
                fillPaint.color = Color.parseColor("#FFCA3A")
                canvas.drawCircle(0f, 0f, radius * 0.52f, fillPaint)
                strokePaint.color = Color.parseColor("#18252D")
                strokePaint.strokeWidth = 2f
                canvas.drawCircle(0f, 0f, radius * 0.52f, strokePaint)
                canvas.restore()
            }

            TrapType.FAKE_EXIT -> {
                drawPortal(canvas, drawX, t.y, t.width, t.height, worldTime * 4f, isFake = t.triggered, label = "خروج", region = region)
                if (t.messageTimer > 0f && t.messageFa.isNotEmpty()) {
                    textPaint.color = Color.parseColor("#FFCA3A")
                    canvas.drawText(t.messageFa, drawX + t.width * 0.5f, t.y - 14f, textPaint)
                }
            }

            TrapType.MOVING_EXIT -> {
                // Visual anchor handled by ExitRuntime
            }
        }
    }

    private fun drawSpikes(canvas: Canvas, x: Float, y: Float, width: Float, height: Float, color: Int) {
        val count = (width / 16f).toInt().coerceAtLeast(1)
        val spikeW = width / count
        fillPaint.color = color
        strokePaint.color = Color.parseColor("#18252D")
        strokePaint.strokeWidth = 1.6f
        for (i in 0 until count) {
            val sx = x + i * spikeW
            path.reset()
            path.moveTo(sx, y + height)
            path.lineTo(sx + spikeW * 0.5f, y)
            path.lineTo(sx + spikeW, y + height)
            path.close()
            canvas.drawPath(path, fillPaint)
            canvas.drawPath(path, strokePaint)
        }
    }

    private fun drawPortal(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        pulsePhase: Float,
        isFake: Boolean,
        label: String,
        region: RegionInfo
    ) {
        val pulse = 1f + sin(pulsePhase.toDouble()).toFloat() * 0.06f
        val cx = x + width * 0.5f
        val cy = y + height * 0.5f

        // Persian pointed arch frame
        fillPaint.color = if (isFake) Color.parseColor("#E63946") else Color.parseColor("#F4A261")
        rect.set(x - 4f, y - 4f, x + width + 4f, y + height)
        canvas.drawRoundRect(rect, width * 0.5f, width * 0.5f, fillPaint)

        // Glowing portal core
        fillPaint.color = if (isFake) Color.parseColor("#590D22") else region.palette.nearAccentColor
        rect.set(
            cx - (width * 0.36f * pulse),
            cy - (height * 0.38f * pulse),
            cx + (width * 0.36f * pulse),
            y + height - 4f
        )
        canvas.drawRoundRect(rect, width * 0.4f, width * 0.4f, fillPaint)

        // Inner golden shimmer
        fillPaint.color = Color.argb(145, 255, 245, 190)
        canvas.drawCircle(cx, cy - 4f, 9f * pulse, fillPaint)

        // Arch outline
        rect.set(x - 4f, y - 4f, x + width + 4f, y + height)
        strokePaint.color = Color.parseColor("#111D24")
        strokePaint.strokeWidth = 2.4f
        canvas.drawRoundRect(rect, width * 0.5f, width * 0.5f, strokePaint)
    }

    private fun drawGem(canvas: Canvas, cx: Float, cy: Float, worldTime: Float) {
        val pulse = 1f + sin((worldTime * 5f).toDouble()).toFloat() * 0.08f
        val r = 11f * pulse
        fillPaint.color = Color.argb(70, 0, 229, 255)
        canvas.drawCircle(cx, cy, r * 1.45f, fillPaint)

        path.reset()
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r * 0.8f, cy)
        path.lineTo(cx, cy + r)
        path.lineTo(cx - r * 0.8f, cy)
        path.close()
        fillPaint.color = Color.parseColor("#00E5FF")
        canvas.drawPath(path, fillPaint)
        strokePaint.color = Color.WHITE
        strokePaint.strokeWidth = 1.8f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawWindStreaks(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        windForceX: Float,
        worldTime: Float
    ) {
        val dir = if (windForceX >= 0f) 1f else -1f
        strokePaint.color = Color.argb(120, 255, 232, 180)
        strokePaint.strokeWidth = 2.2f
        for (i in 0..7) {
            val offset = ((worldTime * 420f * dir + i * 150f) % (viewWorldW + 120f) + (viewWorldW + 120f)) % (viewWorldW + 120f)
            val sx = cameraX + offset - 60f
            val sy = 65f + (i * 63f) % (worldH - 120f)
            canvas.drawLine(sx, sy, sx + 55f * dir, sy + 4f, strokePaint)
        }
    }
}
