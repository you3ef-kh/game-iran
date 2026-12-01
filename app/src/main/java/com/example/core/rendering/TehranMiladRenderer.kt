package com.example.core.rendering

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import com.example.features.levels.UrbanPropKind
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.UrbanPropRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedicated preloaded-bitmap & zero-allocation Canvas renderer for the first Tehran stage
 * (`tehran_01`: "برج میلاد و بزرگراه تهران", theme `TEHRAN_MILAD_SKYLINE`).
 *
 * Strictly uses modular transparent sprites extracted from the Tehran asset sheet:
 * - Multi-layer parallax backdrop: late-afternoon sky, Alborz snow peaks, distant Tehran skyline,
 *   a SINGLE non-repeating Milad Tower hero landmark, and an elevated mid-ground highway viaduct.
 * - Roadway & architectural platform skins aligned 1:1 to exact collision hitboxes.
 * - Urban props (`SKY_TOWER`, `TRAFFIC_LIGHT`, `METRO_SIGN`, `CONSTRUCTION_CRANE`, `STREET_LAMP`,
 *   `APARTMENT_BLOCK`) and non-colliding roadside dressing (`trees`, `jersey_barrier`,
 *   `highway_sign_gantry`).
 * - Animated yellow Tehran taxi hazard (`taxi_hazard`) and Persian turquoise exit arch.
 */
class TehranMiladRenderer {

    private object AssetPaths {
        const val ALBORZ_MOUNTAINS = "levels/tehran/milad_highway/background/alborz_mountains.png"
        const val DISTANT_SKYLINE = "levels/tehran/milad_highway/background/distant_skyline.png"
        const val MILAD_TOWER = "levels/tehran/milad_highway/architecture/milad_tower.png"
        const val MID_HIGHWAY_VIADUCT = "levels/tehran/milad_highway/architecture/mid_highway_viaduct.png"
        const val EXIT_PORTAL = "levels/tehran/milad_highway/architecture/exit_portal.png"
        const val ROAD_ASPHALT_CAP = "levels/tehran/milad_highway/platforms/road_asphalt_cap.png"
        const val HIGHWAY_WALL_TILE = "levels/tehran/milad_highway/platforms/highway_wall_tile.png"
        const val ROOFTOP_BUILDING = "levels/tehran/milad_highway/platforms/rooftop_building.png"
        const val PEDESTRIAN_BRIDGE = "levels/tehran/milad_highway/platforms/pedestrian_bridge.png"
        const val CONSTRUCTION_LIFT = "levels/tehran/milad_highway/platforms/construction_lift.png"
        const val CITY_BUS = "levels/tehran/milad_highway/vehicles/city_bus.png"
        const val TAXI_HAZARD = "levels/tehran/milad_highway/vehicles/taxi_hazard.png"
        const val TRAFFIC_LIGHT = "levels/tehran/milad_highway/props/traffic_light.png"
        const val METRO_SIGN = "levels/tehran/milad_highway/props/metro_sign.png"
        const val CONSTRUCTION_CRANE = "levels/tehran/milad_highway/props/construction_crane.png"
        const val STREET_LAMP = "levels/tehran/milad_highway/props/street_lamp.png"
        const val APARTMENT_BLOCK = "levels/tehran/milad_highway/props/apartment_block.png"
        const val TREES = "levels/tehran/milad_highway/props/trees.png"
        const val JERSEY_BARRIER = "levels/tehran/milad_highway/props/jersey_barrier.png"
        const val HIGHWAY_SIGN_GANTRY = "levels/tehran/milad_highway/props/highway_sign_gantry.png"
    }

    private class Assets {
        var alborzMountains: Bitmap? = null
        var distantSkyline: Bitmap? = null
        var miladTower: Bitmap? = null
        var midHighwayViaduct: Bitmap? = null
        var exitPortal: Bitmap? = null
        var roadAsphaltCap: Bitmap? = null
        var highwayWallTile: Bitmap? = null
        var rooftopBuilding: Bitmap? = null
        var pedestrianBridge: Bitmap? = null
        var constructionLift: Bitmap? = null
        var cityBus: Bitmap? = null
        var taxiHazard: Bitmap? = null
        var trafficLight: Bitmap? = null
        var metroSign: Bitmap? = null
        var constructionCrane: Bitmap? = null
        var streetLamp: Bitmap? = null
        var apartmentBlock: Bitmap? = null
        var trees: Bitmap? = null
        var jerseyBarrier: Bitmap? = null
        var highwaySignGantry: Bitmap? = null
        @Volatile var loaded: Boolean = false
    }

    private val assets = Assets()
    private val loadLock = Any()

    // Reusable per-frame rendering primitives (ZERO allocations inside draw calls)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val mutedPropPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        // Subtle cool-dusk atmospheric tint for tall background buildings so foreground player/gems pop
        val cm = ColorMatrix(
            floatArrayOf(
                0.86f, 0f, 0f, 0f, 10f,
                0f, 0.87f, 0f, 0f, 12f,
                0f, 0f, 0.94f, 0f, 20f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        colorFilter = ColorMatrixColorFilter(cm)
        alpha = 225
    }
    private val skyOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val tempRect = RectF()
    private val path = Path()

    private var cachedSkyW = -1f
    private var cachedSkyH = -1f
    private var cachedSkyShader: LinearGradient? = null

    /**
     * Decodes and caches all 20 Tehran Milad Highway sprites ONCE before the render loop runs.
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

            assets.alborzMountains = decode(AssetPaths.ALBORZ_MOUNTAINS)
            assets.distantSkyline = decode(AssetPaths.DISTANT_SKYLINE)
            assets.miladTower = decode(AssetPaths.MILAD_TOWER)
            assets.midHighwayViaduct = decode(AssetPaths.MID_HIGHWAY_VIADUCT)
            assets.exitPortal = decode(AssetPaths.EXIT_PORTAL)
            assets.roadAsphaltCap = decode(AssetPaths.ROAD_ASPHALT_CAP)
            assets.highwayWallTile = decode(AssetPaths.HIGHWAY_WALL_TILE)
            assets.rooftopBuilding = decode(AssetPaths.ROOFTOP_BUILDING)
            assets.pedestrianBridge = decode(AssetPaths.PEDESTRIAN_BRIDGE)
            assets.constructionLift = decode(AssetPaths.CONSTRUCTION_LIFT)
            assets.cityBus = decode(AssetPaths.CITY_BUS)
            assets.taxiHazard = decode(AssetPaths.TAXI_HAZARD)
            assets.trafficLight = decode(AssetPaths.TRAFFIC_LIGHT)
            assets.metroSign = decode(AssetPaths.METRO_SIGN)
            assets.constructionCrane = decode(AssetPaths.CONSTRUCTION_CRANE)
            assets.streetLamp = decode(AssetPaths.STREET_LAMP)
            assets.apartmentBlock = decode(AssetPaths.APARTMENT_BLOCK)
            assets.trees = decode(AssetPaths.TREES)
            assets.jerseyBarrier = decode(AssetPaths.JERSEY_BARRIER)
            assets.highwaySignGantry = decode(AssetPaths.HIGHWAY_SIGN_GANTRY)
            assets.loaded = true
        }
    }

    fun skyColors(): Pair<Int, Int> = 0xFF283E78.toInt() to 0xFFF4B886.toInt()

    /**
     * Draws multi-stop late-afternoon sky, Alborz peaks (0.12x), distant skyline (0.20x),
     * a SINGLE non-repeating Milad Tower hero landmark (0.28x), and the mid-ground elevated
     * highway viaduct (0.42x) in screen-scaled world coordinates BEFORE camera translation.
     */
    fun drawParallaxBackdrop(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean
    ) {
        val cityBaseY = worldH - 112f

        // 0. Rich 4-stop late-afternoon Tehran sky transition (blue-violet zenith -> peach-gold horizon)
        if (cachedSkyW != viewWorldW || cachedSkyH != worldH || cachedSkyShader == null) {
            cachedSkyW = viewWorldW
            cachedSkyH = worldH
            cachedSkyShader = LinearGradient(
                0f, 0f, 0f, cityBaseY + 80f,
                intArrayOf(
                    0xFF283E78.toInt(),
                    0xFF4F669E.toInt(),
                    0xFFBD8A9E.toInt(),
                    0xFFF4B886.toInt()
                ),
                floatArrayOf(0f, 0.38f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        skyOverlayPaint.shader = cachedSkyShader
        canvas.drawRect(0f, 0f, viewWorldW, worldH + 40f, skyOverlayPaint)

        // Warm late-afternoon western sun halo
        val sunX = viewWorldW * 0.22f - cameraX * 0.02f
        val sunY = cityBaseY - 116f
        fillPaint.color = Color.argb(48, 255, 224, 158)
        canvas.drawCircle(sunX, sunY, 72f, fillPaint)
        fillPaint.color = Color.argb(120, 255, 240, 198)
        canvas.drawCircle(sunX, sunY, 34f, fillPaint)

        // Soft drifting evening clouds
        if (ambientEffectsEnabled) {
            fillPaint.color = Color.argb(40, 255, 242, 232)
            for (i in 0..3) {
                val span = viewWorldW + 240f
                val cx = ((i * 290f + worldTime * (8f + i * 1.8f) - cameraX * 0.06f) % span + span) % span - 120f
                val cy = 54f + (i % 2) * 34f
                canvas.drawCircle(cx, cy, 22f, fillPaint)
                canvas.drawCircle(cx + 22f, cy - 6f, 27f, fillPaint)
                canvas.drawCircle(cx + 46f, cy + 2f, 20f, fillPaint)
            }
        }

        // 1. Snow-Capped Alborz Mountain Range (0.12x parallax, seamless horizontal wrap)
        val mtnBmp = assets.alborzMountains
        val mtnBottomY = cityBaseY - 46f
        if (mtnBmp != null && !mtnBmp.isRecycled) {
            val tileW = 1180f
            val tileH = 122f
            val startX = wrapOffset(-(cameraX * 0.12f), tileW) - tileW
            srcRect.set(0, 0, mtnBmp.width, mtnBmp.height)
            bitmapPaint.alpha = 248
            var mx = startX
            while (mx < viewWorldW + tileW) {
                dstRect.set(mx, mtnBottomY - tileH, mx + tileW, mtnBottomY)
                canvas.drawBitmap(mtnBmp, srcRect, dstRect, bitmapPaint)
                mx += tileW
            }
        } else {
            fillPaint.color = 0xFF4F6690.toInt()
            var mx = wrapOffset(-(cameraX * 0.12f), 440f) - 440f
            while (mx < viewWorldW + 440f) {
                path.reset()
                path.moveTo(mx, mtnBottomY)
                path.lineTo(mx + 145f, mtnBottomY - 105f)
                path.lineTo(mx + 290f, mtnBottomY - 62f)
                path.lineTo(mx + 440f, mtnBottomY - 112f)
                path.lineTo(mx + 440f, mtnBottomY)
                path.close()
                canvas.drawPath(path, fillPaint)
                mx += 440f
            }
        }
        // Foothill atmospheric fill down behind skyline & viaduct
        fillPaint.color = 0xFF5D789E.toInt()
        canvas.drawRect(0f, mtnBottomY - 14f, viewWorldW, worldH + 40f, fillPaint)

        // 2. Distant Tehran Skyline Silhouette (0.20x parallax, seamless horizontal wrap)
        val skyBmp = assets.distantSkyline
        if (skyBmp != null && !skyBmp.isRecycled) {
            val tileW = 1080f
            val tileH = 116f
            val startX = wrapOffset(-(cameraX * 0.20f), tileW) - tileW
            srcRect.set(0, 0, skyBmp.width, skyBmp.height)
            bitmapPaint.alpha = 240
            var sx = startX
            while (sx < viewWorldW + tileW) {
                dstRect.set(sx, cityBaseY - tileH, sx + tileW, cityBaseY)
                canvas.drawBitmap(skyBmp, srcRect, dstRect, bitmapPaint)
                sx += tileW
            }
        }
        // Subtle green urban treeline base behind highway viaduct
        fillPaint.color = 0xFF3E6A42.toInt()
        canvas.drawRect(0f, cityBaseY - 4f, viewWorldW, worldH + 40f, fillPaint)

        // 3. SINGLE Hero Milad Tower Landmark (0.28x parallax — NEVER tiled or repeated!)
        val miladBmp = assets.miladTower
        val towerCenterX = 685f - cameraX * 0.28f
        val towerBottomY = cityBaseY + 4f
        val towerH = 388f
        val towerW = if (miladBmp != null && miladBmp.height > 0) {
            towerH * (miladBmp.width.toFloat() / miladBmp.height.toFloat())
        } else {
            98f
        }
        if (towerCenterX + towerW * 0.6f >= -40f && towerCenterX - towerW * 0.6f <= viewWorldW + 40f) {
            val towerTopY = towerBottomY - towerH
            if (miladBmp != null && !miladBmp.isRecycled) {
                srcRect.set(0, 0, miladBmp.width, miladBmp.height)
                dstRect.set(towerCenterX - towerW * 0.5f, towerTopY, towerCenterX + towerW * 0.5f, towerBottomY)
                bitmapPaint.alpha = 255
                canvas.drawBitmap(miladBmp, srcRect, dstRect, bitmapPaint)
            } else {
                // Clean vector fallback for headless JVM / Robolectric tests
                fillPaint.color = 0xFFCBD5E1.toInt()
                canvas.drawRect(towerCenterX - 11f, towerTopY + 135f, towerCenterX + 11f, towerBottomY, fillPaint)
                fillPaint.color = 0xFF2B4C7E.toInt()
                canvas.drawOval(towerCenterX - 36f, towerTopY + 90f, towerCenterX + 36f, towerTopY + 140f, fillPaint)
                canvas.drawRect(towerCenterX - 2.5f, towerTopY, towerCenterX + 2.5f, towerTopY + 95f, fillPaint)
            }
            if (ambientEffectsEnabled) {
                val beaconAlpha = (125 + sin((worldTime * 3.8f).toDouble()).toFloat() * 115f).toInt().coerceIn(20, 240)
                fillPaint.color = Color.argb(beaconAlpha, 255, 72, 72)
                canvas.drawCircle(towerCenterX, towerTopY + 4f, 6.5f, fillPaint)
                fillPaint.color = Color.argb(230, 255, 220, 220)
                canvas.drawCircle(towerCenterX, towerTopY + 4f, 2.2f, fillPaint)
            }
        }

        // 4. Mid-Ground Elevated Highway Viaduct (0.42x parallax)
        val viaductBmp = assets.midHighwayViaduct
        val viaductBottomY = worldH + 12f
        if (viaductBmp != null && !viaductBmp.isRecycled) {
            val tileW = 440f
            val tileH = tileW * (viaductBmp.height.toFloat() / viaductBmp.width.toFloat())
            val startX = wrapOffset(-(cameraX * 0.42f), tileW) - tileW
            srcRect.set(0, 0, viaductBmp.width, viaductBmp.height)
            bitmapPaint.alpha = 230
            var vx = startX
            while (vx < viewWorldW + tileW) {
                dstRect.set(vx, viaductBottomY - tileH, vx + tileW, viaductBottomY)
                canvas.drawBitmap(viaductBmp, srcRect, dstRect, bitmapPaint)
                vx += tileW
            }
        } else {
            fillPaint.color = 0xFF5A626E.toInt()
            canvas.drawRect(0f, viaductBottomY - 125f, viewWorldW, viaductBottomY, fillPaint)
        }

        // Gentle warm dusk atmospheric separation veil over lower horizon
        fillPaint.color = Color.argb(30, 244, 184, 134)
        canvas.drawRect(0f, cityBaseY - 20f, viewWorldW, worldH + 40f, fillPaint)
    }

    /**
     * Draws non-colliding roadside props (park trees, concrete Jersey barriers, highway overhead
     * Tehran/Karaj sign gantry) behind interactive `urbanProps` and foreground platforms.
     */
    fun drawWorldEnvironmentBehindPlatforms(
        canvas: Canvas,
        cameraX: Float,
        viewWorldW: Float
    ) {
        val minVisX = cameraX - 240f
        val maxVisX = cameraX + viewWorldW + 240f

        // Left highway shoulder on p1 (x=0..340, y=430) behind Arash spawn (x=48)
        drawRoadsideProp(canvas, assets.trees, x = -22f, bottomY = 433f, width = 118f, height = 112f, minVisX = minVisX, maxVisX = maxVisX)
        drawRoadsideProp(canvas, assets.jerseyBarrier, x = 222f, bottomY = 432f, width = 66f, height = 34f, minVisX = minVisX, maxVisX = maxVisX)

        // End highway section on p6_end (x=1560..1980, y=360) framing taxi lane & exit arch
        drawRoadsideProp(canvas, assets.highwaySignGantry, x = 1574f, bottomY = 362f, width = 238f, height = 80f, minVisX = minVisX, maxVisX = maxVisX)
        drawRoadsideProp(canvas, assets.jerseyBarrier, x = 1664f, bottomY = 362f, width = 68f, height = 35f, minVisX = minVisX, maxVisX = maxVisX)
        drawRoadsideProp(canvas, assets.trees, x = 1798f, bottomY = 363f, width = 104f, height = 99f, minVisX = minVisX, maxVisX = maxVisX)
    }

    /**
     * Draws interactive-layer background city props defined in `tehran_01.urbanProps`.
     */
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
            UrbanPropKind.SKY_TOWER -> {
                val bmp = assets.apartmentBlock
                if (bmp != null && !bmp.isRecycled) {
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    // High-rise city tower (never Milad!) with calm dusk atmospheric tint
                    val drawW = maxOf(w + 18f, h * (bmp.width.toFloat() / bmp.height.toFloat()) * 0.68f)
                    dstRect.set(x - (drawW - w) * 0.5f, y, x + w + (drawW - w) * 0.5f, y + h)
                    canvas.drawBitmap(bmp, srcRect, dstRect, mutedPropPaint)
                    true
                } else false
            }

            UrbanPropKind.APARTMENT_BLOCK -> {
                val bmp = assets.apartmentBlock
                if (bmp != null && !bmp.isRecycled) {
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    val drawW = h * (bmp.width.toFloat() / bmp.height.toFloat())
                    val cx = x + w * 0.5f
                    dstRect.set(cx - drawW * 0.5f, y, cx + drawW * 0.5f, y + h)
                    canvas.drawBitmap(bmp, srcRect, dstRect, mutedPropPaint)
                    true
                } else false
            }

            UrbanPropKind.TRAFFIC_LIGHT -> {
                val bmp = assets.trafficLight
                if (bmp != null && !bmp.isRecycled) {
                    val drawW = h * (bmp.width.toFloat() / bmp.height.toFloat())
                    val cx = x + w * 0.5f
                    val left = cx - drawW * 0.5f
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    dstRect.set(left, y, left + drawW, y + h)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)

                    // Synced 4.5s signal glow overlay on the active lens
                    val cycle = (worldTime % 4.5f)
                    val glowY = when {
                        cycle < 1.8f -> y + h * 0.125f
                        cycle <= 2.5f -> y + h * 0.25f
                        else -> y + h * 0.375f
                    }
                    val glowCol = when {
                        cycle < 1.8f -> Color.argb(115, 255, 72, 72)
                        cycle <= 2.5f -> Color.argb(120, 255, 210, 65)
                        else -> Color.argb(115, 58, 224, 155)
                    }
                    fillPaint.color = glowCol
                    canvas.drawCircle(cx, glowY, 10.5f, fillPaint)
                    true
                } else false
            }

            UrbanPropKind.METRO_SIGN -> {
                val bmp = assets.metroSign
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

            UrbanPropKind.CONSTRUCTION_CRANE -> {
                val bmp = assets.constructionCrane
                if (bmp != null && !bmp.isRecycled) {
                    // Crane mast base anchoring down to rooftop/construction level (`y + h`)
                    val mastX = x + w * 0.72f
                    fillPaint.color = 0xFFD99A18.toInt()
                    canvas.drawRect(mastX - 6f, y + 70f, mastX + 6f, y + h, fillPaint)
                    strokePaint.color = 0xFF282012.toInt()
                    strokePaint.strokeWidth = 1.6f
                    canvas.drawRect(mastX - 6f, y + 70f, mastX + 6f, y + h, strokePaint)

                    val boomH = 152f
                    val boomW = boomH * (bmp.width.toFloat() / bmp.height.toFloat())
                    val right = x + w + 26f
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    dstRect.set(right - boomW, y - 4f, right, y - 4f + boomH)
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
                    true
                } else false
            }

            UrbanPropKind.STREET_LAMP -> {
                val bmp = assets.streetLamp
                if (bmp != null && !bmp.isRecycled) {
                    val drawW = h * (bmp.width.toFloat() / bmp.height.toFloat())
                    srcRect.set(0, 0, bmp.width, bmp.height)
                    dstRect.set(x - 6f, y, x - 6f + drawW, y + h)
                    if (ambientEffectsEnabled) {
                        val pulse = 1f + sin((worldTime * 2.8f + x * 0.02f).toDouble()).toFloat() * 0.07f
                        fillPaint.color = Color.argb(54, 255, 224, 128)
                        canvas.drawCircle(x - 6f + drawW * 0.74f, y + h * 0.12f, 22f * pulse, fillPaint)
                    }
                    bitmapPaint.alpha = 255
                    canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
                    true
                } else false
            }

            else -> false
        }
    }

    /**
     * Renders `tehran_01` platforms with exact 1:1 collision surface alignment.
     */
    fun drawPlatform(canvas: Canvas, p: PlatformRuntime, worldTime: Float): Boolean {
        return when (p.def.visualStyle) {
            "urban_road" -> {
                drawUrbanRoadPlatform(canvas, p)
                true
            }
            "city_bus" -> {
                drawCityBusPlatform(canvas, p)
                true
            }
            "rooftop" -> {
                drawRooftopBuildingPlatform(canvas, p)
                true
            }
            "construction_lift" -> {
                drawConstructionLiftPlatform(canvas, p)
                true
            }
            "pedestrian_bridge" -> {
                drawPedestrianBridgePlatform(canvas, p)
                true
            }
            else -> false
        }
    }

    private fun drawUrbanRoadPlatform(canvas: Canvas, p: PlatformRuntime) {
        val wallBmp = assets.highwayWallTile
        val capBmp = assets.roadAsphaltCap
        val capH = 52f
        val bodyTop = p.y + 42f

        if (wallBmp != null && !wallBmp.isRecycled) {
            val sliceW = 180f
            val sliceH = 84f
            bitmapPaint.alpha = 255
            var wy = bodyTop
            while (wy < p.y + p.height - 0.5f) {
                val segH = minOf(sliceH, p.y + p.height - wy)
                val srcH = ((segH / sliceH) * wallBmp.height).toInt().coerceIn(1, wallBmp.height)
                var wx = p.x
                while (wx < p.x + p.width - 0.5f) {
                    val segW = minOf(sliceW, p.x + p.width - wx)
                    val srcW = ((segW / sliceW) * wallBmp.width).toInt().coerceIn(1, wallBmp.width)
                    srcRect.set(0, 0, srcW, srcH)
                    dstRect.set(wx, wy, wx + segW, wy + segH)
                    canvas.drawBitmap(wallBmp, srcRect, dstRect, bitmapPaint)
                    wx += segW
                }
                wy += segH
            }
        } else {
            fillPaint.color = 0xFF706B68.toInt()
            canvas.drawRect(p.x, bodyTop, p.x + p.width, p.y + p.height, fillPaint)
        }

        if (capBmp != null && !capBmp.isRecycled) {
            val sliceW = 176f
            bitmapPaint.alpha = 255
            var dx = p.x
            while (dx < p.x + p.width - 0.5f) {
                val segW = minOf(sliceW, p.x + p.width - dx)
                val srcW = ((segW / sliceW) * capBmp.width).toInt().coerceIn(1, capBmp.width)
                srcRect.set(0, 0, srcW, capBmp.height)
                dstRect.set(dx, p.y - 2f, dx + segW, p.y + capH)
                canvas.drawBitmap(capBmp, srcRect, dstRect, bitmapPaint)
                dx += segW
            }
        } else {
            fillPaint.color = 0xFF2B303A.toInt()
            canvas.drawRect(p.x, p.y, p.x + p.width, p.y + capH, fillPaint)
            fillPaint.color = 0xFFFFCA3A.toInt()
            var lx = p.x + 16f
            while (lx < p.x + p.width - 24f) {
                canvas.drawRect(lx, p.y + 18f, lx + 20f, p.y + 22f, fillPaint)
                lx += 38f
            }
        }
    }

    private fun drawCityBusPlatform(canvas: Canvas, p: PlatformRuntime) {
        val busBmp = assets.cityBus
        val facingRight = p.vx >= -1f
        if (busBmp != null && !busBmp.isRecycled) {
            val cx = p.x + p.width * 0.5f
            val cy = p.y + p.height * 0.5f
            canvas.save()
            if (!facingRight) {
                canvas.scale(-1f, 1f, cx, cy)
            }
            srcRect.set(0, 0, busBmp.width, busBmp.height)
            // Keep roof aligned to `p.y` (-2f for AC bulge) and bottom tires right at `p.y + p.height`
            dstRect.set(p.x - 2f, p.y - 2f, p.x + p.width + 2f, p.y + p.height)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(busBmp, srcRect, dstRect, bitmapPaint)

            // Subtle wheel rotation shimmer driven by platform position
            val wheelAngle = p.x * 2.2f
            strokePaint.color = Color.argb(120, 220, 232, 245)
            strokePaint.strokeWidth = 1.4f
            val wheelY = p.y + p.height - 6.5f
            val w1x = p.x + p.width * 0.22f
            val w2x = p.x + p.width * 0.77f
            val dx = cos(Math.toRadians(wheelAngle.toDouble())).toFloat() * 4.2f
            val dy = sin(Math.toRadians(wheelAngle.toDouble())).toFloat() * 4.2f
            canvas.drawLine(w1x - dx, wheelY - dy, w1x + dx, wheelY + dy, strokePaint)
            canvas.drawLine(w2x - dx, wheelY - dy, w2x + dx, wheelY + dy, strokePaint)
            canvas.restore()
        } else {
            tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height - 5f)
            fillPaint.color = 0xFF1D63B8.toInt()
            canvas.drawRoundRect(tempRect, 7f, 7f, fillPaint)
            fillPaint.color = 0xFFE63946.toInt()
            canvas.drawRect(p.x + 4f, p.y + p.height * 0.48f, p.x + p.width - 4f, p.y + p.height * 0.62f, fillPaint)
        }
    }

    private fun drawRooftopBuildingPlatform(canvas: Canvas, p: PlatformRuntime) {
        val roofBmp = assets.rooftopBuilding
        if (roofBmp != null && !roofBmp.isRecycled) {
            // Sheet top 23.6% of rooftop_building.png is AC units; cornice walkable roof begins at ~0.236f
            val totalH = p.width * (roofBmp.height.toFloat() / roofBmp.width.toFloat())
            val acRise = totalH * 0.236f
            val bmpBottom = p.y - acRise + totalH

            // Solid warm concrete lower facade if platform extends below bitmap height
            if (bmpBottom < p.y + p.height) {
                fillPaint.color = 0xFFC59B76.toInt()
                canvas.drawRect(p.x + 2f, bmpBottom - 8f, p.x + p.width - 2f, p.y + p.height, fillPaint)
                strokePaint.color = 0xFF282018.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawRect(p.x + 2f, bmpBottom - 8f, p.x + p.width - 2f, p.y + p.height, strokePaint)
            }

            srcRect.set(0, 0, roofBmp.width, roofBmp.height)
            dstRect.set(p.x - 4f, p.y - acRise, p.x + p.width + 4f, bmpBottom)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(roofBmp, srcRect, dstRect, bitmapPaint)
        } else {
            tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
            fillPaint.color = 0xFFC59B76.toInt()
            canvas.drawRoundRect(tempRect, 5f, 5f, fillPaint)
            fillPaint.color = 0xFFE0BA92.toInt()
            canvas.drawRect(p.x, p.y, p.x + p.width, p.y + 12f, fillPaint)
        }
    }

    private fun drawConstructionLiftPlatform(canvas: Canvas, p: PlatformRuntime) {
        // Draw twin steel hoist cables upward cleanly toward overhead crane boom (`y = 186f`)
        val leftCableX = p.x + p.width * 0.24f
        val rightCableX = p.x + p.width * 0.76f
        val anchorTopY = minOf(186f, p.y - 36f)
        strokePaint.color = 0xFF2C343C.toInt()
        strokePaint.strokeWidth = 2.6f
        canvas.drawLine(leftCableX, anchorTopY, leftCableX, p.y + 4f, strokePaint)
        canvas.drawLine(rightCableX, anchorTopY, rightCableX, p.y + 4f, strokePaint)

        val liftBmp = assets.constructionLift
        if (liftBmp != null && !liftBmp.isRecycled) {
            // Bottom ~43% of construction_lift.png is the hazard-striped yellow deck; above is safety rail
            val deckH = p.height
            val totalH = deckH / 0.43f
            val topY = p.y - (totalH - deckH)
            srcRect.set(0, 0, liftBmp.width, liftBmp.height)
            dstRect.set(p.x - 2f, topY, p.x + p.width + 2f, p.y + p.height)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(liftBmp, srcRect, dstRect, bitmapPaint)
        } else {
            tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
            fillPaint.color = 0xFFFFB703.toInt()
            canvas.drawRoundRect(tempRect, 4f, 4f, fillPaint)
            strokePaint.color = 0xFF18252D.toInt()
            strokePaint.strokeWidth = 2f
            canvas.drawRoundRect(tempRect, 4f, 4f, strokePaint)
        }
    }

    private fun drawPedestrianBridgePlatform(canvas: Canvas, p: PlatformRuntime) {
        val bridgeBmp = assets.pedestrianBridge
        if (bridgeBmp != null && !bridgeBmp.isRecycled) {
            // Sheet rows: 0..29.6% = blue X-braced guardrail, 29.6%..57.4% = walkable steel girder, 57.4%..100% = piers
            val girderH = p.height
            val totalH = girderH / 0.278f
            val railH = totalH * 0.296f
            val topY = p.y - railH
            val botY = topY + totalH
            srcRect.set(0, 0, bridgeBmp.width, bridgeBmp.height)
            dstRect.set(p.x - 4f, topY, p.x + p.width + 4f, botY)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(bridgeBmp, srcRect, dstRect, bitmapPaint)
        } else {
            tempRect.set(p.x, p.y, p.x + p.width, p.y + p.height)
            fillPaint.color = 0xFF3B5A7A.toInt()
            canvas.drawRoundRect(tempRect, 4f, 4f, fillPaint)
            fillPaint.color = 0xFF48CAE4.toInt()
            canvas.drawRect(p.x + 2f, p.y, p.x + p.width - 2f, p.y + 6f, fillPaint)
        }
    }

    /**
     * Draws the animated yellow Iranian taxi hazard (`t_taxi`) with smooth horizontal direction flip.
     */
    fun drawMovingHazard(
        canvas: Canvas,
        t: TrapRuntime,
        drawX: Float,
        ambientEffectsEnabled: Boolean
    ): Boolean {
        if (t.def.visualStyle != "taxi_hazard") return false
        val facingRight = if (t.def.moveDx != 0f) {
            val period = if (t.def.cycleSec > 0f) t.def.cycleSec else 2.6f
            cos((t.stateTimer * (2f * Math.PI.toFloat() / period)).toDouble()) * t.def.moveDx >= 0.0
        } else true

        val taxiBmp = assets.taxiHazard
        if (taxiBmp != null && !taxiBmp.isRecycled) {
            val cx = drawX + t.width * 0.5f
            val cy = t.y + t.height * 0.5f
            canvas.save()
            if (!facingRight) {
                canvas.scale(-1f, 1f, cx, cy)
            }
            if (ambientEffectsEnabled) {
                fillPaint.color = Color.argb(46, 255, 224, 118)
                path.reset()
                path.moveTo(drawX + t.width - 2f, t.y + t.height * 0.54f)
                path.lineTo(drawX + t.width + 36f, t.y + t.height * 0.25f)
                path.lineTo(drawX + t.width + 36f, t.y + t.height + 2f)
                path.close()
                canvas.drawPath(path, fillPaint)
            }
            srcRect.set(0, 0, taxiBmp.width, taxiBmp.height)
            dstRect.set(drawX - 4f, t.y - 3f, drawX + t.width + 4f, t.y + t.height)
            bitmapPaint.alpha = 255
            canvas.drawBitmap(taxiBmp, srcRect, dstRect, bitmapPaint)
            canvas.restore()
            return true
        }
        return false
    }

    /**
     * Draws the Persian turquoise tile exit portal arch (`exit_portal.png`) centered around
     * the level's exact exit bounds.
     */
    fun drawExitPortal(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        pulsePhase: Float
    ): Boolean {
        val portalBmp = assets.exitPortal ?: return false
        if (portalBmp.isRecycled) return false

        val pulse = 1f + sin(pulsePhase.toDouble()).toFloat() * 0.06f
        val cx = x + width * 0.5f
        val cy = y + height * 0.5f
        val drawH = height + 10f
        val drawW = drawH * (portalBmp.width.toFloat() / portalBmp.height.toFloat())

        // Soft glowing turquoise beacon aura behind the arch
        fillPaint.color = Color.argb(72, 0, 229, 255)
        canvas.drawCircle(cx, cy + 2f, width * 0.62f * pulse, fillPaint)

        srcRect.set(0, 0, portalBmp.width, portalBmp.height)
        dstRect.set(cx - drawW * 0.5f, y + height - drawH + 2f, cx + drawW * 0.5f, y + height + 2f)
        bitmapPaint.alpha = 255
        canvas.drawBitmap(portalBmp, srcRect, dstRect, bitmapPaint)
        return true
    }

    private fun drawRoadsideProp(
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

    private fun wrapOffset(offset: Float, period: Float): Float {
        if (period <= 0f) return 0f
        val m = offset % period
        return if (m < 0f) m + period else m
    }
}
