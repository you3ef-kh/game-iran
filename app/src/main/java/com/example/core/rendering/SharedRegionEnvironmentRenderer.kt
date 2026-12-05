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
import com.example.features.levels.StageVisualTheme
import com.example.features.regions.RegionId
import com.example.features.regionsession.ActiveSegmentRenderSlice
import kotlin.math.floor

/**
 * Region-level continuous backdrop definition used by [SharedRegionEnvironmentRenderer] so outdoor
 * segments inside a Region Adventure Session share one unified sky and compatible distant horizon
 * anchored strictly to global Region parallax coordinates rather than per-slice local offsets.
 */
data class RegionEnvironmentProfile(
    val regionId: RegionId,
    val skyAssetPath: String,
    val distantAssetPath: String,
    val fallbackSkyTopColor: Int,
    val fallbackSkyBottomColor: Int,
    val skyParallaxFactor: Float = 0.03f,
    val distantParallaxFactor: Float = 0.14f,
    val baseHorizonY: Float = 318f,
    val horizonVerticalParallaxSpan: Float = 30f
)

/**
 * Pre-allocated mutable evaluation state filled in-place once per frame before any segment draw
 * loops execute. Contains pure geometric values so both rendering and JVM unit tests can validate
 * continuous sky/horizon invariants without needing a live Surface.
 */
class SharedRegionEnvironmentEvaluation {
    var isSharedEnvironmentActive: Boolean = false
    var regionId: RegionId? = null
    var shouldRenderSharedSky: Boolean = false
    var shouldRenderSharedDistant: Boolean = false
    var fullIndoorEnclosed: Boolean = false
    var globalCameraX: Float = 0f
    var globalCameraY: Float = 0f
    var skyParallaxOffsetX: Float = 0f
    var distantParallaxOffsetX: Float = 0f
    var sharedHorizonY: Float = 318f
    var fallbackSkyTopColor: Int = DEFAULT_SKY_TOP
    var fallbackSkyBottomColor: Int = DEFAULT_SKY_BOTTOM

    fun reset() {
        isSharedEnvironmentActive = false
        regionId = null
        shouldRenderSharedSky = false
        shouldRenderSharedDistant = false
        fullIndoorEnclosed = false
        globalCameraX = 0f
        globalCameraY = 0f
        skyParallaxOffsetX = 0f
        distantParallaxOffsetX = 0f
        sharedHorizonY = 318f
        fallbackSkyTopColor = DEFAULT_SKY_TOP
        fallbackSkyBottomColor = DEFAULT_SKY_BOTTOM
    }

    companion object {
        const val DEFAULT_SKY_TOP = 0xFF42679E.toInt()
        const val DEFAULT_SKY_BOTTOM = 0xFFF6A564.toInt()
    }
}

/**
 * Renders the continuous region-wide shared sky and compatible distant mountain/foliage horizon
 * ONCE per frame across the entire viewport before individual segment layers render.
 *
 * Also owns the single synchronized bitmap cache for shared region assets so segment renderers
 * (such as [SiOSePolRenderer]) reuse the exact same decoded `Bitmap` instances with zero duplicate
 * allocations or image decoding.
 */
class SharedRegionEnvironmentRenderer {

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val fallbackPath = Path()

    fun preload(context: Context) {
        obtainSharedSky(context)
        obtainSharedDistantLandscape(context)
    }

    /**
     * Draws Layer A (Region-Level Sky): renders the shared Isfahan sunset sky ONCE across the full
     * viewport width `[0 .. viewWorldW]` using strictly global Region parallax (`globalCameraX * 0.03f`),
     * completely independent of segment slice boundaries. Alternating mirrored tiles eliminate
     * horizontal repeat seams over arbitrary travel distances.
     */
    fun drawSharedRegionSky(
        canvas: Canvas,
        eval: SharedRegionEnvironmentEvaluation,
        viewWorldW: Float,
        viewportWorldH: Float
    ) {
        if (!eval.shouldRenderSharedSky) return

        val skyBmp = sharedSkyBitmap
        if (skyBmp != null && !skyBmp.isRecycled) {
            val skyAspect = skyBmp.width.toFloat() / skyBmp.height.toFloat()
            val skyDrawH = maxOf(viewportWorldH, eval.sharedHorizonY + 215f)
            val skyDrawW = (skyDrawH * skyAspect).coerceAtLeast(1f)
            val shift = eval.skyParallaxOffsetX
            val firstTileIdx = floor((-shift / skyDrawW).toDouble()).toInt()
            val startScreenX = firstTileIdx * skyDrawW + shift

            srcRect.set(0, 0, skyBmp.width, skyBmp.height)
            bitmapPaint.alpha = 255
            var tileOffset = 0
            var tx = startScreenX
            while (tx < viewWorldW + 2f) {
                val worldTileIdx = firstTileIdx + tileOffset
                val mirrored = ((worldTileIdx % 2) + 2) % 2 == 1
                val left = tx
                val right = tx + skyDrawW + 1f
                if (mirrored) {
                    val s = canvas.save()
                    canvas.scale(-1f, 1f, (left + right) * 0.5f, 0f)
                    dstRect.set(left, 0f, right, skyDrawH)
                    canvas.drawBitmap(skyBmp, srcRect, dstRect, bitmapPaint)
                    canvas.restoreToCount(s)
                } else {
                    dstRect.set(left, 0f, right, skyDrawH)
                    canvas.drawBitmap(skyBmp, srcRect, dstRect, bitmapPaint)
                }
                tx += skyDrawW
                tileOffset++
            }
        } else {
            val sunX = viewWorldW * 0.24f + eval.skyParallaxOffsetX * 0.65f
            val sunY = eval.sharedHorizonY - 58f
            fillPaint.color = Color.argb(65, 255, 232, 165)
            canvas.drawCircle(sunX, sunY, 64f, fillPaint)
            fillPaint.color = Color.argb(165, 255, 244, 200)
            canvas.drawCircle(sunX, sunY, 34f, fillPaint)
        }
    }

    /**
     * Draws Layer A (Region-Level Outdoor Distant Horizon): renders the shared Zagros mountain
     * range and riverside cypress/foliage horizon ONCE across compatible outdoor viewport space,
     * anchored strictly to global Region parallax (`globalCameraX * 0.14f`) and `eval.sharedHorizonY`.
     * Enclosed indoor segments (like `isfahan_05`) draw opaque ceiling/vault architecture over this
     * layer during their segment pass or progressive occlusion pass.
     */
    fun drawSharedOutdoorDistantHorizon(
        canvas: Canvas,
        eval: SharedRegionEnvironmentEvaluation,
        viewWorldW: Float
    ) {
        if (!eval.shouldRenderSharedDistant) return

        val horizonBottomY = eval.sharedHorizonY + 34f
        val landscapeBmp = sharedDistantBitmap
        if (landscapeBmp != null && !landscapeBmp.isRecycled) {
            val tileW = 860f
            val tileH = tileW * (landscapeBmp.height.toFloat() / landscapeBmp.width.toFloat())
            val shift = eval.distantParallaxOffsetX
            val firstTileIdx = floor((-shift / tileW).toDouble()).toInt()
            val startScreenX = firstTileIdx * tileW + shift

            srcRect.set(0, 0, landscapeBmp.width, landscapeBmp.height)
            bitmapPaint.alpha = 255
            var tileOffset = 0
            var lx = startScreenX
            while (lx < viewWorldW + 2f) {
                val worldTileIdx = firstTileIdx + tileOffset
                val mirrored = ((worldTileIdx % 2) + 2) % 2 == 1
                val left = lx
                val right = lx + tileW + 1f
                if (mirrored) {
                    val s = canvas.save()
                    canvas.scale(-1f, 1f, (left + right) * 0.5f, 0f)
                    dstRect.set(left, horizonBottomY - tileH, right, horizonBottomY)
                    canvas.drawBitmap(landscapeBmp, srcRect, dstRect, bitmapPaint)
                    canvas.restoreToCount(s)
                } else {
                    dstRect.set(left, horizonBottomY - tileH, right, horizonBottomY)
                    canvas.drawBitmap(landscapeBmp, srcRect, dstRect, bitmapPaint)
                }
                lx += tileW
                tileOffset++
            }
        } else {
            val tileW = 440f
            val shift = eval.distantParallaxOffsetX
            val firstTileIdx = floor((-shift / tileW).toDouble()).toInt()
            var mx = firstTileIdx * tileW + shift
            fillPaint.color = 0xFF8C6B78.toInt()
            while (mx < viewWorldW + tileW) {
                fallbackPath.reset()
                fallbackPath.moveTo(mx, horizonBottomY)
                fallbackPath.lineTo(mx + 140f, horizonBottomY - 92f)
                fallbackPath.lineTo(mx + 290f, horizonBottomY - 56f)
                fallbackPath.lineTo(mx + tileW, horizonBottomY - 106f)
                fallbackPath.lineTo(mx + tileW, horizonBottomY)
                fallbackPath.close()
                canvas.drawPath(fallbackPath, fillPaint)
                mx += tileW
            }
        }
    }

    companion object {
        private const val ISFAHAN_SKY_PATH = "levels/isfahan/sio_se_pol/background/sky.png"
        private const val ISFAHAN_DISTANT_PATH = "levels/isfahan/sio_se_pol/background/distant_landscape.png"

        private val ISFAHAN_PROFILE = RegionEnvironmentProfile(
            regionId = RegionId.ISFAHAN,
            skyAssetPath = ISFAHAN_SKY_PATH,
            distantAssetPath = ISFAHAN_DISTANT_PATH,
            fallbackSkyTopColor = SharedRegionEnvironmentEvaluation.DEFAULT_SKY_TOP,
            fallbackSkyBottomColor = SharedRegionEnvironmentEvaluation.DEFAULT_SKY_BOTTOM,
            skyParallaxFactor = 0.03f,
            distantParallaxFactor = 0.14f,
            baseHorizonY = 316f,
            horizonVerticalParallaxSpan = 28f
        )

        private val bitmapLoadLock = Any()
        @Volatile private var sharedSkyBitmap: Bitmap? = null
        @Volatile private var sharedDistantBitmap: Bitmap? = null
        @Volatile private var attemptedSkyDecode: Boolean = false
        @Volatile private var attemptedDistantDecode: Boolean = false

        fun obtainSharedSky(context: Context): Bitmap? {
            val existing = sharedSkyBitmap
            if (existing != null && !existing.isRecycled) return existing
            if (attemptedSkyDecode && existing == null) return null
            synchronized(bitmapLoadLock) {
                val again = sharedSkyBitmap
                if (again != null && !again.isRecycled) return again
                attemptedSkyDecode = true
                sharedSkyBitmap = decodeAssetBitmap(context.applicationContext, ISFAHAN_SKY_PATH)
                return sharedSkyBitmap
            }
        }

        fun obtainSharedDistantLandscape(context: Context): Bitmap? {
            val existing = sharedDistantBitmap
            if (existing != null && !existing.isRecycled) return existing
            if (attemptedDistantDecode && existing == null) return null
            synchronized(bitmapLoadLock) {
                val again = sharedDistantBitmap
                if (again != null && !again.isRecycled) return again
                attemptedDistantDecode = true
                sharedDistantBitmap = decodeAssetBitmap(context.applicationContext, ISFAHAN_DISTANT_PATH)
                return sharedDistantBitmap
            }
        }

        private fun decodeAssetBitmap(context: Context, assetPath: String): Bitmap? = runCatching {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inScaled = false
            }
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        }.getOrNull()

        fun profileForRegion(regionId: RegionId): RegionEnvironmentProfile? = when (regionId) {
            RegionId.ISFAHAN -> ISFAHAN_PROFILE
            else -> null
        }

        fun isCompatibleOutdoorDistantSegment(theme: StageVisualTheme): Boolean = when (theme) {
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN,
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER,
            StageVisualTheme.ISFAHAN_SIO_SE_POL,
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> true
            else -> false
        }

        fun computeSharedHorizonY(
            globalCameraY: Float,
            totalWorldHeight: Float,
            viewportWorldH: Float,
            profile: RegionEnvironmentProfile
        ): Float {
            val camSpanY = (totalWorldHeight - viewportWorldH).coerceAtLeast(1f)
            val normRemaining = ((camSpanY - globalCameraY) / camSpanY).coerceIn(0f, 1f)
            return profile.baseHorizonY + normRemaining * profile.horizonVerticalParallaxSpan
        }

        /**
         * Pure zero-allocation evaluation of the Region-wide continuous sky & distant horizon state.
         * Parallax offsets depend STRICTLY on global Region coordinates (`globalCameraX`,
         * `globalCameraY`) so loading, overlapping, or unloading segments never causes sky jumps.
         */
        fun evaluateInto(
            regionId: RegionId,
            activeSegmentSlices: List<ActiveSegmentRenderSlice>,
            globalCameraX: Float,
            globalCameraY: Float,
            totalWorldHeight: Float,
            viewportWorldH: Float,
            transitionState: TransitionEvaluationState?,
            out: SharedRegionEnvironmentEvaluation
        ): SharedRegionEnvironmentEvaluation {
            val profile = profileForRegion(regionId)
            if (profile == null || activeSegmentSlices.isEmpty()) {
                out.reset()
                return out
            }

            var allEnclosedIndoor = true
            var hasCompatibleOutdoor = false
            for (i in activeSegmentSlices.indices) {
                val theme = activeSegmentSlices[i].visualTheme
                if (theme != StageVisualTheme.ISFAHAN_BAZAAR_ARCHES) {
                    allEnclosedIndoor = false
                }
                if (isCompatibleOutdoorDistantSegment(theme)) {
                    hasCompatibleOutdoor = true
                }
            }

            // Even when [isfahan_04, isfahan_05] are both active, once the Bazaar roof reaches
            // 100% full-viewport enclosure at the end of the pilot zone (roofOcclusionProgress >= 1f),
            // outdoor sky/horizon draw passes are cleanly occluded and can be skipped cleanly.
            val fullyOccludedByPilotRoof = transitionState != null &&
                transitionState.isPilotActive &&
                transitionState.roofOcclusionProgress >= 0.999f

            val skipOutdoorPass = allEnclosedIndoor || fullyOccludedByPilotRoof

            out.isSharedEnvironmentActive = true
            out.regionId = regionId
            out.fullIndoorEnclosed = allEnclosedIndoor
            out.shouldRenderSharedSky = !skipOutdoorPass
            out.shouldRenderSharedDistant = !skipOutdoorPass && hasCompatibleOutdoor
            out.globalCameraX = globalCameraX
            out.globalCameraY = globalCameraY
            out.skyParallaxOffsetX = -(globalCameraX * profile.skyParallaxFactor)
            out.distantParallaxOffsetX = -(globalCameraX * profile.distantParallaxFactor)
            out.sharedHorizonY = computeSharedHorizonY(
                globalCameraY = globalCameraY,
                totalWorldHeight = totalWorldHeight,
                viewportWorldH = viewportWorldH,
                profile = profile
            )
            out.fallbackSkyTopColor = profile.fallbackSkyTopColor
            out.fallbackSkyBottomColor = profile.fallbackSkyBottomColor
            return out
        }
    }
}
