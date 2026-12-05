package com.example.core.game

import android.content.Context
import android.graphics.Canvas
import com.example.core.audio.SoundEngine
import com.example.core.collision.CollisionSystem
import com.example.core.input.GameInputState
import com.example.core.physics.PhysicsSystem
import com.example.core.rendering.EnvironmentTransitionController
import com.example.core.rendering.GameRenderer
import com.example.core.rendering.Particle
import com.example.features.levels.LevelDefinition
import com.example.features.levels.TrapType
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.obstacles.UrbanPropRuntime
import com.example.features.obstacles.WildlifeRuntime
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkin
import com.example.features.player.PlayerSkinCatalog
import com.example.features.regionsession.ActiveSegmentRenderSlice
import com.example.features.regionsession.ActiveWorldSlice
import com.example.features.regionsession.RegionDefinition
import com.example.features.regionsession.RegionSessionCatalog
import com.example.features.regionsession.RegionSessionState
import com.example.features.traps.CheckpointRuntime
import com.example.features.traps.ExitRuntime
import com.example.features.traps.TrapRuntime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class EnginePhase {
    PLAYING,
    PAUSED,
    DYING,
    VICTORY
}

data class HudSnapshot(
    val elapsedMs: Long = 0L,
    val deathsInRun: Int = 0,
    val gemsCollected: Int = 0,
    val totalGems: Int = 0,
    val phase: EnginePhase = EnginePhase.PLAYING,
    val dashReadyFraction: Float = 1f,
    val windActive: Boolean = false,
    val waterCurrentActive: Boolean = false,
    val sandstormActive: Boolean = false,
    val envEventLabelFa: String = "",
    val checkpointActivated: Boolean = false,
    val remainingChances: Int = 3,
    val maxChances: Int = 3,
    val airBoostReady: Boolean = true,
    val respawnEpoch: Int = 0
)

interface GameSessionListener {
    fun onLevelCompleted(elapsedMs: Long, deathsInRun: Int, gemsCollected: Int, totalGems: Int)
    fun onPlayerDied(deathsInRun: Int)
    fun onRelicsDiscovered(relicIds: List<String>) {}
    fun onRegionSessionCompleted(
        region: RegionDefinition,
        elapsedMs: Long,
        deathsInRun: Int,
        gemsCollected: Int,
        totalGems: Int
    ) {}
    fun onRegionSegmentChanged(state: RegionSessionState) {}
}

class GameEngine(
    val input: GameInputState,
    private val soundEngine: SoundEngine,
    private val listener: GameSessionListener
) {
    companion object {
        const val VIEWPORT_WORLD_HEIGHT = 540f
    }

    private val physics = PhysicsSystem()
    private val collision = CollisionSystem()
    private val transitionController = EnvironmentTransitionController()
    private val renderer by lazy { GameRenderer() }

    private val lock = Any()

    private var currentLevel: LevelDefinition? = null
    private var activeRegion: RegionDefinition? = null
    private var activeSlice: ActiveWorldSlice? = null
    private var activeSegmentId: String = ""
    private val preloadedSegmentIds = LinkedHashSet<String>()
    private val visitedSegmentIds = LinkedHashSet<String>()
    private val sessionCollectedIds = LinkedHashSet<String>()
    private val discoveredCheckpointIds = LinkedHashSet<String>()
    private var activeCheckpointId: String? = null
    private var activeCheckpointSegmentId: String? = null
    private var regionCompleted: Boolean = false
    private var preloadContext: Context? = null

    private var currentSkin: PlayerSkin = PlayerSkinCatalog.skins.first()
    private var currentGender: CharacterGender = CharacterGender.BOY

    @Volatile var ambientEffectsEnabled: Boolean = true

    private val player = PlayerEntity()
    private var platforms = emptyList<PlatformRuntime>()
    private var traps = emptyList<TrapRuntime>()
    private var collectibles = emptyList<CollectibleRuntime>()
    private var checkpoints = emptyList<CheckpointRuntime>()
    private var wildlife = emptyList<WildlifeRuntime>()
    private var urbanProps = emptyList<UrbanPropRuntime>()
    private var exit: ExitRuntime? = null
    private val particles = ArrayList<Particle>(64)

    // Hybrid Checkpoint + Chances state
    private var activeCheckpointX: Float? = null
    private var activeCheckpointY: Float? = null
    private var checkpointCollectedGemIds: Set<String> = emptySet()
    private var remainingChances: Int = 3
    private var maxChances: Int = 3
    private var respawnEpoch: Int = 0

    private var phase: EnginePhase = EnginePhase.PLAYING
    private var worldTime: Float = 0f
    private var elapsedPlayTimeSec: Float = 0f
    private var deathAnimTimer: Float = 0f
    private var deathsInRun: Int = 0
    private var gemsCollected: Int = 0
    private var cameraX: Float = 0f
    private var cameraY: Float = 0f
    private var cameraLookAheadX: Float = 0f
    private var cameraLookAheadY: Float = 0f
    private var lastViewWidth: Int = 1280
    private var lastViewHeight: Int = 720
    private var cameraShake: Float = 0f
    private var activeWindForceX: Float = 0f
    private var activeWaterCurrentActive: Boolean = false
    private var activeSandstormActive: Boolean = false
    private var activeEnvLabelFa: String = ""
    private var fountainSoundCooldown: Float = 0f
    private var windSoundCooldown: Float = 0f

    private val _hudState = MutableStateFlow(HudSnapshot())
    val hudState: StateFlow<HudSnapshot> = _hudState.asStateFlow()

    private val _regionSessionState = MutableStateFlow<RegionSessionState?>(null)
    val regionSessionState: StateFlow<RegionSessionState?> = _regionSessionState.asStateFlow()

    fun loadLevel(
        level: LevelDefinition,
        skin: PlayerSkin,
        gender: CharacterGender = currentGender
    ) {
        synchronized(lock) {
            clearRegionSessionStateLocked()
            currentLevel = level
            currentSkin = skin
            currentGender = gender
            platforms = level.platforms.map { PlatformRuntime(it) }
            traps = level.traps.map { TrapRuntime(it, level.difficulty) }
            collectibles = level.collectibles.map { CollectibleRuntime(it) }
            checkpoints = level.checkpoints.map { CheckpointRuntime(it) }
            wildlife = level.wildlife.map { WildlifeRuntime(it) }
            urbanProps = level.urbanProps.map { UrbanPropRuntime(it) }
            exit = ExitRuntime(level.exit)
            deathsInRun = 0
            elapsedPlayTimeSec = 0f
            maxChances = level.difficulty.defaultChances
            remainingChances = maxChances
            activeCheckpointX = null
            activeCheckpointY = null
            checkpointCollectedGemIds = emptySet()
            resetWorldStateLocked(fromCheckpoint = false)
            emitHudLocked()
        }
    }

    fun loadRegionSession(
        region: RegionDefinition,
        skin: PlayerSkin,
        gender: CharacterGender = currentGender
    ) {
        synchronized(lock) {
            val startSegment = region.findSegment(region.startSegmentId) ?: region.segments.firstOrNull() ?: return
            activeRegion = region
            activeSlice = ActiveWorldSlice()
            activeSegmentId = startSegment.segmentId
            preloadedSegmentIds.clear()
            preloadedSegmentIds.add(startSegment.segmentId)
            visitedSegmentIds.clear()
            visitedSegmentIds.add(startSegment.segmentId)
            sessionCollectedIds.clear()
            discoveredCheckpointIds.clear()
            activeCheckpointId = null
            activeCheckpointSegmentId = null
            regionCompleted = false

            currentSkin = skin
            currentGender = gender
            currentLevel = region.toSyntheticLevelDefinition(startSegment)
            preloadContext?.let { ctx -> renderer.preloadAssets(ctx, startSegment.visualTheme) }

            deathsInRun = 0
            elapsedPlayTimeSec = 0f
            maxChances = startSegment.difficulty.defaultChances
            remainingChances = maxChances
            activeCheckpointX = null
            activeCheckpointY = null
            checkpointCollectedGemIds = emptySet()

            resetWorldStateLocked(fromCheckpoint = false)
            emitHudLocked()
            emitRegionSessionLocked()
        }
    }

    fun clearSession() {
        synchronized(lock) {
            clearRegionSessionStateLocked()
            currentLevel = null
            platforms = emptyList()
            traps = emptyList()
            collectibles = emptyList()
            checkpoints = emptyList()
            wildlife = emptyList()
            urbanProps = emptyList()
            exit = null
            particles.clear()
            input.clearAll()
        }
    }

    private fun clearRegionSessionStateLocked() {
        activeRegion = null
        activeSlice = null
        activeSegmentId = ""
        preloadedSegmentIds.clear()
        visitedSegmentIds.clear()
        sessionCollectedIds.clear()
        discoveredCheckpointIds.clear()
        activeCheckpointId = null
        activeCheckpointSegmentId = null
        regionCompleted = false
        _regionSessionState.value = null
    }

    fun updateSkin(skin: PlayerSkin) {
        synchronized(lock) {
            currentSkin = skin
        }
    }

    fun updateGender(gender: CharacterGender) {
        synchronized(lock) {
            currentGender = gender
        }
    }

    fun restartFullRun() {
        synchronized(lock) {
            val region = activeRegion
            if (region != null) {
                loadRegionSession(region, currentSkin, currentGender)
                return
            }
            val lvl = currentLevel ?: return
            deathsInRun = 0
            elapsedPlayTimeSec = 0f
            maxChances = lvl.difficulty.defaultChances
            remainingChances = maxChances
            activeCheckpointX = null
            activeCheckpointY = null
            checkpointCollectedGemIds = emptySet()
            checkpoints.forEach { it.reset() }
            resetWorldStateLocked(fromCheckpoint = false)
            emitHudLocked()
        }
    }

    fun quickRespawn() {
        synchronized(lock) {
            val useCheckpoint = activeCheckpointX != null && (activeRegion != null || remainingChances > 0)
            resetWorldStateLocked(fromCheckpoint = useCheckpoint)
            emitHudLocked()
            emitRegionSessionLocked()
        }
    }

    fun setPaused(paused: Boolean) {
        synchronized(lock) {
            if (paused && phase == EnginePhase.PLAYING) {
                phase = EnginePhase.PAUSED
                input.clearAll()
                emitHudLocked()
            } else if (!paused && phase == EnginePhase.PAUSED) {
                phase = EnginePhase.PLAYING
                emitHudLocked()
            }
        }
    }

    private fun resetWorldStateLocked(fromCheckpoint: Boolean) {
        val region = activeRegion
        val slice = activeSlice
        if (region != null && slice != null) {
            val targetSegId = if (fromCheckpoint) (activeCheckpointSegmentId ?: region.startSegmentId) else region.startSegmentId
            val targetSeg = region.findSegment(targetSegId) ?: region.segments.first()

            if (!fromCheckpoint) {
                sessionCollectedIds.clear()
                discoveredCheckpointIds.clear()
                activeCheckpointId = null
                activeCheckpointSegmentId = null
                activeCheckpointX = null
                activeCheckpointY = null
                checkpointCollectedGemIds = emptySet()
                remainingChances = maxChances
                regionCompleted = false
                visitedSegmentIds.clear()
                visitedSegmentIds.add(targetSeg.segmentId)
                slice.clear()
                slice.activateSegment(targetSeg, sessionCollectedIds, discoveredCheckpointIds)
            } else {
                // Ensure the respawn checkpoint segment and any overlapping neighbor are streamed cleanly
                if (!slice.isLoaded(targetSeg.segmentId)) {
                    slice.activateSegment(targetSeg, sessionCollectedIds, discoveredCheckpointIds)
                }
                val spawnPreviewX = activeCheckpointX ?: (targetSeg.localSpawnX + targetSeg.worldOffsetX)
                targetSeg.connectionOut?.let { conn ->
                    if (spawnPreviewX >= conn.streamInStartX) {
                        region.findSegment(conn.toSegmentId)?.let { nextSeg ->
                            slice.activateSegment(nextSeg, sessionCollectedIds, discoveredCheckpointIds)
                        }
                    }
                }
                region.segments.forEach { prev ->
                    val conn = prev.connectionOut
                    if (conn != null && conn.toSegmentId == targetSeg.segmentId && spawnPreviewX < conn.unloadPreviousAfterX) {
                        slice.activateSegment(prev, sessionCollectedIds, discoveredCheckpointIds)
                    }
                }
                slice.resetDynamicObjects(sessionCollectedIds, discoveredCheckpointIds)
            }

            syncRuntimeCollectionsFromSliceLocked(slice)
            activeSegmentId = targetSeg.segmentId
            val lvl = region.toSyntheticLevelDefinition(targetSeg)
            currentLevel = lvl
            val spawnX = if (fromCheckpoint) {
                activeCheckpointX ?: (targetSeg.localSpawnX + targetSeg.worldOffsetX)
            } else {
                targetSeg.localSpawnX + targetSeg.worldOffsetX
            }
            val spawnY = if (fromCheckpoint) {
                activeCheckpointY ?: (targetSeg.localSpawnY + targetSeg.worldOffsetY)
            } else {
                targetSeg.localSpawnY + targetSeg.worldOffsetY
            }
            player.resetTo(spawnX, spawnY)
            gemsCollected = sessionCollectedIds.size
            particles.clear()
            deathAnimTimer = 0f
            cameraShake = 0f
            snapCameraToSpawnLocked(lvl, spawnX, spawnY)
            activeWindForceX = 0f
            activeWaterCurrentActive = false
            activeSandstormActive = false
            activeEnvLabelFa = ""
            fountainSoundCooldown = 0f
            windSoundCooldown = 0f
            phase = EnginePhase.PLAYING
            respawnEpoch++
            input.clearAll()
            return
        }

        val lvl = currentLevel ?: return
        val spawnX = if (fromCheckpoint) (activeCheckpointX ?: lvl.spawnX) else lvl.spawnX
        val spawnY = if (fromCheckpoint) (activeCheckpointY ?: lvl.spawnY) else lvl.spawnY
        player.resetTo(spawnX, spawnY)

        platforms.forEach { it.reset() }
        traps.forEach { it.reset() }
        wildlife.forEach { it.reset() }
        urbanProps.forEach { it.reset() }
        exit?.reset()
        particles.clear()

        if (fromCheckpoint) {
            var restored = 0
            collectibles.forEach { c ->
                val alreadySaved = checkpointCollectedGemIds.contains(c.def.id)
                c.reset()
                c.collected = alreadySaved
                if (alreadySaved) restored++
            }
            gemsCollected = restored
        } else {
            collectibles.forEach { it.reset() }
            checkpoints.forEach { it.reset() }
            gemsCollected = 0
            activeCheckpointX = null
            activeCheckpointY = null
            checkpointCollectedGemIds = emptySet()
            remainingChances = maxChances
        }

        deathAnimTimer = 0f
        cameraShake = 0f
        snapCameraToSpawnLocked(lvl, spawnX, spawnY)
        activeWindForceX = 0f
        activeWaterCurrentActive = false
        activeSandstormActive = false
        activeEnvLabelFa = ""
        fountainSoundCooldown = 0f
        windSoundCooldown = 0f
        phase = EnginePhase.PLAYING
        respawnEpoch++
        // Guarantee completely stationary player with zero carried touches or buffered jumps
        input.clearAll()
    }

    private fun syncRuntimeCollectionsFromSliceLocked(slice: ActiveWorldSlice) {
        platforms = slice.platforms
        traps = slice.traps
        collectibles = slice.collectibles
        checkpoints = slice.checkpoints
        wildlife = slice.wildlife
        urbanProps = slice.urbanProps
        exit = slice.exit
    }

    private fun snapCameraToSpawnLocked(lvl: LevelDefinition, spawnX: Float, spawnY: Float) {
        val effW = lastViewWidth.coerceAtLeast(640)
        val effH = lastViewHeight.coerceAtLeast(360)
        val scale = effH.toFloat() / VIEWPORT_WORLD_HEIGHT
        val viewWorldW = (effW.toFloat() / scale).coerceAtLeast(320f)
        val maxCamX = (lvl.worldWidth - viewWorldW).coerceAtLeast(0f)
        val maxCamY = (lvl.worldHeight - VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)
        val activeSeg = activeRegion?.findSegment(activeSegmentId)
        val rawSegMinCamY = activeSeg?.worldOffsetY ?: 0f
        val rawSegMaxCamY = if (activeSeg != null) {
            activeSeg.worldOffsetY + (activeSeg.localHeight - VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)
        } else {
            maxCamY
        }
        val bothPilotLoaded = activeSlice?.let {
            it.isLoaded(RegionSessionCatalog.ISFAHAN_SEG_4_ID) &&
                it.isLoaded(RegionSessionCatalog.ISFAHAN_SEG_5_ID)
        } ?: false
        val playerCenterX = spawnX + player.width * 0.5f
        val segMinCamY = transitionController.resolveSmoothCameraMinY(
            region = activeRegion,
            activeSegment = activeSeg,
            playerCenterX = playerCenterX,
            areBothPilotSegmentsLoaded = bothPilotLoaded,
            fallbackMinY = rawSegMinCamY
        )
        val segMaxCamY = transitionController.resolveSmoothCameraMaxY(
            region = activeRegion,
            activeSegment = activeSeg,
            playerCenterX = playerCenterX,
            areBothPilotSegmentsLoaded = bothPilotLoaded,
            viewportWorldHeight = VIEWPORT_WORLD_HEIGHT,
            fallbackMaxY = rawSegMaxCamY
        )
        cameraLookAheadX = 0f
        cameraLookAheadY = 0f
        cameraX = (playerCenterX - viewWorldW * 0.38f).coerceIn(0f, maxCamX)
        cameraY = (spawnY + player.height * 0.5f - VIEWPORT_WORLD_HEIGHT * 0.62f).coerceIn(segMinCamY, segMaxCamY)
    }

    fun update(dt: Float, viewWidth: Int, viewHeight: Int) {
        synchronized(lock) {
            val lvl = currentLevel ?: return
            if (viewWidth > 0 && viewHeight > 0) {
                lastViewWidth = viewWidth
                lastViewHeight = viewHeight
            }
            val clampedDt = dt.coerceIn(0.001f, 0.033f)
            worldTime += clampedDt

            if (cameraShake > 0f) {
                cameraShake = (cameraShake - clampedDt * 28f).coerceAtLeast(0f)
            }
            updateParticlesLocked(clampedDt)

            when (phase) {
                EnginePhase.PAUSED -> return
                EnginePhase.VICTORY -> {
                    player.animTime += clampedDt
                    return
                }
                EnginePhase.DYING -> {
                    deathAnimTimer -= clampedDt
                    player.animTime += clampedDt
                    if (deathAnimTimer <= 0f) {
                        val region = activeRegion
                        if (region != null) {
                            val hasCheckpoint = activeCheckpointX != null
                            if (hasCheckpoint && remainingChances > 0) {
                                remainingChances--
                            }
                            resetWorldStateLocked(fromCheckpoint = hasCheckpoint)
                            emitHudLocked()
                            emitRegionSessionLocked()
                        } else {
                            val hasCheckpointChance = activeCheckpointX != null && remainingChances > 0
                            if (hasCheckpointChance) {
                                remainingChances--
                                resetWorldStateLocked(fromCheckpoint = true)
                            } else {
                                resetWorldStateLocked(fromCheckpoint = false)
                            }
                            emitHudLocked()
                        }
                    }
                    return
                }
                EnginePhase.PLAYING -> Unit
            }

            elapsedPlayTimeSec += clampedDt

            if (fountainSoundCooldown > 0f) {
                fountainSoundCooldown = (fountainSoundCooldown - clampedDt).coerceAtLeast(0f)
            }
            if (windSoundCooldown > 0f) {
                windSoundCooldown = (windSoundCooldown - clampedDt).coerceAtLeast(0f)
            }

            // 0. Region Session seamless segment preloading, streaming & transition handling
            val region = activeRegion
            val slice = activeSlice
            if (region != null && slice != null) {
                handleRegionStreamingAndTransitionsLocked(region, slice)
            }

            // 1. Environment events (Yazd wind gusts, Kerman Shahdad sandstorms, Khuzestan/Hormozgan water currents)
            activeWindForceX = 0f
            activeWaterCurrentActive = false
            activeSandstormActive = false
            activeEnvLabelFa = ""
            val activeEnvEvents = if (region != null) {
                region.findSegment(activeSegmentId)?.environmentEvents ?: emptyList()
            } else {
                lvl.environmentEvents
            }
            for (ev in activeEnvEvents) {
                if (ev.periodSec > 0f) {
                    val mod = worldTime % ev.periodSec
                    if (mod < ev.activeDurationSec) {
                        when {
                            ev.type.equals("WIND_GUST", ignoreCase = true) -> {
                                activeWindForceX += ev.forceX
                                if (activeEnvLabelFa.isEmpty()) activeEnvLabelFa = "باد شدید!"
                            }
                            ev.type.equals("SAND_STORM", ignoreCase = true) -> {
                                activeWindForceX += ev.forceX
                                activeSandstormActive = true
                                activeEnvLabelFa = "طوفان شن!"
                            }
                            ev.type.equals("WATER_CURRENT", ignoreCase = true) -> {
                                activeWindForceX += ev.forceX
                                activeWaterCurrentActive = true
                                activeEnvLabelFa = "جریان آب!"
                            }
                        }
                    }
                }
            }

            // 2. Update platforms, collectibles, urban props, and wildlife
            for (p in platforms) p.update(clampedDt)
            for (c in collectibles) c.update(clampedDt)
            for (u in urbanProps) u.update(clampedDt)
            for (w in wildlife) w.update(clampedDt, player)

            val riding = player.ridingPlatform
            if (player.isGrounded && riding != null && player.attachedRopeId == null) {
                player.x += riding.deltaX
                player.y += riding.deltaY
            }

            // 3. Step player physics (or handle swinging rope hang/release)
            val prevX = player.x
            val prevY = player.y
            var justReleasedRope = false
            if (player.attachedRopeId != null) {
                val activeRope = traps.find { it.def.id == player.attachedRopeId && it.def.type == TrapType.SWINGING_ROPE }
                if (activeRope == null) {
                    player.attachedRopeId = null
                } else {
                    player.ropeCooldownTimer = (player.ropeCooldownTimer - clampedDt).coerceAtLeast(0f)
                    player.isGrounded = false
                    player.canAirBoost = true
                    player.airBoostUsed = false
                    player.isBackflipping = false
                    player.backflipAngleDeg = 0f
                    if (input.consumeJumpJustPressed()) {
                        val len = activeRope.def.height.coerceAtLeast(60f)
                        val swingVx = cos(activeRope.currentRopeAngleRad.toDouble()).toFloat() * len * activeRope.ropeAngularVelRad
                        val dir = when {
                            input.rightHeld && !input.leftHeld -> 1f
                            input.leftHeld && !input.rightHeld -> -1f
                            swingVx >= 0f -> 1f
                            else -> -1f
                        }
                        player.attachedRopeId = null
                        player.ropeCooldownTimer = 0.36f
                        player.facingRight = dir > 0f
                        player.vx = (swingVx * 0.72f + dir * 245f).coerceIn(-390f, 390f)
                        player.vy = -565f
                        player.envLaunchNoCut = true
                        justReleasedRope = true
                        soundEngine.playJump()
                        spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height * 0.5f, 8, 0xFFFFF8EE.toInt())
                    }
                }
            }

            if (player.attachedRopeId == null && !justReleasedRope) {
                val physEvents = physics.stepPreCollision(
                    player = player,
                    input = input,
                    dt = clampedDt,
                    allowDash = lvl.hasDash,
                    windForceX = activeWindForceX,
                    difficulty = lvl.difficulty,
                    allowAirBoost = true
                )
                if (physEvents.jumped) {
                    soundEngine.playJump()
                    spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height, 6, 0xFFFFF8EE.toInt())
                }
                if (physEvents.airBoosted) {
                    soundEngine.playAirBoost()
                    spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height * 0.8f, 10, 0xFF4DD0E1.toInt())
                }
                if (physEvents.dashed) {
                    soundEngine.playDash()
                    spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height * 0.5f, 10, 0xFF00E5FF.toInt())
                }
            }

            // 4. Resolve collisions (always uses unrotated player hitbox)
            val activeExit = exit
            val outcome = collision.resolveWorldCollisions(
                player = player,
                prevX = prevX,
                prevY = prevY,
                platforms = platforms,
                traps = traps,
                collectibles = collectibles,
                exit = activeExit,
                worldWidth = lvl.worldWidth
            )

            // 5. Checkpoints
            for (cp in checkpoints) {
                if (cp.update(clampedDt, player)) {
                    activeCheckpointX = (cp.def.x - player.width * 0.5f).coerceIn(0f, lvl.worldWidth - player.width)
                    activeCheckpointY = (cp.def.y - player.height - 6f)
                    if (region != null) {
                        discoveredCheckpointIds.add(cp.def.id)
                        activeCheckpointId = cp.def.id
                        activeCheckpointSegmentId = cp.def.id.substringBefore("::", activeSegmentId)
                        checkpointCollectedGemIds = sessionCollectedIds.toSet()
                    } else {
                        checkpointCollectedGemIds = collectibles.filter { it.collected }.map { it.def.id }.toSet()
                    }
                    remainingChances = maxChances
                    soundEngine.playCheckpoint()
                    spawnDustBurst(cp.def.x, cp.def.y - 26f, 16, 0xFFFFCA3A.toInt())
                }
            }

            // 6. Update traps, sync switch-to-gate/bridge links, and update rope attach position
            syncSwitchTargetsLocked()
            for (t in traps) {
                t.update(
                    dt = clampedDt,
                    player = player,
                    playerStoodOn = outcome.stoodOnTraps.contains(t),
                    onTelegraph = {
                        soundEngine.playTrapTelegraph()
                    },
                    onTrapActivated = {
                        when (t.def.type) {
                            TrapType.PRESSURE_PLATE,
                            TrapType.LEVER_SWITCH -> {
                                soundEngine.playSwitchToggle()
                                spawnDustBurst(t.x + t.width * 0.5f, t.y + t.height * 0.4f, 12, 0xFF00E5FF.toInt())
                            }
                            TrapType.FRAGILE_BRIDGE -> {
                                soundEngine.playBridgeCrack()
                                spawnDustBurst(t.x + t.width * 0.5f, t.y + t.height * 0.5f, 10, 0xFFD99B66.toInt())
                            }
                            else -> {
                                soundEngine.playTrapActivate()
                                cameraShake = maxOf(cameraShake, 2.2f)
                            }
                        }
                    },
                    onImpact = {
                        soundEngine.playStoneImpact()
                        cameraShake = 4.8f
                        spawnDustBurst(t.x + t.width * 0.5f, t.y + t.height, 12, 0xFFE6CCB2.toInt())
                    }
                )
            }
            syncSwitchTargetsLocked()
            activeExit?.update(clampedDt, player) {
                soundEngine.playTrapActivate()
            }

            // Latch onto nearby swinging rope or keep player synced to active rope tip
            if (player.attachedRopeId == null && outcome.nearbyRope != null) {
                player.attachedRopeId = outcome.nearbyRope.def.id
                player.isGrounded = false
                player.canAirBoost = true
                player.airBoostUsed = false
                player.isBackflipping = false
                player.backflipAngleDeg = 0f
                input.consumeJumpJustPressed()
            }
            val currentRopeId = player.attachedRopeId
            if (currentRopeId != null) {
                val rope = traps.find { it.def.id == currentRopeId && it.def.type == TrapType.SWINGING_ROPE }
                if (rope != null) {
                    player.x = rope.ropeTipX - player.width * 0.5f
                    player.y = rope.ropeTipY - player.height * 0.35f
                    player.vx = 0f
                    player.vy = 0f
                    if (input.rightHeld && !input.leftHeld) {
                        player.facingRight = true
                    } else if (input.leftHeld && !input.rightHeld) {
                        player.facingRight = false
                    } else if (kotlin.math.abs(rope.ropeAngularVelRad) > 0.05f) {
                        player.facingRight = rope.ropeAngularVelRad > 0f
                    }
                } else {
                    player.attachedRopeId = null
                }
            }

            // 7. Post-collision animation & landing sound
            val landedNow = physics.updateAnimationPostCollision(player, clampedDt)
            if (landedNow) {
                soundEngine.playLanding()
                spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height, 5, 0xFFF4EAD5.toInt())
            }

            // 7b. Bagh-e Shazdeh / Water Fountain Jet vertical launch
            if (outcome.launchedByFountain) {
                val targetVy = outcome.fountainLaunchVy
                if (player.vy > targetVy + 35f) {
                    player.vy = targetVy
                    player.isGrounded = false
                    player.canAirBoost = true
                    player.airBoostUsed = false
                    player.coyoteTimer = 0f
                    player.envLaunchNoCut = true
                }
                if (fountainSoundCooldown <= 0f) {
                    fountainSoundCooldown = 0.28f
                    soundEngine.playFountainBoost()
                    spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height, 10, 0xFF4DD0E1.toInt())
                }
            }

            // 7c. Spring Pad bounce launch
            val spring = outcome.bouncedOnSpring
            if (spring != null && spring.cooldownTimer <= 0f) {
                val launchVy = if (spring.def.moveDy < -100f) spring.def.moveDy else -820f
                player.vy = launchVy
                player.isGrounded = false
                player.coyoteTimer = 0f
                player.canAirBoost = true
                player.airBoostUsed = false
                player.envLaunchNoCut = true
                spring.cooldownTimer = 0.16f
                spring.animProgress = 1f
                soundEngine.playSpringBounce()
                spawnDustBurst(spring.x + spring.width * 0.5f, spring.y, 12, 0xFFFFCA3A.toInt())
            }

            // 7d. Wind Updraft (Badgir / thermal lift)
            val updraft = outcome.activeUpdraft
            if (updraft != null && player.attachedRopeId == null) {
                val liftStrength = if (updraft.def.moveDy < -10f) -updraft.def.moveDy else 2250f
                val maxUpSpeed = if (updraft.def.speed > 200f) updraft.def.speed else 410f
                player.vy = (player.vy - liftStrength * clampedDt).coerceIn(-maxUpSpeed, 180f)
                if (updraft.def.moveDx != 0f) {
                    player.vx = (player.vx + updraft.def.moveDx * clampedDt).coerceIn(-360f, 360f)
                }
                player.isGrounded = false
                player.canAirBoost = true
                player.airBoostUsed = false
                player.envLaunchNoCut = true
                if (windSoundCooldown <= 0f) {
                    windSoundCooldown = 0.55f
                    soundEngine.playWindGust()
                }
            }

            // 7e. Waterfall Zone cascade push
            val waterfall = outcome.activeWaterfall
            if (waterfall != null && player.attachedRopeId == null) {
                val pushY = if (waterfall.def.moveDy != 0f) waterfall.def.moveDy else 300f
                player.vy = (player.vy + pushY * clampedDt).coerceAtMost(PhysicsSystem.MAX_FALL_SPEED)
                if (waterfall.def.moveDx != 0f) {
                    player.vx = (player.vx + waterfall.def.moveDx * clampedDt).coerceIn(-340f, 340f)
                }
            }

            // 8. Gem & Regional Collectible pickups
            if (outcome.collectedGems.isNotEmpty()) {
                if (region != null) {
                    for (g in outcome.collectedGems) {
                        sessionCollectedIds.add(g.def.id)
                    }
                    gemsCollected = sessionCollectedIds.size
                } else {
                    gemsCollected += outcome.collectedGems.size
                }
                soundEngine.playCollectGem()
                for (g in outcome.collectedGems) {
                    val burstCol = if (g.def.relicId != null) 0xFFFFCA3A.toInt() else 0xFF00E5FF.toInt()
                    spawnDustBurst(g.def.x, g.currentY(), if (g.def.relicId != null) 18 else 10, burstCol)
                }
            }
            if (outcome.collectedRelicIds.isNotEmpty()) {
                soundEngine.playRelicDiscovery()
                listener.onRelicsDiscovered(outcome.collectedRelicIds)
            }

            // 9. Check death (pit fall or deadly trap)
            val activeSegForPit = region?.findSegment(activeSegmentId)
            val pitDeathY = if (activeSegForPit != null) {
                activeSegForPit.worldOffsetY + activeSegForPit.localHeight + 60f
            } else {
                lvl.worldHeight + 60f
            }
            if (outcome.hitDeadlyTrap || player.y > pitDeathY) {
                triggerDeathLocked()
                return
            }

            // 10. Check victory
            if (outcome.reachedExit && activeExit != null) {
                phase = EnginePhase.VICTORY
                player.animTime = 0f
                player.isBackflipping = false
                player.backflipAngleDeg = 0f
                soundEngine.playVictory()
                spawnDustBurst(activeExit.x + activeExit.width * 0.5f, activeExit.y + activeExit.height * 0.5f, 22, 0xFFFFCA3A.toInt())
                if (region != null) {
                    regionCompleted = true
                    emitHudLocked()
                    emitRegionSessionLocked()
                    listener.onRegionSessionCompleted(
                        region = region,
                        elapsedMs = (elapsedPlayTimeSec * 1000f).toLong(),
                        deathsInRun = deathsInRun,
                        gemsCollected = sessionCollectedIds.size,
                        totalGems = totalCollectiblesInRegionLocked(region)
                    )
                } else {
                    emitHudLocked()
                    listener.onLevelCompleted(
                        elapsedMs = (elapsedPlayTimeSec * 1000f).toLong(),
                        deathsInRun = deathsInRun,
                        gemsCollected = gemsCollected,
                        totalGems = collectibles.size
                    )
                }
                return
            }

            // 11. Hybrid Smooth Camera Follow (horizontal + vertical with dead-zones, look-ahead, and strict bounds clamping)
            val effW = if (viewWidth > 0) viewWidth else lastViewWidth
            val effH = if (viewHeight > 0) viewHeight else lastViewHeight
            if (effH > 0) {
                val scale = effH.toFloat() / VIEWPORT_WORLD_HEIGHT
                val viewWorldW = effW.toFloat() / scale
                val maxCamX = (lvl.worldWidth - viewWorldW).coerceAtLeast(0f)
                val maxCamY = (lvl.worldHeight - VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)

                val playerCenterX = player.x + player.width * 0.5f
                val playerCenterY = player.y + player.height * 0.5f

                val targetLookX = when {
                    player.vx > 45f -> 56f
                    player.vx < -45f -> -46f
                    else -> if (player.facingRight) 26f else -26f
                }
                cameraLookAheadX += (targetLookX - cameraLookAheadX) * (clampedDt * 4.5f).coerceAtMost(1f)

                val relX = playerCenterX - cameraX
                val deadLeft = viewWorldW * 0.34f
                val deadRight = viewWorldW * 0.52f
                val desiredCamX = when {
                    relX > deadRight -> playerCenterX - deadRight + cameraLookAheadX * 0.45f
                    relX < deadLeft -> playerCenterX - deadLeft + cameraLookAheadX * 0.45f
                    else -> cameraX + cameraLookAheadX * 0.08f
                }.coerceIn(0f, maxCamX)
                cameraX += (desiredCamX - cameraX) * (clampedDt * 7.5f).coerceAtMost(1f)
                cameraX = cameraX.coerceIn(0f, maxCamX)

                val activeSegForCam = region?.findSegment(activeSegmentId)
                val rawSegMinCamY = activeSegForCam?.worldOffsetY ?: 0f
                val rawSegMaxCamY = if (activeSegForCam != null) {
                    activeSegForCam.worldOffsetY + (activeSegForCam.localHeight - VIEWPORT_WORLD_HEIGHT).coerceAtLeast(0f)
                } else {
                    maxCamY
                }
                val bothPilotLoaded = slice?.let {
                    it.isLoaded(RegionSessionCatalog.ISFAHAN_SEG_4_ID) &&
                        it.isLoaded(RegionSessionCatalog.ISFAHAN_SEG_5_ID)
                } ?: false
                val segMinCamY = transitionController.resolveSmoothCameraMinY(
                    region = region,
                    activeSegment = activeSegForCam,
                    playerCenterX = playerCenterX,
                    areBothPilotSegmentsLoaded = bothPilotLoaded,
                    fallbackMinY = rawSegMinCamY
                )
                val segMaxCamY = transitionController.resolveSmoothCameraMaxY(
                    region = region,
                    activeSegment = activeSegForCam,
                    playerCenterX = playerCenterX,
                    areBothPilotSegmentsLoaded = bothPilotLoaded,
                    viewportWorldHeight = VIEWPORT_WORLD_HEIGHT,
                    fallbackMaxY = rawSegMaxCamY
                )
                if (segMaxCamY - segMinCamY > 0.5f) {
                    val targetLookY = when {
                        player.vy > 220f -> 48f
                        player.vy < -260f -> -32f
                        else -> 0f
                    }
                    cameraLookAheadY += (targetLookY - cameraLookAheadY) * (clampedDt * 4.2f).coerceAtMost(1f)

                    val relY = playerCenterY - cameraY
                    val deadTop = VIEWPORT_WORLD_HEIGHT * 0.32f
                    val deadBottom = VIEWPORT_WORLD_HEIGHT * 0.66f
                    val desiredCamY = when {
                        relY < deadTop -> playerCenterY - deadTop + cameraLookAheadY * 0.35f
                        relY > deadBottom -> playerCenterY - deadBottom + cameraLookAheadY * 0.35f
                        else -> cameraY
                    }.coerceIn(segMinCamY, segMaxCamY)
                    val yBlend = if (player.vy > 260f) 9.5f else 6.5f
                    cameraY += (desiredCamY - cameraY) * (clampedDt * yBlend).coerceAtMost(1f)
                    cameraY = cameraY.coerceIn(0f, maxCamY)
                } else if (region != null) {
                    cameraLookAheadY = 0f
                    cameraY += (segMinCamY - cameraY) * (clampedDt * 6.5f).coerceAtMost(1f)
                    cameraY = cameraY.coerceIn(0f, maxCamY)
                } else {
                    cameraY = 0f
                }
            }

            emitHudLocked()
            if (region != null) {
                emitRegionSessionLocked()
            }
        }
    }

    private fun handleRegionStreamingAndTransitionsLocked(region: RegionDefinition, slice: ActiveWorldSlice) {
        val playerCenterX = player.x + player.width * 0.5f
        for (seg in region.segments) {
            val conn = seg.connectionOut ?: continue
            val nextSeg = region.findSegment(conn.toSegmentId) ?: continue

            if (playerCenterX >= conn.preloadTriggerX && preloadedSegmentIds.add(nextSeg.segmentId)) {
                preloadContext?.let { ctx -> renderer.preloadAssets(ctx, nextSeg.visualTheme) }
            }

            if (playerCenterX >= conn.streamInStartX && !slice.isLoaded(nextSeg.segmentId)) {
                if (slice.activateSegment(nextSeg, sessionCollectedIds, discoveredCheckpointIds)) {
                    syncRuntimeCollectionsFromSliceLocked(slice)
                }
            }

            if (activeSegmentId == conn.toSegmentId &&
                playerCenterX < conn.unloadPreviousAfterX - 140f &&
                !slice.isLoaded(seg.segmentId)
            ) {
                if (slice.activateSegment(seg, sessionCollectedIds, discoveredCheckpointIds)) {
                    syncRuntimeCollectionsFromSliceLocked(slice)
                }
            }

            if (activeSegmentId == conn.fromSegmentId && playerCenterX >= conn.boundaryX) {
                activeSegmentId = conn.toSegmentId
                visitedSegmentIds.add(conn.toSegmentId)
                currentLevel = region.toSyntheticLevelDefinition(nextSeg)
                listener.onRegionSegmentChanged(buildRegionSessionStateLocked(region, slice))
            } else if (activeSegmentId == conn.toSegmentId && playerCenterX < conn.boundaryX - 24f) {
                activeSegmentId = conn.fromSegmentId
                visitedSegmentIds.add(conn.fromSegmentId)
                currentLevel = region.toSyntheticLevelDefinition(seg)
                listener.onRegionSegmentChanged(buildRegionSessionStateLocked(region, slice))
            }

            if (activeSegmentId == conn.toSegmentId &&
                playerCenterX >= conn.unloadPreviousAfterX &&
                cameraX > conn.boundaryX + 60f &&
                slice.isLoaded(seg.segmentId)
            ) {
                if (slice.unloadSegment(seg.segmentId)) {
                    syncRuntimeCollectionsFromSliceLocked(slice)
                }
            }
        }
    }

    private fun syncSwitchTargetsLocked() {
        var hasSwitch = false
        for (i in traps.indices) {
            val t = traps[i]
            if (t.def.type == TrapType.PRESSURE_PLATE || t.def.type == TrapType.LEVER_SWITCH) {
                hasSwitch = true
                break
            }
        }
        if (!hasSwitch) return
        val activeTargets = HashSet<String>(4)
        for (i in traps.indices) {
            val t = traps[i]
            if ((t.def.type == TrapType.PRESSURE_PLATE || t.def.type == TrapType.LEVER_SWITCH) &&
                t.isActivatedBySwitch &&
                t.def.targetId.isNotEmpty()
            ) {
                activeTargets.add(t.def.targetId)
            }
        }
        for (i in traps.indices) {
            val t = traps[i]
            if (t.def.type == TrapType.ACTIVATABLE_GATE || t.def.type == TrapType.ACTIVATABLE_BRIDGE) {
                t.linkedActive = activeTargets.contains(t.effectiveLinkKey())
            }
        }
    }

    private fun triggerDeathLocked() {
        phase = EnginePhase.DYING
        deathAnimTimer = 0.36f
        player.animTime = 0f
        player.isBackflipping = false
        player.backflipAngleDeg = 0f
        deathsInRun++
        cameraShake = 8.5f
        input.clearAll()
        soundEngine.playDeath()
        spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height * 0.5f, 18, 0xFFE63946.toInt())
        emitHudLocked()
        listener.onPlayerDied(deathsInRun)
    }

    fun preloadSceneAssets(context: Context) {
        val appContext = context.applicationContext
        val theme = synchronized(lock) {
            preloadContext = appContext
            currentLevel?.visualTheme
        }
        renderer.preloadAssets(appContext, theme)
    }

    fun render(canvas: Canvas, viewWidth: Int, viewHeight: Int) {
        synchronized(lock) {
            val lvl = currentLevel ?: return
            val slice = activeSlice
            val activeExit = exit
            if (slice == null && activeExit == null) return
            renderer.render(
                canvas = canvas,
                viewWidth = viewWidth,
                viewHeight = viewHeight,
                level = lvl,
                player = player,
                skin = currentSkin,
                platforms = platforms,
                traps = traps,
                collectibles = collectibles,
                checkpoints = checkpoints,
                exit = activeExit,
                particles = particles,
                cameraX = cameraX,
                cameraY = cameraY,
                cameraShake = cameraShake,
                windForceX = activeWindForceX,
                worldTime = worldTime,
                isDying = (phase == EnginePhase.DYING),
                isVictory = (phase == EnginePhase.VICTORY),
                ambientEffectsEnabled = ambientEffectsEnabled,
                waterCurrentActive = activeWaterCurrentActive,
                sandstormActive = activeSandstormActive,
                gender = currentGender,
                wildlife = wildlife,
                urbanProps = urbanProps,
                activeSegmentSlices = slice?.renderSlices().orEmpty()
            )
        }
    }

    /** Test-friendly helper to inspect current player physics position/velocity safely */
    internal fun playerSnapshotForTest(): PlayerEntity = player.copy()

    /** Test-friendly helper to inspect current camera shake intensity */
    internal fun cameraShakeForTest(): Float = cameraShake

    /** Test-friendly helper to inspect current horizontal camera position */
    internal fun cameraXForTest(): Float = cameraX

    /** Test-friendly helper to inspect current vertical camera position */
    internal fun cameraYForTest(): Float = cameraY

    /** Test-friendly helper to inspect runtime platform positions */
    internal fun platformsForTest(): List<PlatformRuntime> = platforms.toList()

    /** Test-friendly helper to inspect runtime trap/mechanic states */
    internal fun trapsForTest(): List<TrapRuntime> = traps.toList()

    /** Test-friendly helper to inspect runtime wildlife entities */
    internal fun wildlifeForTest(): List<WildlifeRuntime> = wildlife.toList()

    /** Test-friendly helper to inspect runtime urban props */
    internal fun urbanPropsForTest(): List<UrbanPropRuntime> = urbanProps.toList()

    /** Test-friendly helper to inspect current Region Adventure Session snapshot */
    internal fun regionSessionSnapshotForTest(): RegionSessionState? = _regionSessionState.value

    /** Test-friendly helper to inspect currently loaded segment IDs in ActiveWorldSlice */
    internal fun loadedSegmentIdsForTest(): List<String> = activeSlice?.loadedSegmentIds().orEmpty()

    /** Test-friendly helper to inspect current ActiveSegmentRenderSlice snapshots */
    internal fun renderSlicesForTest(): List<ActiveSegmentRenderSlice> =
        activeSlice?.renderSlices()?.toList().orEmpty()

    /** Test-friendly helper to inspect current collectibles runtime list */
    internal fun collectiblesForTest(): List<CollectibleRuntime> = collectibles.toList()

    private fun spawnDustBurst(cx: Float, cy: Float, count: Int, color: Int) {
        for (i in 0 until count) {
            if (particles.size >= 110) particles.removeAt(0)
            val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = 55f + Random.nextFloat() * 175f
            val life = 0.25f + Random.nextFloat() * 0.35f
            particles.add(
                Particle(
                    x = cx,
                    y = cy,
                    vx = cos(angle.toDouble()).toFloat() * speed,
                    vy = sin(angle.toDouble()).toFloat() * speed - 35f,
                    life = life,
                    maxLife = life,
                    size = 2.5f + Random.nextFloat() * 3.5f,
                    color = color
                )
            )
        }
    }

    private fun updateParticlesLocked(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            if (p.life <= 0f) {
                it.remove()
            } else {
                p.vy += 260f * dt
                p.x += p.vx * dt
                p.y += p.vy * dt
            }
        }
    }

    private fun totalCollectiblesInRegionLocked(region: RegionDefinition): Int =
        region.segments.sumOf { it.collectibles.size }

    private fun buildRegionSessionStateLocked(
        region: RegionDefinition,
        slice: ActiveWorldSlice
    ): RegionSessionState {
        val seg = region.findSegment(activeSegmentId) ?: region.segments.first()
        val segIdx = region.indexOfSegment(seg.segmentId).coerceAtLeast(0)
        return RegionSessionState(
            regionId = region.regionId,
            sessionId = region.sessionId,
            activeSegmentId = seg.segmentId,
            activeSegmentTitleFa = seg.titleFa,
            activeSegmentIndex = segIdx + 1,
            totalSegments = region.segments.size,
            loadedSegmentIds = slice.loadedSegmentIds(),
            preloadedSegmentIds = preloadedSegmentIds.toSet(),
            visitedSegmentIds = visitedSegmentIds.toSet(),
            playerGlobalX = player.x,
            playerGlobalY = player.y,
            elapsedMs = (elapsedPlayTimeSec * 1000f).toLong(),
            deathsInRun = deathsInRun,
            collectedItemIds = sessionCollectedIds.toSet(),
            totalItemsInRegion = totalCollectiblesInRegionLocked(region),
            discoveredCheckpointIds = discoveredCheckpointIds.toSet(),
            activeCheckpointId = activeCheckpointId,
            activeCheckpointGlobalX = activeCheckpointX,
            activeCheckpointGlobalY = activeCheckpointY,
            activeCheckpointSegmentId = activeCheckpointSegmentId,
            isCompleted = regionCompleted
        )
    }

    private fun emitRegionSessionLocked() {
        val region = activeRegion ?: return
        val slice = activeSlice ?: return
        _regionSessionState.value = buildRegionSessionStateLocked(region, slice)
    }

    private fun emitHudLocked() {
        val region = activeRegion
        val dashReady = if (player.dashCooldown <= 0f) 1f else (1f - player.dashCooldown / PhysicsSystem.DASH_COOLDOWN).coerceIn(0f, 1f)
        val effectiveGems = if (region != null) sessionCollectedIds.size else gemsCollected
        val effectiveTotalGems = if (region != null) totalCollectiblesInRegionLocked(region) else collectibles.size
        _hudState.value = HudSnapshot(
            elapsedMs = (elapsedPlayTimeSec * 1000f).toLong(),
            deathsInRun = deathsInRun,
            gemsCollected = effectiveGems,
            totalGems = effectiveTotalGems,
            phase = phase,
            dashReadyFraction = dashReady,
            windActive = kotlin.math.abs(activeWindForceX) > 20f,
            waterCurrentActive = activeWaterCurrentActive,
            sandstormActive = activeSandstormActive,
            envEventLabelFa = activeEnvLabelFa,
            checkpointActivated = activeCheckpointX != null,
            remainingChances = remainingChances,
            maxChances = maxChances,
            airBoostReady = player.canAirBoost && !player.airBoostUsed,
            respawnEpoch = respawnEpoch
        )
    }
}
