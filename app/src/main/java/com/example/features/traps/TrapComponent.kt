package com.example.features.traps

import com.example.features.levels.CheckpointDef
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.player.PlayerEntity
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class TrapRuntime(
    val def: TrapDef,
    private val levelDifficulty: LevelDifficulty = LevelDifficulty.NORMAL
) {
    var x: Float = def.x
    var y: Float = def.y
    var width: Float = def.width
    var height: Float = def.height

    var isSolid: Boolean = false
    var isDeadly: Boolean = false
    var isVisible: Boolean = def.initiallyVisible
    var triggered: Boolean = false
    var stateTimer: Float = 0f
    var animProgress: Float = 0f
    var telegraphProgress: Float = 0f // 0..1 multi-stage warning cue before full activation
    var proximityShimmer: Float = 0f  // 0..1 subtle stage-0 clue on ground / portal / invisible platform
    var shakeOffset: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var messageFa: String = ""
    var messageTimer: Float = 0f

    // Strict one-shot event guards so sound & camera shake NEVER loop repeatedly
    private var telegraphFired: Boolean = false
    private var activationFired: Boolean = false
    private var impactFired: Boolean = false
    var hasLanded: Boolean = false
    var isJetActive: Boolean = false
    var isActivatedBySwitch: Boolean = false
    var linkedActive: Boolean = false
    var currentRopeAngleRad: Float = 0f
    var ropeAngularVelRad: Float = 0f
    var ropeTipX: Float = def.x + def.width * 0.5f
    var ropeTipY: Float = def.y + def.height
    var cooldownTimer: Float = 0f

    fun effectiveLinkKey(): String = def.linkId.ifEmpty { def.id }

    init {
        reset()
    }

    private fun effectiveDelaySec(): Float {
        val minFairDelay = when (levelDifficulty) {
            LevelDifficulty.EASY -> 0.46f
            LevelDifficulty.NORMAL -> 0.34f
            LevelDifficulty.HARD, LevelDifficulty.EXPERT -> 0.24f
        }
        return maxOf(def.delaySec, minFairDelay)
    }

    private fun effectiveTriggerRadius(player: PlayerEntity): Float {
        // Scale warning distance gently with player speed so sprinting players still get fair reaction time
        val speedBonus = (abs(player.vx) * 0.14f).coerceAtMost(45f)
        val diffBonus = when (levelDifficulty) {
            LevelDifficulty.EASY -> 24f
            LevelDifficulty.NORMAL -> 14f
            LevelDifficulty.HARD, LevelDifficulty.EXPERT -> 6f
        }
        return def.triggerRadius + diffBonus + speedBonus
    }

    fun reset() {
        x = def.x
        y = def.y
        width = def.width
        height = def.height
        triggered = false
        stateTimer = 0f
        animProgress = 0f
        telegraphProgress = 0f
        proximityShimmer = 0f
        shakeOffset = 0f
        vx = 0f
        vy = 0f
        messageFa = ""
        messageTimer = 0f
        telegraphFired = false
        activationFired = false
        impactFired = false
        hasLanded = false
        isJetActive = false
        isActivatedBySwitch = false
        linkedActive = false
        currentRopeAngleRad = 0f
        ropeAngularVelRad = 0f
        ropeTipX = def.x + def.width * 0.5f
        ropeTipY = def.y + def.height
        cooldownTimer = 0f
        isVisible = when (def.type) {
            TrapType.INVISIBLE_PLATFORM -> false
            TrapType.HIDDEN_SPIKE -> false
            else -> def.initiallyVisible
        }
        when (def.type) {
            TrapType.DISAPPEARING_GROUND,
            TrapType.FALLING_PLATFORM,
            TrapType.SUDDEN_PIT,
            TrapType.SPRING_PAD,
            TrapType.FRAGILE_BRIDGE,
            TrapType.PRESSURE_PLATE,
            TrapType.ACTIVATABLE_GATE -> {
                isSolid = true
                isDeadly = false
            }
            TrapType.INVISIBLE_PLATFORM -> {
                isSolid = true
                isDeadly = false
            }
            TrapType.MOVING_WALL,
            TrapType.FALLING_CEILING -> {
                isSolid = true
                isDeadly = true
            }
            TrapType.HIDDEN_SPIKE -> {
                isSolid = false
                isDeadly = false
            }
            TrapType.MOVING_OBSTACLE,
            TrapType.TRIGGERED_TRAP -> {
                isSolid = false
                isDeadly = true
            }
            TrapType.FAKE_EXIT,
            TrapType.MOVING_EXIT,
            TrapType.DYNAMIC_ENVIRONMENT,
            TrapType.FOUNTAIN_JET,
            TrapType.WIND_UPDRAFT,
            TrapType.WATERFALL_ZONE,
            TrapType.SWINGING_ROPE,
            TrapType.LEVER_SWITCH,
            TrapType.ACTIVATABLE_BRIDGE -> {
                isSolid = false
                isDeadly = false
            }
        }
    }

    fun update(
        dt: Float,
        player: PlayerEntity,
        playerStoodOn: Boolean,
        onTelegraph: () -> Unit = {},
        onTrapActivated: () -> Unit,
        onImpact: () -> Unit = {}
    ) {
        if (messageTimer > 0f) {
            messageTimer = (messageTimer - dt).coerceAtLeast(0f)
        }

        val playerCenterX = player.x + player.width * 0.5f
        val playerCenterY = player.y + player.height * 0.5f
        val distToTrigger = hypot(
            (playerCenterX - def.triggerX).toDouble(),
            (playerCenterY - def.triggerY).toDouble()
        ).toFloat()

        val delay = effectiveDelaySec()

        when (def.type) {
            TrapType.DISAPPEARING_GROUND -> {
                if (def.cycleSec > 0f) {
                    stateTimer += dt
                    val phase = stateTimer % def.cycleSec
                    val warnStart = def.cycleSec * 0.45f
                    val hideAt = def.cycleSec * 0.65f
                    val visibleNow = phase < hideAt
                    isVisible = visibleNow
                    isSolid = visibleNow
                    if (visibleNow && phase >= warnStart) {
                        telegraphProgress = ((phase - warnStart) / (hideAt - warnStart)).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 52f).toDouble()).toFloat() * 2.5f
                    } else {
                        telegraphProgress = 0f
                        shakeOffset = 0f
                    }
                } else {
                    if (playerStoodOn && !triggered) {
                        triggered = true
                        stateTimer = 0f
                        fireTelegraphOnce(onTelegraph)
                    }
                    if (triggered) {
                        stateTimer += dt
                        if (stateTimer < delay) {
                            telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                            shakeOffset = sin((stateTimer * 58f).toDouble()).toFloat() * 3.8f
                        } else {
                            fireActivatedOnce(onTrapActivated)
                            shakeOffset = 0f
                            isSolid = false
                            isVisible = false
                        }
                    }
                }
            }

            TrapType.FALLING_PLATFORM -> {
                if (playerStoodOn && !triggered) {
                    triggered = true
                    stateTimer = 0f
                    fireTelegraphOnce(onTelegraph)
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 62f).toDouble()).toFloat() * 4.2f
                    } else {
                        fireActivatedOnce(onTrapActivated)
                        shakeOffset = 0f
                        val prevY = y
                        vy = (vy + 980f * dt).coerceAtMost(650f)
                        y += vy * dt
                        vy = (y - prevY) / dt.coerceAtLeast(0.001f)
                        if (y > def.y + 420f) {
                            isSolid = false
                            isVisible = false
                        }
                    }
                }
            }

            TrapType.HIDDEN_SPIKE -> {
                // Stage 0: Subtle seam glint / ground crack clue before trigger range
                val triggerRange = effectiveTriggerRadius(player)
                val hintRange = when (levelDifficulty) {
                    LevelDifficulty.EASY -> triggerRange + 95f
                    LevelDifficulty.NORMAL -> triggerRange + 65f
                    else -> triggerRange + 35f
                }
                proximityShimmer = if (!triggered && distToTrigger < hintRange) {
                    (1f - distToTrigger / hintRange).coerceIn(0f, 1f)
                } else 0f

                // Stage 1: Trigger multi-stage warning
                if (!triggered && distToTrigger <= triggerRange) {
                    triggered = true
                    isVisible = true
                    stateTimer = 0f
                    fireTelegraphOnce(onTelegraph)
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        // Stage 1 (0..0.55): Ground crack & vibration -> Stage 2 (0.55..1.0): Tip peek (non-deadly!)
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 56f).toDouble()).toFloat() * (if (telegraphProgress > 0.35f) 2.2f else 1.2f)
                        animProgress = if (telegraphProgress > 0.55f) {
                            ((telegraphProgress - 0.55f) / 0.45f) * 0.24f
                        } else {
                            0f
                        }
                        isDeadly = false
                    } else {
                        // Stage 3: Full spike extension
                        shakeOffset = 0f
                        fireActivatedOnce(onTrapActivated)
                        animProgress = (animProgress + dt * 11f).coerceAtMost(1f)
                        isDeadly = animProgress > 0.42f
                    }
                }
            }

            TrapType.MOVING_WALL -> {
                if (def.cycleSec > 0f) {
                    stateTimer += dt
                    val prevX = x
                    val prevY = y
                    val factor = (sin((stateTimer * (2f * Math.PI.toFloat() / def.cycleSec)).toDouble()).toFloat() + 1f) * 0.5f
                    x = def.x + def.moveDx * factor
                    y = def.y + def.moveDy * factor
                    vx = (x - prevX) / dt.coerceAtLeast(0.001f)
                    vy = (y - prevY) / dt.coerceAtLeast(0.001f)
                    telegraphProgress = if (factor < 0.08f || factor > 0.92f) 0.7f else 0f
                } else {
                    if (!triggered && distToTrigger <= effectiveTriggerRadius(player)) {
                        triggered = true
                        stateTimer = 0f
                        fireTelegraphOnce(onTelegraph)
                    }
                    if (triggered) {
                        stateTimer += dt
                        if (stateTimer < delay) {
                            telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                            shakeOffset = sin((stateTimer * 50f).toDouble()).toFloat() * 3f
                        } else {
                            fireActivatedOnce(onTrapActivated)
                            shakeOffset = 0f
                            val targetX = def.x + def.moveDx
                            val targetY = def.y + def.moveDy
                            val dx = targetX - x
                            val dy = targetY - y
                            val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                            if (len > 2f) {
                                val step = (def.speed * dt).coerceAtMost(len)
                                vx = (dx / len) * (step / dt.coerceAtLeast(0.001f))
                                vy = (dy / len) * (step / dt.coerceAtLeast(0.001f))
                                x += (dx / len) * step
                                y += (dy / len) * step
                            } else {
                                vx = 0f
                                vy = 0f
                                hasLanded = true
                            }
                        }
                    }
                }
            }

            TrapType.FAKE_EXIT -> {
                val overlaps = player.x + player.width > x &&
                    player.x < x + width &&
                    player.y + player.height > y &&
                    player.y < y + height
                val cx = x + width * 0.5f
                val cy = y + height * 0.5f
                val d = hypot((playerCenterX - cx).toDouble(), (playerCenterY - cy).toDouble()).toFloat()
                proximityShimmer = if (!triggered && d < 120f) (1f - d / 120f) else 0f

                if (overlaps && !triggered) {
                    triggered = true
                    stateTimer = 0f
                    isDeadly = true
                    messageFa = if (def.labelFa.isNotEmpty()) def.labelFa else "درب قلابی بود!"
                    messageTimer = 1.6f
                    fireActivatedOnce(onTrapActivated)
                }
                if (triggered) {
                    animProgress = (animProgress + dt * 5f).coerceAtMost(1f)
                }
            }

            TrapType.FALLING_CEILING -> {
                if (!hasLanded) {
                    val horizontallyAligned = abs(playerCenterX - (x + width * 0.5f)) < (width * 0.72f + def.triggerRadius * 0.55f)
                    if (!triggered && ((horizontallyAligned && playerCenterY > y) || distToTrigger <= def.triggerRadius)) {
                        triggered = true
                        stateTimer = 0f
                        fireTelegraphOnce(onTelegraph)
                    }
                    if (triggered) {
                        stateTimer += dt
                        if (stateTimer < delay) {
                            telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                            shakeOffset = sin((stateTimer * 54f).toDouble()).toFloat() * 3.5f
                        } else {
                            fireActivatedOnce(onTrapActivated)
                            shakeOffset = 0f
                            val targetY = def.y + (if (def.moveDy != 0f) def.moveDy else 220f)
                            if (y < targetY) {
                                vy = (vy + 1400f * dt).coerceAtMost(760f)
                                y = (y + vy * dt).coerceAtMost(targetY)
                            }
                            if (y >= targetY) {
                                y = targetY
                                vy = 0f
                                isDeadly = false
                                hasLanded = true
                                telegraphProgress = 0f
                                fireImpactOnce(onImpact)
                            }
                        }
                    }
                }
            }

            TrapType.SUDDEN_PIT -> {
                if (!triggered && distToTrigger <= effectiveTriggerRadius(player)) {
                    triggered = true
                    stateTimer = 0f
                    fireTelegraphOnce(onTelegraph)
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 54f).toDouble()).toFloat() * 3f
                    } else {
                        fireActivatedOnce(onTrapActivated)
                        shakeOffset = 0f
                        animProgress = (animProgress + dt * 8f).coerceAtMost(1f)
                        if (animProgress > 0.35f) {
                            isSolid = false
                            isVisible = false
                        }
                    }
                }
            }

            TrapType.MOVING_OBSTACLE -> {
                stateTimer += dt
                animProgress += dt * 6f
                if (def.moveDx != 0f || def.moveDy != 0f) {
                    val period = if (def.cycleSec > 0f) def.cycleSec else 2.8f
                    val factor = (sin((stateTimer * (2f * Math.PI.toFloat() / period)).toDouble()).toFloat() + 1f) * 0.5f
                    x = def.x + def.moveDx * factor
                    y = def.y + def.moveDy * factor
                }
            }

            TrapType.TRIGGERED_TRAP -> {
                val triggerRange = effectiveTriggerRadius(player)
                proximityShimmer = if (!triggered && distToTrigger < triggerRange + 60f) {
                    (1f - distToTrigger / (triggerRange + 60f)).coerceIn(0f, 1f)
                } else 0f

                if (!triggered && distToTrigger <= triggerRange) {
                    triggered = true
                    stateTimer = 0f
                    fireTelegraphOnce(onTelegraph)
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 50f).toDouble()).toFloat() * 2.5f
                    } else {
                        fireActivatedOnce(onTrapActivated)
                        shakeOffset = 0f
                        val targetX = def.x + def.moveDx
                        val targetY = def.y + def.moveDy
                        val dx = targetX - x
                        val dy = targetY - y
                        val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        if (len > 2f) {
                            val step = (def.speed * dt).coerceAtMost(len)
                            x += (dx / len) * step
                            y += (dy / len) * step
                        }
                    }
                }
            }

            TrapType.INVISIBLE_PLATFORM -> {
                val px = x + width * 0.5f
                val py = y + height * 0.5f
                val d = hypot((playerCenterX - px).toDouble(), (playerCenterY - py).toDouble()).toFloat()
                if (d < 140f && !isVisible) {
                    proximityShimmer = (1f - d / 140f).coerceIn(0f, 1f)
                }
                if (playerStoodOn || d < 72f) {
                    isVisible = true
                    if (playerStoodOn && !triggered) {
                        triggered = true
                        fireActivatedOnce(onTrapActivated)
                    }
                }
            }

            TrapType.MOVING_EXIT -> {
                if (!triggered && distToTrigger <= def.triggerRadius) {
                    triggered = true
                    fireActivatedOnce(onTrapActivated)
                }
                if (triggered) {
                    val targetX = def.x + def.moveDx
                    val targetY = def.y + def.moveDy
                    val dx = targetX - x
                    val dy = targetY - y
                    val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    if (len > 1f) {
                        val step = (def.speed * dt).coerceAtMost(len)
                        x += (dx / len) * step
                        y += (dy / len) * step
                    }
                }
            }

            TrapType.DYNAMIC_ENVIRONMENT -> {
                stateTimer += dt
                if (def.cycleSec > 0f) {
                    val phase = stateTimer % def.cycleSec
                    val active = phase < def.cycleSec * 0.55f
                    if (active) {
                        val targetX = def.x + def.moveDx
                        val targetY = def.y + def.moveDy
                        x += (targetX - x) * (dt * 4f).coerceAtMost(1f)
                        y += (targetY - y) * (dt * 4f).coerceAtMost(1f)
                    } else {
                        x += (def.x - x) * (dt * 4f).coerceAtMost(1f)
                        y += (def.y - y) * (dt * 4f).coerceAtMost(1f)
                    }
                    isSolid = true
                    isDeadly = false
                }
            }

            TrapType.FOUNTAIN_JET -> {
                stateTimer += dt
                val cycle = if (def.cycleSec > 0f) def.cycleSec else 2.6f
                val phase = stateTimer % cycle
                val warnStart = cycle * 0.25f
                val activeStart = cycle * 0.45f
                val activeEnd = cycle * 0.88f
                when {
                    phase in warnStart..activeStart -> {
                        telegraphProgress = ((phase - warnStart) / (activeStart - warnStart)).coerceIn(0f, 1f)
                        animProgress = 0.18f * telegraphProgress
                        isJetActive = false
                    }
                    phase in activeStart..activeEnd -> {
                        telegraphProgress = 0f
                        animProgress = (animProgress + dt * 7f).coerceAtMost(1f)
                        isJetActive = true
                    }
                    else -> {
                        telegraphProgress = 0f
                        animProgress = (animProgress - dt * 5f).coerceAtLeast(0f)
                        isJetActive = false
                    }
                }
                isSolid = false
                isDeadly = false
            }

            TrapType.SPRING_PAD -> {
                isSolid = true
                isDeadly = false
                if (cooldownTimer > 0f) {
                    cooldownTimer = (cooldownTimer - dt).coerceAtLeast(0f)
                }
                if (animProgress > 0f) {
                    animProgress = (animProgress - dt * 5f).coerceAtLeast(0f)
                }
            }

            TrapType.FRAGILE_BRIDGE -> {
                val breakDelay = maxOf(
                    def.delaySec,
                    when (levelDifficulty) {
                        LevelDifficulty.EASY -> 0.55f
                        LevelDifficulty.NORMAL -> 0.42f
                        LevelDifficulty.HARD, LevelDifficulty.EXPERT -> 0.30f
                    }
                )
                if (playerStoodOn && !triggered) {
                    triggered = true
                    stateTimer = 0f
                    fireTelegraphOnce(onTelegraph)
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < breakDelay) {
                        telegraphProgress = (stateTimer / breakDelay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 64f).toDouble()).toFloat() * 3.5f
                        isSolid = true
                        isVisible = true
                    } else if (def.cycleSec > 0f && stateTimer >= breakDelay + def.cycleSec) {
                        triggered = false
                        telegraphFired = false
                        activationFired = false
                        telegraphProgress = 0f
                        shakeOffset = 0f
                        stateTimer = 0f
                        isSolid = true
                        isVisible = true
                    } else {
                        fireActivatedOnce(onTrapActivated)
                        shakeOffset = 0f
                        telegraphProgress = 0f
                        isSolid = false
                        isVisible = false
                    }
                }
            }

            TrapType.WIND_UPDRAFT -> {
                stateTimer += dt
                isSolid = false
                isDeadly = false
                if (def.cycleSec > 0f) {
                    val phase = stateTimer % def.cycleSec
                    val warnStart = def.cycleSec * 0.12f
                    val activeStart = def.cycleSec * 0.28f
                    val activeEnd = def.cycleSec * 0.90f
                    when {
                        phase in warnStart..activeStart -> {
                            telegraphProgress = ((phase - warnStart) / (activeStart - warnStart)).coerceIn(0f, 1f)
                            animProgress = 0.25f * telegraphProgress
                            isJetActive = false
                        }
                        phase in activeStart..activeEnd -> {
                            telegraphProgress = 0f
                            animProgress = (animProgress + dt * 6f).coerceAtMost(1f)
                            isJetActive = true
                        }
                        else -> {
                            telegraphProgress = 0f
                            animProgress = (animProgress - dt * 4f).coerceAtLeast(0f)
                            isJetActive = false
                        }
                    }
                } else {
                    telegraphProgress = 0f
                    animProgress = 1f
                    isJetActive = true
                }
            }

            TrapType.WATERFALL_ZONE -> {
                stateTimer += dt
                isSolid = false
                isDeadly = false
                if (def.cycleSec > 0f) {
                    val phase = stateTimer % def.cycleSec
                    val activeEnd = def.cycleSec * 0.72f
                    isJetActive = phase < activeEnd
                    animProgress = if (isJetActive) (animProgress + dt * 6f).coerceAtMost(1f) else (animProgress - dt * 5f).coerceAtLeast(0.15f)
                    telegraphProgress = if (!isJetActive && phase > def.cycleSec * 0.85f) 1f else 0f
                } else {
                    isJetActive = true
                    animProgress = 1f
                    telegraphProgress = 0f
                }
            }

            TrapType.SWINGING_ROPE -> {
                stateTimer += dt
                isSolid = false
                isDeadly = false
                val period = if (def.cycleSec > 0f) def.cycleSec else 2.4f
                val maxAngle = if (def.moveDx != 0f) def.moveDx.coerceIn(0.25f, 1.15f) else 0.58f
                val omega = (2f * Math.PI.toFloat()) / period
                val len = def.height.coerceAtLeast(60f)
                currentRopeAngleRad = sin((stateTimer * omega).toDouble()).toFloat() * maxAngle
                ropeAngularVelRad = cos((stateTimer * omega).toDouble()).toFloat() * maxAngle * omega
                val anchorX = def.x + def.width * 0.5f
                val anchorY = def.y
                ropeTipX = anchorX + sin(currentRopeAngleRad.toDouble()).toFloat() * len
                ropeTipY = anchorY + cos(currentRopeAngleRad.toDouble()).toFloat() * len
            }

            TrapType.PRESSURE_PLATE -> {
                isSolid = true
                isDeadly = false
                if (playerStoodOn) {
                    if (!isActivatedBySwitch) {
                        isActivatedBySwitch = true
                        triggered = true
                        fireActivatedOnce(onTrapActivated)
                    }
                    stateTimer = 0f
                } else if (isActivatedBySwitch && def.cycleSec > 0f) {
                    stateTimer += dt
                    if (stateTimer >= def.cycleSec) {
                        isActivatedBySwitch = false
                        triggered = false
                        activationFired = false
                        stateTimer = 0f
                    }
                }
                val targetAnim = if (isActivatedBySwitch) 1f else 0f
                animProgress += (targetAnim - animProgress) * (dt * 12f).coerceAtMost(1f)
            }

            TrapType.LEVER_SWITCH -> {
                isSolid = false
                isDeadly = false
                if (cooldownTimer > 0f) {
                    cooldownTimer = (cooldownTimer - dt).coerceAtLeast(0f)
                }
                val overlapsLever = player.x + player.width > x - 4f &&
                    player.x < x + width + 4f &&
                    player.y + player.height > y - 4f &&
                    player.y < y + height + 4f
                if (overlapsLever && cooldownTimer <= 0f && !isActivatedBySwitch) {
                    isActivatedBySwitch = true
                    triggered = true
                    cooldownTimer = 0.65f
                    stateTimer = 0f
                    fireActivatedOnce(onTrapActivated)
                } else if (isActivatedBySwitch && def.cycleSec > 0f) {
                    stateTimer += dt
                    if (stateTimer >= def.cycleSec) {
                        isActivatedBySwitch = false
                        triggered = false
                        activationFired = false
                        stateTimer = 0f
                    }
                }
                val targetAnim = if (isActivatedBySwitch) 1f else 0f
                animProgress += (targetAnim - animProgress) * (dt * 10f).coerceAtMost(1f)
            }

            TrapType.ACTIVATABLE_GATE -> {
                isDeadly = false
                val targetAnim = if (linkedActive) 1f else 0f
                if (animProgress < targetAnim) {
                    animProgress = (animProgress + dt * 3.8f).coerceAtMost(targetAnim)
                } else if (animProgress > targetAnim) {
                    animProgress = (animProgress - dt * 3.8f).coerceAtLeast(targetAnim)
                }
                val openSlide = def.height * 0.88f * animProgress
                y = def.y - openSlide
                isSolid = animProgress < 0.72f
            }

            TrapType.ACTIVATABLE_BRIDGE -> {
                isDeadly = false
                val targetAnim = if (linkedActive) 1f else 0f
                if (animProgress < targetAnim) {
                    animProgress = (animProgress + dt * 4.2f).coerceAtMost(targetAnim)
                } else if (animProgress > targetAnim) {
                    animProgress = (animProgress - dt * 4.2f).coerceAtLeast(targetAnim)
                }
                isSolid = animProgress >= 0.35f
            }
        }
    }

    private fun fireTelegraphOnce(cb: () -> Unit) {
        if (!telegraphFired) {
            telegraphFired = true
            cb()
        }
    }

    private fun fireActivatedOnce(cb: () -> Unit) {
        if (!activationFired) {
            activationFired = true
            cb()
        }
    }

    private fun fireImpactOnce(cb: () -> Unit) {
        if (!impactFired) {
            impactFired = true
            cb()
        }
    }
}

class CheckpointRuntime(val def: CheckpointDef) {
    var activated: Boolean = false
    var pulsePhase: Float = 0f

    fun update(dt: Float, player: PlayerEntity): Boolean {
        pulsePhase += dt * 4.5f
        if (!activated) {
            val px = player.x + player.width * 0.5f
            val py = player.y + player.height * 0.5f
            val dist = hypot((px - def.x).toDouble(), (py - (def.y - 24f)).toDouble()).toFloat()
            if (dist <= 44f) {
                activated = true
                return true
            }
        }
        return false
    }

    fun reset() {
        activated = false
        pulsePhase = 0f
    }
}

class ExitRuntime(val def: ExitDef) {
    var x: Float = def.x
    var y: Float = def.y
    val width: Float = def.width
    val height: Float = def.height
    var moved: Boolean = false
    var pulsePhase: Float = 0f

    fun update(dt: Float, player: PlayerEntity, onMoved: () -> Unit) {
        pulsePhase += dt * 4f
        if (def.triggerDistance > 0f && !moved && (def.moveDx != 0f || def.moveDy != 0f)) {
            val px = player.x + player.width * 0.5f
            val py = player.y + player.height * 0.5f
            val ex = x + width * 0.5f
            val ey = y + height * 0.5f
            val dist = hypot((px - ex).toDouble(), (py - ey).toDouble()).toFloat()
            if (dist < def.triggerDistance) {
                moved = true
                onMoved()
            }
        }
        if (moved) {
            val targetX = def.x + def.moveDx
            val targetY = def.y + def.moveDy
            val dx = targetX - x
            val dy = targetY - y
            val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (len > 1f) {
                val step = (def.speed * dt).coerceAtMost(len)
                x += (dx / len) * step
                y += (dy / len) * step
            }
        }
    }

    fun reset() {
        x = def.x
        y = def.y
        moved = false
        pulsePhase = 0f
    }
}
