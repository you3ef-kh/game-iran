package com.example.core.input

import java.util.concurrent.atomic.AtomicBoolean

class GameInputState {
    @Volatile var leftHeld: Boolean = false
    @Volatile var rightHeld: Boolean = false
    @Volatile var jumpHeld: Boolean = false

    private val jumpJustPressedFlag = AtomicBoolean(false)
    private val dashJustPressedFlag = AtomicBoolean(false)

    fun setMoveDirection(left: Boolean, right: Boolean) {
        leftHeld = left
        rightHeld = right
    }

    fun setMoveLeft(held: Boolean) {
        leftHeld = held
    }

    fun setMoveRight(held: Boolean) {
        rightHeld = held
    }

    fun onJumpDown() {
        if (!jumpHeld) {
            jumpJustPressedFlag.set(true)
        }
        jumpHeld = true
    }

    fun onJumpUp() {
        jumpHeld = false
    }

    fun onDashPress() {
        dashJustPressedFlag.set(true)
    }

    fun consumeJumpJustPressed(): Boolean = jumpJustPressedFlag.getAndSet(false)
    fun consumeDashJustPressed(): Boolean = dashJustPressedFlag.getAndSet(false)

    fun clearPendingPresses() {
        jumpJustPressedFlag.set(false)
        dashJustPressedFlag.set(false)
    }

    fun clearAll() {
        leftHeld = false
        rightHeld = false
        jumpHeld = false
        jumpJustPressedFlag.set(false)
        dashJustPressedFlag.set(false)
    }
}
