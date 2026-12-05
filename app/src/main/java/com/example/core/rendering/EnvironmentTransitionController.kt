package com.example.core.rendering

import com.example.features.regions.RegionId
import com.example.features.regionsession.ActiveSegmentRenderSlice
import com.example.features.regionsession.RegionDefinition
import com.example.features.regionsession.RegionSessionCatalog
import com.example.features.regionsession.SegmentConnection
import com.example.features.regionsession.SegmentDefinition

/**
 * Spatial transition zone definition linking two adjacent segments in a Region Adventure Session.
 *
 * All transitions derived from this model are driven strictly by global horizontal player position
 * (`playerCenterX`) within `[startX .. endX]` and remain bounded inside the active dual-segment
 * streaming window `[streamInStartX .. unloadPreviousAfterX]`.
 */
data class TransitionZoneConfig(
    val fromSegmentId: String,
    val toSegmentId: String,
    val startX: Float,
    val boundaryX: Float,
    val endX: Float
) {
    val spanWidth: Float get() = (endX - startX).coerceAtLeast(1f)
}

/**
 * Pre-allocated mutable evaluation state filled in-place by [EnvironmentTransitionController]
 * so the 60 FPS Canvas render loop incurs zero per-frame object allocations.
 */
class TransitionEvaluationState {
    var isPilotActive: Boolean = false
    var pilotPrevSliceIndex: Int = -1
    var seamX: Float = 0f
    var boundaryGroundYGlobal: Float = 855f
    var startX: Float = 0f
    var endX: Float = 0f
    var linearProgress: Float = 0f
    var progress: Float = 0f
    var atmosphereFactor: Float = 0f
    var distantSilhouetteAlpha: Float = 0f
    var canopyFactor: Float = 0f
    var roofOcclusionProgress: Float = 0f
    var corridorRevealAlpha: Float = 0f
    var lightingWarmth: Float = 0f

    fun reset(defaultProgress: Float = 0f) {
        val clamped = defaultProgress.coerceIn(0f, 1f)
        isPilotActive = false
        pilotPrevSliceIndex = -1
        seamX = 0f
        boundaryGroundYGlobal = 855f
        startX = 0f
        endX = 0f
        linearProgress = clamped
        progress = clamped
        atmosphereFactor = clamped
        distantSilhouetteAlpha = clamped
        canopyFactor = clamped
        roofOcclusionProgress = clamped
        corridorRevealAlpha = clamped
        lightingWarmth = clamped * MAX_BACKGROUND_WARMTH
    }

    companion object {
        const val MAX_BACKGROUND_WARMTH = 0.28f
    }
}

/**
 * Reusable position-driven controller for seamless environment transitions between streamed
 * Region Session segments.
 *
 * Currently scoped strictly as a controlled pilot for `isfahan_04` (Si-o-se-pol) ->
 * `isfahan_05` (Safavid Underpass / Bazaar). All other segment seams retain existing rendering
 * and transition behavior.
 */
class EnvironmentTransitionController {

    /**
     * Pre-allocated container for Bazaar roof progressive sky-occlusion geometry in screen-scaled
     * world coordinates.
     */
    class RoofOcclusionMetrics {
        var ceilingLeftX: Float = 0f
        var upperEaveX: Float = 0f
        var wallLeftX: Float = 0f
        var upperEaveY: Float = 0f
        var midVaultY: Float = 0f
        var fullyEnclosed: Boolean = false
    }

    companion object {
        // Pilot zone for isfahan_04 (boundary 7140, streamInStartX 6600, unloadPreviousAfterX 7720):
        // Symmetric 880px span centered on boundaryX = 7140f:
        // - Starts at 6700f (safely after isfahan_05 streams in at 6600f)
        // - Completes at 7580f (safely before isfahan_04 unloads at 7720f, and inside the 7580f reverse-reload threshold)
        val PILOT_SIO_SE_POL_TO_BAZAAR = TransitionZoneConfig(
            fromSegmentId = RegionSessionCatalog.ISFAHAN_SEG_4_ID,
            toSegmentId = RegionSessionCatalog.ISFAHAN_SEG_5_ID,
            startX = 6700f,
            boundaryX = 7140f,
            endX = 7580f
        )

        fun smoothstep(x: Float): Float {
            val t = x.coerceIn(0f, 1f)
            return t * t * (3f - 2f * t)
        }

        fun smoothstepRange(edge0: Float, edge1: Float, x: Float): Float {
            if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
            return smoothstep((x - edge0) / (edge1 - edge0))
        }

        fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

        /**
         * Computes stepped/vaulted Safavid Bazaar roof geometry around [seamScreenX] so the
         * Bazaar ceiling progressively extends overhead (`ceilingLeftX < wallLeftX`) and then
         * seals the entire viewport `[-24 .. viewWorldW + 24]` as [roofOcclusionProgress] reaches 1.
         */
        fun computeRoofOcclusionMetrics(
            seamScreenX: Float,
            viewWorldW: Float,
            worldH: Float,
            roofOcclusionProgress: Float,
            out: RoofOcclusionMetrics = RoofOcclusionMetrics()
        ): RoofOcclusionMetrics {
            val r = roofOcclusionProgress.coerceIn(0f, 1f)
            if (r >= 0.999f) {
                out.ceilingLeftX = minOf(-24f, seamScreenX - 270f)
                out.upperEaveX = minOf(-24f, seamScreenX - 155f)
                out.wallLeftX = minOf(-24f, seamScreenX - 22f)
                out.upperEaveY = worldH + 40f
                out.midVaultY = worldH + 40f
                out.fullyEnclosed = true
                return out
            }
            val approachLead = smoothstepRange(0.0f, 0.70f, r)
            val enclosureSweep = smoothstepRange(0.62f, 1.0f, r)
            val wallSweep = smoothstepRange(0.74f, 1.0f, r)

            val outerOverhangBase = seamScreenX - 42f
            val porticoOverhangX = seamScreenX - 270f
            val ceilingPreSweep = lerp(outerOverhangBase, porticoOverhangX, approachLead)
            val ceilingLeft = minOf(ceilingPreSweep, lerp(ceilingPreSweep, -24f, enclosureSweep))
                .coerceAtMost(viewWorldW + 24f)

            val eavePreSweep = lerp(seamScreenX - 28f, seamScreenX - 155f, approachLead)
            val eaveSwept = minOf(eavePreSweep, lerp(eavePreSweep, -24f, enclosureSweep))
                .coerceAtMost(viewWorldW + 24f)

            val wallBase = seamScreenX - 22f
            val wallLeft = minOf(wallBase, lerp(wallBase, -24f, wallSweep))
                .coerceAtMost(viewWorldW + 24f)

            out.ceilingLeftX = minOf(ceilingLeft, wallLeft)
            out.upperEaveX = minOf(maxOf(out.ceilingLeftX, eaveSwept), wallLeft)
            out.wallLeftX = wallLeft
            out.upperEaveY = lerp(128f, worldH * 0.56f, r)
            out.midVaultY = lerp(242f, worldH + 20f, smoothstepRange(0.28f, 1.0f, r))
            out.fullyEnclosed = out.ceilingLeftX <= -20f && out.wallLeftX <= -20f
            return out
        }

        /**
         * Derives a bounded pilot [TransitionZoneConfig] from a [SegmentConnection] if it represents
         * the `isfahan_04 -> isfahan_05` connection, or returns `null` for non-pilot connections.
         */
        fun configFromConnection(conn: SegmentConnection?): TransitionZoneConfig? {
            if (conn == null) return null
            if (conn.fromSegmentId != RegionSessionCatalog.ISFAHAN_SEG_4_ID ||
                conn.toSegmentId != RegionSessionCatalog.ISFAHAN_SEG_5_ID
            ) {
                return null
            }
            val halfSpanBefore = (conn.boundaryX - (conn.streamInStartX + 100f)).coerceIn(180f, 440f)
            val halfSpanAfter = ((conn.unloadPreviousAfterX - 140f) - conn.boundaryX).coerceIn(180f, 440f)
            val symmetricHalf = minOf(halfSpanBefore, halfSpanAfter)
            return TransitionZoneConfig(
                fromSegmentId = conn.fromSegmentId,
                toSegmentId = conn.toSegmentId,
                startX = conn.boundaryX - symmetricHalf,
                boundaryX = conn.boundaryX,
                endX = conn.boundaryX + symmetricHalf
            )
        }
    }

    /**
     * Evaluates position-driven transition curves against an explicit [TransitionZoneConfig].
     * Pure, deterministic, bidirectional, and suitable for direct testing or engine/renderer reuse.
     */
    fun evaluateAtPosition(
        playerCenterX: Float,
        zone: TransitionZoneConfig = PILOT_SIO_SE_POL_TO_BAZAAR,
        out: TransitionEvaluationState = TransitionEvaluationState()
    ): TransitionEvaluationState {
        val raw = ((playerCenterX - zone.startX) / zone.spanWidth).coerceIn(0f, 1f)
        val eased = smoothstep(raw)
        out.isPilotActive = raw > 0f && raw < 1f
        out.pilotPrevSliceIndex = -1
        out.seamX = zone.boundaryX
        out.startX = zone.startX
        out.endX = zone.endX
        out.linearProgress = raw
        out.progress = eased
        out.atmosphereFactor = smoothstepRange(0.00f, 0.78f, raw)
        out.distantSilhouetteAlpha = smoothstepRange(0.05f, 0.68f, raw)
        out.canopyFactor = smoothstepRange(0.18f, 0.88f, raw)
        out.roofOcclusionProgress = smoothstepRange(0.05f, 0.96f, raw)
        out.corridorRevealAlpha = smoothstepRange(0.30f, 0.96f, raw)
        out.lightingWarmth = eased * TransitionEvaluationState.MAX_BACKGROUND_WARMTH
        return out
    }

    /**
     * Evaluates the pilot transition in-place from live [ActiveSegmentRenderSlice] snapshots
     * with ZERO allocations during rendering.
     *
     * Sets [TransitionEvaluationState.isPilotActive] = `true` ONLY when both adjacent slices
     * `isfahan_04` and `isfahan_05` are concurrently active.
     */
    fun evaluateSlicesInto(
        activeSegmentSlices: List<ActiveSegmentRenderSlice>,
        playerCenterX: Float,
        out: TransitionEvaluationState
    ) {
        val pilotIdx = findPilotPairIndex(activeSegmentSlices)
        if (pilotIdx < 0) {
            val pastPilot = activeSegmentSlices.any {
                it.segmentId == RegionSessionCatalog.ISFAHAN_SEG_5_ID ||
                    it.segmentId == RegionSessionCatalog.ISFAHAN_SEG_6_ID
            }
            out.reset(defaultProgress = if (pastPilot) 1f else 0f)
            return
        }

        val prevSlice = activeSegmentSlices[pilotIdx]
        val nextSlice = activeSegmentSlices[pilotIdx + 1]
        val boundaryX = nextSlice.worldOffsetX
        val halfSpan = 440f.coerceAtMost(minOf(prevSlice.localWidth * 0.45f, nextSlice.localWidth * 0.45f))
        val startX = boundaryX - halfSpan
        val endX = boundaryX + halfSpan
        val span = (endX - startX).coerceAtLeast(1f)
        val raw = ((playerCenterX - startX) / span).coerceIn(0f, 1f)
        val eased = smoothstep(raw)

        out.isPilotActive = true
        out.pilotPrevSliceIndex = pilotIdx
        out.seamX = boundaryX
        out.boundaryGroundYGlobal = prevSlice.boundaryGroundYGlobal
        out.startX = startX
        out.endX = endX
        out.linearProgress = raw
        out.progress = eased
        out.atmosphereFactor = smoothstepRange(0.00f, 0.78f, raw)
        out.distantSilhouetteAlpha = smoothstepRange(0.05f, 0.68f, raw)
        out.canopyFactor = smoothstepRange(0.18f, 0.88f, raw)
        out.roofOcclusionProgress = smoothstepRange(0.05f, 0.96f, raw)
        out.corridorRevealAlpha = smoothstepRange(0.30f, 0.96f, raw)
        out.lightingWarmth = eased * TransitionEvaluationState.MAX_BACKGROUND_WARMTH
    }

    /**
     * Smoothly blends vertical camera clamping bounds ONLY across the `isfahan_04 <-> isfahan_05`
     * pilot zone when both segments are concurrently loaded in [region], preventing a vertical jump
     * when crossing `boundaryX = 7140` while leaving all other segments and levels untouched.
     */
    fun resolveSmoothCameraMinY(
        region: RegionDefinition?,
        activeSegment: SegmentDefinition?,
        playerCenterX: Float,
        areBothPilotSegmentsLoaded: Boolean,
        fallbackMinY: Float
    ): Float {
        val zone = resolveActivePilotCameraZone(region, activeSegment, areBothPilotSegmentsLoaded) ?: return fallbackMinY
        val seg4 = region!!.findSegment(RegionSessionCatalog.ISFAHAN_SEG_4_ID) ?: return fallbackMinY
        val seg5 = region.findSegment(RegionSessionCatalog.ISFAHAN_SEG_5_ID) ?: return fallbackMinY
        val t = smoothstep(((playerCenterX - zone.startX) / zone.spanWidth).coerceIn(0f, 1f))
        return lerp(seg4.worldOffsetY, seg5.worldOffsetY, t)
    }

    fun resolveSmoothCameraMaxY(
        region: RegionDefinition?,
        activeSegment: SegmentDefinition?,
        playerCenterX: Float,
        areBothPilotSegmentsLoaded: Boolean,
        viewportWorldHeight: Float,
        fallbackMaxY: Float
    ): Float {
        val zone = resolveActivePilotCameraZone(region, activeSegment, areBothPilotSegmentsLoaded) ?: return fallbackMaxY
        val seg4 = region!!.findSegment(RegionSessionCatalog.ISFAHAN_SEG_4_ID) ?: return fallbackMaxY
        val seg5 = region.findSegment(RegionSessionCatalog.ISFAHAN_SEG_5_ID) ?: return fallbackMaxY
        val seg4Max = seg4.worldOffsetY + (seg4.localHeight - viewportWorldHeight).coerceAtLeast(0f)
        val seg5Max = seg5.worldOffsetY + (seg5.localHeight - viewportWorldHeight).coerceAtLeast(0f)
        val t = smoothstep(((playerCenterX - zone.startX) / zone.spanWidth).coerceIn(0f, 1f))
        return lerp(seg4Max, seg5Max, t)
    }

    private fun resolveActivePilotCameraZone(
        region: RegionDefinition?,
        activeSegment: SegmentDefinition?,
        areBothPilotSegmentsLoaded: Boolean
    ): TransitionZoneConfig? {
        if (!areBothPilotSegmentsLoaded || region == null || activeSegment == null) return null
        if (region.regionId != RegionId.ISFAHAN) return null
        if (activeSegment.segmentId != RegionSessionCatalog.ISFAHAN_SEG_4_ID &&
            activeSegment.segmentId != RegionSessionCatalog.ISFAHAN_SEG_5_ID
        ) {
            return null
        }
        val seg4 = region.findSegment(RegionSessionCatalog.ISFAHAN_SEG_4_ID) ?: return null
        return configFromConnection(seg4.connectionOut)
    }

    private fun findPilotPairIndex(slices: List<ActiveSegmentRenderSlice>): Int {
        for (i in 0 until slices.lastIndex) {
            if (slices[i].segmentId == RegionSessionCatalog.ISFAHAN_SEG_4_ID &&
                slices[i + 1].segmentId == RegionSessionCatalog.ISFAHAN_SEG_5_ID
            ) {
                return i
            }
        }
        return -1
    }
}
