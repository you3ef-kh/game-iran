package com.example.features.obstacles

import com.example.features.levels.CollectibleDef
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import kotlin.math.cos
import kotlin.math.sin

class PlatformRuntime(val def: PlatformDef) {
    var x: Float = def.x
    var y: Float = def.y
    val width: Float = def.width
    val height: Float = def.height
    val style: PlatformStyle = def.style
    val oneWay: Boolean = def.oneWay

    var vx: Float = 0f
    var vy: Float = 0f
    var deltaX: Float = 0f
    var deltaY: Float = 0f
    var bendOffsetY: Float = 0f
    var playerStanding: Boolean = false
    private var phase: Float = 0f
    private var cycleTime: Float = 0f
    private var wavePhase: Float = (def.x * 0.02f)

    fun update(dt: Float) {
        val prevX = x
        val prevY = y
        var nextX = def.x
        var nextY = def.y

        if ((def.moveDx != 0f || def.moveDy != 0f) && def.moveSpeed > 0f) {
            val factor = if (def.pauseSec > 0f) {
                cycleTime += dt
                val travelTime = Math.PI.toFloat() / def.moveSpeed
                val totalCycle = 2f * (travelTime + def.pauseSec)
                val t = if (totalCycle > 0f) cycleTime % totalCycle else 0f
                when {
                    t < travelTime -> (1f - cos((t * def.moveSpeed).toDouble()).toFloat()) * 0.5f
                    t < travelTime + def.pauseSec -> 1f
                    t < 2f * travelTime + def.pauseSec -> {
                        val u = t - travelTime - def.pauseSec
                        (1f + cos((u * def.moveSpeed).toDouble()).toFloat()) * 0.5f
                    }
                    else -> 0f
                }
            } else {
                phase += dt * def.moveSpeed
                (1f - cos(phase.toDouble()).toFloat()) * 0.5f
            }
            nextX += def.moveDx * factor
            nextY += def.moveDy * factor
        }

        if (style == PlatformStyle.FLOATING_RAFT) {
            wavePhase += dt * 2.8f
            nextY += sin(wavePhase.toDouble()).toFloat() * 6.5f
        }

        if (style == PlatformStyle.BENDING_BRANCH) {
            val targetBend = if (playerStanding) 12f else 0f
            val rate = if (playerStanding) 7.5f else 10.5f
            bendOffsetY += (targetBend - bendOffsetY) * (dt * rate).coerceAtMost(1f)
            nextY += bendOffsetY
        }

        x = nextX
        y = nextY
        deltaX = x - prevX
        deltaY = y - prevY
        if (dt > 0f) {
            vx = deltaX / dt
            vy = deltaY / dt
        } else {
            vx = 0f
            vy = 0f
        }
        playerStanding = false
    }

    fun reset() {
        x = def.x
        y = def.y
        vx = 0f
        vy = 0f
        deltaX = 0f
        deltaY = 0f
        bendOffsetY = 0f
        playerStanding = false
        phase = 0f
        cycleTime = 0f
        wavePhase = (def.x * 0.02f)
    }
}

class CollectibleRuntime(val def: CollectibleDef) {
    var collected: Boolean = false
    var bobPhase: Float = (def.x * 0.03f)

    fun update(dt: Float) {
        bobPhase += dt * 4f
    }

    fun currentY(): Float = def.y + sin(bobPhase.toDouble()).toFloat() * 5f

    fun reset() {
        collected = false
        bobPhase = def.x * 0.03f
    }
}
