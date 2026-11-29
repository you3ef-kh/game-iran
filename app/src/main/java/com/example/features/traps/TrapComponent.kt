package com.example.features.traps

import com.example.features.levels.CheckpointDef
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.player.PlayerEntity
import kotlin.math.abs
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
    var telegraphProgress: Float = 0f // 0..1 warning cue before full activation
    var proximityShimmer: Float = 0f  // 0..1 subtle clue for hidden/invisible elements
    var shakeOffset: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var messageFa: String = ""
    var messageTimer: Float = 0f

    init {
        reset()
    }

    private fun effectiveDelaySec(): Float {
        // Ensure fair reaction window based on difficulty
        val minFairDelay = when (levelDifficulty) {
            LevelDifficulty.EASY -> 0.28f
            LevelDifficulty.NORMAL -> 0.18f
            LevelDifficulty.HARD, LevelDifficulty.EXPERT -> 0.12f
        }
        return maxOf(def.delaySec, minFairDelay)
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
        isVisible = when (def.type) {
            TrapType.INVISIBLE_PLATFORM -> false
            TrapType.HIDDEN_SPIKE -> false
            else -> def.initiallyVisible
        }
        when (def.type) {
            TrapType.DISAPPEARING_GROUND,
            TrapType.FALLING_PLATFORM,
            TrapType.SUDDEN_PIT -> {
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
            TrapType.DYNAMIC_ENVIRONMENT -> {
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
        onTrapActivated: () -> Unit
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
                    val hideAt = def.cycleSec * 0.62f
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
                        onTelegraph()
                    }
                    if (triggered) {
                        stateTimer += dt
                        if (stateTimer < delay) {
                            telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                            shakeOffset = sin((stateTimer * 58f).toDouble()).toFloat() * 3.8f
                        } else {
                            if (isSolid) onTrapActivated()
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
                    onTelegraph()
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 62f).toDouble()).toFloat() * 4.2f
                    } else {
                        if (vy == 0f) onTrapActivated()
                        shakeOffset = 0f
                        val prevY = y
                        vy = (vy + 980f * dt).coerceAtMost(650f)
                        y += vy * dt
                        vy = (y - prevY) / dt.coerceAtLeast(0.001f)
                        if (y > 700f) {
                            isSolid = false
                            isVisible = false
                        }
                    }
                }
            }

            TrapType.HIDDEN_SPIKE -> {
                // Subtle glint clue when getting closer in Easy/Normal
                val hintRange = when (levelDifficulty) {
                    LevelDifficulty.EASY -> def.triggerRadius + 55f
                    LevelDifficulty.NORMAL -> def.triggerRadius + 30f
                    else -> def.triggerRadius + 15f
                }
                proximityShimmer = if (!triggered && distToTrigger < hintRange) {
                    (1f - distToTrigger / hintRange).coerceIn(0f, 1f)
                } else 0f

                if (!triggered && distToTrigger <= def.triggerRadius) {
                    triggered = true
                    isVisible = true
                    stateTimer = 0f
                    onTelegraph()
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        // Subtle tip peek before full spike snap!
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        animProgress = 0.22f * telegraphProgress
                    } else {
                        if (animProgress < 0.35f) onTrapActivated()
                        animProgress = (animProgress + dt * 10f).coerceAtMost(1f)
                        isDeadly = animProgress > 0.38f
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
                    if (!triggered && distToTrigger <= def.triggerRadius) {
                        triggered = true
                        stateTimer = 0f
                        onTelegraph()
                    }
                    if (triggered) {
                        stateTimer += dt
                        if (stateTimer < delay) {
                            telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                            shakeOffset = sin((stateTimer * 50f).toDouble()).toFloat() * 3f
                        } else {
                            if (shakeOffset != 0f) onTrapActivated()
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
                // Subtle flicker clue on fake portal when close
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
                    onTrapActivated()
                }
                if (triggered) {
                    animProgress = (animProgress + dt * 5f).coerceAtMost(1f)
                }
            }

            TrapType.FALLING_CEILING -> {
                val horizontallyAligned = abs(playerCenterX - (x + width * 0.5f)) < (width * 0.72f + def.triggerRadius * 0.55f)
                if (!triggered && (horizontallyAligned && playerCenterY > y || distToTrigger <= def.triggerRadius)) {
                    triggered = true
                    stateTimer = 0f
                    onTelegraph()
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 54f).toDouble()).toFloat() * 3.5f
                    } else {
                        if (vy == 0f) onTrapActivated()
                        shakeOffset = 0f
                        val targetY = def.y + (if (def.moveDy != 0f) def.moveDy else 220f)
                        if (y < targetY) {
                            vy = (vy + 1400f * dt).coerceAtMost(760f)
                            y = (y + vy * dt).coerceAtMost(targetY)
                        } else {
                            vy = 0f
                            isDeadly = false
                        }
                    }
                }
            }

            TrapType.SUDDEN_PIT -> {
                if (!triggered && distToTrigger <= def.triggerRadius) {
                    triggered = true
                    stateTimer = 0f
                    onTelegraph()
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 54f).toDouble()).toFloat() * 3f
                    } else {
                        if (isSolid) onTrapActivated()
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
                if (!triggered && distToTrigger <= def.triggerRadius) {
                    triggered = true
                    stateTimer = 0f
                    onTelegraph()
                }
                if (triggered) {
                    stateTimer += dt
                    if (stateTimer < delay) {
                        telegraphProgress = (stateTimer / delay).coerceIn(0f, 1f)
                        shakeOffset = sin((stateTimer * 50f).toDouble()).toFloat() * 2.5f
                    } else {
                        if (shakeOffset != 0f) onTrapActivated()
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
                        onTrapActivated()
                    }
                }
            }

            TrapType.MOVING_EXIT -> {
                if (!triggered && distToTrigger <= def.triggerRadius) {
                    triggered = true
                    onTrapActivated()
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
