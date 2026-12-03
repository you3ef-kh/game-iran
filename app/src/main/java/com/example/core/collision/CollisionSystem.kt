package com.example.core.collision

import com.example.features.levels.PlatformStyle
import com.example.features.levels.TrapType
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.player.PlayerEntity
import com.example.features.traps.ExitRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.hypot

data class SolidCollider(
    var x: Float = 0f,
    var y: Float = 0f,
    var width: Float = 0f,
    var height: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var oneWay: Boolean = false,
    var isMud: Boolean = false,
    var platformRef: PlatformRuntime? = null,
    var trapRef: TrapRuntime? = null
)

data class CollisionOutcome(
    val stoodOnTraps: Set<TrapRuntime>,
    val hitDeadlyTrap: Boolean,
    val launchedByFountain: Boolean,
    val fountainLaunchVy: Float,
    val bouncedOnSpring: TrapRuntime?,
    val activeUpdraft: TrapRuntime?,
    val activeWaterfall: TrapRuntime?,
    val nearbyRope: TrapRuntime?,
    val reachedExit: Boolean,
    val collectedGems: List<CollectibleRuntime>,
    val collectedRelicIds: List<String>
)

class CollisionSystem {
    private val solidPool = ArrayList<SolidCollider>(64)
    private var activeSolidCount = 0
    private val stoodOnTrapsBuffer = HashSet<TrapRuntime>(16)
    private val newlyCollectedBuffer = ArrayList<CollectibleRuntime>(8)
    private val collectedRelicsBuffer = ArrayList<String>(4)

    private fun obtainSolid(): SolidCollider {
        val idx = activeSolidCount++
        if (idx < solidPool.size) {
            return solidPool[idx]
        }
        val created = SolidCollider()
        solidPool.add(created)
        return created
    }

    fun resolveWorldCollisions(
        player: PlayerEntity,
        prevX: Float,
        prevY: Float,
        platforms: List<PlatformRuntime>,
        traps: List<TrapRuntime>,
        collectibles: List<CollectibleRuntime>,
        exit: ExitRuntime?,
        worldWidth: Float
    ): CollisionOutcome {
        activeSolidCount = 0
        for (i in platforms.indices) {
            val p = platforms[i]
            val slot = obtainSolid()
            slot.x = p.x
            slot.y = p.y
            slot.width = p.width
            slot.height = p.height
            slot.vx = p.vx
            slot.vy = p.vy
            slot.oneWay = p.oneWay
            slot.isMud = (p.style == PlatformStyle.MUD_SLOW)
            slot.platformRef = p
            slot.trapRef = null
        }
        for (i in traps.indices) {
            val t = traps[i]
            if (t.isSolid) {
                val slot = obtainSolid()
                slot.x = t.x
                slot.y = t.y
                slot.width = t.width
                slot.height = t.height
                slot.vx = t.vx
                slot.vy = t.vy
                slot.oneWay = (t.def.type == TrapType.PRESSURE_PLATE || t.def.type == TrapType.SPRING_PAD)
                slot.isMud = false
                slot.platformRef = null
                slot.trapRef = t
            }
        }

        stoodOnTrapsBuffer.clear()
        player.isGrounded = false
        player.ridingPlatformVx = 0f
        player.ridingPlatformVy = 0f
        player.ridingPlatform = null
        player.inSlowMud = false

        if (player.attachedRopeId == null) {
            // 1. Horizontal resolution
            for (i in 0 until activeSolidCount) {
                val s = solidPool[i]
                if (s.oneWay) continue
                if (overlaps(player.x, player.y + 3f, player.width, player.height - 6f, s.x, s.y, s.width, s.height)) {
                    if (prevX + player.width <= s.x + 6f && player.vx >= 0f) {
                        player.x = s.x - player.width
                        player.vx = 0f
                    } else if (prevX >= s.x + s.width - 6f && player.vx <= 0f) {
                        player.x = s.x + s.width
                        player.vx = 0f
                    }
                }
            }
        }

        // Clamp within horizontal world boundaries
        if (player.x < 0f) {
            player.x = 0f
            player.vx = 0f
        } else if (player.x + player.width > worldWidth) {
            player.x = worldWidth - player.width
            player.vx = 0f
        }

        if (player.attachedRopeId == null) {
            // 2. Vertical resolution (floor & ceiling)
            for (i in 0 until activeSolidCount) {
                val s = solidPool[i]
                if (!overlaps(player.x + 3f, player.y, player.width - 6f, player.height, s.x, s.y, s.width, s.height)) {
                    continue
                }
                val prevBottom = prevY + player.height
                val wasAbove = prevBottom <= s.y + 14f
                if (player.vy >= 0f && wasAbove) {
                    player.y = s.y - player.height
                    player.vy = 0f
                    player.isGrounded = true
                    if (s.platformRef != null) {
                        player.ridingPlatform = s.platformRef
                        player.ridingPlatformVx = 0f
                        player.ridingPlatformVy = 0f
                    } else {
                        player.ridingPlatform = null
                        player.ridingPlatformVx = s.vx
                        player.ridingPlatformVy = s.vy
                    }
                    if (s.isMud) player.inSlowMud = true
                    s.platformRef?.playerStanding = true
                    s.trapRef?.let { stoodOnTrapsBuffer.add(it) }
                } else if (!s.oneWay && player.vy < 0f && prevY >= s.y + s.height - 12f) {
                    player.y = s.y + s.height
                    player.vy = 0f
                }
            }
        }

        // 3. Deadly trap, Fountain Jet, Spring Pad, Updraft, Waterfall, Rope, Pressure Plate checks
        var hitDeadly = false
        var launchedByFountain = false
        var fountainLaunchVy = -685f
        var bouncedOnSpring: TrapRuntime? = null
        var activeUpdraft: TrapRuntime? = null
        var activeWaterfall: TrapRuntime? = null
        var nearbyRope: TrapRuntime? = null

        val hx = player.x + 4f
        val hy = player.y + 4f
        val hw = (player.width - 8f).coerceAtLeast(8f)
        val hh = (player.height - 8f).coerceAtLeast(10f)
        val px = player.x + player.width * 0.5f
        val py = player.y + player.height * 0.5f

        for (i in traps.indices) {
            val t = traps[i]
            when (t.def.type) {
                TrapType.FOUNTAIN_JET -> {
                    val plumeH = if (t.def.moveDy < -10f) -t.def.moveDy else 80f
                    val jetLaunch = if (t.def.speed > 200f) -t.def.speed else -685f
                    if (t.isJetActive && overlaps(hx, hy, hw, hh, t.x + 4f, t.y - plumeH * t.animProgress, t.width - 8f, t.height + plumeH * t.animProgress)) {
                        launchedByFountain = true
                        fountainLaunchVy = minOf(fountainLaunchVy, jetLaunch)
                    }
                }
                TrapType.SPRING_PAD -> {
                    if (player.attachedRopeId == null &&
                        (stoodOnTrapsBuffer.contains(t) ||
                            (player.vy >= -20f && overlaps(player.x + 3f, player.y + player.height - 16f, player.width - 6f, 18f, t.x + 2f, t.y - 4f, t.width - 4f, t.height + 6f)))
                    ) {
                        bouncedOnSpring = t
                    }
                }
                TrapType.PRESSURE_PLATE -> {
                    if (player.attachedRopeId == null &&
                        player.vy >= 0f &&
                        (stoodOnTrapsBuffer.contains(t) ||
                            overlaps(player.x + 2f, player.y + player.height - 14f, player.width - 4f, 16f, t.x, t.y - 4f, t.width, t.height + 6f))
                    ) {
                        stoodOnTrapsBuffer.add(t)
                    }
                }
                TrapType.WIND_UPDRAFT -> {
                    if (t.isJetActive && overlaps(hx, hy, hw, hh, t.x, t.y, t.width, t.height)) {
                        activeUpdraft = t
                    }
                }
                TrapType.WATERFALL_ZONE -> {
                    if (t.isJetActive && overlaps(hx, hy, hw, hh, t.x, t.y, t.width, t.height)) {
                        activeWaterfall = t
                    }
                }
                TrapType.SWINGING_ROPE -> {
                    if (player.attachedRopeId == null && player.ropeCooldownTimer <= 0f && nearbyRope == null) {
                        val tipDist = hypot((px - t.ropeTipX).toDouble(), (py - t.ropeTipY).toDouble()).toFloat()
                        val midX = (t.def.x + t.def.width * 0.5f + t.ropeTipX) * 0.5f
                        val midY = (t.def.y + t.ropeTipY) * 0.5f
                        val midDist = hypot((px - midX).toDouble(), (py - midY).toDouble()).toFloat()
                        if (tipDist <= 42f || midDist <= 28f) {
                            nearbyRope = t
                        }
                    }
                }
                else -> Unit
            }

            if (t.isDeadly && overlaps(hx, hy, hw, hh, t.x + 3f, t.y + 3f, (t.width - 6f).coerceAtLeast(4f), (t.height - 6f).coerceAtLeast(4f))) {
                hitDeadly = true
                break
            }
        }

        // 4. Collectibles & Special Relics check
        newlyCollectedBuffer.clear()
        collectedRelicsBuffer.clear()
        for (i in collectibles.indices) {
            val c = collectibles[i]
            if (!c.collected) {
                val dist = hypot((px - c.def.x).toDouble(), (py - c.currentY()).toDouble()).toFloat()
                if (dist <= 30f) {
                    c.collected = true
                    newlyCollectedBuffer.add(c)
                    c.def.relicId?.let { collectedRelicsBuffer.add(it) }
                }
            }
        }

        // 5. Real Exit portal check
        val reachedExit = exit != null && overlaps(
            player.x + 4f,
            player.y + 4f,
            player.width - 8f,
            player.height - 8f,
            exit.x + 6f,
            exit.y + 6f,
            (exit.width - 12f).coerceAtLeast(10f),
            (exit.height - 12f).coerceAtLeast(10f)
        )

        return CollisionOutcome(
            stoodOnTraps = stoodOnTrapsBuffer,
            hitDeadlyTrap = hitDeadly,
            launchedByFountain = launchedByFountain,
            fountainLaunchVy = fountainLaunchVy,
            bouncedOnSpring = bouncedOnSpring,
            activeUpdraft = activeUpdraft,
            activeWaterfall = activeWaterfall,
            nearbyRope = nearbyRope,
            reachedExit = reachedExit,
            collectedGems = newlyCollectedBuffer,
            collectedRelicIds = collectedRelicsBuffer
        )
    }

    private fun overlaps(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }
}
