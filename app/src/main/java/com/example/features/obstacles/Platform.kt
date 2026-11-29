package com.example.features.obstacles

import com.example.features.levels.CollectibleDef
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import kotlin.math.PI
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
    private var phase: Float = 0f

    fun update(dt: Float) {
        if ((def.moveDx != 0f || def.moveDy != 0f) && def.moveSpeed > 0f) {
            val prevX = x
            val prevY = y
            phase += dt * def.moveSpeed
            val factor = (sin(phase.toDouble()).toFloat() + 1f) * 0.5f
            x = def.x + def.moveDx * factor
            y = def.y + def.moveDy * factor
            if (dt > 0f) {
                vx = (x - prevX) / dt
                vy = (y - prevY) / dt
            }
        } else {
            vx = 0f
            vy = 0f
        }
    }

    fun reset() {
        x = def.x
        y = def.y
        vx = 0f
        vy = 0f
        phase = 0f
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
