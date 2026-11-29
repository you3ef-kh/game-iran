package com.example.core.collision

import com.example.features.levels.PlatformStyle
import com.example.features.obstacles.CollectibleRuntime
import com.example.features.obstacles.PlatformRuntime
import com.example.features.player.PlayerEntity
import com.example.features.traps.ExitRuntime
import com.example.features.traps.TrapRuntime
import kotlin.math.hypot

data class SolidCollider(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val vx: Float,
    val vy: Float,
    val oneWay: Boolean,
    val isMud: Boolean = false,
    val platformRef: PlatformRuntime? = null,
    val trapRef: TrapRuntime? = null
)

data class CollisionOutcome(
    val stoodOnTraps: Set<TrapRuntime>,
    val hitDeadlyTrap: Boolean,
    val launchedByFountain: Boolean,
    val reachedExit: Boolean,
    val collectedGems: List<CollectibleRuntime>,
    val collectedRelicIds: List<String>
)

class CollisionSystem {
    private val solids = ArrayList<SolidCollider>(64)

    fun resolveWorldCollisions(
        player: PlayerEntity,
        prevX: Float,
        prevY: Float,
        platforms: List<PlatformRuntime>,
        traps: List<TrapRuntime>,
        collectibles: List<CollectibleRuntime>,
        exit: ExitRuntime,
        worldWidth: Float
    ): CollisionOutcome {
        solids.clear()
        for (p in platforms) {
            solids.add(
                SolidCollider(
                    x = p.x,
                    y = p.y,
                    width = p.width,
                    height = p.height,
                    vx = p.vx,
                    vy = p.vy,
                    oneWay = p.oneWay,
                    isMud = (p.style == PlatformStyle.MUD_SLOW),
                    platformRef = p
                )
            )
        }
        for (t in traps) {
            if (t.isSolid) {
                solids.add(
                    SolidCollider(
                        x = t.x,
                        y = t.y,
                        width = t.width,
                        height = t.height,
                        vx = t.vx,
                        vy = t.vy,
                        oneWay = false,
                        trapRef = t
                    )
                )
            }
        }

        val stoodOnTraps = HashSet<TrapRuntime>()
        player.isGrounded = false
        player.ridingPlatformVx = 0f
        player.ridingPlatformVy = 0f
        player.inSlowMud = false

        // 1. Horizontal resolution
        for (s in solids) {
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

        // Clamp within horizontal world boundaries
        if (player.x < 0f) {
            player.x = 0f
            player.vx = 0f
        } else if (player.x + player.width > worldWidth) {
            player.x = worldWidth - player.width
            player.vx = 0f
        }

        // 2. Vertical resolution (floor & ceiling)
        for (s in solids) {
            if (!overlaps(player.x + 3f, player.y, player.width - 6f, player.height, s.x, s.y, s.width, s.height)) {
                continue
            }
            val prevBottom = prevY + player.height
            val wasAbove = prevBottom <= s.y + 14f
            if (player.vy >= 0f && wasAbove) {
                player.y = s.y - player.height
                player.vy = 0f
                player.isGrounded = true
                player.ridingPlatformVx = s.vx
                player.ridingPlatformVy = s.vy
                if (s.isMud) player.inSlowMud = true
                s.platformRef?.playerStanding = true
                s.trapRef?.let { stoodOnTraps.add(it) }
            } else if (!s.oneWay && player.vy < 0f && prevY >= s.y + s.height - 12f) {
                player.y = s.y + s.height
                player.vy = 0f
            }
        }

        // 3. Deadly trap & Fountain Jet check with fair hitbox inset
        var hitDeadly = false
        var launchedByFountain = false
        val hx = player.x + 4f
        val hy = player.y + 4f
        val hw = (player.width - 8f).coerceAtLeast(8f)
        val hh = (player.height - 8f).coerceAtLeast(10f)
        for (t in traps) {
            if (t.isJetActive && overlaps(hx, hy, hw, hh, t.x + 4f, t.y - 80f * t.animProgress, t.width - 8f, t.height + 80f * t.animProgress)) {
                launchedByFountain = true
            }
            if (t.isDeadly && overlaps(hx, hy, hw, hh, t.x + 3f, t.y + 3f, (t.width - 6f).coerceAtLeast(4f), (t.height - 6f).coerceAtLeast(4f))) {
                hitDeadly = true
                break
            }
        }

        // 4. Collectibles & Special Relics check
        val newlyCollected = mutableListOf<CollectibleRuntime>()
        val collectedRelics = mutableListOf<String>()
        val px = player.x + player.width * 0.5f
        val py = player.y + player.height * 0.5f
        for (c in collectibles) {
            if (!c.collected) {
                val dist = hypot((px - c.def.x).toDouble(), (py - c.currentY()).toDouble()).toFloat()
                if (dist <= 30f) {
                    c.collected = true
                    newlyCollected.add(c)
                    c.def.relicId?.let { collectedRelics.add(it) }
                }
            }
        }

        // 5. Real Exit portal check
        val reachedExit = overlaps(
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
            stoodOnTraps = stoodOnTraps,
            hitDeadlyTrap = hitDeadly,
            launchedByFountain = launchedByFountain,
            reachedExit = reachedExit,
            collectedGems = newlyCollected,
            collectedRelicIds = collectedRelics
        )
    }

    private fun overlaps(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }
}
