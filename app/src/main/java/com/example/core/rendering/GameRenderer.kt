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
import com.example.features.traps.CheckpointRuntime
import com.example.features.traps.ExitRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.abs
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
        checkpoints: List<CheckpointRuntime>,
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

        // 1. Sky Gradient Background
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

        // 2. Deep Multi-Layer Iranian Cultural Parallax Backgrounds
        drawParallaxLayers(canvas, region, cameraX, visibleWorldWidth, level.worldHeight, worldTime)

        // 3. Camera + Shake
        val shakeX = if (cameraShake > 0f) sin((worldTime * 90f).toDouble()).toFloat() * cameraShake else 0f
        val shakeY = if (cameraShake > 0f) cos((worldTime * 75f).toDouble()).toFloat() * cameraShake else 0f
        canvas.translate(-cameraX + shakeX, shakeY)

        // 4. Platforms with regional Iranian brickwork & tilework
        for (p in platforms) {
            drawPlatform(canvas, p, region)
        }

        // 5. Checkpoints (Persian Turquoise Lanterns)
        for (cp in checkpoints) {
            drawCheckpointLantern(canvas, cp, worldTime)
        }

        // 6. Real Exit Portal (Persian Pointed Iwan Arch)
        drawPortal(
            canvas = canvas,
            x = exit.x,
            y = exit.y,
            width = exit.width,
            height = exit.height,
            pulsePhase = exit.pulsePhase,
            isFake = false,
            shimmer = 0f,
            region = region
        )

        // 7. Traps with Fair Telegraph Cues & Cultural Architecture
        for (t in traps) {
            drawTrap(canvas, t, region, worldTime)
        }

        // 8. Collectibles (Turquoise Gems)
        for (c in collectibles) {
            if (!c.collected) {
                drawGem(canvas, c.def.x, c.currentY(), worldTime)
            }
        }

        // 9. Player Character (Arash)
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

        // 10. Particles
        for (pt in particles) {
            if (pt.life > 0f) {
                val alpha = ((pt.life / pt.maxLife) * 255).toInt().coerceIn(0, 255)
                fillPaint.color = pt.color
                fillPaint.alpha = alpha
                canvas.drawCircle(pt.x, pt.y, pt.size, fillPaint)
                fillPaint.alpha = 255
            }
        }

        // 11. Wind Gust Streaks
        if (abs(windForceX) > 20f) {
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
        // Warm sun / moon glow
        fillPaint.color = Color.argb(55, 255, 232, 163)
        canvas.drawCircle(viewWorldW * 0.78f - cameraX * 0.04f, 108f, 56f, fillPaint)
        fillPaint.color = Color.argb(145, 255, 240, 190)
        canvas.drawCircle(viewWorldW * 0.78f - cameraX * 0.04f, 108f, 34f, fillPaint)

        // Far mountains / desert dunes (0.14x parallax)
        val mountainShift = -(cameraX * 0.14f) % 440f
        fillPaint.color = region.palette.farMountainColor
        var mx = mountainShift - 440f
        while (mx < viewWorldW + 440f) {
            path.reset()
            if (region.id == RegionId.YAZD) {
                // Smooth desert dunes
                path.moveTo(mx, worldH)
                path.quadTo(mx + 120f, worldH - 160f, mx + 230f, worldH - 95f)
                path.quadTo(mx + 340f, worldH - 190f, mx + 440f, worldH - 80f)
                path.lineTo(mx + 440f, worldH)
            } else {
                path.moveTo(mx, worldH)
                path.lineTo(mx + 135f, worldH - 185f)
                path.lineTo(mx + 285f, worldH - 115f)
                path.lineTo(mx + 440f, worldH - 210f)
                path.lineTo(mx + 440f, worldH)
            }
            path.close()
            canvas.drawPath(path, fillPaint)
            mx += 440f
        }

        // Mid Cultural Landmarks (0.34x parallax)
        val midShift = -(cameraX * 0.34f) % 520f
        var lx = midShift - 520f
        while (lx < viewWorldW + 520f) {
            when (region.id) {
                RegionId.ISFAHAN -> drawIsfahanSilhouette(canvas, lx, worldH, region.palette.nearAccentColor, worldTime)
                RegionId.YAZD -> drawYazdSilhouette(canvas, lx, worldH, region.palette.nearAccentColor)
                else -> drawShirazSilhouette(canvas, lx, worldH, region.palette.nearAccentColor)
            }
            lx += 520f
        }

        // Ambient floating motes
        fillPaint.color = Color.argb(55, 255, 248, 220)
        for (i in 0..8) {
            val px = ((i * 137f + worldTime * 22f) % (viewWorldW + 80f)) - 40f
            val py = 70f + (i * 53f) % (worldH - 120f) + sin((worldTime * 2f + i).toDouble()).toFloat() * 8f
            canvas.drawCircle(px, py, 2.3f, fillPaint)
        }
    }

    private fun drawIsfahanSilhouette(canvas: Canvas, x: Float, worldH: Float, accentColor: Int, worldTime: Float) {
        val baseY = worldH - 26f
        // Zayandeh Rud river shimmer strip
        fillPaint.color = Color.argb(115, 0, 168, 181)
        canvas.drawRect(x, baseY - 14f, x + 520f, baseY + 26f, fillPaint)

        // Si-o-se-pol / Khaju Bridge two-tier arches
        fillPaint.color = Color.argb(185, 16, 62, 82)
        canvas.drawRect(x + 15f, baseY - 102f, x + 285f, baseY - 6f, fillPaint)
        fillPaint.color = Color.argb(145, 42, 138, 160)
        for (a in 0..4) {
            val ax = x + 30f + a * 50f
            // Lower wide pointed arch
            rect.set(ax, baseY - 62f, ax + 34f, baseY - 6f)
            canvas.drawRoundRect(rect, 17f, 17f, fillPaint)
            // Upper gallery arch
            rect.set(ax + 6f, baseY - 94f, ax + 28f, baseY - 68f)
            canvas.drawRoundRect(rect, 11f, 11f, fillPaint)
        }

        // Naqsh-e Jahan Turquoise Onion Dome + Gold Finial + Twin Minarets
        fillPaint.color = Color.argb(190, 14, 52, 70)
        canvas.drawRect(x + 336f, baseY - 122f, x + 436f, baseY - 6f, fillPaint)
        // Turquoise dome
        fillPaint.color = accentColor
        fillPaint.alpha = 165
        canvas.drawCircle(x + 386f, baseY - 134f, 44f, fillPaint)
        // Dome gold spire
        fillPaint.alpha = 255
        fillPaint.color = 0xFFFFCA3A.toInt()
        canvas.drawRect(x + 384f, baseY - 194f, x + 388f, baseY - 175f, fillPaint)
        // Twin minarets with balconies
        fillPaint.color = Color.argb(190, 14, 52, 70)
        canvas.drawRect(x + 312f, baseY - 182f, x + 328f, baseY - 6f, fillPaint)
        canvas.drawRect(x + 444f, baseY - 182f, x + 460f, baseY - 6f, fillPaint)
        fillPaint.color = accentColor
        fillPaint.alpha = 180
        canvas.drawRect(x + 308f, baseY - 166f, x + 332f, baseY - 158f, fillPaint)
        canvas.drawRect(x + 440f, baseY - 166f, x + 464f, baseY - 158f, fillPaint)
        fillPaint.alpha = 255
    }

    private fun drawYazdSilhouette(canvas: Canvas, x: Float, worldH: Float, accentColor: Int) {
        val baseY = worldH - 22f
        // Adobe mud-brick skyline
        fillPaint.color = Color.argb(185, 102, 48, 28)
        canvas.drawRect(x + 20f, baseY - 82f, x + 225f, baseY, fillPaint)
        canvas.drawRect(x + 245f, baseY - 102f, x + 475f, baseY, fillPaint)
        // Mud-brick domes (Ab Anbar / rooftops)
        canvas.drawCircle(x + 175f, baseY - 82f, 34f, fillPaint)
        canvas.drawCircle(x + 415f, baseY - 102f, 38f, fillPaint)

        // Authentic Tall Yazd Badgirs (Windcatchers) with vertical air-vent louvers
        canvas.drawRect(x + 62f, baseY - 188f, x + 126f, baseY - 82f, fillPaint)
        canvas.drawRect(x + 295f, baseY - 210f, x + 365f, baseY - 102f, fillPaint)
        // Crown eaves
        canvas.drawRect(x + 56f, baseY - 194f, x + 132f, baseY - 184f, fillPaint)
        canvas.drawRect(x + 288f, baseY - 216f, x + 372f, baseY - 206f, fillPaint)

        fillPaint.color = accentColor
        fillPaint.alpha = 135
        for (slot in 0..3) {
            canvas.drawRect(x + 69f + slot * 14f, baseY - 178f, x + 76f + slot * 14f, baseY - 105f, fillPaint)
            canvas.drawRect(x + 303f + slot * 15f, baseY - 200f, x + 311f + slot * 15f, baseY - 122f, fillPaint)
        }
        fillPaint.alpha = 255
    }

    private fun drawShirazSilhouette(canvas: Canvas, x: Float, worldH: Float, accentColor: Int) {
        val baseY = worldH - 24f
        // Persepolis Limestone Terrace & Fluted Columns with Double-Bull Capitals
        fillPaint.color = Color.argb(175, 58, 34, 72)
        canvas.drawRect(x + 25f, baseY - 36f, x + 260f, baseY, fillPaint)
        for (c in 0..2) {
            val cx = x + 52f + c * 68f
            canvas.drawRect(cx, baseY - 176f, cx + 24f, baseY - 36f, fillPaint)
            // Capital & base
            canvas.drawRect(cx - 10f, baseY - 190f, cx + 34f, baseY - 174f, fillPaint)
            canvas.drawRect(cx - 6f, baseY - 46f, cx + 30f, baseY - 36f, fillPaint)
        }
        // Bagh-e Eram Cypresses (Sarv) & Hafezieh octagonal pavilion silhouette
        fillPaint.color = accentColor
        fillPaint.alpha = 145
        for (t in 0..1) {
            val tx = x + 325f + t * 92f
            path.reset()
            path.moveTo(tx, baseY - 172f)
            path.quadTo(tx + 28f, baseY - 92f, tx + 18f, baseY)
            path.lineTo(tx - 18f, baseY)
            path.quadTo(tx - 28f, baseY - 92f, tx, baseY - 172f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
        fillPaint.alpha = 255
    }

    private fun drawPlatform(canvas: Canvas, p: PlatformRuntime, region: RegionInfo) {
        rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
        val bodyColor = when (p.style) {
            PlatformStyle.BRIDGE_WOOD -> 0xFF8D5B34.toInt()
            PlatformStyle.MUD_SLOW -> 0xFF5A4230.toInt()
            PlatformStyle.STONE_PILLAR -> 0xFF7D7466.toInt()
            else -> region.palette.platformBodyColor
        }
        val topColor = when (p.style) {
            PlatformStyle.BRIDGE_WOOD -> 0xFFC68B59.toInt()
            PlatformStyle.MUD_SLOW -> 0xFF3E6B48.toInt()
            else -> region.palette.platformTopColor
        }

        fillPaint.color = bodyColor
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint)

        // Regional surface texture (bricks / tiles / stone blocks)
        strokePaint.color = Color.argb(55, 20, 20, 20)
        strokePaint.strokeWidth = 1.4f
        var bx = p.x + 28f
        while (bx < p.x + p.width - 12f) {
            canvas.drawLine(bx, p.y + 12f, bx, p.y + minOf(38f, p.height), strokePaint)
            bx += 32f
        }

        // Top tilework / cap
        rect.set(p.x, p.y, p.x + p.width, p.y + minOf(12f, p.height))
        fillPaint.color = topColor
        canvas.drawRoundRect(rect, 6f, 6f, fillPaint)

        // Persian diamond tile inlays
        fillPaint.color = region.palette.platformTrimColor
        var tx = p.x + 14f
        while (tx < p.x + p.width - 12f) {
            path.reset()
            path.moveTo(tx, p.y + 2.5f)
            path.lineTo(tx + 3.5f, p.y + 6f)
            path.lineTo(tx, p.y + 9.5f)
            path.lineTo(tx - 3.5f, p.y + 6f)
            path.close()
            canvas.drawPath(path, fillPaint)
            tx += 24f
        }

        rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
        strokePaint.color = 0xFF18252D.toInt()
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint)
    }

    private fun drawCheckpointLantern(canvas: Canvas, cp: CheckpointRuntime, worldTime: Float) {
        val x = cp.def.x
        val y = cp.def.y
        // Brass post
        fillPaint.color = 0xFF6C584C.toInt()
        canvas.drawRect(x - 3f, y - 54f, x + 3f, y, fillPaint)
        // Lantern cage
        val glow = if (cp.activated) 1f + sin(cp.pulsePhase.toDouble()).toFloat() * 0.14f else 0.7f
        if (cp.activated) {
            fillPaint.color = Color.argb(85, 255, 202, 58)
            canvas.drawCircle(x, y - 62f, 22f * glow, fillPaint)
        }
        fillPaint.color = if (cp.activated) 0xFFFFCA3A.toInt() else 0xFF455A64.toInt()
        rect.set(x - 9f, y - 72f, x + 9f, y - 52f)
        canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
        strokePaint.color = 0xFF111D24.toInt()
        strokePaint.strokeWidth = 2f
        canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
        // Dome top
        fillPaint.color = if (cp.activated) 0xFF00A8B5.toInt() else 0xFF37474F.toInt()
        canvas.drawCircle(x, y - 74f, 6f, fillPaint)
    }

    private fun drawTrap(canvas: Canvas, t: TrapRuntime, region: RegionInfo, worldTime: Float) {
        // Draw subtle metallic glint on hidden spike BEFORE activation
        if (t.def.type == TrapType.HIDDEN_SPIKE && !t.triggered && t.proximityShimmer > 0.05f) {
            fillPaint.color = Color.argb((t.proximityShimmer * 140).toInt().coerceIn(0, 200), 255, 230, 140)
            canvas.drawRect(t.x + 4f, t.y + t.height - 4f, t.x + t.width - 4f, t.y + t.height, fillPaint)
        }

        // Draw growing floor drop-shadow under Falling Ceiling so player has a fair visual cue
        if (t.def.type == TrapType.FALLING_CEILING && t.isVisible) {
            val shadowY = t.def.y + (if (t.def.moveDy != 0f) t.def.moveDy else 220f) + t.height - 4f
            val progress = ((t.y - t.def.y) / (if (t.def.moveDy != 0f) t.def.moveDy else 220f)).coerceIn(0f, 1f)
            val shadowAlpha = (65 + t.telegraphProgress * 100 + progress * 70).toInt().coerceIn(0, 210)
            fillPaint.color = Color.argb(shadowAlpha, 10, 12, 16)
            canvas.drawOval(t.x + 4f, shadowY - 4f, t.x + t.width - 4f, shadowY + 6f, fillPaint)
        }

        // Subtle turquoise shimmer outline for nearby Invisible Platforms
        if (t.def.type == TrapType.INVISIBLE_PLATFORM && !t.isVisible && t.proximityShimmer > 0.05f) {
            strokePaint.color = Color.argb((t.proximityShimmer * 145).toInt().coerceIn(0, 160), 77, 208, 225)
            strokePaint.strokeWidth = 2f
            rect.set(t.x, t.y, t.x + t.width, t.y + t.height)
            canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
        }

        if (!t.isVisible && t.def.type != TrapType.INVISIBLE_PLATFORM) return

        val drawX = t.x + t.shakeOffset
        when (t.def.type) {
            TrapType.DISAPPEARING_GROUND,
            TrapType.FALLING_PLATFORM,
            TrapType.SUDDEN_PIT -> {
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                fillPaint.color = region.palette.platformBodyColor
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                rect.set(drawX, t.y, drawX + t.width, t.y + 10f)
                fillPaint.color = if (t.telegraphProgress > 0.1f) 0xFFE76F51.toInt() else region.palette.platformTopColor
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)

                // Progressive fracture cracks during telegraph warning
                if (t.triggered || t.telegraphProgress > 0.05f) {
                    strokePaint.color = 0xFFFFF8EE.toInt()
                    strokePaint.strokeWidth = 2.0f
                    val crackLen = (0.3f + 0.7f * t.telegraphProgress).coerceIn(0.3f, 1f)
                    canvas.drawLine(drawX + t.width * 0.30f, t.y + 2f, drawX + t.width * 0.42f, t.y + t.height * 0.75f * crackLen, strokePaint)
                    canvas.drawLine(drawX + t.width * 0.68f, t.y + 3f, drawX + t.width * 0.56f, t.y + t.height * 0.85f * crackLen, strokePaint)
                }
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
            }

            TrapType.INVISIBLE_PLATFORM -> {
                if (t.isVisible) {
                    rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                    fillPaint.color = Color.argb(180, 0, 180, 197)
                    canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                    strokePaint.color = Color.argb(230, 255, 248, 238)
                    strokePaint.strokeWidth = 2f
                    canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                }
            }

            TrapType.HIDDEN_SPIKE,
            TrapType.TRIGGERED_TRAP -> {
                val rise = if (t.def.type == TrapType.HIDDEN_SPIKE) t.animProgress else 1f
                if (rise > 0.04f) {
                    drawPersianSpikes(canvas, drawX, t.y + t.height * (1f - rise), t.width, t.height * rise, region.palette.hazardColor)
                }
            }

            TrapType.MOVING_WALL,
            TrapType.FALLING_CEILING,
            TrapType.DYNAMIC_ENVIRONMENT -> {
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                // Architectural styling per region (Carved stone pillar / mud-brick wall / Safavid masonry)
                fillPaint.color = when {
                    t.def.type == TrapType.DYNAMIC_ENVIRONMENT -> region.palette.platformBodyColor
                    region.id == RegionId.YAZD -> 0xFF9C5230.toInt()
                    region.id == RegionId.SHIRAZ -> 0xFF6E6558.toInt()
                    else -> 0xFF16425B.toInt()
                }
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)

                // Architectural flutes / brick lines
                strokePaint.color = Color.argb(80, 255, 224, 170)
                strokePaint.strokeWidth = 1.6f
                if (t.height > 60f) {
                    canvas.drawLine(drawX + t.width * 0.33f, t.y + 8f, drawX + t.width * 0.33f, t.y + t.height - 12f, strokePaint)
                    canvas.drawLine(drawX + t.width * 0.66f, t.y + 8f, drawX + t.width * 0.66f, t.y + t.height - 12f, strokePaint)
                }

                strokePaint.color = if (t.telegraphProgress > 0.1f) 0xFFFFCA3A.toInt() else 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2.2f
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)

                if (t.isDeadly) {
                    drawPersianSpikes(canvas, drawX + 2f, t.y + t.height - 10f, t.width - 4f, 10f, 0xFFE63946.toInt())
                }
            }

            TrapType.MOVING_OBSTACLE -> {
                // 8-pointed Persian Shamsa Sunburst Bronze Blade
                val cx = drawX + t.width * 0.5f
                val cy = t.y + t.height * 0.5f
                val radius = minOf(t.width, t.height) * 0.5f
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(worldTime * 230f)
                fillPaint.color = region.palette.hazardColor
                for (i in 0..7) {
                    canvas.rotate(45f)
                    path.reset()
                    path.moveTo(-4.5f, -radius * 0.48f)
                    path.lineTo(0f, -radius)
                    path.lineTo(4.5f, -radius * 0.48f)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                }
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(0f, 0f, radius * 0.50f, fillPaint)
                fillPaint.color = 0xFF18252D.toInt()
                canvas.drawCircle(0f, 0f, radius * 0.20f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawCircle(0f, 0f, radius * 0.50f, strokePaint)
                canvas.restore()
            }

            TrapType.FAKE_EXIT -> {
                drawPortal(
                    canvas = canvas,
                    x = drawX,
                    y = t.y,
                    width = t.width,
                    height = t.height,
                    pulsePhase = worldTime * 4f,
                    isFake = t.triggered,
                    shimmer = t.proximityShimmer,
                    region = region
                )
                if (t.messageTimer > 0f && t.messageFa.isNotEmpty()) {
                    textPaint.color = 0xFFFFCA3A.toInt()
                    canvas.drawText(t.messageFa, drawX + t.width * 0.5f, t.y - 14f, textPaint)
                }
            }

            TrapType.MOVING_EXIT -> Unit
        }
    }

    private fun drawPersianSpikes(canvas: Canvas, x: Float, y: Float, width: Float, height: Float, color: Int) {
        val count = (width / 16f).toInt().coerceAtLeast(1)
        val spikeW = width / count
        strokePaint.color = 0xFF18252D.toInt()
        strokePaint.strokeWidth = 1.6f
        for (i in 0 until count) {
            val sx = x + i * spikeW
            path.reset()
            path.moveTo(sx, y + height)
            path.lineTo(sx + spikeW * 0.5f, y)
            path.lineTo(sx + spikeW, y + height)
            path.close()
            fillPaint.color = color
            canvas.drawPath(path, fillPaint)
            // Metallic edge highlight
            fillPaint.color = 0x55FFFFFF
            path.reset()
            path.moveTo(sx + spikeW * 0.5f, y)
            path.lineTo(sx + spikeW * 0.65f, y + height)
            path.lineTo(sx + spikeW * 0.45f, y + height)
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
        shimmer: Float,
        region: RegionInfo
    ) {
        val pulse = 1f + sin(pulsePhase.toDouble()).toFloat() * 0.06f
        val cx = x + width * 0.5f
        val cy = y + height * 0.5f

        // Persian Pointed Iwan Arch Frame
        fillPaint.color = when {
            isFake -> 0xFFE63946.toInt()
            shimmer > 0.25f && sin((pulsePhase * 5f).toDouble()) > 0.4 -> 0xFFE63946.toInt()
            else -> 0xFFF4A261.toInt()
        }
        path.reset()
        path.moveTo(x - 5f, y + height)
        path.lineTo(x - 5f, y + height * 0.40f)
        path.quadTo(x - 2f, y + 4f, cx, y - 6f)
        path.quadTo(x + width + 2f, y + 4f, x + width + 5f, y + height * 0.40f)
        path.lineTo(x + width + 5f, y + height)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Glowing portal core
        fillPaint.color = if (isFake) 0xFF590D22.toInt() else region.palette.nearAccentColor
        rect.set(
            cx - (width * 0.34f * pulse),
            cy - (height * 0.36f * pulse),
            cx + (width * 0.34f * pulse),
            y + height - 3f
        )
        canvas.drawRoundRect(rect, width * 0.35f, width * 0.35f, fillPaint)

        fillPaint.color = Color.argb(145, 255, 245, 190)
        canvas.drawCircle(cx, cy - 2f, 8.5f * pulse, fillPaint)

        strokePaint.color = 0xFF111D24.toInt()
        strokePaint.strokeWidth = 2.4f
        canvas.drawPath(path, strokePaint)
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
        fillPaint.color = 0xFF00E5FF.toInt()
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
        strokePaint.color = Color.argb(125, 255, 232, 180)
        strokePaint.strokeWidth = 2.2f
        for (i in 0..7) {
            val offset = ((worldTime * 420f * dir + i * 150f) % (viewWorldW + 120f) + (viewWorldW + 120f)) % (viewWorldW + 120f)
            val sx = cameraX + offset - 60f
            val sy = 65f + (i * 63f) % (worldH - 120f)
            canvas.drawLine(sx, sy, sx + 55f * dir, sy + 4f, strokePaint)
        }
    }
}
