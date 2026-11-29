package com.example.core.game

import android.graphics.Canvas
import com.example.core.audio.SoundEngine
import com.example.core.collision.CollisionSystem
import com.example.core.input.GameInputState
import com.example.core.physics.PhysicsSystem
import com.example.core.rendering.GameRenderer
import com.example.core.rendering.Particle
import com.example.features.levels.LevelDefinition
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.player.CharacterGender
import com.example.features.player.PlayerEntity
import com.example.features.player.PlayerSkin
import com.example.features.player.PlayerSkinCatalog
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
}

class GameEngine(
    val input: GameInputState,
    private val soundEngine: SoundEngine,
    private val listener: GameSessionListener
) {
    private val physics = PhysicsSystem()
    private val collision = CollisionSystem()
    private val renderer by lazy { GameRenderer() }

    private val lock = Any()

    private var currentLevel: LevelDefinition? = null
    private var currentSkin: PlayerSkin = PlayerSkinCatalog.skins.first()
    private var currentGender: CharacterGender = CharacterGender.BOY

    @Volatile var ambientEffectsEnabled: Boolean = true

    private val player = PlayerEntity()
    private var platforms = emptyList<PlatformRuntime>()
    private var traps = emptyList<TrapRuntime>()
    private var collectibles = emptyList<CollectibleRuntime>()
    private var checkpoints = emptyList<CheckpointRuntime>()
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
    private var cameraShake: Float = 0f
    private var activeWindForceX: Float = 0f
    private var activeWaterCurrentActive: Boolean = false
    private var activeSandstormActive: Boolean = false
    private var activeEnvLabelFa: String = ""
    private var fountainSoundCooldown: Float = 0f

    private val _hudState = MutableStateFlow(HudSnapshot())
    val hudState: StateFlow<HudSnapshot> = _hudState.asStateFlow()

    fun loadLevel(
        level: LevelDefinition,
        skin: PlayerSkin,
        gender: CharacterGender = currentGender
    ) {
        synchronized(lock) {
            currentLevel = level
            currentSkin = skin
            currentGender = gender
            platforms = level.platforms.map { PlatformRuntime(it) }
            traps = level.traps.map { TrapRuntime(it, level.difficulty) }
            collectibles = level.collectibles.map { CollectibleRuntime(it) }
            checkpoints = level.checkpoints.map { CheckpointRuntime(it) }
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
            val useCheckpoint = activeCheckpointX != null && remainingChances > 0
            resetWorldStateLocked(fromCheckpoint = useCheckpoint)
            emitHudLocked()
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
        val lvl = currentLevel ?: return
        val spawnX = if (fromCheckpoint) (activeCheckpointX ?: lvl.spawnX) else lvl.spawnX
        val spawnY = if (fromCheckpoint) (activeCheckpointY ?: lvl.spawnY) else lvl.spawnY
        player.resetTo(spawnX, spawnY)

        platforms.forEach { it.reset() }
        traps.forEach { it.reset() }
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
        cameraX = (spawnX - 240f).coerceAtLeast(0f)
        activeWindForceX = 0f
        activeWaterCurrentActive = false
        activeSandstormActive = false
        activeEnvLabelFa = ""
        fountainSoundCooldown = 0f
        phase = EnginePhase.PLAYING
        respawnEpoch++
        // Guarantee completely stationary player with zero carried touches or buffered jumps
        input.clearAll()
    }

    fun update(dt: Float, viewWidth: Int, viewHeight: Int) {
        synchronized(lock) {
            val lvl = currentLevel ?: return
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
                        val hasCheckpointChance = activeCheckpointX != null && remainingChances > 0
                        if (hasCheckpointChance) {
                            remainingChances--
                            resetWorldStateLocked(fromCheckpoint = true)
                        } else {
                            resetWorldStateLocked(fromCheckpoint = false)
                        }
                        emitHudLocked()
                    }
                    return
                }
                EnginePhase.PLAYING -> Unit
            }

            elapsedPlayTimeSec += clampedDt

            if (fountainSoundCooldown > 0f) {
                fountainSoundCooldown = (fountainSoundCooldown - clampedDt).coerceAtLeast(0f)
            }

            // 1. Environment events (Yazd wind gusts, Kerman Shahdad sandstorms, Khuzestan/Hormozgan water currents)
            activeWindForceX = 0f
            activeWaterCurrentActive = false
            activeSandstormActive = false
            activeEnvLabelFa = ""
            for (ev in lvl.environmentEvents) {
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

            // 2. Update platforms and collectibles, then apply exact frame delta carry to grounded rider
            for (p in platforms) p.update(clampedDt)
            for (c in collectibles) c.update(clampedDt)

            val riding = player.ridingPlatform
            if (player.isGrounded && riding != null) {
                player.x += riding.deltaX
                player.y += riding.deltaY
            }

            // 3. Step player physics (supports Coyote Time, Jump Buffer, Air Jump Boost, Backflip)
            val prevX = player.x
            val prevY = player.y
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

            // 4. Resolve collisions (always uses unrotated player hitbox)
            val activeExit = exit ?: return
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
                    checkpointCollectedGemIds = collectibles.filter { it.collected }.map { it.def.id }.toSet()
                    remainingChances = maxChances
                    soundEngine.playCheckpoint()
                    spawnDustBurst(cp.def.x, cp.def.y - 26f, 16, 0xFFFFCA3A.toInt())
                }
            }

            // 6. Update traps & exit reactions (strict one-shot callbacks for telegraph/activation/impact)
            for (t in traps) {
                t.update(
                    dt = clampedDt,
                    player = player,
                    playerStoodOn = outcome.stoodOnTraps.contains(t),
                    onTelegraph = {
                        soundEngine.playTrapTelegraph()
                    },
                    onTrapActivated = {
                        soundEngine.playTrapActivate()
                        cameraShake = maxOf(cameraShake, 2.2f)
                    },
                    onImpact = {
                        soundEngine.playStoneImpact()
                        cameraShake = 4.8f
                        spawnDustBurst(t.x + t.width * 0.5f, t.y + t.height, 12, 0xFFE6CCB2.toInt())
                    }
                )
            }
            activeExit.update(clampedDt, player) {
                soundEngine.playTrapActivate()
            }

            // 7. Post-collision animation & landing sound
            val landedNow = physics.updateAnimationPostCollision(player, clampedDt)
            if (landedNow) {
                soundEngine.playLanding()
                spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height, 5, 0xFFF4EAD5.toInt())
            }

            // 7b. Bagh-e Shazdeh / Water Fountain Jet vertical launch
            if (outcome.launchedByFountain) {
                if (player.vy > -650f) {
                    player.vy = -685f
                    player.isGrounded = false
                    player.canAirBoost = true
                    player.airBoostUsed = false
                    player.coyoteTimer = 0f
                }
                if (fountainSoundCooldown <= 0f) {
                    fountainSoundCooldown = 0.28f
                    soundEngine.playFountainBoost()
                    spawnDustBurst(player.x + player.width * 0.5f, player.y + player.height, 10, 0xFF4DD0E1.toInt())
                }
            }

            // 8. Gem & Regional Collectible pickups
            if (outcome.collectedGems.isNotEmpty()) {
                gemsCollected += outcome.collectedGems.size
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
            if (outcome.hitDeadlyTrap || player.y > lvl.worldHeight + 60f) {
                triggerDeathLocked()
                return
            }

            // 10. Check victory
            if (outcome.reachedExit) {
                phase = EnginePhase.VICTORY
                player.animTime = 0f
                player.isBackflipping = false
                player.backflipAngleDeg = 0f
                soundEngine.playVictory()
                spawnDustBurst(activeExit.x + activeExit.width * 0.5f, activeExit.y + activeExit.height * 0.5f, 22, 0xFFFFCA3A.toInt())
                emitHudLocked()
                listener.onLevelCompleted(
                    elapsedMs = (elapsedPlayTimeSec * 1000f).toLong(),
                    deathsInRun = deathsInRun,
                    gemsCollected = gemsCollected,
                    totalGems = collectibles.size
                )
                return
            }

            // 11. Smooth camera horizontal follow
            if (viewHeight > 0) {
                val scale = viewHeight.toFloat() / lvl.worldHeight
                val viewWorldW = viewWidth.toFloat() / scale
                val targetCamX = (player.x + player.width * 0.5f - viewWorldW * 0.42f)
                    .coerceIn(0f, (lvl.worldWidth - viewWorldW).coerceAtLeast(0f))
                cameraX += (targetCamX - cameraX) * (clampedDt * 8f).coerceAtMost(1f)
            }

            emitHudLocked()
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

    fun render(canvas: Canvas, viewWidth: Int, viewHeight: Int) {
        synchronized(lock) {
            val lvl = currentLevel ?: return
            val activeExit = exit ?: return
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
                cameraShake = cameraShake,
                windForceX = activeWindForceX,
                worldTime = worldTime,
                isDying = (phase == EnginePhase.DYING),
                isVictory = (phase == EnginePhase.VICTORY),
                ambientEffectsEnabled = ambientEffectsEnabled,
                waterCurrentActive = activeWaterCurrentActive,
                sandstormActive = activeSandstormActive,
                gender = currentGender
            )
        }
    }

    /** Test-friendly helper to inspect current player physics position/velocity safely */
    internal fun playerSnapshotForTest(): PlayerEntity = player.copy()

    /** Test-friendly helper to inspect current camera shake intensity */
    internal fun cameraShakeForTest(): Float = cameraShake

    /** Test-friendly helper to inspect runtime platform positions */
    internal fun platformsForTest(): List<PlatformRuntime> = platforms.toList()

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

    private fun emitHudLocked() {
        val dashReady = if (player.dashCooldown <= 0f) 1f else (1f - player.dashCooldown / PhysicsSystem.DASH_COOLDOWN).coerceIn(0f, 1f)
        _hudState.value = HudSnapshot(
            elapsedMs = (elapsedPlayTimeSec * 1000f).toLong(),
            deathsInRun = deathsInRun,
            gemsCollected = gemsCollected,
            totalGems = collectibles.size,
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
