package com.example.features.obstacles

import com.example.features.levels.UrbanPropDef
import com.example.features.levels.WildlifeBehavior
import com.example.features.levels.WildlifeDef
import com.example.features.player.PlayerEntity
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Lightweight, zero-allocation runtime for wild & domestic animals.
 * Animals add ecological and rural/mountain authenticity without unfairly
 * harming or blocking the player.
 */
class WildlifeRuntime(val def: WildlifeDef) {
    var x: Float = def.x
    var y: Float = def.y
    var vx: Float = 0f
    var facingRight: Boolean = true
    var animTime: Float = (def.x * 0.03f)
    var stateTimer: Float = 0f
    var fleeing: Boolean = false
    var grazeDip: Float = 0f // 0..1 head-dip progress when grazing

    fun update(dt: Float, player: PlayerEntity) {
        animTime += dt
        stateTimer += dt

        val minX = def.x
        val maxX = def.x + abs(def.patrolDx).coerceAtLeast(12f)
        val playerCx = player.x + player.width * 0.5f
        val playerCy = player.y + player.height * 0.5f
        val distToPlayer = hypot((playerCx - x).toDouble(), (playerCy - y).toDouble()).toFloat()

        when (def.behavior) {
            WildlifeBehavior.FLY_ACROSS -> {
                val span = abs(def.patrolDx).coerceAtLeast(240f)
                val spd = def.speed.coerceAtLeast(48f)
                val dir = if (def.patrolDx >= 0f) 1f else -1f
                facingRight = dir >= 0f
                x += dir * spd * dt
                if (dir > 0f && x > def.x + span) {
                    x = def.x
                } else if (dir < 0f && x < def.x - span) {
                    x = def.x
                }
                y = def.y + sin((animTime * 2.2f).toDouble()).toFloat() * 14f
                vx = dir * spd
                grazeDip = 0f
            }

            WildlifeBehavior.FLEE_PLAYER -> {
                if (!fleeing && distToPlayer < 145f) {
                    fleeing = true
                    stateTimer = 0f
                    facingRight = x >= playerCx
                }
                if (fleeing) {
                    val fleeSpeed = (def.speed.coerceAtLeast(42f)) * 2.1f
                    val dir = if (facingRight) 1f else -1f
                    x = (x + dir * fleeSpeed * dt).coerceIn(minX - 60f, maxX + 120f)
                    vx = dir * fleeSpeed
                    grazeDip = 0f
                    if (stateTimer > 2.2f && distToPlayer > 220f) {
                        fleeing = false
                        stateTimer = 0f
                    }
                } else {
                    // Calm grazing until player gets close
                    val cycle = stateTimer % 4.4f
                    if (cycle < 2.2f) {
                        vx = 0f
                        grazeDip = (sin((cycle * 2.8f).toDouble()).toFloat() * 0.5f + 0.5f)
                    } else {
                        grazeDip = 0f
                        val spd = def.speed.coerceAtLeast(24f) * 0.55f
                        val dir = if (facingRight) 1f else -1f
                        x += dir * spd * dt
                        vx = dir * spd
                        if (x >= maxX) {
                            x = maxX
                            facingRight = false
                        } else if (x <= minX) {
                            x = minX
                            facingRight = true
                        }
                    }
                }
            }

            WildlifeBehavior.GRAZE -> {
                val cycle = stateTimer % 5.0f
                if (cycle < 2.8f) {
                    vx = 0f
                    grazeDip = (sin((cycle * 2.4f).toDouble()).toFloat() * 0.5f + 0.5f)
                } else {
                    grazeDip = 0f
                    val spd = def.speed.coerceAtLeast(22f) * 0.65f
                    val dir = if (facingRight) 1f else -1f
                    x += dir * spd * dt
                    vx = dir * spd
                    if (x >= maxX) {
                        x = maxX
                        facingRight = false
                    } else if (x <= minX) {
                        x = minX
                        facingRight = true
                    }
                }
            }

            WildlifeBehavior.REST -> {
                vx = 0f
                grazeDip = 0.15f + sin((animTime * 1.5f).toDouble()).toFloat() * 0.1f
            }

            WildlifeBehavior.ROAM -> {
                grazeDip = 0f
                val spd = def.speed.coerceAtLeast(26f)
                val dir = if (facingRight) 1f else -1f
                x += dir * spd * dt
                vx = dir * spd
                if (x >= maxX) {
                    x = maxX
                    facingRight = false
                } else if (x <= minX) {
                    x = minX
                    facingRight = true
                }
            }
        }
    }

    fun reset() {
        x = def.x
        y = def.y
        vx = 0f
        facingRight = def.patrolDx >= 0f
        animTime = def.x * 0.03f
        stateTimer = 0f
        fleeing = false
        grazeDip = 0f
    }
}

class UrbanPropRuntime(val def: UrbanPropDef) {
    var x: Float = def.x
    var y: Float = def.y
    var animTime: Float = (def.x * 0.02f)

    fun update(dt: Float) {
        animTime += dt
        if (def.moveDx != 0f && def.speed > 0f) {
            val span = abs(def.moveDx).coerceAtLeast(180f)
            val dir = if (def.moveDx >= 0f) 1f else -1f
            x += dir * def.speed * dt
            if (dir > 0f && x > def.x + span) {
                x = def.x - 160f
            } else if (dir < 0f && x < def.x - span) {
                x = def.x + 160f
            }
        }
    }

    fun reset() {
        x = def.x
        y = def.y
        animTime = def.x * 0.02f
    }
}
