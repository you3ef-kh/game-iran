package com.example.core.rendering

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import com.example.features.levels.PlatformStyle
import com.example.features.obstacles.PlatformRuntime
import kotlin.math.sin

/**
 * Dedicated preloaded-bitmap & zero-allocation Canvas renderer for the Isfahan Si-o-se-pol
 * (Allahverdi Khan Bridge) stage (`isfahan_04`).
 *
 * Strictly depicts the historical 33-arch terracotta/sandstone Si-o-se-pol bridge at warm
 * sunset over Zayandeh Rud with layered parallax depth, shimmering water reflections,
 * non-blocking foreground props, and crisp platform tiles aligned 1:1 with collision hitboxes.
 */
class SiOSePolRenderer {

    private object AssetPaths {
        const val SKY = "levels/isfahan/sio_se_pol/background/sky.png"
        const val DISTANT_LANDSCAPE = "levels/isfahan/sio_se_pol/background/distant_landscape.png"
        const val BRIDGE_MAIN = "levels/isfahan/sio_se_pol/architecture/bridge_main.png"
        const val RIVER_WATER = "levels/isfahan/sio_se_pol/environment/river_water.png"
        const val WATER_REFLECTIONS = "levels/isfahan/sio_se_pol/environment/water_reflections.png"
        const val BRICK_PLATFORM = "levels/isfahan/sio_se_pol/platforms/brick_platform.png"
        const val STONE_PLATFORM = "levels/isfahan/sio_se_pol/platforms/stone_platform.png"
        const val TREES = "levels/isfahan/sio_se_pol/environment/trees.png"
        const val CYPRESS = "levels/isfahan/sio_se_pol/environment/cypress.png"
        const val LAMPS = "levels/isfahan/sio_se_pol/environment/lamps.png"
        const val ROCKS_GRASS = "levels/isfahan/sio_se_pol/environment/rocks_grass.png"
    }

    private class Assets {
        var sky: Bitmap? = null
        var distantLandscape: Bitmap? = null
        var bridgeMain: Bitmap? = null
        var riverWater: Bitmap? = null
        var waterReflections: Bitmap? = null
        var brickPlatform: Bitmap? = null
        var stonePlatform: Bitmap? = null
        var trees: Bitmap? = null
        var cypress: Bitmap? = null
        var lamps: Bitmap? = null
        var rocksGrass: Bitmap? = null
        @Volatile var loaded: Boolean = false
    }

    private val assets = Assets()
    private val loadLock = Any()

    // Reusable per-frame rendering primitives (ZERO allocations inside draw calls)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val reflectionPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val tempRect = RectF()
    private val path = Path()
    private val bridgePlacement = BridgeLandmarkPlacement()

    /**
     * Pre-allocated screen-space placement for the single continuous Si-o-se-pol landmark
     * (`ZERO` per-frame allocations inside render).
     */
    class BridgeLandmarkPlacement {
        var leftX: Float = 0f
        var topY: Float = 0f
        var rightX: Float = 0f
        var bottomY: Float = 0f
        var width: Float = 0f
        var height: Float = 0f
    }

    companion object {
        const val BRIDGE_LANDMARK_HEIGHT = 204f
        const val BRIDGE_LANDMARK_START_X = 36f
        const val BRIDGE_PARALLAX_FACTOR = 0.24f
        const val DEFAULT_BRIDGE_SOURCE_WIDTH = 2172
        const val DEFAULT_BRIDGE_SOURCE_HEIGHT = 408

        /**
         * Computes screen-space placement for the single non-tiled Si-o-se-pol architectural
         * landmark while strictly preserving its source aspect ratio (`srcWidth / srcHeight`).
         */
        fun computeBridgeLandmarkPlacement(
            srcWidth: Int,
            srcHeight: Int,
            cameraX: Float,
            worldH: Float,
            out: BridgeLandmarkPlacement = BridgeLandmarkPlacement()
        ): BridgeLandmarkPlacement {
            val safeW = if (srcWidth > 0) srcWidth else DEFAULT_BRIDGE_SOURCE_WIDTH
            val safeH = if (srcHeight > 0) srcHeight else DEFAULT_BRIDGE_SOURCE_HEIGHT
            val aspect = safeW.toFloat() / safeH.toFloat()
            val height = BRIDGE_LANDMARK_HEIGHT
            val width = height * aspect
            val horizonY = worldH * 0.56f
            val riverTopY = horizonY + 4f
            val baseY = riverTopY + 14f
            val leftX = BRIDGE_LANDMARK_START_X - cameraX * BRIDGE_PARALLAX_FACTOR

            out.leftX = leftX
            out.topY = baseY - height
            out.rightX = leftX + width
            out.bottomY = baseY
            out.width = width
            out.height = height
            return out
        }
    }

    /**
     * Decodes and caches all Si-o-se-pol textures ONCE before the render loop runs.
     * Safe to invoke multiple times; subsequent calls return immediately.
     */
    fun preload(context: Context) {
        if (assets.loaded) return
        synchronized(loadLock) {
            if (assets.loaded) return
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inScaled = false
            }
            val am = context.assets
            fun decode(path: String): Bitmap? = runCatching {
                am.open(path).use { stream -> BitmapFactory.decodeStream(stream, null, opts) }
            }.getOrNull()

            assets.sky = SharedRegionEnvironmentRenderer.obtainSharedSky(context)
            assets.distantLandscape = SharedRegionEnvironmentRenderer.obtainSharedDistantLandscape(context)
            assets.bridgeMain = decode(AssetPaths.BRIDGE_MAIN)
            assets.riverWater = decode(AssetPaths.RIVER_WATER)
            assets.waterReflections = decode(AssetPaths.WATER_REFLECTIONS)
            assets.brickPlatform = decode(AssetPaths.BRICK_PLATFORM)
            assets.stonePlatform = decode(AssetPaths.STONE_PLATFORM)
            assets.trees = decode(AssetPaths.TREES)
            assets.cypress = decode(AssetPaths.CYPRESS)
            assets.lamps = decode(AssetPaths.LAMPS)
            assets.rocksGrass = decode(AssetPaths.ROCKS_GRASS)
            assets.loaded = true
        }
    }

    fun skyColors(): Pair<Int, Int> = 0xFF42679E.toInt() to 0xFFF6A564.toInt()

    /**
     * Draws sunset sky, Zagros/garden distant silhouette, authentic Si-o-se-pol bridge,
     * animated Zayandeh Rud river, and shimmering bridge reflections in screen-scaled
     * viewport coordinates BEFORE camera translation.
     */
    fun drawParallaxBackdrop(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        skipSharedSkyAndDistant: Boolean = false
    ) {
        val horizonY = worldH * 0.56f

        // 1. Sunset Sky Bitmap (skipped when Layer A Region-Wide Shared Sky already rendered it once)
        if (!skipSharedSkyAndDistant) {
            val skyBmp = assets.sky
            if (skyBmp != null && !skyBmp.isRecycled) {
                val skyAspect = skyBmp.width.toFloat() / skyBmp.height.toFloat()
                val skyDrawH = maxOf(horizonY + 26f, viewWorldW / skyAspect)
                val skyDrawW = skyDrawH * skyAspect
                val maxPan = (skyDrawW - viewWorldW).coerceAtLeast(0f)
                val panX = -(cameraX * 0.03f).coerceIn(0f, maxPan)
                srcRect.set(0, 0, skyBmp.width, skyBmp.height)
                dstRect.set(panX, 0f, panX + maxOf(skyDrawW, viewWorldW), skyDrawH)
                bitmapPaint.alpha = 255
                canvas.drawBitmap(skyBmp, srcRect, dstRect, bitmapPaint)
            } else {
                // Headless / fallback warm sunset sun halo
                val sunX = viewWorldW * 0.24f - cameraX * 0.02f
                val sunY = horizonY - 58f
                fillPaint.color = Color.argb(65, 255, 232, 165)
                canvas.drawCircle(sunX, sunY, 64f, fillPaint)
                fillPaint.color = Color.argb(165, 255, 244, 200)
                canvas.drawCircle(sunX, sunY, 34f, fillPaint)
            }
        }

        // Subtle gliding birds in upper sky if ambient effects are enabled
        if (ambientEffectsEnabled) {
            strokePaint.color = Color.argb(135, 72, 46, 52)
            strokePaint.strokeWidth = 1.6f
            for (b in 0..3) {
                val span = viewWorldW + 180f
                val bx = ((b * 230f + worldTime * (12f + b * 2f) - cameraX * 0.06f) % span + span) % span - 90f
                val by = 62f + (b % 2) * 26f + sin((worldTime * 2.4f + b).toDouble()).toFloat() * 4f
                val wing = sin((worldTime * 6.5f + b * 1.4f).toDouble()).toFloat() * 3.2f
                canvas.drawLine(bx - 7f, by - wing, bx, by, strokePaint)
                canvas.drawLine(bx, by, bx + 7f, by - wing, strokePaint)
            }
        }

        // 2. Distant Zagros & Isfahan Riverside Foliage Silhouette (skipped when Region-Wide Distant Horizon rendered it once)
        if (!skipSharedSkyAndDistant) {
            val landscapeBmp = assets.distantLandscape
            if (landscapeBmp != null && !landscapeBmp.isRecycled) {
                val tileW = 860f
                val tileH = tileW * (landscapeBmp.height.toFloat() / landscapeBmp.width.toFloat())
                val startX = wrapOffset(-(cameraX * 0.14f), tileW) - tileW
                srcRect.set(0, 0, landscapeBmp.width, landscapeBmp.height)
                bitmapPaint.alpha = 255
                var lx = startX
                while (lx < viewWorldW + tileW) {
                    dstRect.set(lx, horizonY - tileH + 14f, lx + tileW, horizonY + 14f)
                    canvas.drawBitmap(landscapeBmp, srcRect, dstRect, bitmapPaint)
                    lx += tileW
                }
            } else {
                fillPaint.color = 0xFF8C6B78.toInt()
                var mx = wrapOffset(-(cameraX * 0.14f), 440f) - 440f
                while (mx < viewWorldW + 440f) {
                    path.reset()
                    path.moveTo(mx, horizonY + 10f)
                    path.lineTo(mx + 140f, horizonY - 82f)
                    path.lineTo(mx + 290f, horizonY - 46f)
                    path.lineTo(mx + 440f, horizonY - 96f)
                    path.lineTo(mx + 440f, horizonY + 10f)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                    mx += 440f
                }
            }
        }

        // 3. Zayandeh Rud River Surface (extends smoothly from bridge pier waterline down past bottom)
        val riverTopY = horizonY + 4f
        val riverBottomY = worldH + 40f
        val riverBmp = assets.riverWater
        if (riverBmp != null && !riverBmp.isRecycled) {
            val tileW = 860f
            val riverShift = -(cameraX * 0.26f)
            val startX = wrapOffset(riverShift, tileW) - tileW
            srcRect.set(0, 0, riverBmp.width, riverBmp.height)
            bitmapPaint.alpha = 255
            var rx = startX
            while (rx < viewWorldW + tileW) {
                dstRect.set(rx, riverTopY - 6f, rx + tileW, riverBottomY)
                canvas.drawBitmap(riverBmp, srcRect, dstRect, bitmapPaint)
                rx += tileW
            }

            // Gentle multi-band water shimmer strips over river without any bitmap allocations
            if (ambientEffectsEnabled) {
                reflectionPaint.alpha = 92
                val bandCount = 3
                val srcBandH = riverBmp.height / bandCount
                val dstTotalH = riverBottomY - riverTopY
                val dstBandH = dstTotalH / bandCount
                for (band in 0 until bandCount) {
                    val rippleDx = sin((worldTime * (1.35f + band * 0.25f) + band * 1.9f).toDouble()).toFloat() * (6f + band * 2.5f)
                    srcRect.set(0, band * srcBandH, riverBmp.width, (band + 1) * srcBandH)
                    var bx = startX + rippleDx
                    while (bx < viewWorldW + tileW) {
                        val top = riverTopY + band * dstBandH
                        dstRect.set(bx, top, bx + tileW, top + dstBandH)
                        canvas.drawBitmap(riverBmp, srcRect, dstRect, reflectionPaint)
                        bx += tileW
                    }
                }
            }
        } else {
            fillPaint.color = 0xFF1F93B0.toInt()
            canvas.drawRect(0f, riverTopY, viewWorldW, riverBottomY, fillPaint)
        }

        // 4. Single continuous Si-o-se-pol Landmark Placement (0.24x parallax, strict aspect ratio)
        val bridgeBmp = assets.bridgeMain
        val placement = computeBridgeLandmarkPlacement(
            srcWidth = if (bridgeBmp != null && !bridgeBmp.isRecycled) bridgeBmp.width else DEFAULT_BRIDGE_SOURCE_WIDTH,
            srcHeight = if (bridgeBmp != null && !bridgeBmp.isRecycled) bridgeBmp.height else DEFAULT_BRIDGE_SOURCE_HEIGHT,
            cameraX = cameraX,
            worldH = worldH,
            out = bridgePlacement
        )

        // Bridge Reflection on Zayandeh Rud aligned 1:1 beneath the single bridge landmark
        val reflBmp = assets.waterReflections
        if (reflBmp != null && !reflBmp.isRecycled &&
            placement.rightX >= -30f && placement.leftX <= viewWorldW + 30f
        ) {
            val reflH = 88f
            val strips = if (ambientEffectsEnabled) 4 else 1
            val srcStep = reflBmp.height / strips
            val dstStep = reflH / strips
            reflectionPaint.alpha = 175
            for (s in 0 until strips) {
                val waveX = if (ambientEffectsEnabled) {
                    sin((worldTime * 1.9f + s * 1.3f).toDouble()).toFloat() * (3.5f + s * 1.6f)
                } else 0f
                srcRect.set(0, s * srcStep, reflBmp.width, (s + 1) * srcStep)
                val ry = placement.bottomY - 6f + s * dstStep
                dstRect.set(placement.leftX + waveX, ry, placement.rightX + waveX, ry + dstStep)
                canvas.drawBitmap(reflBmp, srcRect, dstRect, reflectionPaint)
            }
        }

        // 5. Authentic Si-o-se-pol Bridge rendered ONCE as a continuous architectural landmark
        drawSiOSePolBridgeLandmark(canvas, bridgeBmp, placement, viewWorldW)

        // Soft warm atmospheric haze band along distant waterline for clear foreground/background separation
        fillPaint.color = Color.argb(30, 255, 224, 178)
        canvas.drawRect(0f, riverTopY + 56f, viewWorldW, riverBottomY, fillPaint)
    }

    private fun drawSiOSePolBridgeLandmark(
        canvas: Canvas,
        bridgeBmp: Bitmap?,
        placement: BridgeLandmarkPlacement,
        viewWorldW: Float
    ) {
        if (placement.rightX < -16f || placement.leftX > viewWorldW + 16f) return
        if (bridgeBmp != null && !bridgeBmp.isRecycled) {
            srcRect.set(0, 0, bridgeBmp.width, bridgeBmp.height)
            dstRect.set(placement.leftX, placement.topY, placement.rightX, placement.bottomY)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(bridgeBmp, srcRect, dstRect, bitmapPaint)
        } else {
            drawFallbackSiOSePolBridge(canvas, placement.leftX, placement.rightX, placement.bottomY, placement.height)
        }
    }

    /**
     * Draws world-space Zayandeh Rud foreground river edge (in the pit basins between riverbank piers)
     * and non-blocking decorative props (plane tree, cypress, wrought-iron lamps, shoreline rocks)
     * BEFORE platforms, player, traps, and collectibles so interactive gameplay elements stay front-and-center.
     */
    fun drawWorldEnvironmentBehindPlatforms(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean
    ) {
        // Subtle foreground Zayandeh Rud river basin across the lower chasm (y = 654..790)
        val riverSurfaceY = 654f
        fillPaint.color = Color.argb(148, 22, 134, 168)
        canvas.drawRect(cameraX - 60f, riverSurfaceY, cameraX + viewWorldW + 60f, 790f, fillPaint)

        // Bright water surface crest & animated ripples in the chasm
        strokePaint.color = Color.argb(150, 174, 240, 255)
        strokePaint.strokeWidth = 2.4f
        canvas.drawLine(cameraX - 60f, riverSurfaceY, cameraX + viewWorldW + 60f, riverSurfaceY, strokePaint)
        if (ambientEffectsEnabled) {
            strokePaint.color = Color.argb(115, 255, 232, 168)
            strokePaint.strokeWidth = 2f
            for (i in 0..8) {
                val rx = 180f + i * 240f + sin((worldTime * 1.8f + i).toDouble()).toFloat() * 14f
                if (rx + 70f >= cameraX - 40f && rx <= cameraX + viewWorldW + 40f) {
                    val ry = riverSurfaceY + 14f + (i % 3) * 16f
                    canvas.drawLine(rx, ry, rx + 52f, ry, strokePaint)
                }
            }
        }

        // Safe, non-blocking foreground props placed strictly on flat riverbank surfaces away from hitboxes:
        // p1 (x=0..310, y=630, spawn at 50)
        drawProp(canvas, assets.trees, x = -22f, bottomY = 635f, width = 148f, height = 157f, minVisX = cameraX - 180f, maxVisX = cameraX + viewWorldW + 180f)
        drawProp(canvas, assets.rocksGrass, x = 132f, bottomY = 634f, width = 88f, height = 40f, minVisX = cameraX - 120f, maxVisX = cameraX + viewWorldW + 120f)
        drawLampProp(canvas, x = 248f, bottomY = 632f, width = 44f, height = 120f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = cameraX - 100f, maxVisX = cameraX + viewWorldW + 100f)

        // p3 (x=630..970, y=620, cp1 at 675, t_inv1 at 655..770 y=500, t_fake at 885..933)
        drawProp(canvas, assets.rocksGrass, x = 716f, bottomY = 624f, width = 84f, height = 38f, minVisX = cameraX - 120f, maxVisX = cameraX + viewWorldW + 120f)
        drawLampProp(canvas, x = 796f, bottomY = 622f, width = 40f, height = 108f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = cameraX - 100f, maxVisX = cameraX + viewWorldW + 100f)

        // p7_end (x=1885..2220, y=240, exit at 2110..2158)
        drawProp(canvas, assets.cypress, x = 1906f, bottomY = 243f, width = 42f, height = 150f, minVisX = cameraX - 120f, maxVisX = cameraX + viewWorldW + 120f)
        drawProp(canvas, assets.rocksGrass, x = 1954f, bottomY = 243f, width = 84f, height = 38f, minVisX = cameraX - 120f, maxVisX = cameraX + viewWorldW + 120f)
        drawLampProp(canvas, x = 2024f, bottomY = 242f, width = 42f, height = 114f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = cameraX - 100f, maxVisX = cameraX + viewWorldW + 100f)
    }

    /**
     * Renders every platform in `isfahan_04` flush to its exact physics hitbox `(p.x, p.y, p.width, p.height)`.
     */
    fun drawPlatform(canvas: Canvas, p: PlatformRuntime) {
        when (p.style) {
            PlatformStyle.ELEVATOR_STONE -> {
                // Draw elevator guide rail between endpoints first
                if (p.def.moveDx != 0f || p.def.moveDy != 0f) {
                    val startCx = p.def.x + p.width * 0.5f
                    val startCy = p.def.y + p.height * 0.5f
                    val endCx = startCx + p.def.moveDx
                    val endCy = startCy + p.def.moveDy
                    strokePaint.color = Color.argb(125, 36, 48, 58)
                    strokePaint.strokeWidth = 6f
                    canvas.drawLine(startCx, startCy, endCx, endCy, strokePaint)
                    strokePaint.color = Color.argb(170, 72, 202, 228)
                    strokePaint.strokeWidth = 2.2f
                    canvas.drawLine(startCx, startCy, endCx, endCy, strokePaint)
                }
                drawSandstoneBlock(canvas, p.x, p.y, p.width, p.height, isElevator = true)
            }

            PlatformStyle.BRIDGE_WOOD -> {
                // Bridge span deck (`p2`) — sandstone deck with low bridge end-posts
                drawSandstoneBlock(canvas, p.x, p.y, p.width, p.height, isElevator = false)
                fillPaint.color = 0xFF7D492D.toInt()
                canvas.drawRect(p.x + 5f, p.y - 10f, p.x + 12f, p.y + 1f, fillPaint)
                canvas.drawRect(p.x + p.width - 12f, p.y - 10f, p.x + p.width - 5f, p.y + 1f, fillPaint)
                strokePaint.color = 0xFFE6A56B.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(p.x + 8.5f, p.y - 8f, p.x + p.width - 8.5f, p.y - 8f, strokePaint)
            }

            else -> {
                drawBrickAndTilePlatform(canvas, p)
            }
        }
    }

    private fun drawBrickAndTilePlatform(canvas: Canvas, p: PlatformRuntime) {
        val brickBmp = assets.brickPlatform
        val isDeepPier = p.height > 44f

        if (isDeepPier) {
            // 1. Deep terracotta brick pier masonry body aligned exactly to collision rect
            tempRect.set(p.x, p.y + 6f, p.x + p.width, p.y + p.height)
            fillPaint.color = 0xFF9C5B38.toInt()
            canvas.drawRoundRect(tempRect, 6f, 6f, fillPaint)

            // Horizontal mortar courses & alternating vertical brick joints
            strokePaint.color = Color.argb(95, 52, 26, 16)
            strokePaint.strokeWidth = 1.6f
            val rowH = 24f
            var rowIdx = 0
            var ry = p.y + 42f
            while (ry < p.y + p.height - 6f) {
                canvas.drawLine(p.x + 2f, ry, p.x + p.width - 2f, ry, strokePaint)
                val offset = if (rowIdx % 2 == 0) 24f else 48f
                var jx = p.x + offset
                val nextY = minOf(ry + rowH, p.y + p.height - 2f)
                while (jx < p.x + p.width - 12f) {
                    canvas.drawLine(jx, ry, jx, nextY, strokePaint)
                    jx += 48f
                }
                ry += rowH
                rowIdx++
            }

            // Subtle recessed Safavid pointed arch niche on tall pier faces (e.g. p7_end)
            if (p.height >= 160f && p.width >= 180f) {
                val archCx = p.x + p.width * 0.5f
                val archTop = p.y + 110f
                val archBot = minOf(p.y + p.height - 24f, p.y + 300f)
                fillPaint.color = Color.argb(85, 58, 28, 18)
                path.reset()
                path.moveTo(archCx - 54f, archBot)
                path.lineTo(archCx - 54f, archTop + 48f)
                path.quadTo(archCx - 50f, archTop, archCx, archTop - 10f)
                path.quadTo(archCx + 50f, archTop, archCx + 54f, archTop + 48f)
                path.lineTo(archCx + 54f, archBot)
                path.close()
                canvas.drawPath(path, fillPaint)
            }

            // Crisp dark border around pier base
            tempRect.set(p.x, p.y + 4f, p.x + p.width, p.y + p.height)
            strokePaint.color = 0xFF281912.toInt()
            strokePaint.strokeWidth = 2.2f
            canvas.drawRoundRect(tempRect, 6f, 6f, strokePaint)

            // 2. Top grassy + turquoise Safavid tile cap using preloaded brick_platform.png
            if (brickBmp != null && !brickBmp.isRecycled) {
                val capH = 48f
                val sliceW = 160f
                val tileSrcH = (brickBmp.height * 0.92f).toInt().coerceIn(1, brickBmp.height)
                var dx = p.x
                bitmapPaint.alpha = 255
                while (dx < p.x + p.width - 0.5f) {
                    val segW = minOf(sliceW, p.x + p.width - dx)
                    val srcW = ((segW / sliceW) * brickBmp.width).toInt().coerceIn(1, brickBmp.width)
                    srcRect.set(0, 0, srcW, tileSrcH)
                    // Offset -3f so the 3px grass tuft blades sit gently above the solid tile lip at p.y
                    dstRect.set(dx, p.y - 3f, dx + segW, p.y + capH)
                    canvas.drawBitmap(brickBmp, srcRect, dstRect, bitmapPaint)
                    dx += segW
                }
            } else {
                drawFallbackPlatformTop(canvas, p.x, p.y, p.width, 20f)
            }
        } else {
            // Thin suspended brick & turquoise-tile platform (`p4_high`, `p6_upper`)
            if (brickBmp != null && !brickBmp.isRecycled) {
                // Crop upper 72% (grass + turquoise Safavid tile frieze + top brick course) so proportions stay sharp
                val srcH = (brickBmp.height * 0.72f).toInt().coerceIn(1, brickBmp.height)
                val sliceW = 175f
                var dx = p.x
                bitmapPaint.alpha = 255
                while (dx < p.x + p.width - 0.5f) {
                    val segW = minOf(sliceW, p.x + p.width - dx)
                    val srcW = ((segW / sliceW) * brickBmp.width).toInt().coerceIn(1, brickBmp.width)
                    srcRect.set(0, 0, srcW, srcH)
                    dstRect.set(dx, p.y - 3f, dx + segW, p.y + p.height)
                    canvas.drawBitmap(brickBmp, srcRect, dstRect, bitmapPaint)
                    dx += segW
                }
            } else {
                tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFFB86B3E.toInt()
                canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
                drawFallbackPlatformTop(canvas, p.x, p.y, p.width, minOf(12f, p.height))
            }
        }
    }

    private fun drawSandstoneBlock(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        isElevator: Boolean
    ) {
        val stoneBmp = assets.stonePlatform
        if (stoneBmp != null && !stoneBmp.isRecycled) {
            val srcH = (stoneBmp.height * 0.72f).toInt().coerceIn(1, stoneBmp.height)
            srcRect.set(0, 0, stoneBmp.width, srcH)
            dstRect.set(x, y, x + width, y + height)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(stoneBmp, srcRect, dstRect, bitmapPaint)
            if (isElevator) {
                fillPaint.color = 0xFF00D4E8.toInt()
                canvas.drawRect(x + 10f, y + height - 6f, x + width - 10f, y + height - 2.5f, fillPaint)
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(x + 8f, y + height * 0.5f, 3f, fillPaint)
                canvas.drawCircle(x + width - 8f, y + height * 0.5f, 3f, fillPaint)
            }
        } else {
            tempRect.set(x, y, x + width, y + height)
            fillPaint.color = if (isElevator) 0xFF8C7056.toInt() else 0xFFC78F52.toInt()
            canvas.drawRoundRect(tempRect, 6f, 6f, fillPaint)
            strokePaint.color = 0xFF281912.toInt()
            strokePaint.strokeWidth = 2f
            canvas.drawRoundRect(tempRect, 6f, 6f, strokePaint)
        }
    }

    private fun drawFallbackPlatformTop(canvas: Canvas, x: Float, y: Float, width: Float, h: Float) {
        tempRect.set(x, y, x + width, y + h)
        fillPaint.color = 0xFF1F9E9C.toInt()
        canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
        fillPaint.color = 0xFF6AA84F.toInt()
        canvas.drawRect(x + 2f, y, x + width - 2f, y + 4f, fillPaint)
    }

    private fun drawFallbackSiOSePolBridge(
        canvas: Canvas,
        startX: Float,
        endX: Float,
        baseY: Float,
        bridgeH: Float
    ) {
        val totalW = (endX - startX).coerceAtLeast(1f)
        fillPaint.color = 0xFFD98E55.toInt()
        canvas.drawRect(startX, baseY - bridgeH, endX, baseY, fillPaint)
        fillPaint.color = 0xFFE9AF76.toInt()
        canvas.drawRect(startX, baseY - bridgeH, endX, baseY - bridgeH + 14f, fillPaint)
        fillPaint.color = 0xFF3E2924.toInt()
        val archCount = 14
        val step = totalW / archCount
        for (a in 0 until archCount) {
            val ax = startX + a * step + step * 0.16f
            val aw = step * 0.68f
            tempRect.set(ax, baseY - bridgeH * 0.42f, ax + aw, baseY)
            canvas.drawRoundRect(tempRect, aw * 0.5f, aw * 0.5f, fillPaint)
            tempRect.set(ax + aw * 0.16f, baseY - bridgeH * 0.78f, ax + aw * 0.84f, baseY - bridgeH * 0.52f)
            canvas.drawRoundRect(tempRect, aw * 0.28f, aw * 0.28f, fillPaint)
        }
    }

    private fun drawProp(
        canvas: Canvas,
        bmp: Bitmap?,
        x: Float,
        bottomY: Float,
        width: Float,
        height: Float,
        minVisX: Float,
        maxVisX: Float
    ) {
        if (bmp == null || bmp.isRecycled) return
        if (x + width < minVisX || x > maxVisX) return
        srcRect.set(0, 0, bmp.width, bmp.height)
        dstRect.set(x, bottomY - height, x + width, bottomY)
        bitmapPaint.alpha = 255
        canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
    }

    private fun drawLampProp(
        canvas: Canvas,
        x: Float,
        bottomY: Float,
        width: Float,
        height: Float,
        worldTime: Float,
        ambient: Boolean,
        minVisX: Float,
        maxVisX: Float
    ) {
        if (x + width < minVisX || x > maxVisX) return
        if (ambient) {
            val pulse = 1f + sin((worldTime * 3.1f + x * 0.02f).toDouble()).toFloat() * 0.08f
            val lanternCx = x + width * 0.5f
            val lanternCy = bottomY - height * 0.80f
            fillPaint.color = Color.argb(46, 255, 210, 102)
            canvas.drawCircle(lanternCx, lanternCy, 26f * pulse, fillPaint)
        }
        drawProp(canvas, assets.lamps, x, bottomY, width, height, minVisX, maxVisX)
    }

    private fun wrapOffset(offset: Float, period: Float): Float {
        if (period <= 0f) return 0f
        val m = offset % period
        return if (m < 0f) m + period else m
    }
}
