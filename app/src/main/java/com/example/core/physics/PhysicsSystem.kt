package com.example.core.physics

import com.example.core.input.GameInputState
import com.example.features.levels.LevelDifficulty
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

data class PhysicsEvents(
    val jumped: Boolean = false,
    val airBoosted: Boolean = false,
    val dashed: Boolean = false,
    val landed: Boolean = false
)

class PhysicsSystem {
    companion object {
        const val GRAVITY = 1560f
        const val EARLY_RELEASE_GRAVITY_MULT = 2.05f
        const val MAX_FALL_SPEED = 860f
        const val JUMP_FORCE = -620f
        const val MOVE_SPEED = 282f
        const val MUD_MOVE_SPEED = 160f
        const val GROUND_ACCEL = 2400f
        const val AIR_ACCEL = 1720f
        const val GROUND_DECEL = 2550f
        const val AIR_DECEL = 980f
        const val COYOTE_TIME = 0.14f
        const val JUMP_BUFFER_TIME = 0.16f
        const val DASH_SPEED = 635f
        const val DASH_DURATION = 0.15f
        const val DASH_COOLDOWN = 0.85f
        const val BACKFLIP_DURATION = 0.42f
    }

    fun stepPreCollision(
        player: PlayerEntity,
        input: GameInputState,
        dt: Float,
        allowDash: Boolean,
        windForceX: Float,
        difficulty: LevelDifficulty = LevelDifficulty.NORMAL,
        allowAirBoost: Boolean = true
    ): PhysicsEvents {
        var jumped = false
        var airBoosted = false
        var dashed = false

        player.wasGrounded = player.isGrounded

        // Recharge single-use air boost & clear backflip when grounded
        if (player.isGrounded) {
            player.coyoteTimer = COYOTE_TIME
            player.canAirBoost = true
            player.airBoostUsed = false
            player.airTime = 0f
            player.isBackflipping = false
            player.backflipTimer = 0f
            player.backflipAngleDeg = 0f
            player.backflipDoneThisJump = false
            player.envLaunchNoCut = false
        } else {
            player.coyoteTimer = (player.coyoteTimer - dt).coerceAtLeast(0f)
            player.airTime += dt
        }

        val jumpJustPressed = input.consumeJumpJustPressed()
        if (jumpJustPressed) {
            player.jumpBufferTimer = JUMP_BUFFER_TIME
        } else {
            player.jumpBufferTimer = (player.jumpBufferTimer - dt).coerceAtLeast(0f)
        }

        if (player.dashCooldown > 0f) {
            player.dashCooldown = (player.dashCooldown - dt).coerceAtLeast(0f)
        }
        if (player.ropeCooldownTimer > 0f) {
            player.ropeCooldownTimer = (player.ropeCooldownTimer - dt).coerceAtLeast(0f)
        }
        if (player.landingTimer > 0f) {
            player.landingTimer = (player.landingTimer - dt).coerceAtLeast(0f)
        }

        // Dash activation
        if (allowDash && input.consumeDashJustPressed() && player.dashCooldown <= 0f && player.dashTimer <= 0f) {
            player.dashTimer = DASH_DURATION
            player.dashCooldown = DASH_COOLDOWN
            val dir = when {
                input.rightHeld && !input.leftHeld -> 1f
                input.leftHeld && !input.rightHeld -> -1f
                player.facingRight -> 1f
                else -> -1f
            }
            player.facingRight = dir > 0f
            player.vx = dir * DASH_SPEED
            player.vy = 0f
            dashed = true
        }

        if (player.dashTimer > 0f) {
            player.dashTimer = (player.dashTimer - dt).coerceAtLeast(0f)
            player.x += player.vx * dt
            player.y += player.vy * dt
            return PhysicsEvents(jumped = false, airBoosted = false, dashed = dashed, landed = false)
        }

        // Horizontal movement
        val moveDir = when {
            input.rightHeld && !input.leftHeld -> 1f
            input.leftHeld && !input.rightHeld -> -1f
            else -> 0f
        }

        if (moveDir != 0f) {
            player.facingRight = moveDir > 0f
        }

        val maxSpeed = if (player.inSlowMud) MUD_MOVE_SPEED else MOVE_SPEED
        val accel = if (player.isGrounded) GROUND_ACCEL else AIR_ACCEL
        val decel = if (player.isGrounded) GROUND_DECEL else AIR_DECEL

        if (moveDir != 0f) {
            val targetVx = moveDir * maxSpeed
            player.vx = moveToward(player.vx, targetVx, accel * dt)
        } else {
            player.vx = moveToward(player.vx, 0f, decel * dt)
        }

        // Environmental wind gust
        if (windForceX != 0f) {
            player.vx += windForceX * dt
            player.vx = player.vx.coerceIn(-maxSpeed * 1.45f, maxSpeed * 1.45f)
        }

        // Carry player cleanly with moving platforms on BOTH X and Y axes
        if (player.isGrounded) {
            if (player.ridingPlatformVx != 0f) {
                player.x += player.ridingPlatformVx * dt
            }
            if (player.ridingPlatformVy > 0f) {
                player.y += player.ridingPlatformVy * dt
            }
        }

        // Primary Jump execution (ground or coyote time)
        if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
            player.vy = JUMP_FORCE
            player.isGrounded = false
            player.coyoteTimer = 0f
            player.jumpBufferTimer = 0f
            player.canAirBoost = true
            player.airBoostUsed = false
            player.airTime = 0f
            player.envLaunchNoCut = false
            jumped = true
        } else if (
            allowAirBoost &&
            jumpJustPressed &&
            !player.isGrounded &&
            player.coyoteTimer <= 0f &&
            player.canAirBoost &&
            !player.airBoostUsed
        ) {
            // Single-use Air Jump Boost: capped upward lift + horizontal momentum preservation
            val boostImpulse = difficulty.airBoostImpulse
            player.vy = if (player.vy < boostImpulse * 0.65f) {
                // Already ascending quickly -> add bounded boost without unlimited skyrocket
                (player.vy - 180f).coerceAtLeast(-665f)
            } else {
                boostImpulse
            }
            if (moveDir != 0f) {
                player.vx = moveDir * maxSpeed * 1.08f
            }
            player.canAirBoost = false
            player.airBoostUsed = true
            player.jumpBufferTimer = 0f
            player.envLaunchNoCut = false
            startBackflip(player)
            airBoosted = true
        }

        // Update backflip rotation smoothly (purely visual; hitbox never rotates)
        if (player.isBackflipping) {
            player.backflipTimer += dt
            val progress = (player.backflipTimer / BACKFLIP_DURATION).coerceIn(0f, 1f)
            val eased = 0.5f - 0.5f * cos(progress * PI.toFloat())
            player.backflipAngleDeg = -360f * eased
            if (progress >= 1f) {
                player.isBackflipping = false
                player.backflipAngleDeg = 0f
            }
        }

        if (player.vy >= -40f) {
            player.envLaunchNoCut = false
        }

        // Smooth variable jump height via early-release gravity multiplier (manual jumps only)
        val effectiveGravity = if (!input.jumpHeld && !player.envLaunchNoCut && player.vy < -60f) {
            GRAVITY * EARLY_RELEASE_GRAVITY_MULT
        } else {
            GRAVITY
        }

        player.vy = (player.vy + effectiveGravity * dt).coerceAtMost(MAX_FALL_SPEED)

        // Integrate position
        player.x += player.vx * dt
        player.y += player.vy * dt

        return PhysicsEvents(jumped = jumped, airBoosted = airBoosted, dashed = dashed, landed = false)
    }

    private fun startBackflip(player: PlayerEntity) {
        player.isBackflipping = true
        player.backflipTimer = 0f
        player.backflipAngleDeg = 0f
        player.backflipDoneThisJump = true
    }

    fun updateAnimationPostCollision(player: PlayerEntity, dt: Float): Boolean {
        player.animTime += dt
        val landedNow = !player.wasGrounded && player.isGrounded
        if (landedNow) {
            player.landingTimer = 0.12f
            player.isBackflipping = false
            player.backflipTimer = 0f
            player.backflipAngleDeg = 0f
            player.backflipDoneThisJump = false
        }

        player.animState = when {
            !player.isGrounded && player.vy < -20f -> PlayerAnimState.JUMPING
            !player.isGrounded && player.vy >= -20f -> PlayerAnimState.FALLING
            player.landingTimer > 0f -> PlayerAnimState.LANDING
            abs(player.vx) > 205f -> PlayerAnimState.RUNNING
            abs(player.vx) > 18f -> PlayerAnimState.WALKING
            else -> PlayerAnimState.IDLE
        }
        return landedNow
    }

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        return when {
            abs(target - current) <= maxDelta -> target
            current < target -> current + maxDelta
            else -> current - maxDelta
        }
    }
}
