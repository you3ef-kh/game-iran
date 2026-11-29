package com.example.core.physics

import com.example.core.input.GameInputState
import com.example.features.player.PlayerAnimState
import com.example.features.player.PlayerEntity
import kotlin.math.abs

data class PhysicsEvents(
    val jumped: Boolean = false,
    val dashed: Boolean = false,
    val landed: Boolean = false
)

class PhysicsSystem {
    companion object {
        const val GRAVITY = 1560f
        const val EARLY_RELEASE_GRAVITY_MULT = 2.15f
        const val MAX_FALL_SPEED = 860f
        const val JUMP_FORCE = -595f
        const val MOVE_SPEED = 278f
        const val MUD_MOVE_SPEED = 158f
        const val GROUND_ACCEL = 2350f
        const val AIR_ACCEL = 1650f
        const val GROUND_DECEL = 2500f
        const val AIR_DECEL = 980f
        const val COYOTE_TIME = 0.14f
        const val JUMP_BUFFER_TIME = 0.16f
        const val DASH_SPEED = 630f
        const val DASH_DURATION = 0.15f
        const val DASH_COOLDOWN = 0.85f
    }

    fun stepPreCollision(
        player: PlayerEntity,
        input: GameInputState,
        dt: Float,
        allowDash: Boolean,
        windForceX: Float
    ): PhysicsEvents {
        var jumped = false
        var dashed = false

        player.wasGrounded = player.isGrounded

        // Coyote Time & Jump Buffer
        if (player.isGrounded) {
            player.coyoteTimer = COYOTE_TIME
        } else {
            player.coyoteTimer = (player.coyoteTimer - dt).coerceAtLeast(0f)
        }

        if (input.consumeJumpJustPressed()) {
            player.jumpBufferTimer = JUMP_BUFFER_TIME
        } else {
            player.jumpBufferTimer = (player.jumpBufferTimer - dt).coerceAtLeast(0f)
        }

        if (player.dashCooldown > 0f) {
            player.dashCooldown = (player.dashCooldown - dt).coerceAtLeast(0f)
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
            return PhysicsEvents(jumped = false, dashed = dashed, landed = false)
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

        // Jump execution (supports coyote time + jump buffer, prevents accidental mid-air jump)
        if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
            player.vy = JUMP_FORCE
            player.isGrounded = false
            player.coyoteTimer = 0f
            player.jumpBufferTimer = 0f
            jumped = true
        }

        // Smooth variable jump height via early-release gravity multiplier (prevents choppy velocity cut on quick taps)
        val effectiveGravity = if (!input.jumpHeld && player.vy < -60f) {
            GRAVITY * EARLY_RELEASE_GRAVITY_MULT
        } else {
            GRAVITY
        }

        player.vy = (player.vy + effectiveGravity * dt).coerceAtMost(MAX_FALL_SPEED)

        // Integrate position
        player.x += player.vx * dt
        player.y += player.vy * dt

        return PhysicsEvents(jumped = jumped, dashed = dashed, landed = false)
    }

    fun updateAnimationPostCollision(player: PlayerEntity, dt: Float): Boolean {
        player.animTime += dt
        val landedNow = !player.wasGrounded && player.isGrounded
        if (landedNow) {
            player.landingTimer = 0.12f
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
