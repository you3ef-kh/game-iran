package com.example.core.rendering

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapType
import com.example.features.levels.UrbanPropKind
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.UrbanPropRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.sin

/**
 * Dedicated preloaded-bitmap & zero-allocation Canvas renderer for the Isfahan province stages:
 * - `ISFAHAN_NAQSH_E_JAHAN`: `isfahan_01` (میدان نقش جهان)
 * - `ISFAHAN_BRIDGE_RIVER`: `isfahan_02` (پل خواجو), `isfahan_06` (موج زاینده‌رود)
 * - `ISFAHAN_BAZAAR_ARCHES`: `isfahan_05` (زیرگذر صفوی)
 * - `ISFAHAN_EASTERN_CORRIDOR`: `isfahan_seg_2` (گذرگاه تاریخی شرقی — Region Session Segment 2)
 *
 * `ISFAHAN_SIO_SE_POL` (`isfahan_04`) remains exclusively handled by [SiOSePolRenderer].
 */
class IsfahanHeritageRenderer {

    private object AssetPaths {
        // Naqsh-e Jahan Square & Monuments
        const val BACKDROP_SQUARE = "levels/isfahan/naqsh_e_jahan/backdrop_square.png"
        const val SHAH_MOSQUE_PORTAL = "levels/isfahan/naqsh_e_jahan/shah_mosque_portal.png"
        const val LOTFOLLAH_DOME = "levels/isfahan/naqsh_e_jahan/lotfollah_dome.png"
        const val MOSQUE_DOME_MINARETS = "levels/isfahan/naqsh_e_jahan/mosque_dome_minarets.png"
        const val MARKET_STALL = "levels/isfahan/naqsh_e_jahan/market_stall.png"
        const val TILE_PANEL_SQUARE = "levels/isfahan/naqsh_e_jahan/tile_panel_square.png"
        const val PLATFORM_TILE_STRIP = "levels/isfahan/naqsh_e_jahan/platform_tile_strip.png"
        const val PLATFORM_TILE_BLOCK = "levels/isfahan/naqsh_e_jahan/platform_tile_block.png"

        // Khaju Bridge & Zayandeh Rud River
        const val BACKDROP_KHAJU = "levels/isfahan/khaju_bridge/backdrop_khaju.png"
        const val BACKDROP_RIVERSIDE = "levels/isfahan/khaju_bridge/backdrop_riverside.png"
        const val BRIDGE_ARCH_WIDE = "levels/isfahan/khaju_bridge/bridge_arch_wide.png"
        const val BRIDGE_ARCH_DOUBLE = "levels/isfahan/khaju_bridge/bridge_arch_double.png"
        const val BRIDGE_ARCH_NARROW = "levels/isfahan/khaju_bridge/bridge_arch_narrow.png"
        const val BRIDGE_PIER = "levels/isfahan/khaju_bridge/bridge_pier.png"
        const val BRIDGE_PIER_STEPPED = "levels/isfahan/khaju_bridge/bridge_pier_stepped.png"
        const val RIVER_WATER_STRIP = "levels/isfahan/khaju_bridge/river_water_strip.png"
        const val GRASS_STONE_PLATFORM = "levels/isfahan/khaju_bridge/grass_stone_platform.png"
        const val GRASS_STONE_SMALL = "levels/isfahan/khaju_bridge/grass_stone_small.png"
        const val STONE_BLOCK = "levels/isfahan/khaju_bridge/stone_block.png"
        const val RIVER_WAVE_1 = "levels/isfahan/khaju_bridge/river_wave_1.png"
        const val RIVER_WAVE_2 = "levels/isfahan/khaju_bridge/river_wave_2.png"
        const val RIVER_WAVE_3 = "levels/isfahan/khaju_bridge/river_wave_3.png"
        const val WOODEN_RAFT = "levels/isfahan/khaju_bridge/wooden_raft.png"
        const val RIVER_BOAT = "levels/isfahan/khaju_bridge/river_boat.png"

        // Safavid Grand Bazaar
        const val BACKDROP_BAZAAR = "levels/isfahan/bazaar_arches/backdrop_bazaar.png"
        const val BAZAAR_ARCH_1 = "levels/isfahan/bazaar_arches/bazaar_arch_1.png"
        const val BAZAAR_ARCH_2 = "levels/isfahan/bazaar_arches/bazaar_arch_2.png"
        const val BAZAAR_DOOR_1 = "levels/isfahan/bazaar_arches/bazaar_door_1.png"
        const val BAZAAR_DOOR_2 = "levels/isfahan/bazaar_arches/bazaar_door_2.png"
        const val BAZAAR_PORTAL_EXIT = "levels/isfahan/bazaar_arches/bazaar_portal_exit.png"
        const val BAZAAR_DOOR_BLUE = "levels/isfahan/bazaar_arches/bazaar_door_blue.png"
        const val BAZAAR_TILE_PANEL = "levels/isfahan/bazaar_arches/bazaar_tile_panel.png"
        const val LANTERN_HANGING = "levels/isfahan/bazaar_arches/lantern_hanging.png"
        const val BAZAAR_PLATFORM_LEDGE = "levels/isfahan/bazaar_arches/bazaar_platform_ledge.png"
        const val BAZAAR_STEPS = "levels/isfahan/bazaar_arches/bazaar_steps.png"
        const val BAZAAR_STONE_BLOCK = "levels/isfahan/bazaar_arches/bazaar_stone_block.png"

        // Shared Isfahan Dressing & Urban Props
        const val TREE_PLANE = "levels/isfahan/shared/tree_plane.png"
        const val CYPRESS_TALL = "levels/isfahan/shared/cypress_tall.png"
        const val STREET_LAMP = "levels/isfahan/shared/street_lamp.png"
        const val PARK_BENCH = "levels/isfahan/shared/park_bench.png"
        const val ROCKS_GRASS = "levels/isfahan/shared/rocks_grass.png"
        const val REEDS_TUFT = "levels/isfahan/shared/reeds_tuft.png"
    }

    private class Assets {
        var backdropSquare: Bitmap? = null
        var shahMosquePortal: Bitmap? = null
        var lotfollahDome: Bitmap? = null
        var mosqueDomeMinarets: Bitmap? = null
        var marketStall: Bitmap? = null
        var tilePanelSquare: Bitmap? = null
        var platformTileStrip: Bitmap? = null
        var platformTileBlock: Bitmap? = null

        var backdropKhaju: Bitmap? = null
        var backdropRiverside: Bitmap? = null
        var bridgeArchWide: Bitmap? = null
        var bridgeArchDouble: Bitmap? = null
        var bridgeArchNarrow: Bitmap? = null
        var bridgePier: Bitmap? = null
        var bridgePierStepped: Bitmap? = null
        var riverWaterStrip: Bitmap? = null
        var grassStonePlatform: Bitmap? = null
        var grassStoneSmall: Bitmap? = null
        var stoneBlock: Bitmap? = null
        var riverWave1: Bitmap? = null
        var riverWave2: Bitmap? = null
        var riverWave3: Bitmap? = null
        var woodenRaft: Bitmap? = null
        var riverBoat: Bitmap? = null

        var backdropBazaar: Bitmap? = null
        var bazaarArch1: Bitmap? = null
        var bazaarArch2: Bitmap? = null
        var bazaarDoor1: Bitmap? = null
        var bazaarDoor2: Bitmap? = null
        var bazaarPortalExit: Bitmap? = null
        var bazaarDoorBlue: Bitmap? = null
        var bazaarTilePanel: Bitmap? = null
        var lanternHanging: Bitmap? = null
        var bazaarPlatformLedge: Bitmap? = null
        var bazaarSteps: Bitmap? = null
        var bazaarStoneBlock: Bitmap? = null

        var treePlane: Bitmap? = null
        var cypressTall: Bitmap? = null
        var streetLamp: Bitmap? = null
        var parkBench: Bitmap? = null
        var rocksGrass: Bitmap? = null
        var reedsTuft: Bitmap? = null

        @Volatile var loaded: Boolean = false
    }

    private val assets = Assets()
    private val loadLock = Any()

    // Pre-allocated rendering primitives (ZERO allocations during draw calls)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val backdropPropPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        val cm = ColorMatrix(
            floatArrayOf(
                0.92f, 0f, 0f, 0f, 8f,
                0f, 0.92f, 0f, 0f, 10f,
                0f, 0f, 0.96f, 0f, 12f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        colorFilter = ColorMatrixColorFilter(cm)
        alpha = 235
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val tempRect = RectF()
    private val path = Path()
    private val roofOcclusionMetrics = EnvironmentTransitionController.RoofOcclusionMetrics()
    private val shaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val shaderMatrix = Matrix()
    private val approachDuskShader = LinearGradient(
        0f, 0f, 1f, 0f,
        intArrayOf(
            Color.argb(0, 62, 38, 28),
            Color.argb(92, 128, 66, 38),
            Color.argb(176, 62, 38, 28)
        ),
        floatArrayOf(0f, 0.56f, 1f),
        Shader.TileMode.CLAMP
    )
    private val seamFeatherLeftShader = LinearGradient(
        0f, 0f, 1f, 0f,
        intArrayOf(
            Color.argb(0, 62, 38, 28),
            Color.argb(145, 74, 46, 32),
            Color.argb(242, 62, 38, 28)
        ),
        floatArrayOf(0f, 0.52f, 1f),
        Shader.TileMode.CLAMP
    )
    private val seamFeatherRightShader = LinearGradient(
        0f, 0f, 1f, 0f,
        intArrayOf(
            Color.argb(242, 62, 38, 28),
            Color.argb(128, 74, 46, 32),
            Color.argb(0, 74, 46, 32)
        ),
        floatArrayOf(0f, 0.48f, 1f),
        Shader.TileMode.CLAMP
    )
    private val sunbeamEntranceShader = LinearGradient(
        0f, 0f, 1f, 0f,
        intArrayOf(
            Color.argb(88, 255, 214, 138),
            Color.argb(46, 255, 198, 118),
            Color.argb(0, 255, 198, 118)
        ),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP
    )

    fun supportsTheme(theme: StageVisualTheme): Boolean =
        theme == StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN ||
            theme == StageVisualTheme.ISFAHAN_BRIDGE_RIVER ||
            theme == StageVisualTheme.ISFAHAN_BAZAAR_ARCHES ||
            theme == StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR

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

            assets.backdropSquare = decode(AssetPaths.BACKDROP_SQUARE)
            assets.shahMosquePortal = decode(AssetPaths.SHAH_MOSQUE_PORTAL)
            assets.lotfollahDome = decode(AssetPaths.LOTFOLLAH_DOME)
            assets.mosqueDomeMinarets = decode(AssetPaths.MOSQUE_DOME_MINARETS)
            assets.marketStall = decode(AssetPaths.MARKET_STALL)
            assets.tilePanelSquare = decode(AssetPaths.TILE_PANEL_SQUARE)
            assets.platformTileStrip = decode(AssetPaths.PLATFORM_TILE_STRIP)
            assets.platformTileBlock = decode(AssetPaths.PLATFORM_TILE_BLOCK)

            assets.backdropKhaju = decode(AssetPaths.BACKDROP_KHAJU)
            assets.backdropRiverside = decode(AssetPaths.BACKDROP_RIVERSIDE)
            assets.bridgeArchWide = decode(AssetPaths.BRIDGE_ARCH_WIDE)
            assets.bridgeArchDouble = decode(AssetPaths.BRIDGE_ARCH_DOUBLE)
            assets.bridgeArchNarrow = decode(AssetPaths.BRIDGE_ARCH_NARROW)
            assets.bridgePier = decode(AssetPaths.BRIDGE_PIER)
            assets.bridgePierStepped = decode(AssetPaths.BRIDGE_PIER_STEPPED)
            assets.riverWaterStrip = decode(AssetPaths.RIVER_WATER_STRIP)
            assets.grassStonePlatform = decode(AssetPaths.GRASS_STONE_PLATFORM)
            assets.grassStoneSmall = decode(AssetPaths.GRASS_STONE_SMALL)
            assets.stoneBlock = decode(AssetPaths.STONE_BLOCK)
            assets.riverWave1 = decode(AssetPaths.RIVER_WAVE_1)
            assets.riverWave2 = decode(AssetPaths.RIVER_WAVE_2)
            assets.riverWave3 = decode(AssetPaths.RIVER_WAVE_3)
            assets.woodenRaft = decode(AssetPaths.WOODEN_RAFT)
            assets.riverBoat = decode(AssetPaths.RIVER_BOAT)

            assets.backdropBazaar = decode(AssetPaths.BACKDROP_BAZAAR)
            assets.bazaarArch1 = decode(AssetPaths.BAZAAR_ARCH_1)
            assets.bazaarArch2 = decode(AssetPaths.BAZAAR_ARCH_2)
            assets.bazaarDoor1 = decode(AssetPaths.BAZAAR_DOOR_1)
            assets.bazaarDoor2 = decode(AssetPaths.BAZAAR_DOOR_2)
            assets.bazaarPortalExit = decode(AssetPaths.BAZAAR_PORTAL_EXIT)
            assets.bazaarDoorBlue = decode(AssetPaths.BAZAAR_DOOR_BLUE)
            assets.bazaarTilePanel = decode(AssetPaths.BAZAAR_TILE_PANEL)
            assets.lanternHanging = decode(AssetPaths.LANTERN_HANGING)
            assets.bazaarPlatformLedge = decode(AssetPaths.BAZAAR_PLATFORM_LEDGE)
            assets.bazaarSteps = decode(AssetPaths.BAZAAR_STEPS)
            assets.bazaarStoneBlock = decode(AssetPaths.BAZAAR_STONE_BLOCK)

            assets.treePlane = decode(AssetPaths.TREE_PLANE)
            assets.cypressTall = decode(AssetPaths.CYPRESS_TALL)
            assets.streetLamp = decode(AssetPaths.STREET_LAMP)
            assets.parkBench = decode(AssetPaths.PARK_BENCH)
            assets.rocksGrass = decode(AssetPaths.ROCKS_GRASS)
            assets.reedsTuft = decode(AssetPaths.REEDS_TUFT)
            assets.loaded = true
        }
    }

    fun skyColors(theme: StageVisualTheme, levelId: String): Pair<Int, Int>? = when (theme) {
        StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> 0xFF2B7BB2.toInt() to 0xFFC8E9FA.toInt()
        StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> {
            if (levelId == "isfahan_06") {
                0xFF1A6D92.toInt() to 0xFF9BE0EE.toInt()
            } else {
                0xFF1F5D82.toInt() to 0xFFEBAE74.toInt()
            }
        }
        StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> 0xFF251B28.toInt() to 0xFF7D4B34.toInt()
        StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> 0xFF2E3A5E.toInt() to 0xFFD99559.toInt()
        else -> null
    }

    fun drawParallaxBackdrop(
        canvas: Canvas,
        theme: StageVisualTheme,
        levelId: String,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        useSharedBackdrop: Boolean = false
    ): Boolean {
        if (!supportsTheme(theme)) return false

        when (theme) {
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> {
                drawNaqshEJahanBackdrop(
                    canvas, cameraX, viewWorldW, worldH, worldTime, ambientEffectsEnabled, useSharedBackdrop
                )
            }
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> {
                drawBridgeRiverBackdrop(
                    canvas, levelId, cameraX, viewWorldW, worldH, worldTime, ambientEffectsEnabled, useSharedBackdrop
                )
            }
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> {
                drawBazaarBackdrop(canvas, cameraX, viewWorldW, worldH, worldTime, ambientEffectsEnabled)
            }
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> {
                drawEasternCorridorBackdrop(
                    canvas, cameraX, viewWorldW, worldH, worldTime, ambientEffectsEnabled, useSharedBackdrop
                )
            }
            else -> return false
        }
        return true
    }

    private fun drawNaqshEJahanBackdrop(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        useSharedBackdrop: Boolean
    ) {
        val horizonY = worldH * 0.68f

        if (!useSharedBackdrop) {
            // Warm sun halo
            val sunX = viewWorldW * 0.78f - cameraX * 0.03f
            val sunY = 92f
            fillPaint.color = Color.argb(48, 255, 232, 168)
            canvas.drawCircle(sunX, sunY, 64f, fillPaint)
            fillPaint.color = Color.argb(135, 255, 245, 204)
            canvas.drawCircle(sunX, sunY, 34f, fillPaint)
        }

        // Drifting clouds & distant birds
        if (ambientEffectsEnabled) {
            drawSoftClouds(canvas, cameraX, viewWorldW, worldTime, alpha = 65)
            drawSkyBirds(canvas, cameraX, viewWorldW, worldTime, darkInk = true)
        }

        if (!useSharedBackdrop) {
            // Far Zagros mountain ridge (0.12x parallax)
            fillPaint.color = 0xFF7CA7C9.toInt()
            var mx = wrapOffset(-(cameraX * 0.12f), 460f) - 460f
            while (mx < viewWorldW + 460f) {
                path.reset()
                path.moveTo(mx, horizonY + 12f)
                path.lineTo(mx + 130f, horizonY - 115f)
                path.lineTo(mx + 275f, horizonY - 68f)
                path.lineTo(mx + 460f, horizonY - 128f)
                path.lineTo(mx + 460f, horizonY + 12f)
                path.close()
                canvas.drawPath(path, fillPaint)
                mx += 460f
            }
        }

        // Full panoramic Naqsh-e Jahan Square (`backdrop_square.png`):
        // Tile ONLY the neutral two-story arcade wing horizontally so the horizon never ends abruptly,
        // and render the iconic central Imam Mosque & corner cypress vista STRICTLY ONCE.
        val squareBmp = assets.backdropSquare
        val plazaBaseY = horizonY + 18f
        if (squareBmp != null && !squareBmp.isRecycled) {
            val aspectRatio = squareBmp.height.toFloat() / squareBmp.width.toFloat()
            val fullW = 940f
            val fullH = fullW * aspectRatio

            // 1. Seamless Safavid two-story arcade wing slice (19%..35% of backdrop_square.png)
            val wingSrcLeft = (squareBmp.width * 0.19f).toInt().coerceIn(0, squareBmp.width - 2)
            val wingSrcRight = (squareBmp.width * 0.35f).toInt().coerceIn(wingSrcLeft + 1, squareBmp.width)
            val wingTileW = 190f
            val wingTileH = fullH * 0.56f
            val wingStartX = wrapOffset(-(cameraX * 0.20f), wingTileW) - wingTileW
            srcRect.set(wingSrcLeft, (squareBmp.height * 0.44f).toInt(), wingSrcRight, squareBmp.height)
            bitmapPaint.alpha = 232
            var wx = wingStartX
            while (wx < viewWorldW + wingTileW) {
                dstRect.set(wx, plazaBaseY - wingTileH, wx + wingTileW + 1.5f, plazaBaseY)
                canvas.drawBitmap(squareBmp, srcRect, dstRect, bitmapPaint)
                wx += wingTileW
            }

            // 2. Single non-repeating central Naqsh-e Jahan Mosque & Plaza vista
            val vistaLeft = 80f - cameraX * 0.18f
            val vistaRight = vistaLeft + fullW
            if (vistaRight >= -40f && vistaLeft <= viewWorldW + 40f) {
                srcRect.set(0, 0, squareBmp.width, squareBmp.height)
                dstRect.set(vistaLeft, plazaBaseY - fullH, vistaRight, plazaBaseY)
                bitmapPaint.alpha = 248
                canvas.drawBitmap(squareBmp, srcRect, dstRect, bitmapPaint)
            }
            bitmapPaint.alpha = 255
        } else {
            fillPaint.color = 0xFFD9AE7E.toInt()
            canvas.drawRect(0f, plazaBaseY - 120f, viewWorldW, plazaBaseY, fillPaint)
        }

        // Paved sandstone square terrace & turquoise courtyard reflecting channel below horizon
        fillPaint.color = 0xFFD2B48C.toInt()
        canvas.drawRect(0f, plazaBaseY - 2f, viewWorldW, plazaBaseY + 34f, fillPaint)
        fillPaint.color = 0xFF2395B0.toInt()
        canvas.drawRect(0f, plazaBaseY + 32f, viewWorldW, worldH + 40f, fillPaint)

        // Soft atmospheric veil to keep foreground platforms distinct
        fillPaint.color = Color.argb(32, 232, 246, 255)
        canvas.drawRect(0f, plazaBaseY - 18f, viewWorldW, worldH + 40f, fillPaint)
    }

    private fun drawBridgeRiverBackdrop(
        canvas: Canvas,
        levelId: String,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        useSharedBackdrop: Boolean
    ) {
        val isRiverside = levelId == "isfahan_06"
        val horizonY = worldH * 0.56f

        if (!useSharedBackdrop) {
            // Warm sunset sun halo (Khaju) or midday glow (Riverside)
            val sunX = viewWorldW * (if (isRiverside) 0.72f else 0.25f) - cameraX * 0.03f
            val sunY = if (isRiverside) 86f else horizonY - 72f
            fillPaint.color = Color.argb(if (isRiverside) 45 else 68, 255, 235, 175)
            canvas.drawCircle(sunX, sunY, 64f, fillPaint)
            fillPaint.color = Color.argb(145, 255, 246, 208)
            canvas.drawCircle(sunX, sunY, 32f, fillPaint)
        }

        if (ambientEffectsEnabled) {
            drawSoftClouds(canvas, cameraX, viewWorldW, worldTime, alpha = 52)
            drawSkyBirds(canvas, cameraX, viewWorldW, worldTime, darkInk = true)
        }

        if (!useSharedBackdrop) {
            // Far Zagros mountain silhouette (0.14x)
            fillPaint.color = if (isRiverside) 0xFF6B94AD.toInt() else 0xFF8C6B78.toInt()
            var mx = wrapOffset(-(cameraX * 0.14f), 460f) - 460f
            while (mx < viewWorldW + 460f) {
                path.reset()
                path.moveTo(mx, horizonY + 16f)
                path.lineTo(mx + 140f, horizonY - 94f)
                path.lineTo(mx + 290f, horizonY - 52f)
                path.lineTo(mx + 460f, horizonY - 104f)
                path.lineTo(mx + 460f, horizonY + 16f)
                path.close()
                canvas.drawPath(path, fillPaint)
                mx += 460f
            }
        }

        val vistaBmp = if (isRiverside) assets.backdropRiverside else assets.backdropKhaju
        val vistaBaseY = if (isRiverside) worldH * 0.68f else worldH * 0.78f
        if (vistaBmp != null && !vistaBmp.isRecycled) {
            val tileW = 980f
            val tileH = tileW * (vistaBmp.height.toFloat() / vistaBmp.width.toFloat())
            val startX = wrapOffset(-(cameraX * 0.26f), tileW) - tileW
            srcRect.set(0, 0, vistaBmp.width, vistaBmp.height)
            bitmapPaint.alpha = 248
            var vx = startX
            while (vx < viewWorldW + tileW) {
                dstRect.set(vx, vistaBaseY - tileH, vx + tileW, vistaBaseY)
                canvas.drawBitmap(vistaBmp, srcRect, dstRect, bitmapPaint)
                vx += tileW
            }
        } else {
            fillPaint.color = 0xFFD99559.toInt()
            canvas.drawRect(0f, horizonY - 30f, viewWorldW, vistaBaseY, fillPaint)
        }

        // Deep Zayandeh Rud river basin extending beneath horizon
        fillPaint.color = if (isRiverside) 0xFF1585A6.toInt() else 0xFF1B86A4.toInt()
        canvas.drawRect(0f, vistaBaseY - 4f, viewWorldW, worldH + 40f, fillPaint)

        // Subtle tiled river water strip & gentle shimmer lines
        val stripBmp = assets.riverWaterStrip
        if (stripBmp != null && !stripBmp.isRecycled) {
            val stripW = 420f
            val stripH = 44f
            val drift = if (ambientEffectsEnabled) worldTime * (if (isRiverside) -26f else -10f) else 0f
            val startX = wrapOffset(-(cameraX * 0.34f) + drift, stripW) - stripW
            srcRect.set(0, 0, stripBmp.width, stripBmp.height)
            bitmapPaint.alpha = 195
            var rx = startX
            while (rx < viewWorldW + stripW) {
                dstRect.set(rx, vistaBaseY - 10f, rx + stripW, vistaBaseY + stripH)
                canvas.drawBitmap(stripBmp, srcRect, dstRect, bitmapPaint)
                if (isRiverside) {
                    dstRect.set(rx + 60f, vistaBaseY + 34f, rx + 60f + stripW, vistaBaseY + 34f + stripH)
                    canvas.drawBitmap(stripBmp, srcRect, dstRect, bitmapPaint)
                }
                rx += stripW
            }
            bitmapPaint.alpha = 255
        }

        if (ambientEffectsEnabled) {
            strokePaint.color = Color.argb(if (isRiverside) 125 else 95, 195, 246, 255)
            strokePaint.strokeWidth = 2.2f
            val count = if (isRiverside) 10 else 7
            val speed = if (isRiverside) 28f else 18f
            for (i in 0..count) {
                val span = viewWorldW + 180f
                val rx = ((i * 175f - cameraX * 0.38f + worldTime * speed) % span + span) % span - 90f
                val ry = vistaBaseY + 22f + (i % 4) * 18f
                canvas.drawLine(rx, ry, rx + (if (isRiverside) 68f else 54f), ry, strokePaint)
            }
        }

        fillPaint.color = Color.argb(24, 255, 232, 196)
        canvas.drawRect(0f, vistaBaseY - 12f, viewWorldW, worldH + 40f, fillPaint)
    }

    private fun drawBazaarBackdrop(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean
    ) {
        val vaultBaseY = worldH * 0.72f
        val bazaarBmp = assets.backdropBazaar
        if (bazaarBmp != null && !bazaarBmp.isRecycled) {
            val tileW = 1020f
            val tileH = tileW * (bazaarBmp.height.toFloat() / bazaarBmp.width.toFloat())
            val startX = wrapOffset(-(cameraX * 0.26f), tileW) - tileW
            srcRect.set(0, 0, bazaarBmp.width, bazaarBmp.height)
            bitmapPaint.alpha = 235
            var bx = startX
            while (bx < viewWorldW + tileW) {
                // Dark vaulted brickwork ceiling above the arcade domes
                fillPaint.color = 0xFF3E261C.toInt()
                canvas.drawRect(bx, 0f, bx + tileW + 2f, vaultBaseY - tileH + 8f, fillPaint)
                dstRect.set(bx, vaultBaseY - tileH, bx + tileW, vaultBaseY)
                canvas.drawBitmap(bazaarBmp, srcRect, dstRect, bitmapPaint)
                bx += tileW
            }
            bitmapPaint.alpha = 255
        } else {
            fillPaint.color = 0xFF5D3827.toInt()
            canvas.drawRect(0f, 0f, viewWorldW, vaultBaseY, fillPaint)
        }

        // Cobblestone Safavid corridor depth below arcade horizon
        fillPaint.color = 0xFF4A2E20.toInt()
        canvas.drawRect(0f, vaultBaseY - 2f, viewWorldW, worldH + 40f, fillPaint)

        // Warm diagonal skylight oculus sunbeams cutting softly across vaulted corridor
        if (ambientEffectsEnabled) {
            val beamPeriod = 340f
            val beamStart = wrapOffset(-(cameraX * 0.30f), beamPeriod) - beamPeriod
            var sx = beamStart
            var idx = 0
            while (sx < viewWorldW + beamPeriod) {
                val pulse = (26 + sin((worldTime * 1.4f + idx).toDouble()).toFloat() * 8f).toInt().coerceIn(14, 40)
                fillPaint.color = Color.argb(pulse, 255, 226, 158)
                path.reset()
                path.moveTo(sx + 130f, 0f)
                path.lineTo(sx + 178f, 0f)
                path.lineTo(sx + 258f, worldH)
                path.lineTo(sx + 92f, worldH)
                path.close()
                canvas.drawPath(path, fillPaint)
                sx += beamPeriod
                idx++
            }
        }
    }

    private fun drawEasternCorridorBackdrop(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        useSharedBackdrop: Boolean
    ) {
        // Golden-twilight semi-covered eastern Safavid passageway ("گذرگاه تاریخی شرقی")
        val galleryFloorY = worldH * 0.74f
        val roofBottomY = 74f

        if (!useSharedBackdrop) {
            // Warm golden dusk glow visible through eastern gallery arches
            val sunX = viewWorldW * 0.76f - cameraX * 0.03f
            val sunY = worldH * 0.34f
            fillPaint.color = Color.argb(68, 255, 198, 116)
            canvas.drawCircle(sunX, sunY, 84f, fillPaint)
            fillPaint.color = Color.argb(138, 255, 226, 165)
            canvas.drawCircle(sunX, sunY, 38f, fillPaint)
        }

        // Far twilight Safavid colonnade silhouette (0.16x)
        fillPaint.color = 0xFF6B4A58.toInt()
        val ridgePeriod = 420f
        var rx = wrapOffset(-(cameraX * 0.16f), ridgePeriod) - ridgePeriod
        while (rx < viewWorldW + ridgePeriod) {
            canvas.drawRect(rx, galleryFloorY - 96f, rx + ridgePeriod + 2f, galleryFloorY, fillPaint)
            canvas.drawCircle(rx + ridgePeriod * 0.5f, galleryFloorY - 96f, 44f, fillPaint)
            rx += ridgePeriod
        }

        // Historic bazaar arcade backdrop tinted for twilight corridor (0.24x)
        val bazaarBmp = assets.backdropBazaar
        if (bazaarBmp != null && !bazaarBmp.isRecycled) {
            val tileW = 1020f
            val tileH = tileW * (bazaarBmp.height.toFloat() / bazaarBmp.width.toFloat())
            val startX = wrapOffset(-(cameraX * 0.24f), tileW) - tileW
            srcRect.set(0, 0, bazaarBmp.width, bazaarBmp.height)
            bitmapPaint.alpha = 205
            var bx = startX
            while (bx < viewWorldW + tileW) {
                dstRect.set(bx, galleryFloorY - tileH + 14f, bx + tileW, galleryFloorY + 14f)
                canvas.drawBitmap(bazaarBmp, srcRect, dstRect, bitmapPaint)
                bx += tileW
            }
            bitmapPaint.alpha = 255
        }

        // Upper covered historic timber & brickwork ceiling soffit + hanging arch trim
        fillPaint.color = 0xFF452A22.toInt()
        canvas.drawRect(0f, 0f, viewWorldW, roofBottomY, fillPaint)
        fillPaint.color = 0xFF8C5332.toInt()
        canvas.drawRect(0f, roofBottomY - 12f, viewWorldW, roofBottomY, fillPaint)
        fillPaint.color = 0xFF00A8B5.toInt()
        canvas.drawRect(0f, roofBottomY - 5f, viewWorldW, roofBottomY - 1f, fillPaint)

        // Overhead timber ribs repeating along ceiling
        val beamSpan = 220f
        var cx = wrapOffset(-(cameraX * 0.34f), beamSpan) - beamSpan
        fillPaint.color = 0xFF2B1812.toInt()
        while (cx < viewWorldW + beamSpan) {
            canvas.drawRect(cx, 0f, cx + 16f, roofBottomY + 6f, fillPaint)
            cx += beamSpan
        }

        // Warm terracotta-brick corridor wall base below gallery horizon
        fillPaint.color = 0xFF5D3829.toInt()
        canvas.drawRect(0f, galleryFloorY - 2f, viewWorldW, worldH + 40f, fillPaint)
        fillPaint.color = Color.argb(38, 255, 206, 138)
        canvas.drawRect(0f, roofBottomY, viewWorldW, galleryFloorY, fillPaint)

        if (ambientEffectsEnabled) {
            fillPaint.color = Color.argb(72, 255, 224, 150)
            for (d in 0..7) {
                val dx = ((d * 165f + worldTime * 16f - cameraX * 0.18f) % (viewWorldW + 80f) + (viewWorldW + 80f)) % (viewWorldW + 80f) - 40f
                val dy = roofBottomY + 24f + (d * 43f) % (galleryFloorY - roofBottomY - 40f) + sin((worldTime * 1.9f + d).toDouble()).toFloat() * 6f
                canvas.drawCircle(dx, dy, 2.2f, fillPaint)
            }
        }
    }

    /**
     * Draws non-blocking architectural props, shoreline trees, hanging bazaar lanterns, and chasm
     * water basins BEHIND platforms, checkpoints, traps, collectibles, wildlife, and Arash.
     */
    fun drawWorldEnvironmentBehindPlatforms(
        canvas: Canvas,
        theme: StageVisualTheme,
        levelId: String,
        cameraX: Float,
        viewWorldW: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        skipChasmWater: Boolean = false
    ): Boolean {
        if (!supportsTheme(theme)) return false
        val minVisX = cameraX - 240f
        val maxVisX = cameraX + viewWorldW + 240f

        when (levelId) {
            "isfahan_01" -> {
                // Courtyard reflecting canal across low chasm gaps (y=468..560)
                if (!skipChasmWater) {
                    drawChasmRiver(canvas, cameraX, viewWorldW, surfaceY = 472f, bottomY = 560f, worldTime = worldTime, ambient = ambientEffectsEnabled)
                }
                // p1 (0..390, y=430, spawn 56, bench 195)
                drawProp(canvas, assets.treePlane, x = -18f, bottomY = 434f, width = 128f, height = 146f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.rocksGrass, x = 96f, bottomY = 433f, width = 82f, height = 28f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.marketStall, x = 274f, bottomY = 432f, width = 92f, height = 60f, minVisX = minVisX, maxVisX = maxVisX)
                // p2 (455..705, y=395)
                drawProp(canvas, assets.tilePanelSquare, x = 588f, bottomY = 396f, width = 62f, height = 44f, minVisX = minVisX, maxVisX = maxVisX)
                // p4 (1170..1390, y=385, horse 1205..1320)
                drawProp(canvas, assets.treePlane, x = 1300f, bottomY = 389f, width = 110f, height = 125f, minVisX = minVisX, maxVisX = maxVisX)
                // p5 (1455..1760, y=415, spike2 1545, exit 1670)
                drawProp(canvas, assets.cypressTall, x = 1468f, bottomY = 418f, width = 44f, height = 152f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.rocksGrass, x = 1602f, bottomY = 418f, width = 76f, height = 26f, minVisX = minVisX, maxVisX = maxVisX)
            }

            "isfahan_seg_2" -> {
                // Independent covered eastern corridor ("گذرگاه تاریخی شرقی") — dark stone undercroft under gaps (NO outdoor canal)
                drawCorridorUndercroft(canvas, cameraX, viewWorldW, surfaceY = 470f, bottomY = 560f)

                // s2_p1 (0..340, y=415, bench 96, cp1 180)
                drawProp(canvas, assets.bazaarSteps, x = 14f, bottomY = 417f, width = 60f, height = 38f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.bazaarArch1, x = 198f, bottomY = 417f, width = 116f, height = 104f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawHangingLantern(canvas, x = 144f, topY = 175f, width = 30f, height = 48f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)

                // s2_p2 (420..640, y=375)
                drawProp(canvas, assets.bazaarTilePanel, x = 434f, bottomY = 336f, width = 68f, height = 44f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.bazaarDoorBlue, x = 522f, bottomY = 377f, width = 74f, height = 98f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawHangingLantern(canvas, x = 534f, topY = 145f, width = 30f, height = 48f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)

                // Hanging lantern framing the moving wooden bridge gap (700..850)
                drawHangingLantern(canvas, x = 766f, topY = 132f, width = 32f, height = 50f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)

                // s2_p4_end (920..1280, y=385, lamp 955, spike 1000, exit 1170)
                drawProp(canvas, assets.bazaarDoor2, x = 924f, bottomY = 387f, width = 78f, height = 88f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawProp(canvas, assets.bazaarArch2, x = 1044f, bottomY = 387f, width = 106f, height = 98f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawProp(canvas, assets.bazaarDoor1, x = 1142f, bottomY = 387f, width = 84f, height = 90f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawHangingLantern(canvas, x = 1084f, topY = 148f, width = 32f, height = 50f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)
            }

            "isfahan_02" -> {
                // Full Zayandeh Rud river water strip in chasm (`y=438..560`)
                drawChasmRiver(canvas, cameraX, viewWorldW, surfaceY = 442f, bottomY = 560f, worldTime = worldTime, ambient = ambientEffectsEnabled)
                // Khaju bridge stone arch piers supporting `p2_arch` (`x=530..710, y=300`) down to river
                drawProp(canvas, assets.bridgeArchDouble, x = 532f, bottomY = 446f, width = 176f, height = 126f, minVisX = minVisX, maxVisX = maxVisX)
                // p1 (0..270, y=430)
                drawProp(canvas, assets.treePlane, x = -18f, bottomY = 434f, width = 124f, height = 142f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.reedsTuft, x = 212f, bottomY = 434f, width = 46f, height = 46f, minVisX = minVisX, maxVisX = maxVisX)
                // p3 (755..1015, y=405, cp1 815)
                drawProp(canvas, assets.reedsTuft, x = 762f, bottomY = 408f, width = 44f, height = 44f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.bridgePierStepped, x = 895f, bottomY = 407f, width = 74f, height = 72f, minVisX = minVisX, maxVisX = maxVisX)
                // p5 (1410..1880, y=400, bench 1455, spike 1645, exit 1780)
                drawProp(canvas, assets.cypressTall, x = 1416f, bottomY = 403f, width = 40f, height = 138f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.rocksGrass, x = 1528f, bottomY = 403f, width = 84f, height = 28f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.treePlane, x = 1692f, bottomY = 404f, width = 114f, height = 130f, minVisX = minVisX, maxVisX = maxVisX)
            }

            "isfahan_05" -> {
                // Vaulted Safavid Bazaar dressing & glowing hanging lanterns
                // p1 (0..520, y=680)
                drawProp(canvas, assets.bazaarArch1, x = 118f, bottomY = 683f, width = 116f, height = 102f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawProp(canvas, assets.bazaarDoor1, x = 408f, bottomY = 683f, width = 88f, height = 92f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawHangingLantern(canvas, x = 162f, topY = 420f, width = 32f, height = 50f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)
                drawHangingLantern(canvas, x = 436f, topY = 445f, width = 30f, height = 46f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)

                // p2 (605..900, y=635, cp1 630)
                drawProp(canvas, assets.bazaarSteps, x = 612f, bottomY = 637f, width = 62f, height = 40f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.bazaarDoorBlue, x = 805f, bottomY = 637f, width = 76f, height = 100f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawHangingLantern(canvas, x = 740f, topY = 405f, width = 32f, height = 50f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)

                // p4_upper (1185..1615, y=385, cp2 1225, lever 1430)
                drawProp(canvas, assets.bazaarArch2, x = 1270f, bottomY = 387f, width = 110f, height = 102f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawProp(canvas, assets.marketStall, x = 1502f, bottomY = 387f, width = 94f, height = 60f, minVisX = minVisX, maxVisX = maxVisX)
                drawHangingLantern(canvas, x = 1320f, topY = 165f, width = 34f, height = 52f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)

                // p5_end (1845..2360, y=385, t_ceil2 1970, spike 2110, exit 2255)
                drawProp(canvas, assets.bazaarDoor2, x = 1862f, bottomY = 387f, width = 88f, height = 94f, minVisX = minVisX, maxVisX = maxVisX, useMutedPaint = true)
                drawProp(canvas, assets.bazaarTilePanel, x = 2166f, bottomY = 350f, width = 74f, height = 46f, minVisX = minVisX, maxVisX = maxVisX)
                drawHangingLantern(canvas, x = 2188f, topY = 158f, width = 32f, height = 48f, worldTime = worldTime, ambient = ambientEffectsEnabled, minVisX = minVisX, maxVisX = maxVisX)
            }

            "isfahan_06" -> {
                // Rushing Zayandeh Rud river basin across `y=550..720`
                drawChasmRiver(canvas, cameraX, viewWorldW, surfaceY = 556f, bottomY = 720f, worldTime = worldTime, ambient = ambientEffectsEnabled)
                // p1 (0..270, y=560)
                drawProp(canvas, assets.treePlane, x = -18f, bottomY = 564f, width = 126f, height = 144f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.reedsTuft, x = 205f, bottomY = 563f, width = 46f, height = 46f, minVisX = minVisX, maxVisX = maxVisX)
                // p3 (790..1045, y=520, cp1 830, spring 965)
                drawProp(canvas, assets.rocksGrass, x = 868f, bottomY = 523f, width = 84f, height = 28f, minVisX = minVisX, maxVisX = maxVisX)
                // p5 (1420..1690, y=460, cp2 1470) — lush natural riverbank distinct from Khaju bridge stonework
                drawProp(canvas, assets.treePlane, x = 1480f, bottomY = 464f, width = 112f, height = 128f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.reedsTuft, x = 1632f, bottomY = 463f, width = 44f, height = 44f, minVisX = minVisX, maxVisX = maxVisX)
                // p6_end (1970..2580, y=420, spike 2110, moving exit 2230..2440)
                drawProp(canvas, assets.rocksGrass, x = 2005f, bottomY = 423f, width = 88f, height = 30f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.reedsTuft, x = 2436f, bottomY = 423f, width = 46f, height = 46f, minVisX = minVisX, maxVisX = maxVisX)
                drawProp(canvas, assets.cypressTall, x = 2496f, bottomY = 423f, width = 44f, height = 152f, minVisX = minVisX, maxVisX = maxVisX)
            }
        }
        return true
    }

    fun drawUrbanProp(
        canvas: Canvas,
        prop: UrbanPropRuntime,
        worldTime: Float,
        ambientEffectsEnabled: Boolean
    ): Boolean {
        val x = prop.x
        val y = prop.y
        val w = prop.def.width
        val h = prop.def.height
        return when (prop.def.kind) {
            UrbanPropKind.PARK_BENCH -> {
                val bmp = assets.parkBench
                if (bmp != null && !bmp.isRecycled) {
                    val drawW = h * (bmp.width.toFloat() / bmp.height.toFloat())
                    val cx = x + w * 0.5f
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    dstRect.set(cx - drawW * 0.5f, y, cx + drawW * 0.5f, y + h)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
                    true
                } else false
            }

            UrbanPropKind.STREET_LAMP -> {
                val bmp = assets.streetLamp
                if (bmp != null && !bmp.isRecycled) {
                    val drawW = h * (bmp.width.toFloat() / bmp.height.toFloat())
                    val cx = x + w * 0.5f
                    if (ambientEffectsEnabled) {
                        val pulse = 1f + sin((worldTime * 3.0f + x * 0.02f).toDouble()).toFloat() * 0.08f
                        fillPaint.color = Color.argb(54, 255, 218, 120)
                        canvas.drawCircle(cx, y + h * 0.14f, 22f * pulse, fillPaint)
                    }
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    dstRect.set(cx - drawW * 0.5f, y, cx + drawW * 0.5f, y + h)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
                    true
                } else false
            }

            else -> false
        }
    }

    fun drawPlatform(canvas: Canvas, p: PlatformRuntime, theme: StageVisualTheme, levelId: String): Boolean {
        if (!supportsTheme(theme)) return false

        when (theme) {
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> drawNaqshPlatform(canvas, p)
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> drawKhajuRiverPlatform(canvas, p, levelId)
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> drawBazaarPlatform(canvas, p)
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> drawEasternCorridorPlatform(canvas, p)
            else -> return false
        }
        return true
    }

    private fun drawNaqshPlatform(canvas: Canvas, p: PlatformRuntime) {
        when (p.style) {
            PlatformStyle.ELEVATOR_STONE -> {
                drawElevatorRail(canvas, p)
                val blockBmp = assets.platformTileBlock
                if (blockBmp != null && !blockBmp.isRecycled) {
                    srcRect.set(0, 0, blockBmp.width, blockBmp.height)
                    dstRect.set(p.x, p.y - 2f, p.x + p.width, p.y + p.height + 2f)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(blockBmp, srcRect, dstRect, bitmapPaint)
                } else {
                    fillPaint.color = 0xFF8C6B48.toInt()
                    tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                    canvas.drawRoundRect(tempRect, 6f, 6f, fillPaint)
                }
                fillPaint.color = 0xFF00D4E8.toInt()
                canvas.drawRect(p.x + 12f, p.y + p.height - 6f, p.x + p.width - 12f, p.y + p.height - 2.5f, fillPaint)
            }

            PlatformStyle.BRIDGE_WOOD -> {
                // Turquoise glazed balcony deck (`p2_upper` in isfahan_01)
                fillPaint.color = 0xFF6B4226.toInt()
                canvas.drawRect(p.x + 6f, p.y - 11f, p.x + 12f, p.y + 2f, fillPaint)
                canvas.drawRect(p.x + p.width - 12f, p.y - 11f, p.x + p.width - 6f, p.y + 2f, fillPaint)
                strokePaint.color = 0xFFE9C46A.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(p.x + 9f, p.y - 9f, p.x + p.width - 9f, p.y - 9f, strokePaint)

                val stripBmp = assets.platformTileStrip
                if (stripBmp != null && !stripBmp.isRecycled) {
                    drawTiledCap(canvas, stripBmp, p.x, p.y - 2f, p.width, p.height + 4f, sliceW = 160f)
                } else {
                    tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                    fillPaint.color = 0xFF1E9E9C.toInt()
                    canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
                }
            }

            else -> {
                // Sandstone & turquoise mosaic Safavid pier aligned 1:1 with hitbox
                val isDeep = p.height > 48f
                if (isDeep) {
                    drawMasonryBody(
                        canvas = canvas,
                        p = p,
                        bodyColor = 0xFFA46A42.toInt(),
                        mortarColor = Color.argb(90, 56, 30, 16),
                        borderColor = 0xFF281912.toInt(),
                        nicheColor = Color.argb(72, 48, 24, 16)
                    )
                    val stripBmp = assets.platformTileStrip
                    if (stripBmp != null && !stripBmp.isRecycled) {
                        drawTiledCap(canvas, stripBmp, p.x, p.y - 2f, p.width, 40f, sliceW = 175f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFF1CA3B2.toInt(), 0xFFD99559.toInt())
                    }
                } else {
                    val blockBmp = assets.platformTileBlock
                    if (blockBmp != null && !blockBmp.isRecycled) {
                        drawTiledCap(canvas, blockBmp, p.x, p.y - 2f, p.width, p.height + 3f, sliceW = 90f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFF1CA3B2.toInt(), 0xFFD99559.toInt())
                    }
                }
            }
        }
    }

    private fun drawKhajuRiverPlatform(canvas: Canvas, p: PlatformRuntime, levelId: String) {
        when (p.style) {
            PlatformStyle.FLOATING_RAFT -> {
                val bmp = if (levelId == "isfahan_06") assets.riverBoat else assets.woodenRaft
                if (bmp != null && !bmp.isRecycled) {
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    // Align walkable deck smoothly with p.y while letting hull kiss p.y + p.height
                    dstRect.set(p.x - 4f, p.y - 3f, p.x + p.width + 4f, p.y + p.height + 5f)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
                } else {
                    tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                    fillPaint.color = 0xFF7B4B2A.toInt()
                    canvas.drawRoundRect(tempRect, 8f, 8f, fillPaint)
                }
                // Crisp animated ripple highlight along waterline
                strokePaint.color = Color.argb(185, 168, 244, 255)
                strokePaint.strokeWidth = 2f
                canvas.drawLine(p.x - 6f, p.y + p.height + 3f, p.x + p.width + 6f, p.y + p.height + 3f, strokePaint)
            }

            PlatformStyle.BRIDGE_WOOD -> {
                val stoneBmp = assets.stoneBlock
                if (stoneBmp != null && !stoneBmp.isRecycled) {
                    drawTiledCap(canvas, stoneBmp, p.x, p.y - 2f, p.width, p.height + 3f, sliceW = 84f)
                } else {
                    tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                    fillPaint.color = 0xFFC78F52.toInt()
                    canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
                }
                fillPaint.color = 0xFF6B3E22.toInt()
                canvas.drawRect(p.x + 5f, p.y - 10f, p.x + 11f, p.y + 1f, fillPaint)
                canvas.drawRect(p.x + p.width - 11f, p.y - 10f, p.x + p.width - 5f, p.y + 1f, fillPaint)
                strokePaint.color = 0xFFE6A56B.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(p.x + 8f, p.y - 8f, p.x + p.width - 8f, p.y - 8f, strokePaint)
            }

            else -> {
                val isDeep = p.height > 48f
                if (isDeep) {
                    drawMasonryBody(
                        canvas = canvas,
                        p = p,
                        bodyColor = 0xFF9C633E.toInt(),
                        mortarColor = Color.argb(92, 48, 26, 14),
                        borderColor = 0xFF281912.toInt(),
                        nicheColor = Color.argb(74, 42, 22, 14)
                    )
                    val capBmp = assets.grassStonePlatform
                    if (capBmp != null && !capBmp.isRecycled) {
                        drawTiledCap(canvas, capBmp, p.x, p.y - 4f, p.width, 46f, sliceW = 148f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFF6AA84F.toInt(), 0xFF2395B0.toInt())
                    }
                } else {
                    val smallBmp = assets.grassStoneSmall ?: assets.grassStonePlatform
                    if (smallBmp != null && !smallBmp.isRecycled) {
                        drawTiledCap(canvas, smallBmp, p.x, p.y - 3f, p.width, p.height + 4f, sliceW = 92f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFF6AA84F.toInt(), 0xFF2395B0.toInt())
                    }
                }
            }
        }
    }

    private fun drawBazaarPlatform(canvas: Canvas, p: PlatformRuntime) {
        when (p.style) {
            PlatformStyle.ELEVATOR_STONE -> {
                drawElevatorRail(canvas, p)
                val stoneBmp = assets.bazaarStoneBlock
                if (stoneBmp != null && !stoneBmp.isRecycled) {
                    srcRect.set(0, 0, stoneBmp.width, stoneBmp.height)
                    dstRect.set(p.x, p.y - 2f, p.x + p.width, p.y + p.height + 2f)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(stoneBmp, srcRect, dstRect, bitmapPaint)
                } else {
                    tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                    fillPaint.color = 0xFF8C6345.toInt()
                    canvas.drawRoundRect(tempRect, 6f, 6f, fillPaint)
                }
                fillPaint.color = 0xFF00D4E8.toInt()
                canvas.drawRect(p.x + 12f, p.y + p.height - 6f, p.x + p.width - 12f, p.y + p.height - 2.5f, fillPaint)
            }

            else -> {
                val isDeep = p.height > 48f
                if (isDeep) {
                    drawMasonryBody(
                        canvas = canvas,
                        p = p,
                        bodyColor = 0xFF8E5233.toInt(),
                        mortarColor = Color.argb(95, 44, 22, 12),
                        borderColor = 0xFF26160E.toInt(),
                        nicheColor = Color.argb(80, 38, 18, 12)
                    )
                    val ledgeBmp = assets.bazaarPlatformLedge
                    if (ledgeBmp != null && !ledgeBmp.isRecycled) {
                        drawTiledCap(canvas, ledgeBmp, p.x, p.y - 3f, p.width, 46f, sliceW = 132f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFFC78F52.toInt(), 0xFF2395B0.toInt())
                    }
                } else {
                    val ledgeBmp = assets.bazaarPlatformLedge
                    if (ledgeBmp != null && !ledgeBmp.isRecycled) {
                        drawTiledCap(canvas, ledgeBmp, p.x, p.y - 2f, p.width, p.height + 3f, sliceW = 122f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFFC78F52.toInt(), 0xFF2395B0.toInt())
                    }
                }
            }
        }
    }

    private fun drawEasternCorridorPlatform(canvas: Canvas, p: PlatformRuntime) {
        when (p.style) {
            PlatformStyle.BRIDGE_WOOD -> {
                // Moving timber bridge anchored along a visible bronze/iron rail inside the covered gallery
                drawElevatorRail(canvas, p)
                fillPaint.color = 0xFF5D351E.toInt()
                canvas.drawRect(p.x + 6f, p.y - 10f, p.x + 12f, p.y + 2f, fillPaint)
                canvas.drawRect(p.x + p.width - 12f, p.y - 10f, p.x + p.width - 6f, p.y + 2f, fillPaint)
                strokePaint.color = 0xFFFFCA3A.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawLine(p.x + 9f, p.y - 8f, p.x + p.width - 9f, p.y - 8f, strokePaint)

                tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                fillPaint.color = 0xFF7B4828.toInt()
                canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
                tempRect.set(p.x + 2f, p.y, p.x + p.width - 2f, p.y + 9f)
                fillPaint.color = 0xFFD49B5E.toInt()
                canvas.drawRoundRect(tempRect, 4f, 4f, fillPaint)
                fillPaint.color = 0xFF00A8B5.toInt()
                canvas.drawRect(p.x + 10f, p.y + p.height - 6f, p.x + p.width - 10f, p.y + p.height - 2.5f, fillPaint)
                tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
                strokePaint.color = 0xFF281912.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(tempRect, 5f, 5f, strokePaint)
            }

            else -> {
                val isDeep = p.height > 48f
                if (isDeep) {
                    drawMasonryBody(
                        canvas = canvas,
                        p = p,
                        bodyColor = 0xFF7A452C.toInt(),
                        mortarColor = Color.argb(95, 40, 20, 12),
                        borderColor = 0xFF26160E.toInt(),
                        nicheColor = Color.argb(76, 36, 16, 12)
                    )
                    val ledgeBmp = assets.bazaarPlatformLedge
                    if (ledgeBmp != null && !ledgeBmp.isRecycled) {
                        drawTiledCap(canvas, ledgeBmp, p.x, p.y - 3f, p.width, 44f, sliceW = 132f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFFC78F52.toInt(), 0xFF00A8B5.toInt())
                    }
                    // Subtle warm turquoise glaze accent separating walkway from backdrop
                    fillPaint.color = 0xFF00B4C5.toInt()
                    canvas.drawRect(p.x + 4f, p.y + 39f, p.x + p.width - 4f, p.y + 42f, fillPaint)
                } else {
                    val ledgeBmp = assets.bazaarPlatformLedge
                    if (ledgeBmp != null && !ledgeBmp.isRecycled) {
                        drawTiledCap(canvas, ledgeBmp, p.x, p.y - 2f, p.width, p.height + 3f, sliceW = 122f)
                    } else {
                        drawSimpleTopCap(canvas, p.x, p.y, p.width, 0xFFC78F52.toInt(), 0xFF00A8B5.toInt())
                    }
                }
            }
        }
    }

    fun drawArchitecturalBlock(
        canvas: Canvas,
        t: TrapRuntime,
        drawX: Float,
        theme: StageVisualTheme
    ): Boolean {
        if (!supportsTheme(theme)) return false

        val blockBmp = when (theme) {
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> assets.bazaarStoneBlock
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> assets.stoneBlock
            else -> if (t.def.type == TrapType.MOVING_WALL) assets.tilePanelSquare else assets.platformTileBlock
        }

        if (blockBmp != null && !blockBmp.isRecycled) {
            srcRect.set(0, 0, blockBmp.width, blockBmp.height)
            dstRect.set(drawX, t.y, drawX + t.width, t.y + t.height)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(blockBmp, srcRect, dstRect, bitmapPaint)
        } else {
            tempRect.set(drawX, t.y, drawX + t.width, t.y + t.height)
            fillPaint.color = if (theme == StageVisualTheme.ISFAHAN_BAZAAR_ARCHES || theme == StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR) {
                0xFF8C5234.toInt()
            } else {
                0xFF16425B.toInt()
            }
            canvas.drawRoundRect(tempRect, 6f, 6f, fillPaint)
        }

        tempRect.set(drawX, t.y, drawX + t.width, t.y + t.height)
        strokePaint.color = if (t.telegraphProgress > 0.1f) 0xFFFFCA3A.toInt() else 0xFF18252D.toInt()
        strokePaint.strokeWidth = if (t.telegraphProgress > 0.1f) 2.6f else 2f
        canvas.drawRoundRect(tempRect, 6f, 6f, strokePaint)
        return true
    }

    fun drawExitPortal(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        pulsePhase: Float,
        theme: StageVisualTheme
    ): Boolean {
        if (!supportsTheme(theme)) return false
        val portalBmp = when (theme) {
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> assets.shahMosquePortal
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> assets.bridgeArchWide
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> assets.bazaarPortalExit
            else -> null
        } ?: return false
        if (portalBmp.isRecycled) return false

        val pulse = 1f + sin(pulsePhase.toDouble()).toFloat() * 0.06f
        val cx = x + width * 0.5f
        val cy = y + height * 0.5f
        val drawH = when (theme) {
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> height + 26f
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> height + 16f
            else -> height + 12f
        }
        val drawW = drawH * (portalBmp.width.toFloat() / portalBmp.height.toFloat())

        // Soft glowing turquoise portal halo behind monument arch
        fillPaint.color = Color.argb(82, 0, 229, 255)
        canvas.drawCircle(cx, cy + 2f, width * 0.64f * pulse, fillPaint)

        srcRect.set(0, 0, portalBmp.width, portalBmp.height)
        dstRect.set(cx - drawW * 0.5f, y + height - drawH + 2f, cx + drawW * 0.5f, y + height + 2f)
        bitmapPaint.alpha = 255
        canvas.drawBitmap(portalBmp, srcRect, dstRect, bitmapPaint)

        // Bright interactive turquoise core inside the doorway so exit target stays unmistakable
        fillPaint.color = Color.argb(135, 0, 229, 255)
        tempRect.set(
            cx - width * 0.24f * pulse,
            y + height - height * 0.54f * pulse,
            cx + width * 0.24f * pulse,
            y + height - 3f
        )
        canvas.drawRoundRect(tempRect, width * 0.24f, width * 0.24f, fillPaint)
        fillPaint.color = Color.argb(175, 255, 248, 210)
        canvas.drawCircle(cx, y + height - height * 0.28f, 6.5f * pulse, fillPaint)
        return true
    }

    // --- HELPER DRAWING ROUTINES ---

    private fun drawCorridorUndercroft(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        surfaceY: Float,
        bottomY: Float
    ) {
        val leftX = cameraX - 80f
        val rightX = cameraX + viewWorldW + 80f
        fillPaint.color = Color.argb(210, 38, 22, 18)
        canvas.drawRect(leftX, surfaceY, rightX, bottomY, fillPaint)
        fillPaint.color = Color.argb(85, 255, 198, 120)
        canvas.drawRect(leftX, surfaceY, rightX, surfaceY + 4f, fillPaint)
    }

    private fun drawChasmRiver(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        surfaceY: Float,
        bottomY: Float,
        worldTime: Float,
        ambient: Boolean
    ) {
        val leftX = cameraX - 80f
        val rightX = cameraX + viewWorldW + 80f
        fillPaint.color = Color.argb(165, 20, 134, 168)
        canvas.drawRect(leftX, surfaceY, rightX, bottomY, fillPaint)

        val stripBmp = assets.riverWaterStrip
        if (stripBmp != null && !stripBmp.isRecycled) {
            val stripW = 380f
            val drift = if (ambient) worldTime * -14f else 0f
            val startX = leftX + wrapOffset(drift - leftX, stripW) - stripW
            srcRect.set(0, 0, stripBmp.width, stripBmp.height)
            bitmapPaint.alpha = 215
            var rx = startX
            while (rx < rightX) {
                dstRect.set(rx, surfaceY - 5f, rx + stripW, surfaceY + 30f)
                canvas.drawBitmap(stripBmp, srcRect, dstRect, bitmapPaint)
                rx += stripW
            }
            bitmapPaint.alpha = 255
        }

        if (ambient) {
            val wave1 = assets.riverWave1
            val wave2 = assets.riverWave2
            val wave3 = assets.riverWave3
            val startIdx = ((leftX / 280f).toInt()).coerceAtLeast(0)
            val endIdx = ((rightX / 280f).toInt() + 1)
            for (i in startIdx..endIdx) {
                val waveBmp = when (i % 3) {
                    0 -> wave1
                    1 -> wave2
                    else -> wave3
                } ?: continue
                if (waveBmp.isRecycled) continue
                val wx = i * 280f + sin((worldTime * 1.6f + i).toDouble()).toFloat() * 14f
                val wy = surfaceY + 8f + (i % 2) * 10f
                val ww = 88f
                val wh = ww * (waveBmp.height.toFloat() / waveBmp.width.toFloat())
                srcRect.set(0, 0, waveBmp.width, waveBmp.height)
                dstRect.set(wx, wy, wx + ww, wy + wh)
                bitmapPaint.alpha = 200
                canvas.drawBitmap(waveBmp, srcRect, dstRect, bitmapPaint)
            }
            bitmapPaint.alpha = 255
        }
    }

    private fun drawMasonryBody(
        canvas: Canvas,
        p: PlatformRuntime,
        bodyColor: Int,
        mortarColor: Int,
        borderColor: Int,
        nicheColor: Int
    ) {
        tempRect.set(p.x, p.y + 6f, p.x + p.width, p.y + p.height)
        fillPaint.color = bodyColor
        canvas.drawRoundRect(tempRect, 6f, 6f, fillPaint)

        strokePaint.color = mortarColor
        strokePaint.strokeWidth = 1.6f
        val rowH = 26f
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

        if (p.height >= 165f && p.width >= 180f) {
            val archCx = p.x + p.width * 0.5f
            val archTop = p.y + 104f
            val archBot = minOf(p.y + p.height - 22f, p.y + 295f)
            fillPaint.color = nicheColor
            path.reset()
            path.moveTo(archCx - 50f, archBot)
            path.lineTo(archCx - 50f, archTop + 44f)
            path.quadTo(archCx - 46f, archTop, archCx, archTop - 10f)
            path.quadTo(archCx + 46f, archTop, archCx + 50f, archTop + 44f)
            path.lineTo(archCx + 50f, archBot)
            path.close()
            canvas.drawPath(path, fillPaint)
        }

        tempRect.set(p.x, p.y + 4f, p.x + p.width, p.y + p.height)
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 2.2f
        canvas.drawRoundRect(tempRect, 6f, 6f, strokePaint)
    }

    private fun drawTiledCap(
        canvas: Canvas,
        bmp: Bitmap,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        sliceW: Float
    ) {
        var dx = x
        bitmapPaint.alpha = 255
        while (dx < x + width - 0.5f) {
            val segW = minOf(sliceW, x + width - dx)
            val srcW = ((segW / sliceW) * bmp.width).toInt().coerceIn(1, bmp.width)
            srcRect.set(0, 0, srcW, bmp.height)
            dstRect.set(dx, y, dx + segW, y + height)
            canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
            dx += segW
        }
    }

    private fun drawSimpleTopCap(canvas: Canvas, x: Float, y: Float, width: Float, topCol: Int, trimCol: Int) {
        tempRect.set(x, y, x + width, y + 14f)
        fillPaint.color = topCol
        canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
        fillPaint.color = trimCol
        canvas.drawRect(x + 4f, y + 8f, x + width - 4f, y + 12f, fillPaint)
    }

    private fun drawElevatorRail(canvas: Canvas, p: PlatformRuntime) {
        if (p.def.moveDx == 0f && p.def.moveDy == 0f) return
        val startCx = p.def.x + p.width * 0.5f
        val startCy = p.def.y + p.height * 0.5f
        val endCx = startCx + p.def.moveDx
        val endCy = startCy + p.def.moveDy
        strokePaint.color = Color.argb(125, 36, 48, 58)
        strokePaint.strokeWidth = 6f
        canvas.drawLine(startCx, startCy, endCx, endCy, strokePaint)
        strokePaint.color = Color.argb(175, 72, 202, 228)
        strokePaint.strokeWidth = 2.2f
        canvas.drawLine(startCx, startCy, endCx, endCy, strokePaint)
    }

    private fun drawScaledSprite(
        canvas: Canvas,
        bmp: Bitmap?,
        x: Float,
        bottomY: Float,
        width: Float,
        height: Float,
        alpha: Int
    ) {
        if (bmp == null || bmp.isRecycled) return
        srcRect.set(0, 0, bmp.width, bmp.height)
        dstRect.set(x, bottomY - height, x + width, bottomY)
        bitmapPaint.alpha = alpha
        canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
        bitmapPaint.alpha = 255
    }

    private fun drawProp(
        canvas: Canvas,
        bmp: Bitmap?,
        x: Float,
        bottomY: Float,
        width: Float,
        height: Float,
        minVisX: Float,
        maxVisX: Float,
        useMutedPaint: Boolean = false
    ) {
        if (bmp == null || bmp.isRecycled) return
        if (x + width < minVisX || x > maxVisX) return
        srcRect.set(0, 0, bmp.width, bmp.height)
        dstRect.set(x, bottomY - height, x + width, bottomY)
        val paint = if (useMutedPaint) backdropPropPaint else bitmapPaint
        if (!useMutedPaint) bitmapPaint.alpha = 255
        canvas.drawBitmap(bmp, srcRect, dstRect, paint)
    }

    private fun drawLamp(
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
            fillPaint.color = Color.argb(48, 255, 210, 102)
            canvas.drawCircle(x + width * 0.5f, bottomY - height * 0.80f, 24f * pulse, fillPaint)
        }
        drawProp(canvas, assets.streetLamp, x, bottomY, width, height, minVisX, maxVisX)
    }

    private fun drawHangingLantern(
        canvas: Canvas,
        x: Float,
        topY: Float,
        width: Float,
        height: Float,
        worldTime: Float,
        ambient: Boolean,
        minVisX: Float,
        maxVisX: Float
    ) {
        if (x + width < minVisX || x > maxVisX) return
        val cx = x + width * 0.5f
        strokePaint.color = 0xFF281912.toInt()
        strokePaint.strokeWidth = 2f
        canvas.drawLine(cx, topY - 40f, cx, topY + 3f, strokePaint)
        if (ambient) {
            val pulse = 1f + sin((worldTime * 3.4f + x * 0.03f).toDouble()).toFloat() * 0.09f
            fillPaint.color = Color.argb(54, 255, 206, 98)
            canvas.drawCircle(cx, topY + height * 0.62f, 26f * pulse, fillPaint)
        }
        drawProp(canvas, assets.lanternHanging, x, topY + height, width, height, minVisX, maxVisX)
    }

    private fun drawSoftClouds(canvas: Canvas, cameraX: Float, viewWorldW: Float, worldTime: Float, alpha: Int) {
        fillPaint.color = Color.argb(alpha, 255, 250, 242)
        val span = viewWorldW + 220f
        for (i in 0..3) {
            val cx = ((i * 290f + worldTime * (9f + i * 2f) - cameraX * 0.06f) % span + span) % span - 110f
            val cy = 54f + (i % 2) * 32f
            canvas.drawCircle(cx, cy, 20f, fillPaint)
            canvas.drawCircle(cx + 22f, cy - 5f, 25f, fillPaint)
            canvas.drawCircle(cx + 46f, cy + 2f, 19f, fillPaint)
        }
    }

    private fun drawSkyBirds(canvas: Canvas, cameraX: Float, viewWorldW: Float, worldTime: Float, darkInk: Boolean) {
        strokePaint.color = if (darkInk) Color.argb(130, 32, 38, 48) else Color.argb(135, 72, 46, 52)
        strokePaint.strokeWidth = 1.8f
        val span = viewWorldW + 160f
        for (b in 0..3) {
            val bx = ((b * 235f + worldTime * (22f + b * 4f) - cameraX * 0.12f) % span + span) % span - 80f
            val by = 72f + (b % 2) * 28f + sin((worldTime * 2.2f + b).toDouble()).toFloat() * 6f
            val wing = sin((worldTime * 8.2f + b * 1.4f).toDouble()).toFloat() * 4.2f
            canvas.drawLine(bx - 7f, by - wing, bx, by, strokePaint)
            canvas.drawLine(bx, by, bx + 7f, by - wing, strokePaint)
        }
    }

    /**
     * Fills a pre-allocated [Path] representing the Safavid Bazaar's stepped & arched overhead
     * roof silhouette so clipping `drawBazaarBackdrop` to this contour causes the Bazaar roof
     * masonry to progressively extend overhead and occlude the shared outdoor sky without any
     * sharp vertical rectangular cut.
     */
    fun populatePilotBazaarOcclusionClipPath(
        outPath: Path,
        seamScreenX: Float,
        viewWorldW: Float,
        worldH: Float,
        state: TransitionEvaluationState
    ) {
        val m = EnvironmentTransitionController.computeRoofOcclusionMetrics(
            seamScreenX = seamScreenX,
            viewWorldW = viewWorldW,
            worldH = worldH,
            roofOcclusionProgress = state.roofOcclusionProgress,
            out = roofOcclusionMetrics
        )
        outPath.reset()
        if (m.fullyEnclosed) {
            outPath.addRect(-24f, -24f, viewWorldW + 24f, worldH + 40f, Path.Direction.CW)
            return
        }
        val rightEdge = viewWorldW + 24f
        val eaveLipY = m.upperEaveY * 0.42f
        val midCtrlX = (m.ceilingLeftX + m.upperEaveX) * 0.5f
        val midCtrlY = m.upperEaveY * 0.78f

        outPath.moveTo(m.ceilingLeftX, -20f)
        outPath.lineTo(rightEdge, -20f)
        outPath.lineTo(rightEdge, worldH + 40f)
        outPath.lineTo(m.wallLeftX, worldH + 40f)
        outPath.lineTo(m.wallLeftX, m.midVaultY)
        outPath.quadTo(m.upperEaveX, m.midVaultY - 22f, m.upperEaveX, m.upperEaveY)
        outPath.quadTo(midCtrlX, midCtrlY, m.ceilingLeftX, eaveLipY)
        outPath.close()
    }

    /**
     * Pilot Layer A (Viewport Parallax Space, on open sunset approach before crossing seam):
     * Reveals a non-repeating distant Safavid brick Bazaar roofline along the right horizon
     * while preserving the continuous shared sky above.
     */
    fun drawPilotApproachDistantLayer(
        canvas: Canvas,
        seamScreenX: Float,
        viewWorldW: Float,
        worldH: Float,
        state: TransitionEvaluationState
    ) {
        val atmo = state.atmosphereFactor
        if (atmo > 0.01f) {
            val veilLeft = seamScreenX - 340f
            val veilRight = seamScreenX + 80f
            val veilTop = worldH * 0.38f
            if (veilRight > 0f && veilLeft < viewWorldW) {
                shaderMatrix.setScale((veilRight - veilLeft).coerceAtLeast(1f), 1f)
                shaderMatrix.postTranslate(veilLeft, 0f)
                approachDuskShader.setLocalMatrix(shaderMatrix)
                shaderPaint.shader = approachDuskShader
                shaderPaint.alpha = (atmo * 195f).toInt().coerceIn(0, 195)
                canvas.drawRect(
                    veilLeft.coerceAtLeast(0f),
                    veilTop,
                    veilRight.coerceAtMost(viewWorldW),
                    worldH + 40f,
                    shaderPaint
                )
                shaderPaint.shader = null
                shaderPaint.alpha = 255
            }
        }

        val skylineAlpha = state.distantSilhouetteAlpha
        if (skylineAlpha > 0.01f) {
            val horizonY = worldH * 0.58f
            val anchorRight = seamScreenX + 40f
            val anchorLeft = seamScreenX - 310f
            if (anchorRight > -40f && anchorLeft < viewWorldW + 40f) {
                val baseAlpha = (skylineAlpha * 205f).toInt().coerceIn(0, 205)
                // Far terraced Safavid Bazaar brick parapet + twin shallow domes
                fillPaint.color = Color.argb(baseAlpha, 92, 54, 42)
                canvas.drawRect(anchorLeft + 30f, horizonY - 62f, anchorRight, horizonY + 18f, fillPaint)
                canvas.drawRect(anchorLeft + 115f, horizonY - 88f, anchorRight, horizonY - 58f, fillPaint)

                // Shallow Safavid brick bazaar domes on distant skyline (non-repeating landmark approach)
                fillPaint.color = Color.argb((baseAlpha * 0.92f).toInt(), 78, 44, 34)
                canvas.drawCircle(anchorLeft + 158f, horizonY - 88f, 28f, fillPaint)
                canvas.drawCircle(anchorLeft + 236f, horizonY - 94f, 34f, fillPaint)

                // Subtle turquoise mosaic crest accent band on distant gate silhouette
                fillPaint.color = Color.argb((baseAlpha * 0.72f).toInt(), 18, 132, 148)
                canvas.drawRect(anchorLeft + 124f, horizonY - 82f, anchorRight - 6f, horizonY - 76f, fillPaint)

                // Warm distant lantern windows recessed along roofline
                fillPaint.color = Color.argb((baseAlpha * 0.85f).toInt(), 255, 202, 118)
                canvas.drawRect(anchorLeft + 148f, horizonY - 46f, anchorLeft + 162f, horizonY - 26f, fillPaint)
                canvas.drawRect(anchorLeft + 226f, horizonY - 48f, anchorLeft + 242f, horizonY - 26f, fillPaint)
                fillPaint.alpha = 255
            }
        }
    }

    /**
     * Pilot Layer B (Viewport Parallax Space, lower threshold band around `seamScreenX`):
     * Softens the lower riverbank-to-cobblestone threshold behind the physical entrance portico
     * while leaving the upper sky unobstructed for progressive roof occlusion.
     */
    fun drawPilotParallaxSeamCurtain(
        canvas: Canvas,
        seamScreenX: Float,
        viewWorldW: Float,
        worldH: Float,
        state: TransitionEvaluationState
    ) {
        val strength = (0.30f + 0.70f * maxOf(state.atmosphereFactor, state.canopyFactor)).coerceIn(0f, 1f)
        val curtainAlpha = (strength * 215f).toInt().coerceIn(0, 215)
        if (curtainAlpha <= 2) return

        val pivotX = seamScreenX - 22f
        val leftStart = pivotX - 135f
        val rightEnd = pivotX + 105f
        val bandTopY = worldH * 0.50f

        if (pivotX > 0f && leftStart < viewWorldW) {
            shaderMatrix.setScale((pivotX - leftStart).coerceAtLeast(1f), 1f)
            shaderMatrix.postTranslate(leftStart, 0f)
            seamFeatherLeftShader.setLocalMatrix(shaderMatrix)
            shaderPaint.shader = seamFeatherLeftShader
            shaderPaint.alpha = curtainAlpha
            canvas.drawRect(
                leftStart.coerceAtLeast(0f),
                bandTopY,
                pivotX.coerceAtMost(viewWorldW),
                worldH + 40f,
                shaderPaint
            )
        }

        if (rightEnd > 0f && pivotX < viewWorldW) {
            shaderMatrix.setScale((rightEnd - pivotX).coerceAtLeast(1f), 1f)
            shaderMatrix.postTranslate(pivotX, 0f)
            seamFeatherRightShader.setLocalMatrix(shaderMatrix)
            shaderPaint.shader = seamFeatherRightShader
            shaderPaint.alpha = curtainAlpha
            canvas.drawRect(
                pivotX.coerceAtLeast(0f),
                bandTopY,
                rightEnd.coerceAtMost(viewWorldW),
                worldH + 40f,
                shaderPaint
            )
        }

        shaderPaint.shader = null
        shaderPaint.alpha = 255
    }

    /**
     * Pilot Layer C (World Space BEHIND slice props & platforms, centered around `seamX = 7140`):
     * Constructs a progressive 3-bay Safavid brick & timber entrance portico ("پیش‌خان بازار") whose
     * ceiling soffit lowers smoothly from open sunset sky into the covered Safavid Bazaar vault.
     */
    fun drawPilotForecourtArchitectureBehindProps(
        canvas: Canvas,
        seamX: Float,
        groundY: Float,
        state: TransitionEvaluationState
    ) {
        val canopyReveal = (0.32f + 0.68f * maxOf(state.canopyFactor, state.atmosphereFactor)).coerceIn(0f, 1f)
        val mainAlpha = (canopyReveal * 255f).toInt().coerceIn(82, 255)

        // Continuous stone & brick pier foundation below groundY so Camera Y interpolation never exposes a slab gap
        fillPaint.color = 0xFF4A2E20.toInt()
        canvas.drawRect(seamX - 26f, groundY + 120f, seamX + 125f, groundY + 320f, fillPaint)

        // BAY 3 (Main Safavid Entrance Iwan & Covered Bazaar Vestibule spanning seamX: seamX - 42 .. seamX + 112)
        val bay3Left = seamX - 42f
        val bay3Right = seamX + 112f
        val roofTopY = groundY - 495f
        val bay3ArchCrownY = groundY - 196f
        val bay3SpringY = groundY - 122f

        // Upper vaulted brickwork bulkhead closing cleanly into the Bazaar roof mass
        fillPaint.color = Color.argb(mainAlpha, 62, 38, 28)
        canvas.drawRect(bay3Left, roofTopY, bay3Right, bay3SpringY, fillPaint)

        // Pointed Safavid brick spandrel & recessed interior passageway void
        fillPaint.color = Color.argb(mainAlpha, 44, 25, 18)
        path.reset()
        path.moveTo(bay3Left + 18f, groundY)
        path.lineTo(bay3Left + 18f, bay3SpringY)
        path.quadTo(bay3Left + 24f, bay3ArchCrownY, seamX + 35f, bay3ArchCrownY - 14f)
        path.quadTo(bay3Right - 24f, bay3ArchCrownY, bay3Right - 18f, bay3SpringY)
        path.lineTo(bay3Right - 18f, groundY)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Left & Right Iwan terracotta masonry piers anchored to groundY = 855f
        fillPaint.color = Color.argb(mainAlpha, 128, 72, 44)
        canvas.drawRect(bay3Left, bay3ArchCrownY - 38f, bay3Left + 20f, groundY, fillPaint)
        canvas.drawRect(bay3Right - 20f, bay3ArchCrownY - 38f, bay3Right, groundY, fillPaint)

        // Turquoise Safavid glazed tile cornice & iwan border
        fillPaint.color = Color.argb(mainAlpha, 0, 168, 181)
        canvas.drawRect(bay3Left - 2f, bay3ArchCrownY - 38f, bay3Right + 2f, bay3ArchCrownY - 27f, fillPaint)
        fillPaint.color = Color.argb((mainAlpha * 0.78f).toInt(), 218, 168, 86)
        canvas.drawRect(bay3Left + 2f, bay3ArchCrownY - 26f, bay3Right - 2f, bay3ArchCrownY - 22f, fillPaint)

        // BAY 2 (Stepped Forecourt Brick Archway: seamX - 142 .. seamX - 42, open sunlit sky underneath)
        val bay2Left = seamX - 142f
        val bay2CrownY = groundY - 226f
        val bay2SpringY = groundY - 150f
        val bay2RoofTopY = groundY - 332f
        fillPaint.color = Color.argb((mainAlpha * 0.92f).toInt(), 110, 62, 38)
        canvas.drawRect(bay2Left, bay2RoofTopY, bay3Left, bay2CrownY - 4f, fillPaint)

        // Curved arch spandrels above Bay 2 opening while leaving sky/horizon glowing through the archway
        fillPaint.color = Color.argb((mainAlpha * 0.92f).toInt(), 92, 50, 32)
        path.reset()
        path.moveTo(bay2Left, bay2SpringY)
        path.lineTo(bay2Left, bay2CrownY - 4f)
        path.lineTo(bay3Left, bay2CrownY - 4f)
        path.lineTo(bay3Left, bay2SpringY)
        path.quadTo(bay3Left - 14f, bay2CrownY + 4f, (bay2Left + bay3Left) * 0.5f, bay2CrownY + 2f)
        path.quadTo(bay2Left + 14f, bay2CrownY + 4f, bay2Left, bay2SpringY)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Slim colonnade column separating Bay 1 & Bay 2 (positioned cleanly east of p7_end lamp)
        fillPaint.color = Color.argb((mainAlpha * 0.94f).toInt(), 138, 82, 50)
        canvas.drawRect(bay2Left - 8f, bay2CrownY - 4f, bay2Left + 10f, groundY, fillPaint)
        fillPaint.color = Color.argb(mainAlpha, 0, 168, 181)
        canvas.drawRect(bay2Left - 10f, bay2RoofTopY + 12f, bay3Left, bay2RoofTopY + 20f, fillPaint)

        // BAY 1 (Outer Timber Pergola & Glazed Overhang Projecting Outward: seamX - 246 .. seamX - 142)
        val bay1Left = seamX - 246f
        val eaveTopY = groundY - 294f
        val eaveBotY = groundY - 246f
        fillPaint.color = Color.argb((mainAlpha * 0.85f).toInt(), 102, 58, 36)
        path.reset()
        path.moveTo(bay1Left, eaveBotY - 12f)
        path.lineTo(bay2Left, eaveTopY - 24f)
        path.lineTo(bay2Left, bay2CrownY + 4f)
        path.lineTo(bay1Left, eaveBotY)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Exposed timber purlins along the projecting outer eaves
        strokePaint.color = Color.argb(mainAlpha, 58, 32, 20)
        strokePaint.strokeWidth = 3f
        for (i in 0..3) {
            val rx = bay1Left + 18f + i * 24f
            canvas.drawLine(rx, eaveBotY - 18f - i * 3f, rx + 8f, eaveBotY + 2f - i * 3f, strokePaint)
        }
        fillPaint.alpha = 255
        strokePaint.alpha = 255
    }

    /**
     * Pilot Layer D (World Space BEHIND platforms & player, over archway interior):
     * Adds warm directional sunset light spill entering the vestibule, subtle golden dusk contrast
     * harmony, and glowing Safavid hanging lanterns without obscuring foreground gameplay contrast.
     */
    fun drawPilotTransitionLightingAccent(
        canvas: Canvas,
        seamX: Float,
        groundY: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        state: TransitionEvaluationState
    ) {
        val beamAlpha = ((0.25f + 0.75f * state.corridorRevealAlpha) * 255f).toInt().coerceIn(0, 255)
        if (beamAlpha > 4) {
            // Diagonal warm golden sunset shaft streaming from open bridge into Bazaar threshold
            shaderMatrix.setScale(190f, 1f)
            shaderMatrix.postTranslate(seamX - 65f, 0f)
            sunbeamEntranceShader.setLocalMatrix(shaderMatrix)
            shaderPaint.shader = sunbeamEntranceShader
            shaderPaint.alpha = beamAlpha
            path.reset()
            path.moveTo(seamX - 65f, groundY - 210f)
            path.lineTo(seamX + 18f, groundY - 205f)
            path.lineTo(seamX + 125f, groundY)
            path.lineTo(seamX - 24f, groundY)
            path.close()
            canvas.drawPath(path, shaderPaint)
            shaderPaint.shader = null
            shaderPaint.alpha = 255
        }

        // Subtle warm twilight harmony over the interior recess only (strictly capped by MAX_BACKGROUND_WARMTH)
        val warmthAlpha = (state.lightingWarmth * 255f).toInt().coerceIn(0, 72)
        if (warmthAlpha > 2) {
            fillPaint.color = Color.argb(warmthAlpha, 212, 134, 72)
            canvas.drawRect(seamX - 24f, groundY - 205f, seamX + 94f, groundY, fillPaint)
            fillPaint.alpha = 255
        }

        // Hanging Safavid lanterns framing Bay 2 & Bay 3 vestibule (behind platforms & player)
        val visMin = seamX - 420f
        val visMax = seamX + 420f
        drawHangingLantern(
            canvas = canvas,
            x = seamX - 106f,
            topY = groundY - 212f,
            width = 28f,
            height = 44f,
            worldTime = worldTime,
            ambient = ambientEffectsEnabled,
            minVisX = visMin,
            maxVisX = visMax
        )
        drawHangingLantern(
            canvas = canvas,
            x = seamX + 20f,
            topY = groundY - 192f,
            width = 30f,
            height = 48f,
            worldTime = worldTime,
            ambient = ambientEffectsEnabled,
            minVisX = visMin,
            maxVisX = visMax
        )
    }

    private fun wrapOffset(offset: Float, period: Float): Float {
        if (period <= 0f) return 0f
        val m = offset % period
        return if (m < 0f) m + period else m
    }
}
