package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.features.levels.CollectibleKind
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapType
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.regions.RegionInfo
import com.example.features.traps.TrapRuntime
import kotlin.math.sin

/**
 * Renders specialized platform types (floating rafts, bending branches, wooden docks,
 * coral & red soil), themed architectural/nature traps, Fountain Jets, all 9 regional
 * collectible items (including the Arjan Golden Ring), and monument portals.
 */
class WorldElementsRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val rect = RectF()
    private val path = Path()

    fun drawPlatform(canvas: Canvas, p: PlatformRuntime, region: RegionInfo, theme: StageVisualTheme) {
        when (p.style) {
            PlatformStyle.FLOATING_RAFT -> {
                // Timber raft / boat deck with water ripples underneath
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF7B4B2A.toInt()
                canvas.drawRoundRect(rect, 9f, 9f, fillPaint)
                fillPaint.color = 0xFFB07848.toInt()
                canvas.drawRect(p.x + 6f, p.y + 3f, p.x + p.width - 6f, p.y + 9f, fillPaint)
                strokePaint.color = 0xFF3E2212.toInt()
                strokePaint.strokeWidth = 1.8f
                var lx = p.x + 22f
                while (lx < p.x + p.width - 10f) {
                    canvas.drawLine(lx, p.y + 2f, lx, p.y + p.height - 2f, strokePaint)
                    lx += 24f
                }
                strokePaint.color = 0xFF4DD0E1.toInt()
                canvas.drawLine(p.x - 6f, p.y + p.height + 3f, p.x + p.width + 6f, p.y + p.height + 3f, strokePaint)
                strokePaint.color = 0xFF18252D.toInt()
                canvas.drawRoundRect(rect, 9f, 9f, strokePaint)
                return
            }

            PlatformStyle.BENDING_BRANCH -> {
                // Organic curved forest branch with moss and leaves
                val sag = p.bendOffsetY * 0.45f
                path.reset()
                path.moveTo(p.x, p.y + 4f)
                path.quadTo(p.x + p.width * 0.5f, p.y + sag, p.x + p.width, p.y + 5f)
                path.lineTo(p.x + p.width, p.y + p.height)
                path.quadTo(p.x + p.width * 0.5f, p.y + p.height + sag, p.x, p.y + p.height)
                path.close()
                fillPaint.color = 0xFF6B4226.toInt()
                canvas.drawPath(path, fillPaint)
                // Mossy bark highlight + leaves at tip
                fillPaint.color = 0xFF2D7A4E.toInt()
                canvas.drawOval(p.x + 8f, p.y - 3f, p.x + p.width - 12f, p.y + 8f + sag * 0.3f, fillPaint)
                canvas.drawCircle(p.x + p.width - 6f, p.y + 4f, 8f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawPath(path, strokePaint)
                return
            }

            PlatformStyle.WOOD_DOCK -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF7D4E2D.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                fillPaint.color = 0xFFC28E5C.toInt()
                canvas.drawRect(p.x + 2f, p.y + 1f, p.x + p.width - 2f, p.y + 10f, fillPaint)
                // Vertical pier pilings
                fillPaint.color = 0xFF4A2E1A.toInt()
                canvas.drawRect(p.x + 12f, p.y + 10f, p.x + 22f, p.y + p.height, fillPaint)
                canvas.drawRect(p.x + p.width - 22f, p.y + 10f, p.x + p.width - 12f, p.y + p.height, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                return
            }

            PlatformStyle.CORAL_ROCK -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFFD9B68C.toInt()
                canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
                rect.set(p.x, p.y, p.x + p.width, p.y + minOf(12f, p.height))
                fillPaint.color = 0xFFF4E4C8.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                fillPaint.color = 0xFFEE6C4D.toInt()
                var cx = p.x + 18f
                while (cx < p.x + p.width - 16f) {
                    canvas.drawCircle(cx, p.y + 8f, 3f, fillPaint)
                    cx += 28f
                }
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
                return
            }

            PlatformStyle.RED_SOIL -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF8C2124.toInt()
                canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
                rect.set(p.x, p.y, p.x + p.width, p.y + minOf(12f, p.height))
                fillPaint.color = 0xFFC94A38.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                fillPaint.color = 0xFFEE9B00.toInt()
                var gx = p.x + 16f
                while (gx < p.x + p.width - 14f) {
                    canvas.drawCircle(gx, p.y + 6f, 2.5f, fillPaint)
                    gx += 26f
                }
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 7f, 7f, strokePaint)
                return
            }

            PlatformStyle.BRIDGE_WOOD -> {
                // Dedicated lightweight timber bridge (zero Path allocation/tessellation per plank)
                if (p.height <= 42f) {
                    // Wooden bridge end posts & warm rope handrail for suspended garden spans
                    fillPaint.color = 0xFF5A371E.toInt()
                    canvas.drawRect(p.x + 6f, p.y - 12f, p.x + 13f, p.y + 2f, fillPaint)
                    canvas.drawRect(p.x + p.width - 13f, p.y - 12f, p.x + p.width - 6f, p.y + 2f, fillPaint)
                    strokePaint.color = 0xFFE9C46A.toInt()
                    strokePaint.strokeWidth = 2f
                    canvas.drawLine(p.x + 9.5f, p.y - 9f, p.x + p.width - 9.5f, p.y - 9f, strokePaint)
                }

                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF8D5B34.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)

                // Dark walnut underside shadow beam
                fillPaint.color = 0xFF53311A.toInt()
                canvas.drawRect(p.x + 3f, p.y + p.height - minOf(7f, p.height * 0.35f), p.x + p.width - 3f, p.y + p.height, fillPaint)

                // Warm golden-oak top deck planks
                rect.set(p.x, p.y, p.x + p.width, p.y + minOf(10f, p.height))
                fillPaint.color = 0xFFC98E5B.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)

                // Crisp plank seam ticks (simple hardware-accelerated lines)
                strokePaint.color = 0xFF4A2B16.toInt()
                strokePaint.strokeWidth = 1.6f
                var px = p.x + 24f
                val seamBottom = p.y + minOf(22f, p.height - 2f)
                while (px < p.x + p.width - 12f) {
                    canvas.drawLine(px, p.y + 2f, px, seamBottom, strokePaint)
                    px += 26f
                }

                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                return
            }

            PlatformStyle.ELEVATOR_STONE -> {
                // Draw elevator guide rail between endpoints when moving
                if (p.def.moveDx != 0f || p.def.moveDy != 0f) {
                    val startCx = p.def.x + p.width * 0.5f
                    val startCy = p.def.y + p.height * 0.5f
                    val endCx = startCx + p.def.moveDx
                    val endCy = startCy + p.def.moveDy
                    strokePaint.color = Color.argb(125, 25, 45, 58)
                    strokePaint.strokeWidth = 6f
                    canvas.drawLine(startCx, startCy, endCx, endCy, strokePaint)
                    strokePaint.color = Color.argb(155, 72, 202, 228)
                    strokePaint.strokeWidth = 2f
                    canvas.drawLine(startCx, startCy, endCx, endCy, strokePaint)
                }

                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF5D6B73.toInt()
                canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
                rect.set(p.x, p.y, p.x + p.width, p.y + minOf(10f, p.height))
                fillPaint.color = 0xFF9BB0BA.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)

                // Turquoise power strip + brass corner bolts
                fillPaint.color = 0xFF00E5FF.toInt()
                canvas.drawRect(p.x + 12f, p.y + p.height * 0.52f, p.x + p.width - 12f, p.y + p.height * 0.52f + 4f, fillPaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(p.x + 8f, p.y + p.height * 0.5f, 3f, fillPaint)
                canvas.drawCircle(p.x + p.width - 8f, p.y + p.height * 0.5f, 3f, fillPaint)

                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2.2f
                canvas.drawRoundRect(rect, 7f, 7f, strokePaint)
                return
            }

            PlatformStyle.URBAN_ASPHALT -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF2B303A.toInt()
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                fillPaint.color = 0xFF8D99AE.toInt()
                canvas.drawRect(p.x, p.y, p.x + p.width, p.y + minOf(9f, p.height), fillPaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                var lx = p.x + 18f
                while (lx < p.x + p.width - 22f) {
                    canvas.drawRect(lx, p.y + 13f, lx + 20f, p.y + 17f, fillPaint)
                    lx += 40f
                }
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 4f, 4f, strokePaint)
                return
            }

            PlatformStyle.STEEL_BEAM -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF4A5568.toInt()
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                fillPaint.color = 0xFFFFB703.toInt()
                canvas.drawRect(p.x + 2f, p.y, p.x + p.width - 2f, p.y + minOf(7f, p.height), fillPaint)
                strokePaint.color = 0xFF2D3748.toInt()
                strokePaint.strokeWidth = 2f
                var bx = p.x + 16f
                while (bx < p.x + p.width - 14f) {
                    canvas.drawLine(bx, p.y + 7f, bx + 12f, p.y + p.height - 2f, strokePaint)
                    bx += 22f
                }
                strokePaint.color = 0xFF18252D.toInt()
                canvas.drawRoundRect(rect, 4f, 4f, strokePaint)
                return
            }

            else -> {
                rect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                val bodyColor = when (p.style) {
                    PlatformStyle.BRIDGE_WOOD -> 0xFF8D5B34.toInt()
                    PlatformStyle.MUD_SLOW -> 0xFF5A4230.toInt()
                    PlatformStyle.STONE_PILLAR -> when (theme) {
                        StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> 0xFF847568.toInt()
                        StageVisualTheme.SHIRAZ_HAFEZIEH -> 0xFF7B697A.toInt()
                        else -> 0xFF7D7466.toInt()
                    }
                    else -> region.palette.platformBodyColor
                }
                val topColor = when (p.style) {
                    PlatformStyle.BRIDGE_WOOD -> 0xFFC68B59.toInt()
                    PlatformStyle.MUD_SLOW -> 0xFF3E6B48.toInt()
                    else -> region.palette.platformTopColor
                }

                fillPaint.color = bodyColor
                canvas.drawRoundRect(rect, 7f, 7f, fillPaint)

                strokePaint.color = Color.argb(55, 20, 20, 20)
                strokePaint.strokeWidth = 1.4f
                var bx = p.x + 28f
                while (bx < p.x + p.width - 12f) {
                    canvas.drawLine(bx, p.y + 12f, bx, p.y + minOf(38f, p.height), strokePaint)
                    bx += 32f
                }

                rect.set(p.x, p.y, p.x + p.width, p.y + minOf(12f, p.height))
                fillPaint.color = topColor
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)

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
        }
    }

    fun drawFountainJet(canvas: Canvas, t: TrapRuntime, worldTime: Float) {
        val drawX = t.x + t.shakeOffset
        // Carved Persian stone fountain nozzle basin
        fillPaint.color = 0xFF4A6B78.toInt()
        rect.set(drawX, t.y + t.height - 14f, drawX + t.width, t.y + t.height)
        canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
        fillPaint.color = 0xFF2A9D8F.toInt()
        canvas.drawRect(drawX + 6f, t.y + t.height - 18f, drawX + t.width - 6f, t.y + t.height - 12f, fillPaint)

        // Telegraph bubbling ring before jet erupts
        if (t.telegraphProgress > 0.05f && !t.isJetActive) {
            fillPaint.color = Color.argb((170 * t.telegraphProgress).toInt(), 120, 240, 255)
            canvas.drawCircle(drawX + t.width * 0.5f, t.y + t.height - 20f, 7f + t.telegraphProgress * 6f, fillPaint)
        }

        // Active shimmering vertical water plume (launches Arash upward)
        if (t.animProgress > 0.05f) {
            val basePlume = if (t.def.moveDy < -10f) -t.def.moveDy else 76f
            val jetH = (t.height + basePlume) * t.animProgress
            val topY = t.y + t.height - 14f - jetH
            fillPaint.color = Color.argb(185, 77, 208, 225)
            rect.set(drawX + 7f, topY, drawX + t.width - 7f, t.y + t.height - 14f)
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)

            fillPaint.color = Color.argb(215, 224, 252, 255)
            val shimmer = sin((worldTime * 18f).toDouble()).toFloat() * 3f
            canvas.drawCircle(drawX + t.width * 0.5f + shimmer, topY + 6f, 10f, fillPaint)
            canvas.drawCircle(drawX + t.width * 0.35f, topY + 14f, 5f, fillPaint)
            canvas.drawCircle(drawX + t.width * 0.65f, topY + 14f, 5f, fillPaint)
        }
    }

    fun drawInteractiveMechanic(
        canvas: Canvas,
        t: TrapRuntime,
        drawX: Float,
        region: RegionInfo,
        theme: StageVisualTheme,
        worldTime: Float
    ) {
        when (t.def.type) {
            TrapType.SPRING_PAD -> {
                val compress = t.animProgress * 6f
                // Base stone mount
                fillPaint.color = 0xFF4A3728.toInt()
                rect.set(drawX + 4f, t.y + t.height - 8f, drawX + t.width - 4f, t.y + t.height)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                // Coiled brass spring zig-zag
                strokePaint.color = 0xFFFFCA3A.toInt()
                strokePaint.strokeWidth = 2.6f
                val midX = drawX + t.width * 0.5f
                val padTop = t.y + compress
                canvas.drawLine(midX - 10f, t.y + t.height - 8f, midX + 10f, (padTop + t.y + t.height) * 0.5f, strokePaint)
                canvas.drawLine(midX + 10f, (padTop + t.y + t.height) * 0.5f, midX - 10f, padTop + 8f, strokePaint)
                // Top emerald-gold spring cushion
                fillPaint.color = 0xFF2A9D8F.toInt()
                rect.set(drawX, padTop, drawX + t.width, padTop + 10f)
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFFFFD166.toInt()
                canvas.drawRect(drawX + 6f, padTop + 2f, drawX + t.width - 6f, padTop + 5f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
            }

            TrapType.FRAGILE_BRIDGE -> {
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                fillPaint.color = 0xFF7D5333.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                rect.set(drawX, t.y, drawX + t.width, t.y + minOf(9f, t.height))
                fillPaint.color = if (t.telegraphProgress > 0.1f) 0xFFE76F51.toInt() else 0xFFB07848.toInt()
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                // Always show subtle fracture lines so fragile bridges are visually distinct
                strokePaint.color = if (t.telegraphProgress > 0.1f) 0xFFFFF8EE.toInt() else 0xFF3E2212.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(drawX + t.width * 0.28f, t.y + 2f, drawX + t.width * 0.36f, t.y + t.height - 3f, strokePaint)
                canvas.drawLine(drawX + t.width * 0.65f, t.y + 2f, drawX + t.width * 0.57f, t.y + t.height - 3f, strokePaint)
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                strokePaint.color = 0xFF18252D.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
            }

            TrapType.WIND_UPDRAFT -> {
                // Carved Badgir / ground vent grille at bottom
                fillPaint.color = 0xFF8C5A36.toInt()
                rect.set(drawX + 4f, t.y + t.height - 10f, drawX + t.width - 4f, t.y + t.height)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                if (t.telegraphProgress > 0.05f && !t.isJetActive) {
                    fillPaint.color = Color.argb((110 * t.telegraphProgress).toInt().coerceIn(0, 140), 255, 224, 155)
                    canvas.drawRect(drawX + 6f, t.y + t.height - 26f, drawX + t.width - 6f, t.y + t.height - 10f, fillPaint)
                }
                if (t.animProgress > 0.05f) {
                    val alphaScale = t.animProgress
                    fillPaint.color = Color.argb((38 * alphaScale).toInt().coerceIn(0, 60), 178, 247, 239)
                    canvas.drawRect(drawX + 2f, t.y, drawX + t.width - 2f, t.y + t.height - 10f, fillPaint)
                    strokePaint.color = Color.argb((175 * alphaScale).toInt().coerceIn(0, 200), 235, 252, 255)
                    strokePaint.strokeWidth = 2.2f
                    val colH = (t.height - 14f).coerceAtLeast(30f)
                    for (s in 0..3) {
                        val sx = drawX + 10f + s * ((t.width - 20f) / 3f)
                        val progress = ((worldTime * 1.45f + s * 0.27f) % 1f)
                        val syBottom = t.y + t.height - 14f - progress * colH
                        val syTop = (syBottom - 26f).coerceAtLeast(t.y)
                        val sway = sin((worldTime * 6f + s).toDouble()).toFloat() * 5f
                        canvas.drawLine(sx, syBottom, sx + sway, syTop, strokePaint)
                    }
                }
            }

            TrapType.WATERFALL_ZONE -> {
                val flowAlpha = if (t.isJetActive) 150 else 48
                fillPaint.color = Color.argb(flowAlpha, 56, 189, 212)
                canvas.drawRect(drawX, t.y, drawX + t.width, t.y + t.height, fillPaint)
                if (t.isJetActive) {
                    fillPaint.color = Color.argb(175, 224, 252, 255)
                    val streams = (t.width / 16f).toInt().coerceIn(2, 6)
                    for (i in 0 until streams) {
                        val sx = drawX + 8f + i * ((t.width - 16f) / streams.coerceAtLeast(1))
                        val dropY = t.y + ((worldTime * 260f + i * 42f) % t.height.coerceAtLeast(24f))
                        val dropH = minOf(28f, t.y + t.height - dropY)
                        canvas.drawRect(sx, dropY, sx + 4f, dropY + dropH, fillPaint)
                    }
                    val mistR = 12f + sin((worldTime * 7f).toDouble()).toFloat() * 3f
                    canvas.drawCircle(drawX + t.width * 0.5f, t.y + t.height - 4f, mistR, fillPaint)
                }
            }

            TrapType.SWINGING_ROPE -> {
                val anchorX = t.def.x + t.def.width * 0.5f
                val anchorY = t.def.y
                // Anchor ring / wooden beam mount
                fillPaint.color = 0xFF4A2E1A.toInt()
                canvas.drawCircle(anchorX, anchorY, 6f, fillPaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(anchorX, anchorY, 3f, fillPaint)
                // Braided hemp rope/vine
                strokePaint.color = if (theme == StageVisualTheme.GILAN_HYRCANIAN_FOREST || theme == StageVisualTheme.GILAN_WATERFALL_RIVER) {
                    0xFF2D7A4E.toInt()
                } else {
                    0xFFC28E5C.toInt()
                }
                strokePaint.strokeWidth = 4.2f
                canvas.drawLine(anchorX, anchorY, t.ropeTipX, t.ropeTipY, strokePaint)
                // Glowing grip knot at bottom tip
                fillPaint.color = 0xFFFFD166.toInt()
                canvas.drawCircle(t.ropeTipX, t.ropeTipY, 7f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 1.8f
                canvas.drawCircle(t.ropeTipX, t.ropeTipY, 7f, strokePaint)
            }

            TrapType.PRESSURE_PLATE -> {
                val depress = t.animProgress * 5f
                fillPaint.color = 0xFF4A5568.toInt()
                canvas.drawRect(drawX, t.y + t.height - 6f, drawX + t.width, t.y + t.height, fillPaint)
                fillPaint.color = if (t.isActivatedBySwitch) 0xFF00E5FF.toInt() else 0xFFF4A261.toInt()
                rect.set(drawX + 4f, t.y + depress, drawX + t.width - 4f, t.y + t.height - 4f)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 1.8f
                canvas.drawRoundRect(rect, 4f, 4f, strokePaint)
            }

            TrapType.LEVER_SWITCH -> {
                val baseCx = drawX + t.width * 0.5f
                val baseY = t.y + t.height
                // Stone switch pedestal
                fillPaint.color = 0xFF5C6B73.toInt()
                rect.set(drawX + 4f, baseY - 12f, drawX + t.width - 4f, baseY)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                // Tilting brass lever arm
                val tiltDeg = -32f + t.animProgress * 64f
                val rad = tiltDeg * Math.PI / 180.0
                val tipX = baseCx + (sin(rad) * 26f).toFloat()
                val tipY = baseY - 10f - (kotlin.math.cos(rad) * 26f).toFloat()
                strokePaint.color = 0xFF2B2D42.toInt()
                strokePaint.strokeWidth = 4.5f
                canvas.drawLine(baseCx, baseY - 10f, tipX, tipY, strokePaint)
                fillPaint.color = if (t.isActivatedBySwitch) 0xFF00E5FF.toInt() else 0xFFE63946.toInt()
                canvas.drawCircle(tipX, tipY, 6.5f, fillPaint)
                strokePaint.color = 0xFFFFF8EE.toInt()
                strokePaint.strokeWidth = 1.5f
                canvas.drawCircle(tipX, tipY, 6.5f, strokePaint)
            }

            TrapType.ACTIVATABLE_GATE -> {
                // Arch lintel housing at top of gate's rest position
                fillPaint.color = 0xFF37474F.toInt()
                canvas.drawRect(drawX - 4f, t.def.y - 10f, drawX + t.width + 4f, t.def.y, fillPaint)
                // Moving stone/iron portcullis gate slab
                rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
                fillPaint.color = if (t.linkedActive) 0xFF264653.toInt() else 0xFF4A3728.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                // Glowing turquoise seal rune
                fillPaint.color = if (t.linkedActive) 0xFF00E5FF.toInt() else 0xFFF4A261.toInt()
                canvas.drawRect(drawX + t.width * 0.35f, t.y + 8f, drawX + t.width * 0.65f, t.y + t.height - 8f, fillPaint)
                strokePaint.color = 0xFF18252D.toInt()
                strokePaint.strokeWidth = 2.2f
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
            }

            TrapType.ACTIVATABLE_BRIDGE -> {
                // Anchor sockets on left and right
                fillPaint.color = 0xFF4A5568.toInt()
                canvas.drawRect(drawX - 4f, t.y - 4f, drawX + 8f, t.y + t.height + 4f, fillPaint)
                canvas.drawRect(drawX + t.width - 8f, t.y - 4f, drawX + t.width + 4f, t.y + t.height + 4f, fillPaint)

                if (t.animProgress > 0.05f) {
                    val spanW = t.width * t.animProgress
                    rect.set(drawX, t.y, drawX + spanW, t.y + t.height)
                    fillPaint.color = region.palette.platformBodyColor
                    canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                    fillPaint.color = 0xFF00E5FF.toInt()
                    canvas.drawRect(drawX + 4f, t.y + 2f, drawX + spanW - 4f, t.y + 7f, fillPaint)
                    strokePaint.color = 0xFF18252D.toInt()
                    strokePaint.strokeWidth = 2f
                    canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                } else {
                    // Subtle ghostly outline showing where the activated bridge will extend
                    strokePaint.color = Color.argb(110, 0, 229, 255)
                    strokePaint.strokeWidth = 1.8f
                    rect.set(drawX + 8f, t.y + 3f, drawX + t.width - 8f, t.y + t.height - 3f)
                    canvas.drawRoundRect(rect, 4f, 4f, strokePaint)
                }
            }

            else -> Unit
        }
    }

    fun drawCustomVisualBlock(
        canvas: Canvas,
        t: TrapRuntime,
        drawX: Float,
        region: RegionInfo,
        theme: StageVisualTheme
    ): Boolean {
        val vs = t.def.visualStyle.lowercase()
        rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
        when {
            vs == "branch" || theme == StageVisualTheme.GILAN_HYRCANIAN_FOREST -> {
                fillPaint.color = 0xFF5D3A24.toInt()
                canvas.drawRoundRect(rect, 7f, 7f, fillPaint)
                fillPaint.color = 0xFF2D7A4E.toInt()
                canvas.drawRect(drawX + 4f, t.y + 3f, drawX + t.width - 4f, t.y + 10f, fillPaint)
            }
            vs == "fishing_net" -> {
                fillPaint.color = Color.argb(175, 194, 152, 92)
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                strokePaint.color = 0xFF5C4028.toInt()
                strokePaint.strokeWidth = 1.6f
                var nx = drawX + 10f
                while (nx < drawX + t.width - 6f) {
                    canvas.drawLine(nx, t.y + 2f, nx, t.y + t.height - 2f, strokePaint)
                    nx += 12f
                }
            }
            vs == "chahartaqi" || theme == StageVisualTheme.BEHBAHAN_CHAHARTAQI -> {
                fillPaint.color = 0xFF9E7B58.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFFE63946.toInt()
                canvas.drawCircle(drawX + t.width * 0.5f, t.y + t.height * 0.5f, 6f, fillPaint)
            }
            vs == "bam_wall" || theme == StageVisualTheme.KERMAN_ARG_BAM || theme == StageVisualTheme.KERMAN_ARG_RAYEN -> {
                fillPaint.color = 0xFFA66A43.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFFD99B66.toInt()
                canvas.drawRect(drawX + 2f, t.y + 2f, drawX + t.width - 2f, t.y + 10f, fillPaint)
            }
            vs == "red_rock" || theme == StageVisualTheme.HORMOZGAN_HORMOZ -> {
                fillPaint.color = 0xFF9B2226.toInt()
                canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
                fillPaint.color = 0xFFEE9B00.toInt()
                canvas.drawRect(drawX + 4f, t.y + t.height * 0.45f, drawX + t.width - 4f, t.y + t.height * 0.56f, fillPaint)
            }
            vs == "sluice" || theme == StageVisualTheme.KHUZESTAN_SHUSHTAR || theme == StageVisualTheme.BEHBAHAN_MARUN_DAM -> {
                fillPaint.color = 0xFF5C6B73.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFF38BDD4.toInt()
                canvas.drawRect(drawX + 5f, t.y + 6f, drawX + t.width - 5f, t.y + 14f, fillPaint)
            }
            else -> return false
        }
        strokePaint.color = if (t.telegraphProgress > 0.1f) 0xFFFFCA3A.toInt() else 0xFF18252D.toInt()
        strokePaint.strokeWidth = 2.2f
        canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
        return true
    }

    fun drawCollectible(canvas: Canvas, c: CollectibleRuntime, worldTime: Float) {
        val cx = c.def.x
        val cy = c.currentY()
        val pulse = 1f + sin((worldTime * 5f + cx * 0.02f).toDouble()).toFloat() * 0.08f
        when (c.def.kind) {
            CollectibleKind.ARJAN_RING -> {
                // Iconic Penannular Elamite-Persian Arjan Golden Ring (Kidin-Hutran artifact!)
                fillPaint.color = Color.argb(95, 255, 215, 70)
                canvas.drawCircle(cx, cy, 22f * pulse, fillPaint)
                strokePaint.color = 0xFFFFD166.toInt()
                strokePaint.strokeWidth = 5.2f
                canvas.drawArc(cx - 13f, cy - 13f, cx + 13f, cy + 13f, 225f, 270f, false, strokePaint)
                // Flared lotus/lion terminals at the open top gap
                fillPaint.color = 0xFFFF9F1C.toInt()
                canvas.drawCircle(cx - 8f, cy - 9f, 4.4f, fillPaint)
                canvas.drawCircle(cx + 8f, cy - 9f, 4.4f, fillPaint)
                strokePaint.color = 0xFF7A4E00.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawCircle(cx, cy, 15.6f, strokePaint)
            }

            CollectibleKind.TEA_LEAF -> {
                fillPaint.color = Color.argb(65, 82, 183, 136)
                canvas.drawCircle(cx, cy, 15f * pulse, fillPaint)
                path.reset()
                path.moveTo(cx, cy - 11f)
                path.quadTo(cx + 10f, cy - 2f, cx, cy + 11f)
                path.quadTo(cx - 10f, cy - 2f, cx, cy - 11f)
                path.close()
                fillPaint.color = 0xFF40916C.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFFD8F3DC.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawPath(path, strokePaint)
            }

            CollectibleKind.DATE -> {
                fillPaint.color = Color.argb(65, 244, 162, 97)
                canvas.drawCircle(cx, cy, 14f * pulse, fillPaint)
                fillPaint.color = 0xFF8C4A27.toInt()
                canvas.drawOval(cx - 7f, cy - 10f, cx + 7f, cy + 10f, fillPaint)
                fillPaint.color = 0xFFE9C46A.toInt()
                canvas.drawOval(cx - 3f, cy - 11f, cx + 3f, cy - 7f, fillPaint)
                strokePaint.color = 0xFF3E1F0D.toInt()
                strokePaint.strokeWidth = 1.5f
                canvas.drawOval(cx - 7f, cy - 10f, cx + 7f, cy + 10f, strokePaint)
            }

            CollectibleKind.NARCISSUS -> {
                fillPaint.color = Color.argb(75, 255, 248, 200)
                canvas.drawCircle(cx, cy, 15f * pulse, fillPaint)
                fillPaint.color = Color.WHITE
                for (i in 0..5) {
                    val ang = i * 60.0 * Math.PI / 180.0
                    canvas.drawCircle(cx + (kotlin.math.cos(ang) * 7f).toFloat(), cy + (sin(ang) * 7f).toFloat(), 4.5f, fillPaint)
                }
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(cx, cy, 4.5f, fillPaint)
            }

            CollectibleKind.PISTACHIO -> {
                fillPaint.color = Color.argb(65, 144, 190, 109)
                canvas.drawCircle(cx, cy, 14f * pulse, fillPaint)
                fillPaint.color = 0xFFE8D8B9.toInt()
                canvas.drawOval(cx - 8f, cy - 10f, cx + 8f, cy + 10f, fillPaint)
                fillPaint.color = 0xFF588157.toInt()
                canvas.drawOval(cx - 4f, cy - 6f, cx + 4f, cy + 7f, fillPaint)
                strokePaint.color = 0xFF4A3728.toInt()
                strokePaint.strokeWidth = 1.4f
                canvas.drawOval(cx - 8f, cy - 10f, cx + 8f, cy + 10f, strokePaint)
            }

            CollectibleKind.SHELL -> {
                fillPaint.color = Color.argb(65, 255, 180, 162)
                canvas.drawCircle(cx, cy, 14f * pulse, fillPaint)
                fillPaint.color = 0xFFFFB5A7.toInt()
                canvas.drawArc(cx - 10f, cy - 9f, cx + 10f, cy + 11f, 180f, 180f, true, fillPaint)
                fillPaint.color = 0xFFFCD5CE.toInt()
                canvas.drawCircle(cx, cy + 3f, 4f, fillPaint)
                strokePaint.color = 0xFF6D3B47.toInt()
                strokePaint.strokeWidth = 1.5f
                canvas.drawArc(cx - 10f, cy - 9f, cx + 10f, cy + 11f, 180f, 180f, true, strokePaint)
            }

            CollectibleKind.PEARL -> {
                fillPaint.color = Color.argb(85, 200, 250, 255)
                canvas.drawCircle(cx, cy, 15f * pulse, fillPaint)
                fillPaint.color = 0xFFF8F9FA.toInt()
                canvas.drawCircle(cx, cy, 9.5f, fillPaint)
                fillPaint.color = 0xFFB8F2E6.toInt()
                canvas.drawCircle(cx - 3f, cy - 3f, 3f, fillPaint)
                strokePaint.color = 0xFF90E0EF.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawCircle(cx, cy, 9.5f, strokePaint)
            }

            CollectibleKind.FISH_SHRIMP -> {
                fillPaint.color = Color.argb(65, 72, 202, 228)
                canvas.drawCircle(cx, cy, 14f * pulse, fillPaint)
                fillPaint.color = 0xFF48CAE4.toInt()
                canvas.drawOval(cx - 10f, cy - 6f, cx + 7f, cy + 6f, fillPaint)
                path.reset()
                path.moveTo(cx + 6f, cy)
                path.lineTo(cx + 12f, cy - 6f)
                path.lineTo(cx + 12f, cy + 6f)
                path.close()
                canvas.drawPath(path, fillPaint)
                fillPaint.color = Color.WHITE
                canvas.drawCircle(cx - 5f, cy - 1.5f, 2f, fillPaint)
            }

            CollectibleKind.GEM -> {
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

            CollectibleKind.ROSE_FLOWER -> {
                // Romantic layered crimson-rose blossom with emerald leaves & golden core
                fillPaint.color = Color.argb(85, 255, 117, 143)
                canvas.drawCircle(cx, cy, 17f * pulse, fillPaint)
                fillPaint.color = 0xFF2D7A4E.toInt()
                canvas.drawOval(cx - 12f, cy + 4f, cx - 2f, cy + 11f, fillPaint)
                canvas.drawOval(cx + 2f, cy + 4f, cx + 12f, cy + 11f, fillPaint)
                fillPaint.color = 0xFFE6396F.toInt()
                for (i in 0..4) {
                    val ang = i * 72.0 * Math.PI / 180.0
                    canvas.drawCircle(cx + (kotlin.math.cos(ang) * 6.2f).toFloat(), cy + (sin(ang) * 6.2f).toFloat(), 5.6f, fillPaint)
                }
                fillPaint.color = 0xFFFF9EBB.toInt()
                canvas.drawCircle(cx, cy, 6.2f, fillPaint)
                fillPaint.color = 0xFFFFD166.toInt()
                canvas.drawCircle(cx, cy, 2.8f, fillPaint)
                strokePaint.color = 0xFF6B1839.toInt()
                strokePaint.strokeWidth = 1.4f
                canvas.drawCircle(cx, cy, 10.2f, strokePaint)
            }

            CollectibleKind.BLOSSOM -> {
                // 5-petal spring cherry/orange blossom with warm saffron heart
                fillPaint.color = Color.argb(80, 255, 214, 232)
                canvas.drawCircle(cx, cy, 16f * pulse, fillPaint)
                fillPaint.color = 0xFFFFF0F5.toInt()
                for (i in 0..4) {
                    val ang = (i * 72.0 - 18.0) * Math.PI / 180.0
                    val px = cx + (kotlin.math.cos(ang) * 6.8f).toFloat()
                    val py = cy + (sin(ang) * 6.8f).toFloat()
                    canvas.drawCircle(px, py, 5.2f, fillPaint)
                    fillPaint.color = 0xFFFFB3C6.toInt()
                    canvas.drawCircle(px, py, 2.4f, fillPaint)
                    fillPaint.color = 0xFFFFF0F5.toInt()
                }
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(cx, cy, 4.2f, fillPaint)
            }

            CollectibleKind.PETAL_CLUSTER -> {
                // Trio of swaying pink-coral flower petals
                val tilt = sin((worldTime * 3.8f + cx * 0.04f).toDouble()).toFloat() * 14f
                fillPaint.color = Color.argb(70, 255, 166, 193)
                canvas.drawCircle(cx, cy, 15f * pulse, fillPaint)
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(tilt)
                fillPaint.color = 0xFFFF6B8B.toInt()
                canvas.drawOval(-10f, -6f, 0f, 3f, fillPaint)
                fillPaint.color = 0xFFFFB3C6.toInt()
                canvas.drawOval(0f, -8f, 10f, 1f, fillPaint)
                fillPaint.color = 0xFFFFE5EC.toInt()
                canvas.drawOval(-5f, 1f, 6f, 10f, fillPaint)
                canvas.restore()
            }

            CollectibleKind.SCALLOP_SHELL -> {
                // Pearlescent scalloped fan shell with warm ribs
                fillPaint.color = Color.argb(75, 255, 224, 194)
                canvas.drawCircle(cx, cy, 15.5f * pulse, fillPaint)
                fillPaint.color = 0xFFFFE5D9.toInt()
                canvas.drawArc(cx - 11f, cy - 10f, cx + 11f, cy + 12f, 190f, 160f, true, fillPaint)
                strokePaint.color = 0xFFE76F51.toInt()
                strokePaint.strokeWidth = 1.4f
                canvas.drawLine(cx, cy + 6f, cx - 6f, cy - 6f, strokePaint)
                canvas.drawLine(cx, cy + 6f, cx, cy - 8f, strokePaint)
                canvas.drawLine(cx, cy + 6f, cx + 6f, cy - 6f, strokePaint)
                strokePaint.color = 0xFF7A3E48.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawArc(cx - 11f, cy - 10f, cx + 11f, cy + 12f, 190f, 160f, true, strokePaint)
            }

            CollectibleKind.STARFISH -> {
                // Coral-amber 5-pointed starfish
                val rot = sin((worldTime * 2.4f + cx * 0.02f).toDouble()).toFloat() * 10f
                fillPaint.color = Color.argb(75, 255, 140, 100)
                canvas.drawCircle(cx, cy, 15.5f * pulse, fillPaint)
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(rot)
                path.reset()
                for (i in 0..9) {
                    val r = if (i % 2 == 0) 11.5f else 4.8f
                    val ang = (i * 36.0 - 90.0) * Math.PI / 180.0
                    val px = (kotlin.math.cos(ang) * r).toFloat()
                    val py = (sin(ang) * r).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                fillPaint.color = 0xFFFF7B54.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFFFFE5B4.toInt()
                strokePaint.strokeWidth = 1.5f
                canvas.drawPath(path, strokePaint)
                fillPaint.color = 0xFFFFF8EE.toInt()
                canvas.drawCircle(0f, 0f, 2.2f, fillPaint)
                canvas.restore()
            }

            CollectibleKind.AUTUMN_LEAF -> {
                // Warm saffron-coral ornamental garden leaf
                val sway = sin((worldTime * 3.2f + cx * 0.03f).toDouble()).toFloat() * 12f
                fillPaint.color = Color.argb(70, 244, 162, 97)
                canvas.drawCircle(cx, cy, 15f * pulse, fillPaint)
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(sway)
                path.reset()
                path.moveTo(0f, -11f)
                path.quadTo(11f, -2f, 0f, 11f)
                path.quadTo(-11f, -2f, 0f, -11f)
                path.close()
                fillPaint.color = 0xFFF4A261.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFFE76F51.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawPath(path, strokePaint)
                canvas.drawLine(0f, -7f, 0f, 9f, strokePaint)
                canvas.restore()
            }

            CollectibleKind.BUTTERFLY -> {
                // Iridescent turquoise-gold butterfly with smooth wing-flutter
                val flap = (kotlin.math.abs(sin((worldTime * 8.5f + cx * 0.05f).toDouble())).toFloat() * 0.65f + 0.35f)
                fillPaint.color = Color.argb(80, 72, 202, 228)
                canvas.drawCircle(cx, cy, 16f * pulse, fillPaint)
                val wingW = 10.5f * flap
                fillPaint.color = 0xFF48CAE4.toInt()
                canvas.drawOval(cx - wingW, cy - 9f, cx, cy + 2f, fillPaint)
                canvas.drawOval(cx, cy - 9f, cx + wingW, cy + 2f, fillPaint)
                fillPaint.color = 0xFFFFD166.toInt()
                canvas.drawOval(cx - wingW * 0.78f, cy + 1f, cx, cy + 9f, fillPaint)
                canvas.drawOval(cx, cy + 1f, cx + wingW * 0.78f, cy + 9f, fillPaint)
                fillPaint.color = 0xFF18252D.toInt()
                canvas.drawRect(cx - 1.3f, cy - 7f, cx + 1.3f, cy + 8f, fillPaint)
            }

            CollectibleKind.SAFFRON -> {
                // Khorasan crimson-gold Saffron crocus flower
                fillPaint.color = Color.argb(80, 199, 125, 255)
                canvas.drawCircle(cx, cy, 16f * pulse, fillPaint)
                fillPaint.color = 0xFF9D4EDD.toInt()
                for (i in 0..4) {
                    val ang = (i * 72.0 - 90.0) * Math.PI / 180.0
                    canvas.drawCircle(cx + (kotlin.math.cos(ang) * 6.5f).toFloat(), cy + (sin(ang) * 6.5f).toFloat(), 5.2f, fillPaint)
                }
                strokePaint.color = 0xFFE63946.toInt()
                strokePaint.strokeWidth = 2.2f
                canvas.drawLine(cx, cy, cx - 4f, cy - 9f, strokePaint)
                canvas.drawLine(cx, cy, cx, cy - 10f, strokePaint)
                canvas.drawLine(cx, cy, cx + 4f, cy - 9f, strokePaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(cx, cy, 3f, fillPaint)
            }

            CollectibleKind.APPLE -> {
                // Crisp mountain orchard apple (Sisakht / Shahrestanak / Damavand foothills)
                fillPaint.color = Color.argb(70, 230, 57, 70)
                canvas.drawCircle(cx, cy, 15f * pulse, fillPaint)
                fillPaint.color = 0xFFE63946.toInt()
                canvas.drawCircle(cx - 2.5f, cy + 1f, 8.2f, fillPaint)
                canvas.drawCircle(cx + 2.5f, cy + 1f, 8.2f, fillPaint)
                fillPaint.color = 0xFF52B788.toInt()
                canvas.drawOval(cx + 1f, cy - 11f, cx + 9f, cy - 5f, fillPaint)
                strokePaint.color = 0xFF5C3A21.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(cx, cy - 5f, cx, cy - 11f, strokePaint)
            }

            CollectibleKind.OAK_ACORN -> {
                // Zagros Oak Acorn (Kohgiluyeh & Lorestan forests)
                fillPaint.color = Color.argb(65, 212, 163, 115)
                canvas.drawCircle(cx, cy, 14.5f * pulse, fillPaint)
                fillPaint.color = 0xFFBC6C25.toInt()
                canvas.drawOval(cx - 6.5f, cy - 3f, cx + 6.5f, cy + 10.5f, fillPaint)
                fillPaint.color = 0xFF5C3A21.toInt()
                canvas.drawArc(cx - 8f, cy - 10f, cx + 8f, cy + 2f, 180f, 180f, true, fillPaint)
                strokePaint.color = 0xFF3E2212.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawLine(cx, cy - 10f, cx + 2f, cy - 13f, strokePaint)
            }

            CollectibleKind.POMEGRANATE -> {
                // Ruby Iranian Pomegranate (Anar)
                fillPaint.color = Color.argb(75, 217, 4, 41)
                canvas.drawCircle(cx, cy, 15.5f * pulse, fillPaint)
                fillPaint.color = 0xFFD90429.toInt()
                canvas.drawCircle(cx, cy + 2f, 9.5f, fillPaint)
                path.reset()
                path.moveTo(cx - 5f, cy - 6f)
                path.lineTo(cx - 3f, cy - 12f)
                path.lineTo(cx, cy - 8f)
                path.lineTo(cx + 3f, cy - 12f)
                path.lineTo(cx + 5f, cy - 6f)
                path.close()
                canvas.drawPath(path, fillPaint)
                fillPaint.color = 0xFFFFB3C6.toInt()
                canvas.drawCircle(cx - 3f, cy - 1f, 2.2f, fillPaint)
            }
        }
    }

    /**
     * Radiant celebratory flower displayed at the Spouse's Day Challenge finish gate.
     */
    fun drawChallengeGoalFlower(canvas: Canvas, cx: Float, cy: Float, worldTime: Float) {
        val pulse = 1f + sin((worldTime * 3.6f).toDouble()).toFloat() * 0.08f
        val sway = sin((worldTime * 2.1f).toDouble()).toFloat() * 4f
        val drawCy = cy + sin((worldTime * 2.8f).toDouble()).toFloat() * 4f

        // Warm golden-rose radial aura
        fillPaint.color = Color.argb(55, 255, 214, 102)
        canvas.drawCircle(cx, drawCy, 34f * pulse, fillPaint)
        fillPaint.color = Color.argb(95, 255, 117, 143)
        canvas.drawCircle(cx, drawCy, 23f * pulse, fillPaint)

        canvas.save()
        canvas.translate(cx, drawCy)
        canvas.rotate(sway)

        // Emerald leaves
        fillPaint.color = 0xFF2D9B6E.toInt()
        canvas.drawOval(-19f, 6f, -3f, 16f, fillPaint)
        canvas.drawOval(3f, 6f, 19f, 16f, fillPaint)

        // Outer 8 rose-magenta petals
        fillPaint.color = 0xFFE6396F.toInt()
        for (i in 0..7) {
            val ang = i * 45.0 * Math.PI / 180.0
            canvas.drawCircle((kotlin.math.cos(ang) * 11f).toFloat(), (sin(ang) * 11f).toFloat(), 7.8f, fillPaint)
        }
        // Inner 8 soft blush petals
        fillPaint.color = 0xFFFFB3C6.toInt()
        for (i in 0..7) {
            val ang = (i * 45.0 + 22.5) * Math.PI / 180.0
            canvas.drawCircle((kotlin.math.cos(ang) * 6.5f).toFloat(), (sin(ang) * 6.5f).toFloat(), 5.4f, fillPaint)
        }
        // Golden stamen center
        fillPaint.color = 0xFFFFD166.toInt()
        canvas.drawCircle(0f, 0f, 6.2f, fillPaint)
        fillPaint.color = 0xFFFFF8EE.toInt()
        canvas.drawCircle(-1.8f, -1.8f, 2.2f, fillPaint)
        canvas.restore()
    }

    fun drawCustomPortalFrame(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        theme: StageVisualTheme,
        frameColor: Int
    ): Boolean {
        val cx = x + width * 0.5f
        fillPaint.color = frameColor
        when (theme) {
            StageVisualTheme.BEHBAHAN_ARJAN -> {
                canvas.drawRect(x - 5f, y + 6f, x + width + 5f, y + height, fillPaint)
                strokePaint.color = 0xFFFFD166.toInt()
                strokePaint.strokeWidth = 5f
                canvas.drawArc(cx - 24f, y - 18f, cx + 24f, y + 26f, 160f, 220f, false, strokePaint)
                return true
            }
            StageVisualTheme.BEHBAHAN_CHAHARTAQI -> {
                canvas.drawRect(x - 6f, y + 4f, x + width + 6f, y + height, fillPaint)
                canvas.drawCircle(cx, y + 2f, width * 0.45f, fillPaint)
                return true
            }
            StageVisualTheme.KERMAN_ARG_BAM,
            StageVisualTheme.KERMAN_ARG_RAYEN,
            StageVisualTheme.GILAN_QALEH_RUDKHAN -> {
                canvas.drawRect(x - 6f, y - 4f, x + width + 6f, y + height, fillPaint)
                for (m in 0..3) {
                    canvas.drawRect(x - 5f + m * 15f, y - 12f, x + 5f + m * 15f, y - 4f, fillPaint)
                }
                return true
            }
            StageVisualTheme.GILAN_MASOULEH -> {
                canvas.drawRect(x - 6f, y, x + width + 6f, y + height, fillPaint)
                fillPaint.color = 0xFF4A2E1B.toInt()
                canvas.drawRect(x - 10f, y - 9f, x + width + 10f, y + 2f, fillPaint)
                return true
            }
            StageVisualTheme.TEHRAN_AZADI_SQUARE -> {
                fillPaint.color = 0xFFEAE2D6.toInt()
                canvas.drawRect(x - 8f, y - 6f, x + width + 8f, y + height, fillPaint)
                fillPaint.color = 0xFF0096C7.toInt()
                canvas.drawRect(x - 10f, y - 12f, x + width + 10f, y - 4f, fillPaint)
                return true
            }
            StageVisualTheme.KHORASAN_TUS_FERDOWSI -> {
                fillPaint.color = 0xFFE6CCB2.toInt()
                canvas.drawRect(x - 8f, y - 4f, x + width + 8f, y + height, fillPaint)
                canvas.drawRect(x - 13f, y - 13f, x + width + 13f, y - 4f, fillPaint)
                return true
            }
            StageVisualTheme.LORESTAN_FALAK_OL_AFLAK -> {
                fillPaint.color = 0xFFB08968.toInt()
                canvas.drawRect(x - 7f, y - 4f, x + width + 7f, y + height, fillPaint)
                for (m in 0..3) {
                    canvas.drawRect(x - 6f + m * 15f, y - 12f, x + 5f + m * 15f, y - 4f, fillPaint)
                }
                return true
            }
            else -> return false
        }
    }
}
