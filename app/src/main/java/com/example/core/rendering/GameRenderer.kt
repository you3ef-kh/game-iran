package com.example.core.rendering

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.RectF
import android.graphics.Shader
import com.example.features.challenge.SpouseDayChallenge
import com.example.features.levels.LevelDefinition
import com.example.features.levels.PlatformStyle
import com.example.features.levels.StageVisualTheme
import com.example.features.levels.TrapType
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.UrbanPropRuntime
import com.example.features.obstacles.WildlifeRuntime
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkin
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import com.example.features.regions.RegionInfo
import com.example.features.regionsession.ActiveSegmentRenderSlice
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
    private val provinceLandmarkRenderer = ProvinceLandmarkRenderer()
    private val newProvinceLandmarkRenderer = NewProvinceLandmarkRenderer()
    private val urbanAndWildlifeRenderer = UrbanAndWildlifeRenderer()
    private val worldElementsRenderer = WorldElementsRenderer()
    private val siOSePolRenderer = SiOSePolRenderer()
    private val isfahanHeritageRenderer = IsfahanHeritageRenderer()
    private val tehranMiladRenderer = TehranMiladRenderer()
    private val sharedRegionEnvironmentRenderer = SharedRegionEnvironmentRenderer()
    private val sharedEnvEval = SharedRegionEnvironmentEvaluation()
    private val transitionController = EnvironmentTransitionController()
    private val transitionState = TransitionEvaluationState()
    private val pilotOcclusionPath = Path()
    private val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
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

    private var cachedSkyTheme: StageVisualTheme? = null
    private var cachedSkyLevelId: String? = null
    private var cachedSkyWidth: Int = -1
    private var cachedSkyHeight: Int = -1
    private var cachedSkyTopColor: Int = Color.BLACK
    private var cachedSkyShader: LinearGradient? = null

    private var cachedSky2Theme: StageVisualTheme? = null
    private var cachedSky2LevelId: String? = null
    private var cachedSky2Width: Int = -1
    private var cachedSky2Height: Int = -1
    private var cachedSky2TopColor: Int = Color.BLACK
    private var cachedSky2Shader: LinearGradient? = null

    companion object {
        const val VIEWPORT_WORLD_HEIGHT = 540f
    }

    fun preloadAssets(context: Context, theme: StageVisualTheme? = null) {
        val appContext = context.applicationContext
        when (theme) {
            StageVisualTheme.ISFAHAN_SIO_SE_POL -> {
                sharedRegionEnvironmentRenderer.preload(appContext)
                siOSePolRenderer.preload(appContext)
            }
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN,
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER,
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES,
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> {
                sharedRegionEnvironmentRenderer.preload(appContext)
                isfahanHeritageRenderer.preload(appContext)
            }
            StageVisualTheme.TEHRAN_MILAD_SKYLINE -> tehranMiladRenderer.preload(appContext)
            null -> {
                sharedRegionEnvironmentRenderer.preload(appContext)
                siOSePolRenderer.preload(appContext)
                isfahanHeritageRenderer.preload(appContext)
                tehranMiladRenderer.preload(appContext)
            }
            else -> Unit
        }
    }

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
        exit: ExitRuntime?,
        particles: List<Particle>,
        cameraX: Float,
        cameraY: Float = 0f,
        cameraShake: Float,
        windForceX: Float,
        worldTime: Float,
        isDying: Boolean,
        isVictory: Boolean,
        ambientEffectsEnabled: Boolean = true,
        waterCurrentActive: Boolean = false,
        sandstormActive: Boolean = false,
        gender: CharacterGender = CharacterGender.BOY,
        wildlife: List<WildlifeRuntime> = emptyList(),
        urbanProps: List<UrbanPropRuntime> = emptyList(),
        activeSegmentSlices: List<ActiveSegmentRenderSlice> = emptyList()
    ) {
        if (viewWidth <= 0 || viewHeight <= 0) return

        val region = RegionCatalog.getById(level.regionId)
        val theme = level.visualTheme
        val canvasW = if (canvas.width > 0) canvas.width else viewWidth
        val canvasH = if (canvas.height > 0) canvas.height else viewHeight
        val scale = canvasH.toFloat() / VIEWPORT_WORLD_HEIGHT
        val visibleWorldWidth = canvasW.toFloat() / scale
        val maxCamY = (level.worldHeight - VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)
        val parallaxWorldH = VIEWPORT_WORLD_HEIGHT + (maxCamY - cameraY) * 0.28f
        fun sliceParallaxWorldH(slice: ActiveSegmentRenderSlice): Float {
            val localSpan = (slice.localHeight - VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)
            val segMaxCamY = slice.worldOffsetY + localSpan
            val remaining = (segMaxCamY - cameraY).coerceIn(0f, localSpan)
            return VIEWPORT_WORLD_HEIGHT + remaining * 0.28f
        }

        // Reset shared paint state at frame start
        fillPaint.shader = null
        fillPaint.alpha = 255
        strokePaint.alpha = 255
        val playerCenterX = player.x + player.width * 0.5f
        transitionController.evaluateSlicesInto(activeSegmentSlices, playerCenterX, transitionState)
        SharedRegionEnvironmentRenderer.evaluateInto(
            regionId = level.regionId,
            activeSegmentSlices = activeSegmentSlices,
            globalCameraX = cameraX,
            globalCameraY = cameraY,
            totalWorldHeight = level.worldHeight,
            viewportWorldH = VIEWPORT_WORLD_HEIGHT,
            transitionState = transitionState,
            out = sharedEnvEval
        )

        // 1. Base Sky Clear + Fallback Gradient
        // When Region-Wide Shared Sky is active (Isfahan Region Session), draw ONE continuous base
        // clear/gradient across the full viewport (zero per-slice sky seam or gradient restart).
        if (sharedEnvEval.isSharedEnvironmentActive) {
            if (sharedEnvEval.shouldRenderSharedSky) {
                val sharedShader = resolveSkyShader(
                    slot = 0,
                    theme = StageVisualTheme.ISFAHAN_SIO_SE_POL,
                    region = region,
                    levelId = "isfahan_04",
                    canvasW = canvasW,
                    canvasH = canvasH
                )
                canvas.drawColor(sharedEnvEval.fallbackSkyTopColor, PorterDuff.Mode.SRC)
                skyPaint.shader = sharedShader
                canvas.drawRect(0f, 0f, canvasW.toFloat(), canvasH.toFloat(), skyPaint)
            } else {
                canvas.drawColor(0xFF3E261C.toInt(), PorterDuff.Mode.SRC)
            }
        } else if (activeSegmentSlices.size > 1) {
            val firstSlice = activeSegmentSlices[0]
            val primaryShader = resolveSkyShader(
                slot = 0,
                theme = firstSlice.visualTheme,
                region = region,
                levelId = firstSlice.styleSourceLevelId,
                canvasW = canvasW,
                canvasH = canvasH
            )
            canvas.drawColor(cachedSkyTopColor, PorterDuff.Mode.SRC)
            for (idx in activeSegmentSlices.indices) {
                val slice = activeSegmentSlices[idx]
                val isPilotPrev = transitionState.isPilotActive && idx == transitionState.pilotPrevSliceIndex
                val isPilotNext = transitionState.isPilotActive && idx == transitionState.pilotPrevSliceIndex + 1
                val leftPx = when {
                    idx == 0 -> 0f
                    isPilotNext -> (((slice.worldOffsetX - 24f) - cameraX) * scale).coerceIn(0f, canvasW.toFloat())
                    else -> ((slice.worldOffsetX - cameraX) * scale).coerceIn(0f, canvasW.toFloat())
                }
                val rightPx = when {
                    idx == activeSegmentSlices.lastIndex -> canvasW.toFloat()
                    isPilotPrev -> (((slice.worldOffsetX + slice.localWidth + 40f) - cameraX) * scale).coerceIn(0f, canvasW.toFloat())
                    else -> ((slice.worldOffsetX + slice.localWidth - cameraX) * scale).coerceIn(0f, canvasW.toFloat())
                }
                if (rightPx > leftPx) {
                    skyPaint.shader = if (idx == 0) {
                        primaryShader
                    } else {
                        resolveSkyShader(
                            slot = 1,
                            theme = slice.visualTheme,
                            region = region,
                            levelId = slice.styleSourceLevelId,
                            canvasW = canvasW,
                            canvasH = canvasH
                        )
                    }
                    canvas.drawRect(leftPx, 0f, rightPx, canvasH.toFloat(), skyPaint)
                }
            }
        } else {
            val singleSlice = activeSegmentSlices.firstOrNull()
            val skyTheme = singleSlice?.visualTheme ?: theme
            val skyLevelId = singleSlice?.styleSourceLevelId ?: level.levelId
            val primaryShader = resolveSkyShader(
                slot = 0,
                theme = skyTheme,
                region = region,
                levelId = skyLevelId,
                canvasW = canvasW,
                canvasH = canvasH
            )
            canvas.drawColor(cachedSkyTopColor, PorterDuff.Mode.SRC)
            skyPaint.shader = primaryShader
            canvas.drawRect(0f, 0f, canvasW.toFloat(), canvasH.toFloat(), skyPaint)
        }

        val saveCount = canvas.save()
        try {
            canvas.scale(scale, scale)

        // 2. Layer A (Region-Level Shared Sky + Compatible Distant Horizon drawn ONCE across viewport)
        if (sharedEnvEval.isSharedEnvironmentActive) {
            sharedRegionEnvironmentRenderer.drawSharedRegionSky(
                canvas = canvas,
                eval = sharedEnvEval,
                viewWorldW = visibleWorldWidth,
                viewportWorldH = VIEWPORT_WORLD_HEIGHT
            )
            sharedRegionEnvironmentRenderer.drawSharedOutdoorDistantHorizon(
                canvas = canvas,
                eval = sharedEnvEval,
                viewWorldW = visibleWorldWidth
            )
        }

        // 2b. Layer B (Segment-Level Midground/Foreground Parallax Architecture & Ambient Life)
        val useSharedBackdrop = sharedEnvEval.isSharedEnvironmentActive
        if (activeSegmentSlices.size > 1) {
            val pilotSeamScreenX = transitionState.seamX - cameraX
            var pilotApproachWorldH = VIEWPORT_WORLD_HEIGHT
            for (idx in activeSegmentSlices.indices) {
                val slice = activeSegmentSlices[idx]
                val isPilotPrev = transitionState.isPilotActive && idx == transitionState.pilotPrevSliceIndex
                val isPilotNext = transitionState.isPilotActive && idx == transitionState.pilotPrevSliceIndex + 1
                val sliceWorldH = sliceParallaxWorldH(slice)
                if (isPilotPrev) {
                    pilotApproachWorldH = maxOf(pilotApproachWorldH, sliceWorldH)
                }

                if (useSharedBackdrop && isPilotNext) {
                    // Progressive architectural Bazaar roof occlusion path: ceiling extends overhead
                    // and seals out the shared outdoor sky without any sharp vertical cut.
                    val pSave = canvas.save()
                    isfahanHeritageRenderer.populatePilotBazaarOcclusionClipPath(
                        outPath = pilotOcclusionPath,
                        seamScreenX = pilotSeamScreenX,
                        viewWorldW = visibleWorldWidth,
                        worldH = sliceWorldH,
                        state = transitionState
                    )
                    canvas.clipPath(pilotOcclusionPath)
                    drawParallaxLayers(
                        canvas = canvas,
                        region = region,
                        theme = slice.visualTheme,
                        levelId = slice.styleSourceLevelId,
                        cameraX = cameraX - slice.worldOffsetX,
                        viewWorldW = visibleWorldWidth,
                        worldH = sliceWorldH,
                        worldTime = worldTime,
                        ambientEffectsEnabled = ambientEffectsEnabled,
                        useSharedBackdrop = true
                    )
                    canvas.restoreToCount(pSave)
                } else {
                    val clipLeft = when {
                        idx == 0 -> 0f
                        isPilotNext -> (pilotSeamScreenX - 24f).coerceIn(0f, visibleWorldWidth)
                        else -> (slice.worldOffsetX - cameraX).coerceIn(0f, visibleWorldWidth)
                    }
                    val clipRight = when {
                        idx == activeSegmentSlices.lastIndex -> visibleWorldWidth
                        isPilotPrev -> (pilotSeamScreenX + 56f).coerceIn(0f, visibleWorldWidth)
                        else -> (slice.worldOffsetX + slice.localWidth - cameraX).coerceIn(0f, visibleWorldWidth)
                    }
                    if (clipRight > clipLeft) {
                        val pSave = canvas.save()
                        canvas.clipRect(clipLeft, 0f, clipRight, VIEWPORT_WORLD_HEIGHT)
                        drawParallaxLayers(
                            canvas = canvas,
                            region = region,
                            theme = slice.visualTheme,
                            levelId = slice.styleSourceLevelId,
                            cameraX = cameraX - slice.worldOffsetX,
                            viewWorldW = visibleWorldWidth,
                            worldH = sliceWorldH,
                            worldTime = worldTime,
                            ambientEffectsEnabled = ambientEffectsEnabled,
                            useSharedBackdrop = useSharedBackdrop
                        )
                        if (isPilotPrev) {
                            isfahanHeritageRenderer.drawPilotApproachDistantLayer(
                                canvas = canvas,
                                seamScreenX = pilotSeamScreenX,
                                viewWorldW = visibleWorldWidth,
                                worldH = sliceWorldH,
                                state = transitionState
                            )
                        }
                        canvas.restoreToCount(pSave)
                    }
                }
            }
            if (transitionState.isPilotActive) {
                isfahanHeritageRenderer.drawPilotParallaxSeamCurtain(
                    canvas = canvas,
                    seamScreenX = pilotSeamScreenX,
                    viewWorldW = visibleWorldWidth,
                    worldH = pilotApproachWorldH,
                    state = transitionState
                )
            }
        } else {
            val singleSlice = activeSegmentSlices.firstOrNull()
            drawParallaxLayers(
                canvas = canvas,
                region = region,
                theme = singleSlice?.visualTheme ?: theme,
                levelId = singleSlice?.styleSourceLevelId ?: level.levelId,
                cameraX = if (singleSlice != null) cameraX - singleSlice.worldOffsetX else cameraX,
                viewWorldW = visibleWorldWidth,
                worldH = if (singleSlice != null) sliceParallaxWorldH(singleSlice) else parallaxWorldH,
                worldTime = worldTime,
                ambientEffectsEnabled = ambientEffectsEnabled,
                useSharedBackdrop = useSharedBackdrop
            )
        }

        // 3. Hybrid Camera (X + Y) + Controlled Shake
        val shakeX = if (cameraShake > 0.05f) sin((worldTime * 90f).toDouble()).toFloat() * cameraShake else 0f
        val shakeY = if (cameraShake > 0.05f) cos((worldTime * 75f).toDouble()).toFloat() * cameraShake else 0f
        canvas.translate(-cameraX + shakeX, -cameraY + shakeY)

        val minVisX = cameraX - 90f
        val maxVisX = cameraX + visibleWorldWidth + 90f
        val minVisY = cameraY - 180f
        val maxVisY = cameraY + VIEWPORT_WORLD_HEIGHT + 180f

        // 3b. World-space urban & roadside props behind platforms
        if (activeSegmentSlices.isNotEmpty()) {
            val showPilotVestibule = transitionState.isPilotActive &&
                transitionState.seamX + 160f >= minVisX &&
                transitionState.seamX - 280f <= maxVisX
            if (showPilotVestibule) {
                isfahanHeritageRenderer.drawPilotForecourtArchitectureBehindProps(
                    canvas = canvas,
                    seamX = transitionState.seamX,
                    groundY = transitionState.boundaryGroundYGlobal,
                    state = transitionState
                )
            }
            for (idx in activeSegmentSlices.indices) {
                val slice = activeSegmentSlices[idx]
                val sliceSave = canvas.save()
                canvas.translate(slice.worldOffsetX, slice.worldOffsetY)
                if (activeSegmentSlices.size > 1) {
                    val clipMinX = if (idx == 0) -240f else 0f
                    val clipMaxX = if (idx == activeSegmentSlices.lastIndex) slice.localWidth + 240f else slice.localWidth
                    canvas.clipRect(clipMinX, -240f, clipMaxX, slice.localHeight + 160f)
                } else {
                    canvas.clipRect(-240f, -240f, slice.localWidth + 240f, slice.localHeight + 160f)
                }
                val localCamX = cameraX - slice.worldOffsetX
                when {
                    slice.visualTheme == StageVisualTheme.ISFAHAN_SIO_SE_POL -> {
                        siOSePolRenderer.drawWorldEnvironmentBehindPlatforms(
                            canvas = canvas,
                            cameraX = localCamX,
                            viewWorldW = visibleWorldWidth,
                            worldTime = worldTime,
                            ambientEffectsEnabled = ambientEffectsEnabled
                        )
                    }
                    isfahanHeritageRenderer.supportsTheme(slice.visualTheme) -> {
                        isfahanHeritageRenderer.drawWorldEnvironmentBehindPlatforms(
                            canvas = canvas,
                            theme = slice.visualTheme,
                            levelId = slice.styleSourceLevelId,
                            cameraX = localCamX,
                            viewWorldW = visibleWorldWidth,
                            worldTime = worldTime,
                            ambientEffectsEnabled = ambientEffectsEnabled,
                            skipChasmWater = false
                        )
                    }
                    slice.visualTheme == StageVisualTheme.TEHRAN_MILAD_SKYLINE -> {
                        tehranMiladRenderer.drawWorldEnvironmentBehindPlatforms(
                            canvas = canvas,
                            cameraX = localCamX,
                            viewWorldW = visibleWorldWidth
                        )
                    }
                }
                canvas.restoreToCount(sliceSave)
            }
            if (showPilotVestibule) {
                isfahanHeritageRenderer.drawPilotTransitionLightingAccent(
                    canvas = canvas,
                    seamX = transitionState.seamX,
                    groundY = transitionState.boundaryGroundYGlobal,
                    worldTime = worldTime,
                    ambientEffectsEnabled = ambientEffectsEnabled,
                    state = transitionState
                )
            }
            if (activeSegmentSlices.size > 1) {
                for (idx in 1 until activeSegmentSlices.size) {
                    if (transitionState.isPilotActive && idx - 1 == transitionState.pilotPrevSliceIndex) {
                        continue
                    }
                    val prevSlice = activeSegmentSlices[idx - 1]
                    val nextSlice = activeSegmentSlices[idx]
                    val seamX = nextSlice.worldOffsetX
                    if (seamX + 80f >= minVisX && seamX - 80f <= maxVisX) {
                        drawRegionTransitionGateway(
                            canvas = canvas,
                            seamX = seamX,
                            groundY = prevSlice.boundaryGroundYGlobal,
                            prevTheme = prevSlice.visualTheme,
                            nextTheme = nextSlice.visualTheme
                        )
                    }
                }
            }
        } else {
            when {
                theme == StageVisualTheme.ISFAHAN_SIO_SE_POL -> {
                    siOSePolRenderer.drawWorldEnvironmentBehindPlatforms(
                        canvas = canvas,
                        cameraX = cameraX,
                        viewWorldW = visibleWorldWidth,
                        worldTime = worldTime,
                        ambientEffectsEnabled = ambientEffectsEnabled
                    )
                }
                isfahanHeritageRenderer.supportsTheme(theme) -> {
                    isfahanHeritageRenderer.drawWorldEnvironmentBehindPlatforms(
                        canvas = canvas,
                        theme = theme,
                        levelId = level.levelId,
                        cameraX = cameraX,
                        viewWorldW = visibleWorldWidth,
                        worldTime = worldTime,
                        ambientEffectsEnabled = ambientEffectsEnabled
                    )
                }
                theme == StageVisualTheme.TEHRAN_MILAD_SKYLINE -> {
                    tehranMiladRenderer.drawWorldEnvironmentBehindPlatforms(
                        canvas = canvas,
                        cameraX = cameraX,
                        viewWorldW = visibleWorldWidth
                    )
                }
            }
        }
        for (prop in urbanProps) {
            if (prop.x + prop.def.width >= minVisX - 80f && prop.x <= maxVisX + 80f &&
                prop.y + prop.def.height >= minVisY && prop.y <= maxVisY
            ) {
                val propTheme = resolveSlice(prop.def.id, activeSegmentSlices)?.visualTheme ?: theme
                val handledByCustom = when {
                    propTheme == StageVisualTheme.TEHRAN_MILAD_SKYLINE ->
                        tehranMiladRenderer.drawUrbanProp(canvas, prop, worldTime, ambientEffectsEnabled)
                    isfahanHeritageRenderer.supportsTheme(propTheme) ->
                        isfahanHeritageRenderer.drawUrbanProp(canvas, prop, worldTime, ambientEffectsEnabled)
                    else -> false
                }
                if (!handledByCustom) {
                    urbanAndWildlifeRenderer.drawUrbanProp(canvas, prop, worldTime)
                }
            }
        }

        // 4. Platforms with horizontal + vertical culling & regional brickwork/woodwork/urban rides
        for (p in platforms) {
            if (p.x + p.width >= minVisX && p.x <= maxVisX &&
                p.y + p.height >= minVisY && p.y <= maxVisY
            ) {
                val platSlice = resolveSlice(p.def.id, activeSegmentSlices)
                val platTheme = platSlice?.visualTheme ?: theme
                val platLevelId = platSlice?.styleSourceLevelId ?: level.levelId
                drawPlatform(canvas, p, region, platTheme, platLevelId, worldTime)
            }
        }

        // 5. Checkpoints (Persian Turquoise Lanterns)
        for (cp in checkpoints) {
            if (cp.def.x >= minVisX && cp.def.x <= maxVisX &&
                cp.def.y >= minVisY && cp.def.y <= maxVisY
            ) {
                drawCheckpointLantern(canvas, cp)
            }
        }

        // 6. Real Exit Portal (Stage-Authentic Monument Gate + Challenge Final Flower)
        if (exit != null && exit.x + exit.width >= minVisX && exit.x <= maxVisX) {
            val exitTheme = activeSegmentSlices.lastOrNull()?.visualTheme ?: theme
            drawPortal(
                canvas = canvas,
                x = exit.x,
                y = exit.y,
                width = exit.width,
                height = exit.height,
                pulsePhase = exit.pulsePhase,
                isFake = false,
                shimmer = 0f,
                region = region,
                theme = exitTheme
            )
            if (SpouseDayChallenge.isChallengeLevel(level.levelId)) {
                worldElementsRenderer.drawChallengeGoalFlower(
                    canvas = canvas,
                    cx = exit.x + exit.width * 0.5f,
                    cy = exit.y - 26f,
                    worldTime = worldTime
                )
            }
        }

        // 7. Traps & Interactive Mechanics with Multi-Stage Fair Warnings & Landmark-Specific Architecture
        for (t in traps) {
            val topY = minOf(t.y, t.def.y) - if (t.def.type == TrapType.FOUNTAIN_JET) 180f else 0f
            val botY = maxOf(t.y + t.height, t.def.y + t.def.height)
            if (t.x + t.width >= minVisX && t.x <= maxVisX &&
                botY >= minVisY && topY <= maxVisY
            ) {
                val trapTheme = resolveSlice(t.def.id, activeSegmentSlices)?.visualTheme ?: theme
                drawTrap(canvas, t, region, trapTheme, worldTime, ambientEffectsEnabled)
            }
        }

        // 8. Collectibles (Regional Items + Spouse's Day Challenge Blossoms & Shells)
        for (c in collectibles) {
            val cy = c.currentY()
            if (!c.collected && c.def.x >= minVisX && c.def.x <= maxVisX &&
                cy >= minVisY && cy <= maxVisY
            ) {
                worldElementsRenderer.drawCollectible(canvas, c, worldTime)
            }
        }

        // 8b. Living Wildlife & Domestic Animals (ecologically matched per province)
        for (w in wildlife) {
            if (w.x >= minVisX - 140f && w.x <= maxVisX + 140f &&
                w.y >= minVisY && w.y <= maxVisY
            ) {
                urbanAndWildlifeRenderer.drawWildlife(canvas, w, worldTime)
            }
        }

        // 9. Player Character (Arash) with Backflip support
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
            dashActive = player.dashTimer > 0f,
            backflipAngleDeg = player.backflipAngleDeg,
            isBackflipping = player.isBackflipping,
            gender = gender,
            regionId = level.regionId
        )

        // 10. Gameplay Particles
        for (pt in particles) {
            if (pt.life > 0f) {
                val alpha = ((pt.life / pt.maxLife) * 255).toInt().coerceIn(0, 255)
                fillPaint.color = pt.color
                fillPaint.alpha = alpha
                canvas.drawCircle(pt.x, pt.y, pt.size, fillPaint)
                fillPaint.alpha = 255
            }
        }

        // 11. Environmental Force Overlays (Wind Gust, Shahdad Sandstorm, Karun/Gulf Water Currents)
        if (sandstormActive) {
            provinceLandmarkRenderer.drawSandstormOverlay(canvas, cameraX, cameraY, visibleWorldWidth, VIEWPORT_WORLD_HEIGHT, windForceX, worldTime)
        } else if (waterCurrentActive) {
            provinceLandmarkRenderer.drawWaterCurrentOverlay(canvas, cameraX, cameraY, visibleWorldWidth, VIEWPORT_WORLD_HEIGHT, windForceX, worldTime)
        } else if (abs(windForceX) > 20f) {
            drawWindStreaks(canvas, cameraX, cameraY, visibleWorldWidth, VIEWPORT_WORLD_HEIGHT, windForceX, worldTime)
        }
        } finally {
            canvas.restoreToCount(saveCount)
        }
    }

    private fun resolveSkyShader(
        slot: Int,
        theme: StageVisualTheme,
        region: RegionInfo,
        levelId: String,
        canvasW: Int,
        canvasH: Int
    ): LinearGradient {
        if (slot == 0) {
            val existing = cachedSkyShader
            if (cachedSkyTheme == theme &&
                cachedSkyLevelId == levelId &&
                cachedSkyWidth == canvasW &&
                cachedSkyHeight == canvasH &&
                existing != null
            ) {
                return existing
            }
            val (topCol, botCol) = skyColorsForTheme(theme, region, levelId)
            val created = LinearGradient(
                0f, 0f, 0f, canvasH.toFloat(),
                topCol,
                botCol,
                Shader.TileMode.CLAMP
            )
            cachedSkyTheme = theme
            cachedSkyLevelId = levelId
            cachedSkyWidth = canvasW
            cachedSkyHeight = canvasH
            cachedSkyTopColor = topCol
            cachedSkyShader = created
            return created
        } else {
            val existing = cachedSky2Shader
            if (cachedSky2Theme == theme &&
                cachedSky2LevelId == levelId &&
                cachedSky2Width == canvasW &&
                cachedSky2Height == canvasH &&
                existing != null
            ) {
                return existing
            }
            val (topCol, botCol) = skyColorsForTheme(theme, region, levelId)
            val created = LinearGradient(
                0f, 0f, 0f, canvasH.toFloat(),
                topCol,
                botCol,
                Shader.TileMode.CLAMP
            )
            cachedSky2Theme = theme
            cachedSky2LevelId = levelId
            cachedSky2Width = canvasW
            cachedSky2Height = canvasH
            cachedSky2TopColor = topCol
            cachedSky2Shader = created
            return created
        }
    }

    private fun resolveSlice(
        scopedId: String,
        slices: List<ActiveSegmentRenderSlice>
    ): ActiveSegmentRenderSlice? {
        if (slices.isEmpty()) return null
        for (i in slices.indices) {
            val s = slices[i]
            val segLen = s.segmentId.length
            if (scopedId.length > segLen + 1 &&
                scopedId.startsWith(s.segmentId) &&
                scopedId[segLen] == ':'
            ) {
                return s
            }
        }
        return slices.firstOrNull()
    }

    private fun drawRegionTransitionGateway(
        canvas: Canvas,
        seamX: Float,
        groundY: Float,
        prevTheme: StageVisualTheme,
        nextTheme: StageVisualTheme
    ) {
        val involvesCoveredPortal = prevTheme == StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR ||
            nextTheme == StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR ||
            prevTheme == StageVisualTheme.ISFAHAN_BAZAAR_ARCHES ||
            nextTheme == StageVisualTheme.ISFAHAN_BAZAAR_ARCHES
        if (involvesCoveredPortal) {
            // Safavid brick & turquoise archway framing entry/exit of covered historical corridors
            val archTop = groundY - 350f
            val doorTop = groundY - 215f
            val trimTop = groundY - 247f
            fillPaint.color = 0xFF8C5332.toInt()
            canvas.drawRect(seamX - 24f, archTop, seamX + 24f, groundY, fillPaint)
            fillPaint.color = 0xFF3A2218.toInt()
            rect.set(seamX - 15f, doorTop, seamX + 15f, groundY)
            canvas.drawRoundRect(rect, 15f, 15f, fillPaint)
            fillPaint.color = 0xFF00A8B5.toInt()
            canvas.drawRect(seamX - 22f, trimTop, seamX + 22f, trimTop + 10f, fillPaint)
            strokePaint.color = 0xFF281912.toInt()
            strokePaint.strokeWidth = 2.2f
            canvas.drawRect(seamX - 24f, archTop, seamX + 24f, groundY, strokePaint)
        } else {
            // Open-air bridge threshold (e.g. Khaju -> Si-o-se-pol): low riverside stone bollard that preserves full bridge sky & silhouette
            fillPaint.color = 0xFF9C6D46.toInt()
            rect.set(seamX - 11f, groundY - 46f, seamX + 11f, groundY)
            canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
            fillPaint.color = 0xFF00A8B5.toInt()
            canvas.drawRect(seamX - 9f, groundY - 36f, seamX + 9f, groundY - 30f, fillPaint)
            strokePaint.color = 0xFF281912.toInt()
            strokePaint.strokeWidth = 1.8f
            canvas.drawRoundRect(rect, 4f, 4f, strokePaint)
        }
    }

    private fun skyColorsForTheme(theme: StageVisualTheme, region: RegionInfo, levelId: String): Pair<Int, Int> {
        isfahanHeritageRenderer.skyColors(theme, levelId)?.let { return it }
        if (theme == StageVisualTheme.TEHRAN_MILAD_SKYLINE) {
            return tehranMiladRenderer.skyColors()
        }
        newProvinceLandmarkRenderer.skyColorsForTheme(theme)?.let { return it }
        provinceLandmarkRenderer.skyColorsForNewThemes(theme, region)?.let { return it }
        return when (theme) {
            StageVisualTheme.SHIRAZ_BAGH_ERAM -> 0xFF1A4B5C.toInt() to 0xFF76B7A7.toInt()
            StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> 0xFF1F3B61.toInt() to 0xFFE89B75.toInt()
            StageVisualTheme.SHIRAZ_HAFEZIEH -> 0xFF2B183D.toInt() to 0xFFC86D88.toInt()
            StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> 0xFF3E2232.toInt() to 0xFFE39C5D.toInt()
            StageVisualTheme.YAZD_MUD_ALLEYS -> 0xFF5D2A1F.toInt() to 0xFFD9874E.toInt()
            StageVisualTheme.YAZD_BADGIR_SKYLINE -> 0xFF6B2D26.toInt() to 0xFFE07A3C.toInt()
            StageVisualTheme.YAZD_DESERT_MIRAGE -> 0xFF8C3B22.toInt() to 0xFFF4BD68.toInt()
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> 0xFF0D445E.toInt() to 0xFF47A1B3.toInt()
            StageVisualTheme.ISFAHAN_SIO_SE_POL -> siOSePolRenderer.skyColors()
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> 0xFF2D2532.toInt() to 0xFF8C6147.toInt()
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> 0xFF2E3A5E.toInt() to 0xFFD99559.toInt()
            else -> region.palette.skyTopColor to region.palette.skyBottomColor
        }
    }

    private fun drawParallaxLayers(
        canvas: Canvas,
        region: RegionInfo,
        theme: StageVisualTheme,
        levelId: String,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float,
        ambientEffectsEnabled: Boolean,
        useSharedBackdrop: Boolean = false
    ) {
        if (theme == StageVisualTheme.ISFAHAN_SIO_SE_POL) {
            siOSePolRenderer.drawParallaxBackdrop(
                canvas = canvas,
                cameraX = cameraX,
                viewWorldW = viewWorldW,
                worldH = worldH,
                worldTime = worldTime,
                ambientEffectsEnabled = ambientEffectsEnabled,
                skipSharedSkyAndDistant = useSharedBackdrop
            )
            return
        }
        if (isfahanHeritageRenderer.drawParallaxBackdrop(
                canvas = canvas,
                theme = theme,
                levelId = levelId,
                cameraX = cameraX,
                viewWorldW = viewWorldW,
                worldH = worldH,
                worldTime = worldTime,
                ambientEffectsEnabled = ambientEffectsEnabled,
                useSharedBackdrop = useSharedBackdrop
            )
        ) {
            return
        }
        if (theme == StageVisualTheme.TEHRAN_MILAD_SKYLINE) {
            tehranMiladRenderer.drawParallaxBackdrop(
                canvas = canvas,
                cameraX = cameraX,
                viewWorldW = viewWorldW,
                worldH = worldH,
                worldTime = worldTime,
                ambientEffectsEnabled = ambientEffectsEnabled
            )
            return
        }

        // Sun / Moon glow
        val sunX = viewWorldW * 0.78f - cameraX * 0.04f
        val sunY = if (theme == StageVisualTheme.SHIRAZ_HAFEZIEH) 128f else 102f
        fillPaint.color = Color.argb(52, 255, 232, 163)
        canvas.drawCircle(sunX, sunY, 58f, fillPaint)
        fillPaint.color = Color.argb(145, 255, 240, 190)
        canvas.drawCircle(sunX, sunY, 34f, fillPaint)

        // Drifting Clouds (if ambient enabled)
        if (ambientEffectsEnabled) {
            drawClouds(canvas, theme, cameraX, viewWorldW, worldTime)
        }

        // Far Mountain / Dune Layer (0.14x parallax)
        val mountainShift = -(cameraX * 0.14f) % 440f
        fillPaint.color = newProvinceLandmarkRenderer.farMountainColor(theme)
            ?: provinceLandmarkRenderer.farMountainColor(theme)
            ?: when (theme) {
                StageVisualTheme.SHIRAZ_BAGH_ERAM -> 0xFF265C61.toInt()
                StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> 0xFF454E6E.toInt()
                StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> 0xFF633A40.toInt()
                StageVisualTheme.SHIRAZ_HAFEZIEH -> 0xFF4B2852.toInt()
                else -> region.palette.farMountainColor
            }
        var mx = mountainShift - 440f
        while (mx < viewWorldW + 440f) {
            path.reset()
            if (region.id == RegionId.YAZD || theme == StageVisualTheme.KERMAN_KALUTS) {
                path.moveTo(mx, worldH)
                path.quadTo(mx + 120f, worldH - 155f, mx + 230f, worldH - 92f)
                path.quadTo(mx + 340f, worldH - 185f, mx + 440f, worldH - 78f)
                path.lineTo(mx + 440f, worldH)
            } else if (provinceLandmarkRenderer.isCoastalOrLagoon(theme)) {
                path.moveTo(mx, worldH)
                path.quadTo(mx + 160f, worldH - 92f, mx + 290f, worldH - 64f)
                path.quadTo(mx + 380f, worldH - 102f, mx + 440f, worldH - 58f)
                path.lineTo(mx + 440f, worldH)
            } else if (theme == StageVisualTheme.SHIRAZ_DARVAZEH_QURAN) {
                // Steep Allahu Akbar twin mountain pass framing the gate
                path.moveTo(mx, worldH)
                path.lineTo(mx + 115f, worldH - 235f)
                path.lineTo(mx + 220f, worldH - 110f)
                path.lineTo(mx + 330f, worldH - 245f)
                path.lineTo(mx + 440f, worldH - 120f)
                path.lineTo(mx + 440f, worldH)
            } else {
                path.moveTo(mx, worldH)
                path.lineTo(mx + 135f, worldH - 180f)
                path.lineTo(mx + 285f, worldH - 112f)
                path.lineTo(mx + 440f, worldH - 205f)
                path.lineTo(mx + 440f, worldH)
            }
            path.close()
            canvas.drawPath(path, fillPaint)
            mx += 440f
        }

        // Mid Cultural Landmark Silhouettes (0.34x parallax) - DISTINCT per stage!
        val midShift = -(cameraX * 0.34f) % 540f
        var lx = midShift - 540f
        while (lx < viewWorldW + 540f) {
            if (!newProvinceLandmarkRenderer.drawLandmark(canvas, theme, lx, worldH, worldTime, ambientEffectsEnabled) &&
                !provinceLandmarkRenderer.drawLandmark(canvas, theme, lx, worldH, worldTime, ambientEffectsEnabled)
            ) {
                when (theme) {
                    StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> drawIsfahanNaqshEJahan(canvas, lx, worldH, region.palette.nearAccentColor)
                    StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> drawIsfahanBridgeRiver(canvas, lx, worldH, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> drawIsfahanBazaar(canvas, lx, worldH, region.palette.nearAccentColor, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.YAZD_MUD_ALLEYS -> drawYazdMudAlleys(canvas, lx, worldH, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.YAZD_BADGIR_SKYLINE -> drawYazdBadgirs(canvas, lx, worldH, region.palette.nearAccentColor, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.YAZD_DESERT_MIRAGE -> drawYazdDesertMirage(canvas, lx, worldH, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.SHIRAZ_BAGH_ERAM -> drawShirazBaghEram(canvas, lx, worldH, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> drawShirazDarvazehQuran(canvas, lx, worldH)
                    StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> drawShirazPersepolis(canvas, lx, worldH, worldTime, ambientEffectsEnabled)
                    StageVisualTheme.SHIRAZ_HAFEZIEH -> drawShirazHafezieh(canvas, lx, worldH, worldTime, ambientEffectsEnabled)
                    else -> Unit
                }
            }
            lx += 540f
        }

        // Lightweight Ambient Foreground/Sky Life (Zero gameplay interaction)
        if (ambientEffectsEnabled) {
            drawAmbientEffects(canvas, theme, cameraX, viewWorldW, worldH, worldTime)
            provinceLandmarkRenderer.drawExtraAmbient(canvas, theme, cameraX, viewWorldW, worldH, worldTime)
            newProvinceLandmarkRenderer.drawExtraAmbient(canvas, theme, cameraX, viewWorldW, worldH, worldTime)
        }
    }

    private fun drawClouds(canvas: Canvas, theme: StageVisualTheme, cameraX: Float, viewWorldW: Float, worldTime: Float) {
        val alpha = if (theme == StageVisualTheme.ISFAHAN_BAZAAR_ARCHES) 18 else 42
        fillPaint.color = Color.argb(alpha, 255, 250, 240)
        for (i in 0..3) {
            val cx = ((i * 290f + worldTime * (10f + i * 2.5f) - cameraX * 0.08f) % (viewWorldW + 200f) + (viewWorldW + 200f)) % (viewWorldW + 200f) - 100f
            val cy = 58f + (i % 2) * 34f
            canvas.drawCircle(cx, cy, 22f, fillPaint)
            canvas.drawCircle(cx + 22f, cy - 5f, 26f, fillPaint)
            canvas.drawCircle(cx + 46f, cy + 2f, 20f, fillPaint)
        }
    }

    private fun drawAmbientEffects(
        canvas: Canvas,
        theme: StageVisualTheme,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float
    ) {
        // Birds in outdoor Shiraz / Isfahan skies
        if (theme in listOf(
                StageVisualTheme.SHIRAZ_HAFEZIEH,
                StageVisualTheme.SHIRAZ_BAGH_ERAM,
                StageVisualTheme.SHIRAZ_DARVAZEH_QURAN,
                StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID,
                StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN,
                StageVisualTheme.ISFAHAN_BRIDGE_RIVER
            )
        ) {
            strokePaint.color = Color.argb(145, 28, 32, 42)
            strokePaint.strokeWidth = 2.0f
            for (b in 0..4) {
                val bx = ((b * 240f + worldTime * (34f + b * 5f) - cameraX * 0.16f) % (viewWorldW + 140f) + (viewWorldW + 140f)) % (viewWorldW + 140f) - 70f
                val by = 78f + (b % 3) * 38f + sin((worldTime * 2.1f + b).toDouble()).toFloat() * 10f
                val flap = sin((worldTime * 9.5f + b * 1.4f).toDouble()).toFloat() * 5.5f
                canvas.drawLine(bx - 8f, by + flap, bx, by, strokePaint)
                canvas.drawLine(bx, by, bx + 8f, by + flap, strokePaint)
            }
        }

        // Butterflies / drifting petals in Bagh-e Eram & Hafezieh
        if (theme == StageVisualTheme.SHIRAZ_BAGH_ERAM || theme == StageVisualTheme.SHIRAZ_HAFEZIEH) {
            for (i in 0..4) {
                val fx = ((i * 210f + worldTime * 26f - cameraX * 0.25f) % (viewWorldW + 100f) + (viewWorldW + 100f)) % (viewWorldW + 100f) - 50f
                val fy = worldH - 180f + sin((worldTime * 3.4f + i * 1.8f).toDouble()).toFloat() * 34f
                val wing = abs(sin((worldTime * 14f + i).toDouble()).toFloat()) * 4.5f + 1.5f
                fillPaint.color = if (theme == StageVisualTheme.SHIRAZ_BAGH_ERAM) Color.argb(185, 255, 214, 102) else Color.argb(175, 255, 166, 193)
                canvas.drawOval(fx - wing, fy - 3f, fx, fy + 3f, fillPaint)
                canvas.drawOval(fx, fy - 3f, fx + wing, fy + 3f, fillPaint)
            }
        }

        // Yazd desert dust motes & gentle wind ribbons
        if (theme == StageVisualTheme.YAZD_MUD_ALLEYS ||
            theme == StageVisualTheme.YAZD_BADGIR_SKYLINE ||
            theme == StageVisualTheme.YAZD_DESERT_MIRAGE
        ) {
            fillPaint.color = Color.argb(72, 255, 224, 165)
            for (d in 0..8) {
                val dx = ((d * 145f - worldTime * 48f - cameraX * 0.2f) % (viewWorldW + 90f) + (viewWorldW + 90f)) % (viewWorldW + 90f) - 45f
                val dy = 110f + (d * 47f) % (worldH - 150f) + sin((worldTime * 2.3f + d).toDouble()).toFloat() * 7f
                canvas.drawCircle(dx, dy, 2.2f, fillPaint)
            }
            strokePaint.color = Color.argb(55, 255, 232, 185)
            strokePaint.strokeWidth = 1.6f
            for (r in 0..2) {
                val rx = ((r * 380f - worldTime * 140f) % (viewWorldW + 160f) + (viewWorldW + 160f)) % (viewWorldW + 160f) - 80f
                val ry = 135f + r * 85f
                canvas.drawLine(rx, ry, rx + 62f, ry + sin((worldTime * 4f + r).toDouble()).toFloat() * 5f, strokePaint)
            }
        } else {
            // Subtle sunlit motes for non-desert scenes
            fillPaint.color = Color.argb(46, 255, 248, 220)
            for (i in 0..6) {
                val px = ((i * 170f + worldTime * 18f) % (viewWorldW + 80f)) - 40f
                val py = 80f + (i * 53f) % (worldH - 140f) + sin((worldTime * 1.8f + i).toDouble()).toFloat() * 7f
                canvas.drawCircle(px, py, 2.1f, fillPaint)
            }
        }
    }

    // --- ISFAHAN LANDMARKS ---

    private fun drawIsfahanNaqshEJahan(canvas: Canvas, x: Float, worldH: Float, accentColor: Int) {
        val baseY = worldH - 22f
        // Two-tier Naghsh-e Jahan Safavid Arcades + Sheikh Lotfollah Cream-Gold Dome
        fillPaint.color = Color.argb(180, 14, 52, 70)
        canvas.drawRect(x + 18f, baseY - 118f, x + 210f, baseY, fillPaint)
        fillPaint.color = 0xFFD8B07C.toInt()
        fillPaint.alpha = 185
        canvas.drawCircle(x + 114f, baseY - 128f, 34f, fillPaint)
        fillPaint.alpha = 255
        fillPaint.color = Color.argb(140, 20, 74, 96)
        for (a in 0..3) {
            val ax = x + 30f + a * 42f
            rect.set(ax, baseY - 62f, ax + 24f, baseY)
            canvas.drawRoundRect(rect, 12f, 12f, fillPaint)
        }
        // Imam Mosque Turquoise Onion Dome + Twin Minarets
        fillPaint.color = Color.argb(190, 14, 52, 70)
        canvas.drawRect(x + 295f, baseY - 126f, x + 415f, baseY, fillPaint)
        fillPaint.color = accentColor
        fillPaint.alpha = 185
        canvas.drawCircle(x + 355f, baseY - 142f, 46f, fillPaint)
        fillPaint.alpha = 255
        fillPaint.color = 0xFFFFCA3A.toInt()
        canvas.drawRect(x + 353f, baseY - 204f, x + 357f, baseY - 185f, fillPaint)
        fillPaint.color = Color.argb(190, 14, 52, 70)
        canvas.drawRect(x + 270f, baseY - 190f, x + 286f, baseY, fillPaint)
        canvas.drawRect(x + 424f, baseY - 190f, x + 440f, baseY, fillPaint)
        fillPaint.color = accentColor
        canvas.drawRect(x + 266f, baseY - 172f, x + 290f, baseY - 164f, fillPaint)
        canvas.drawRect(x + 420f, baseY - 172f, x + 444f, baseY - 164f, fillPaint)
    }

    private fun drawIsfahanBridgeRiver(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Zayandeh Rud river with gentle ripple highlights
        fillPaint.color = Color.argb(135, 0, 148, 168)
        canvas.drawRect(x, baseY - 22f, x + 540f, baseY + 24f, fillPaint)
        if (ambient) {
            strokePaint.color = Color.argb(110, 180, 248, 255)
            strokePaint.strokeWidth = 2f
            for (r in 0..4) {
                val rx = x + 30f + r * 102f + sin((worldTime * 2f + r).toDouble()).toFloat() * 12f
                canvas.drawLine(rx, baseY - 10f + (r % 2) * 8f, rx + 36f, baseY - 10f + (r % 2) * 8f, strokePaint)
            }
        }
        // Full-span Si-o-se-pol / Khaju Bridge with double-tier arches & central pavilion
        fillPaint.color = Color.argb(195, 22, 66, 86)
        canvas.drawRect(x + 10f, baseY - 118f, x + 520f, baseY - 12f, fillPaint)
        fillPaint.color = Color.argb(145, 58, 152, 174)
        for (a in 0..7) {
            val ax = x + 26f + a * 62f
            rect.set(ax, baseY - 68f, ax + 38f, baseY - 12f)
            canvas.drawRoundRect(rect, 19f, 19f, fillPaint)
            rect.set(ax + 7f, baseY - 104f, ax + 31f, baseY - 76f)
            canvas.drawRoundRect(rect, 12f, 12f, fillPaint)
        }
        // Central Khaju octagonal bridge pavilion
        fillPaint.color = 0xFFF4A261.toInt()
        fillPaint.alpha = 155
        canvas.drawRect(x + 235f, baseY - 144f, x + 295f, baseY - 118f, fillPaint)
        fillPaint.alpha = 255
    }

    private fun drawIsfahanBazaar(canvas: Canvas, x: Float, worldH: Float, accentColor: Int, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 20f
        fillPaint.color = Color.argb(185, 76, 52, 42)
        canvas.drawRect(x + 12f, baseY - 125f, x + 520f, baseY, fillPaint)
        // Row of Bazaar brick vaults & sunlit oculus shafts
        for (i in 0..3) {
            val bx = x + 78f + i * 124f
            fillPaint.color = Color.argb(195, 96, 66, 50)
            canvas.drawCircle(bx, baseY - 125f, 44f, fillPaint)
            // Skylight sunbeam
            if (ambient) {
                val beamAlpha = (28 + sin((worldTime * 1.3f + i).toDouble()).toFloat() * 10f).toInt().coerceIn(14, 42)
                fillPaint.color = Color.argb(beamAlpha, 255, 230, 170)
                path.reset()
                path.moveTo(bx - 8f, baseY - 165f)
                path.lineTo(bx + 8f, baseY - 165f)
                path.lineTo(bx + 42f, baseY)
                path.lineTo(bx - 42f, baseY)
                path.close()
                canvas.drawPath(path, fillPaint)
            }
            // Recessed arched shop iwan
            fillPaint.color = accentColor
            fillPaint.alpha = 95
            rect.set(bx - 28f, baseY - 82f, bx + 28f, baseY - 6f)
            canvas.drawRoundRect(rect, 28f, 28f, fillPaint)
            fillPaint.alpha = 255
        }
    }

    // --- YAZD LANDMARKS ---

    private fun drawYazdMudAlleys(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 20f
        // Adobe mud-brick alley houses + overhead Sabat arch bridge
        fillPaint.color = Color.argb(190, 118, 62, 34)
        canvas.drawRect(x + 16f, baseY - 135f, x + 185f, baseY, fillPaint)
        canvas.drawRect(x + 285f, baseY - 148f, x + 495f, baseY, fillPaint)
        // Overhead Sabat arched alley tunnel
        canvas.drawRect(x + 175f, baseY - 122f, x + 295f, baseY - 72f, fillPaint)
        fillPaint.color = Color.argb(135, 224, 132, 74)
        rect.set(x + 195f, baseY - 78f, x + 275f, baseY)
        canvas.drawRoundRect(rect, 38f, 38f, fillPaint)
        // Mud-brick domes & recessed wooden doorway
        fillPaint.color = Color.argb(190, 118, 62, 34)
        canvas.drawCircle(x + 100f, baseY - 135f, 36f, fillPaint)
        canvas.drawCircle(x + 410f, baseY - 148f, 40f, fillPaint)
        // Swaying alley lantern / cloth banner
        if (ambient) {
            val sway = sin((worldTime * 3.2f).toDouble()).toFloat() * 8f
            fillPaint.color = 0xFFE63946.toInt()
            fillPaint.alpha = 180
            path.reset()
            path.moveTo(x + 235f, baseY - 72f)
            path.lineTo(x + 247f, baseY - 72f)
            path.lineTo(x + 245f + sway, baseY - 46f)
            path.lineTo(x + 237f + sway, baseY - 46f)
            path.close()
            canvas.drawPath(path, fillPaint)
            fillPaint.alpha = 255
        }
    }

    private fun drawYazdBadgirs(canvas: Canvas, x: Float, worldH: Float, accentColor: Int, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = Color.argb(190, 102, 48, 28)
        canvas.drawRect(x + 20f, baseY - 86f, x + 225f, baseY, fillPaint)
        canvas.drawRect(x + 245f, baseY - 104f, x + 495f, baseY, fillPaint)
        canvas.drawCircle(x + 175f, baseY - 86f, 34f, fillPaint)
        canvas.drawCircle(x + 435f, baseY - 104f, 38f, fillPaint)

        // Tall Yazd Badgirs (Windcatchers) with louvers & timber crossbars
        canvas.drawRect(x + 58f, baseY - 196f, x + 128f, baseY - 86f, fillPaint)
        canvas.drawRect(x + 295f, baseY - 220f, x + 372f, baseY - 104f, fillPaint)
        canvas.drawRect(x + 52f, baseY - 202f, x + 134f, baseY - 192f, fillPaint)
        canvas.drawRect(x + 288f, baseY - 226f, x + 379f, baseY - 216f, fillPaint)

        fillPaint.color = accentColor
        fillPaint.alpha = 140
        for (slot in 0..3) {
            canvas.drawRect(x + 66f + slot * 15f, baseY - 186f, x + 74f + slot * 15f, baseY - 108f, fillPaint)
            canvas.drawRect(x + 304f + slot * 16f, baseY - 210f, x + 313f + slot * 16f, baseY - 124f, fillPaint)
        }
        fillPaint.alpha = 255

        // Gentle wind banners fluttering off Badgir crown
        if (ambient) {
            val flutter = sin((worldTime * 6.5f).toDouble()).toFloat() * 7f
            fillPaint.color = 0xFFFFCA3A.toInt()
            path.reset()
            path.moveTo(x + 288f, baseY - 220f)
            path.lineTo(x + 260f, baseY - 216f + flutter)
            path.lineTo(x + 264f, baseY - 208f + flutter)
            path.lineTo(x + 288f, baseY - 212f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
    }

    private fun drawYazdDesertMirage(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Ab Anbar water reservoir dome flanked by twin Badgirs
        fillPaint.color = Color.argb(185, 118, 56, 30)
        canvas.drawCircle(x + 245f, baseY - 62f, 64f, fillPaint)
        canvas.drawRect(x + 175f, baseY - 64f, x + 315f, baseY, fillPaint)
        // Twin Badgirs
        canvas.drawRect(x + 115f, baseY - 168f, x + 158f, baseY, fillPaint)
        canvas.drawRect(x + 332f, baseY - 168f, x + 375f, baseY, fillPaint)
        fillPaint.color = 0xFFF4A261.toInt()
        fillPaint.alpha = 140
        for (s in 0..2) {
            canvas.drawRect(x + 121f + s * 12f, baseY - 158f, x + 127f + s * 12f, baseY - 82f, fillPaint)
            canvas.drawRect(x + 338f + s * 12f, baseY - 158f, x + 344f + s * 12f, baseY - 82f, fillPaint)
        }
        fillPaint.alpha = 255
        // Heat mirage shimmer band near horizon
        if (ambient) {
            val shimmer = (sin((worldTime * 3.5f).toDouble()).toFloat() * 14f + 38f).toInt()
            fillPaint.color = Color.argb(shimmer, 255, 245, 200)
            canvas.drawRect(x, baseY - 26f, x + 540f, baseY - 10f, fillPaint)
        }
    }

    // --- SHIRAZ LANDMARKS (ALL 4 COMPLETELY DISTINCT!) ---

    private fun drawShirazBaghEram(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Reflecting Garden Pond (Howz) with gentle water ripples
        fillPaint.color = Color.argb(150, 28, 138, 148)
        canvas.drawRect(x + 20f, baseY - 16f, x + 510f, baseY + 20f, fillPaint)
        if (ambient) {
            strokePaint.color = Color.argb(115, 195, 250, 240)
            strokePaint.strokeWidth = 1.8f
            for (r in 0..3) {
                val rx = x + 75f + r * 115f + sin((worldTime * 2.2f + r).toDouble()).toFloat() * 9f
                canvas.drawLine(rx, baseY - 8f, rx + 34f, baseY - 8f, strokePaint)
            }
        }

        // Eram Garden 3-Tier Qajar Pavilion (Emarat) with arched balcony & central pediment
        fillPaint.color = Color.argb(200, 214, 186, 146)
        canvas.drawRect(x + 150f, baseY - 122f, x + 370f, baseY - 16f, fillPaint)
        // Turquoise/floral tiled pediment crown
        fillPaint.color = 0xFF2A9D8F.toInt()
        path.reset()
        path.moveTo(x + 195f, baseY - 122f)
        path.quadTo(x + 260f, baseY - 164f, x + 325f, baseY - 122f)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Arched gallery columns
        fillPaint.color = Color.argb(185, 36, 58, 72)
        for (a in 0..4) {
            val ax = x + 168f + a * 39f
            rect.set(ax, baseY - 102f, ax + 24f, baseY - 62f)
            canvas.drawRoundRect(rect, 12f, 12f, fillPaint)
            rect.set(ax, baseY - 54f, ax + 24f, baseY - 16f)
            canvas.drawRoundRect(rect, 12f, 12f, fillPaint)
        }

        // Tall Swaying Shiraz Cypress Trees (Sarv-e Naz) flanking the pavilion
        val sway = if (ambient) sin((worldTime * 1.9f).toDouble()).toFloat() * 6f else 0f
        fillPaint.color = 0xFF1F6E58.toInt()
        for (t in 0..3) {
            val tx = if (t < 2) x + 48f + t * 52f else x + 412f + (t - 2) * 58f
            path.reset()
            path.moveTo(tx + sway, baseY - 188f)
            path.quadTo(tx + 24f, baseY - 96f, tx + 15f, baseY - 16f)
            path.lineTo(tx - 15f, baseY - 16f)
            path.quadTo(tx - 24f, baseY - 96f, tx + sway, baseY - 188f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
    }

    private fun drawShirazDarvazehQuran(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Iconic Monumental Darvazeh Quran (Quran Gate) stone & brick silhouette
        fillPaint.color = Color.argb(205, 194, 152, 112)
        // Left & Right heavy piers + overhead chamber
        canvas.drawRect(x + 125f, baseY - 162f, x + 415f, baseY - 108f, fillPaint)
        canvas.drawRect(x + 125f, baseY - 108f, x + 195f, baseY, fillPaint)
        canvas.drawRect(x + 345f, baseY - 108f, x + 415f, baseY, fillPaint)
        // Central elevated Quran chamber turret
        canvas.drawRect(x + 215f, baseY - 196f, x + 325f, baseY - 162f, fillPaint)
        // Parapet crenellations (merlons)
        for (m in 0..5) {
            canvas.drawRect(x + 130f + m * 48f, baseY - 172f, x + 155f + m * 48f, baseY - 162f, fillPaint)
        }
        // Central grand pointed roadway arch cutout
        fillPaint.color = Color.argb(160, 48, 62, 92)
        path.reset()
        path.moveTo(x + 205f, baseY)
        path.lineTo(x + 205f, baseY - 72f)
        path.quadTo(x + 270f, baseY - 142f, x + 335f, baseY - 72f)
        path.lineTo(x + 335f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Side pedestrian arches + upper Quran window
        rect.set(x + 146f, baseY - 78f, x + 174f, baseY)
        canvas.drawRoundRect(rect, 14f, 14f, fillPaint)
        rect.set(x + 366f, baseY - 78f, x + 394f, baseY)
        canvas.drawRoundRect(rect, 14f, 14f, fillPaint)
        fillPaint.color = 0xFF2A9D8F.toInt()
        rect.set(x + 245f, baseY - 186f, x + 295f, baseY - 166f)
        canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
    }

    private fun drawShirazPersepolis(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Grand Apadana Limestone Terrace & Double Ceremonial Staircase
        fillPaint.color = Color.argb(190, 96, 68, 64)
        canvas.drawRect(x + 30f, baseY - 46f, x + 505f, baseY, fillPaint)
        // Stepped balustrade
        for (s in 0..4) {
            canvas.drawRect(x + 185f + s * 12f, baseY - 12f - s * 7f, x + 355f - s * 12f, baseY - 5f - s * 7f, fillPaint)
        }
        // Tall Fluted Achaemenid Columns with Double-Bull Capitals
        for (c in 0..3) {
            val cx = x + 78f + c * 118f
            fillPaint.color = Color.argb(195, 134, 98, 86)
            canvas.drawRect(cx, baseY - 186f, cx + 26f, baseY - 46f, fillPaint)
            // Vertical flutes
            strokePaint.color = Color.argb(90, 58, 36, 32)
            strokePaint.strokeWidth = 1.4f
            canvas.drawLine(cx + 8f, baseY - 182f, cx + 8f, baseY - 50f, strokePaint)
            canvas.drawLine(cx + 18f, baseY - 182f, cx + 18f, baseY - 50f, strokePaint)
            // Double-bull capital & bell base
            fillPaint.color = Color.argb(205, 162, 122, 100)
            canvas.drawRect(cx - 14f, baseY - 204f, cx + 40f, baseY - 184f, fillPaint)
            canvas.drawRect(cx - 8f, baseY - 56f, cx + 34f, baseY - 46f, fillPaint)
        }
        // Subtle sunlit golden light beam
        if (ambient) {
            val beamAlpha = (24 + sin((worldTime * 1.4f).toDouble()).toFloat() * 8f).toInt().coerceIn(12, 36)
            fillPaint.color = Color.argb(beamAlpha, 255, 224, 155)
            path.reset()
            path.moveTo(x + 210f, 35f)
            path.lineTo(x + 290f, 35f)
            path.lineTo(x + 390f, baseY)
            path.lineTo(x + 155f, baseY)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
    }

    private fun drawShirazHafezieh(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Hafezieh Stone Colonnade & Garden Terrace
        fillPaint.color = Color.argb(185, 92, 54, 78)
        canvas.drawRect(x + 40f, baseY - 32f, x + 500f, baseY, fillPaint)
        // Iconic Octagonal Copper-Turbaned Hafezieh Pavilion Dome on Slender Columns
        val px = x + 270f
        fillPaint.color = Color.argb(200, 198, 174, 162)
        for (c in -2..2) {
            val colX = px + c * 22f
            canvas.drawRect(colX - 3f, baseY - 134f, colX + 3f, baseY - 32f, fillPaint)
        }
        // Pavilion cornice
        canvas.drawRect(px - 62f, baseY - 144f, px + 62f, baseY - 132f, fillPaint)
        // Iconic scalloped copper-turquoise Hafez dome
        fillPaint.color = 0xFF2A9D8F.toInt()
        path.reset()
        path.moveTo(px - 58f, baseY - 144f)
        path.quadTo(px - 42f, baseY - 196f, px, baseY - 210f)
        path.quadTo(px + 42f, baseY - 196f, px + 58f, baseY - 144f)
        path.close()
        canvas.drawPath(path, fillPaint)
        fillPaint.color = 0xFFFFCA3A.toInt()
        canvas.drawCircle(px, baseY - 214f, 5f, fillPaint)

        // Poetic garden archways & swaying cypresses flanking Hafez tomb
        val sway = if (ambient) sin((worldTime * 1.7f).toDouble()).toFloat() * 5f else 0f
        fillPaint.color = 0xFF22574C.toInt()
        for (s in listOf(-175f, 175f)) {
            val tx = px + s
            path.reset()
            path.moveTo(tx + sway, baseY - 168f)
            path.quadTo(tx + 22f, baseY - 88f, tx + 14f, baseY - 28f)
            path.lineTo(tx - 14f, baseY - 28f)
            path.quadTo(tx - 22f, baseY - 88f, tx + sway, baseY - 168f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
    }

    // --- PLATFORMS, CHECKPOINTS, TRAPS & STAGE-AUTHENTIC PORTALS ---

    private fun drawPlatform(
        canvas: Canvas,
        p: PlatformRuntime,
        region: RegionInfo,
        theme: StageVisualTheme,
        levelId: String,
        worldTime: Float
    ) {
        if (theme == StageVisualTheme.ISFAHAN_SIO_SE_POL) {
            siOSePolRenderer.drawPlatform(canvas, p)
            return
        }
        if (isfahanHeritageRenderer.drawPlatform(canvas, p, theme, levelId)) {
            return
        }
        if (theme == StageVisualTheme.TEHRAN_MILAD_SKYLINE && tehranMiladRenderer.drawPlatform(canvas, p, worldTime)) {
            return
        }
        if (!urbanAndWildlifeRenderer.drawCustomPlatform(canvas, p, worldTime)) {
            worldElementsRenderer.drawPlatform(canvas, p, region, theme)
        }
    }

    private fun drawCheckpointLantern(canvas: Canvas, cp: CheckpointRuntime) {
        val x = cp.def.x
        val y = cp.def.y
        fillPaint.color = 0xFF6C584C.toInt()
        canvas.drawRect(x - 3f, y - 54f, x + 3f, y, fillPaint)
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
        fillPaint.color = if (cp.activated) 0xFF00A8B5.toInt() else 0xFF37474F.toInt()
        canvas.drawCircle(x, y - 74f, 6f, fillPaint)
    }

    private fun drawTrap(
        canvas: Canvas,
        t: TrapRuntime,
        region: RegionInfo,
        theme: StageVisualTheme,
        worldTime: Float,
        ambientEffectsEnabled: Boolean = true
    ) {
        // Multi-stage warning BEFORE spikes shoot out:
        // Stage 0 (proximityShimmer) -> ground seam glint
        // Stage 1 (telegraphProgress > 0) -> ground cracks + amber glow + tremor
        if (t.def.type == TrapType.HIDDEN_SPIKE) {
            val clueStrength = maxOf(t.proximityShimmer * 0.6f, t.telegraphProgress)
            if (clueStrength > 0.04f && !t.isDeadly) {
                val baseY = t.y + t.height
                // Amber warning strip + ground crack zigzags
                fillPaint.color = Color.argb((clueStrength * 190).toInt().coerceIn(0, 220), 255, 190, 60)
                canvas.drawRect(t.x + 2f + t.shakeOffset, baseY - 5f, t.x + t.width - 2f + t.shakeOffset, baseY, fillPaint)
                strokePaint.color = Color.argb((clueStrength * 230).toInt().coerceIn(0, 240), 230, 57, 70)
                strokePaint.strokeWidth = 2f
                val step = t.width / 3f
                for (k in 0..2) {
                    val kx = t.x + k * step + step * 0.5f + t.shakeOffset
                    canvas.drawLine(kx - 5f, baseY - 1f, kx, baseY - 7f * clueStrength, strokePaint)
                    canvas.drawLine(kx, baseY - 7f * clueStrength, kx + 5f, baseY - 1f, strokePaint)
                }
            }
        }

        // Floor drop-shadow under Falling Ceiling so player has a fair visual cue
        if (t.def.type == TrapType.FALLING_CEILING && t.isVisible && !t.hasLanded) {
            val dropDist = if (t.def.moveDy != 0f) t.def.moveDy else 220f
            val shadowY = t.def.y + dropDist + t.height - 4f
            val progress = ((t.y - t.def.y) / dropDist).coerceIn(0f, 1f)
            val shadowAlpha = (65 + t.telegraphProgress * 100 + progress * 70).toInt().coerceIn(0, 210)
            fillPaint.color = Color.argb(shadowAlpha, 10, 12, 16)
            canvas.drawOval(t.x + 4f, shadowY - 4f, t.x + t.width - 4f, shadowY + 6f, fillPaint)
        }

        // Turquoise shimmer outline for nearby Invisible Platforms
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
                drawLandmarkArchitecturalBlock(canvas, t, drawX, region, theme)
            }

            TrapType.MOVING_OBSTACLE -> {
                val handledByTehran = theme == StageVisualTheme.TEHRAN_MILAD_SKYLINE &&
                    tehranMiladRenderer.drawMovingHazard(canvas, t, drawX, ambientEffectsEnabled)
                if (!handledByTehran && !urbanAndWildlifeRenderer.drawCustomMovingHazard(canvas, t, drawX, worldTime)) {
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
                    region = region,
                    theme = theme
                )
                if (t.messageTimer > 0f && t.messageFa.isNotEmpty()) {
                    textPaint.color = 0xFFFFCA3A.toInt()
                    canvas.drawText(t.messageFa, drawX + t.width * 0.5f, t.y - 14f, textPaint)
                }
            }

            TrapType.MOVING_EXIT -> Unit

            TrapType.FOUNTAIN_JET -> {
                worldElementsRenderer.drawFountainJet(canvas, t, worldTime)
            }

            TrapType.SPRING_PAD,
            TrapType.FRAGILE_BRIDGE,
            TrapType.WIND_UPDRAFT,
            TrapType.WATERFALL_ZONE,
            TrapType.SWINGING_ROPE,
            TrapType.PRESSURE_PLATE,
            TrapType.LEVER_SWITCH,
            TrapType.ACTIVATABLE_GATE,
            TrapType.ACTIVATABLE_BRIDGE -> {
                worldElementsRenderer.drawInteractiveMechanic(canvas, t, drawX, region, theme, worldTime)
            }
        }
    }

    private fun drawLandmarkArchitecturalBlock(
        canvas: Canvas,
        t: TrapRuntime,
        drawX: Float,
        region: RegionInfo,
        theme: StageVisualTheme
    ) {
        if (isfahanHeritageRenderer.drawArchitecturalBlock(canvas, t, drawX, theme)) {
            if (t.isDeadly) {
                drawPersianSpikes(canvas, drawX + 2f, t.y + t.height - 10f, t.width - 4f, 10f, 0xFFE63946.toInt())
            }
            return
        }
        if (worldElementsRenderer.drawCustomVisualBlock(canvas, t, drawX, region, theme)) {
            if (t.isDeadly) {
                drawPersianSpikes(canvas, drawX + 2f, t.y + t.height - 10f, t.width - 4f, 10f, 0xFFE63946.toInt())
            }
            return
        }
        rect.set(drawX, t.y, drawX + t.width, t.y + t.height)
        when (theme) {
            StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> {
                // Fluted Persepolis Limestone Column + Bull-Head Capital
                fillPaint.color = 0xFF7D7062.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                // Capital & base bands
                fillPaint.color = 0xFFB8A389.toInt()
                canvas.drawRect(drawX - 3f, t.y, drawX + t.width + 3f, t.y + 11f, fillPaint)
                canvas.drawRect(drawX - 2f, t.y + t.height - 10f, drawX + t.width + 2f, t.y + t.height, fillPaint)
                // Vertical flutes
                strokePaint.color = Color.argb(110, 42, 34, 28)
                strokePaint.strokeWidth = 1.6f
                var fx = drawX + 10f
                while (fx < drawX + t.width - 8f) {
                    canvas.drawLine(fx, t.y + 12f, fx, t.y + t.height - 12f, strokePaint)
                    fx += 10f
                }
            }
            StageVisualTheme.YAZD_MUD_ALLEYS,
            StageVisualTheme.YAZD_BADGIR_SKYLINE,
            StageVisualTheme.YAZD_DESERT_MIRAGE -> {
                // Yazd Windcatcher (Badgir) or Mud-brick Block with air-vent louvers & timber poles
                fillPaint.color = 0xFFA65A36.toInt()
                canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
                fillPaint.color = 0xFFD99559.toInt()
                canvas.drawRect(drawX + 2f, t.y + 2f, drawX + t.width - 2f, t.y + 9f, fillPaint)
                // Badgir vertical slots if tall
                if (t.height > 56f) {
                    fillPaint.color = 0xFF4A2511.toInt()
                    val slots = 3
                    val sw = (t.width - 16f) / slots
                    for (s in 0 until slots) {
                        val sx = drawX + 8f + s * sw
                        canvas.drawRect(sx, t.y + 14f, sx + sw * 0.55f, t.y + t.height - 14f, fillPaint)
                    }
                }
            }
            StageVisualTheme.SHIRAZ_HAFEZIEH,
            StageVisualTheme.SHIRAZ_BAGH_ERAM -> {
                // Carved garden stone column with turquoise diamond medallion
                fillPaint.color = 0xFF726478.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                fillPaint.color = 0xFF2A9D8F.toInt()
                canvas.drawCircle(drawX + t.width * 0.5f, t.y + t.height * 0.5f, minOf(t.width, t.height) * 0.22f, fillPaint)
            }
            else -> {
                // Isfahan / Quran Gate glazed masonry block
                fillPaint.color = if (t.def.type == TrapType.DYNAMIC_ENVIRONMENT) region.palette.platformBodyColor else 0xFF16425B.toInt()
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                fillPaint.color = 0xFF00A8B5.toInt()
                canvas.drawRect(drawX + 4f, t.y + 6f, drawX + t.width - 4f, t.y + 12f, fillPaint)
            }
        }

        strokePaint.color = if (t.telegraphProgress > 0.1f) 0xFFFFCA3A.toInt() else 0xFF18252D.toInt()
        strokePaint.strokeWidth = 2.2f
        canvas.drawRoundRect(rect, 6f, 6f, strokePaint)

        if (t.isDeadly) {
            drawPersianSpikes(canvas, drawX + 2f, t.y + t.height - 10f, t.width - 4f, 10f, 0xFFE63946.toInt())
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
        region: RegionInfo,
        theme: StageVisualTheme
    ) {
        if (!isFake && theme == StageVisualTheme.TEHRAN_MILAD_SKYLINE &&
            tehranMiladRenderer.drawExitPortal(canvas, x, y, width, height, pulsePhase)
        ) {
            return
        }
        if (!isFake && isfahanHeritageRenderer.drawExitPortal(canvas, x, y, width, height, pulsePhase, theme)) {
            return
        }
        val pulse = 1f + sin(pulsePhase.toDouble()).toFloat() * 0.06f
        val cx = x + width * 0.5f
        val cy = y + height * 0.5f

        val frameColor = when {
            isFake -> 0xFFE63946.toInt()
            shimmer > 0.25f && sin((pulsePhase * 5f).toDouble()) > 0.4 -> 0xFFE63946.toInt()
            theme == StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> 0xFFB89F7A.toInt()
            theme == StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> 0xFFD4A373.toInt()
            theme == StageVisualTheme.SHIRAZ_HAFEZIEH -> 0xFF2A9D8F.toInt()
            else -> 0xFFF4A261.toInt()
        }

        fillPaint.color = frameColor
        if (!worldElementsRenderer.drawCustomPortalFrame(canvas, x, y, width, height, theme, frameColor)) {
            when (theme) {
                StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> {
                    // Persepolis monumental square jamb & winged cornice lintel
                    canvas.drawRect(x - 6f, y - 4f, x + width + 6f, y + height, fillPaint)
                    canvas.drawRect(x - 11f, y - 12f, x + width + 11f, y - 2f, fillPaint)
                }
                StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> {
                    // Darvazeh Quran crenellated arch gate
                    canvas.drawRect(x - 6f, y - 6f, x + width + 6f, y + height, fillPaint)
                    for (m in 0..3) {
                        canvas.drawRect(x - 5f + m * 15f, y - 13f, x + 5f + m * 15f, y - 6f, fillPaint)
                    }
                }
                StageVisualTheme.SHIRAZ_HAFEZIEH -> {
                    // Hafezieh pavilion dome top over slender doorway
                    canvas.drawRect(x - 5f, y + 6f, x + width + 5f, y + height, fillPaint)
                    path.reset()
                    path.moveTo(x - 10f, y + 8f)
                    path.quadTo(cx, y - 18f, x + width + 10f, y + 8f)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                }
                else -> {
                    // Classic Persian Pointed Iwan Arch Frame
                    path.reset()
                    path.moveTo(x - 5f, y + height)
                    path.lineTo(x - 5f, y + height * 0.40f)
                    path.quadTo(x - 2f, y + 4f, cx, y - 6f)
                    path.quadTo(x + width + 2f, y + 4f, x + width + 5f, y + height * 0.40f)
                    path.lineTo(x + width + 5f, y + height)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                }
            }
        }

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
        strokePaint.strokeWidth = 2.2f
        rect.set(x - 5f, y, x + width + 5f, y + height)
        canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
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
        cameraY: Float,
        viewWorldW: Float,
        viewWorldH: Float,
        windForceX: Float,
        worldTime: Float
    ) {
        val dir = if (windForceX >= 0f) 1f else -1f
        strokePaint.color = Color.argb(125, 255, 232, 180)
        strokePaint.strokeWidth = 2.2f
        for (i in 0..7) {
            val offset = ((worldTime * 420f * dir + i * 150f) % (viewWorldW + 120f) + (viewWorldW + 120f)) % (viewWorldW + 120f)
            val sx = cameraX + offset - 60f
            val sy = cameraY + 65f + (i * 63f) % (viewWorldH - 120f)
            canvas.drawLine(sx, sy, sx + 55f * dir, sy + 4f, strokePaint)
        }
    }
}
