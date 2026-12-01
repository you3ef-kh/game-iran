package com.example.core.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.PixelFormat
import android.os.Build
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameSurfaceView(
    context: Context,
    private val engine: GameEngine
) : SurfaceView(context), SurfaceHolder.Callback {

    private val loopLock = Any()
    private var gameThread: GameLoopThread? = null
    private var surfaceReady = false

    init {
        holder.setFormat(PixelFormat.OPAQUE)
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        synchronized(loopLock) {
            surfaceReady = true
            startLoopLocked()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        val threadToJoin: GameLoopThread?
        synchronized(loopLock) {
            surfaceReady = false
            threadToJoin = stopLoopLocked()
        }
        joinThreadSafely(threadToJoin)
    }

    fun resumeLoop() {
        synchronized(loopLock) {
            if (surfaceReady) {
                startLoopLocked()
            }
        }
    }

    fun pauseLoop() {
        val threadToJoin: GameLoopThread?
        synchronized(loopLock) {
            threadToJoin = stopLoopLocked()
        }
        joinThreadSafely(threadToJoin)
    }

    private fun startLoopLocked() {
        if (gameThread?.running == true) return
        val thread = GameLoopThread(holder, engine, this, context.applicationContext)
        thread.running = true
        gameThread = thread
        thread.start()
    }

    private fun stopLoopLocked(): GameLoopThread? {
        val thread = gameThread ?: return null
        thread.running = false
        thread.interrupt()
        gameThread = null
        return thread
    }

    private fun joinThreadSafely(thread: GameLoopThread?) {
        if (thread == null || thread === Thread.currentThread()) return
        var retries = 0
        while (thread.isAlive && retries < 4) {
            try {
                thread.join(250)
                retries++
            } catch (_: InterruptedException) {
                retries++
            }
        }
    }

    private class GameLoopThread(
        private val surfaceHolder: SurfaceHolder,
        private val engine: GameEngine,
        private val surfaceView: SurfaceView,
        private val appContext: Context
    ) : Thread("IranAdventureGameLoop") {

        @Volatile
        var running: Boolean = false

        override fun run() {
            engine.preloadSceneAssets(appContext)
            val targetFrameNs = 16_666_667L // 60 FPS
            var lastTimeNs = System.nanoTime()

            while (running) {
                val frameStartNs = System.nanoTime()
                val dt = ((frameStartNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                lastTimeNs = frameStartNs

                val surface = surfaceHolder.surface
                if (surface == null || !surface.isValid) {
                    try {
                        sleep(8)
                    } catch (_: InterruptedException) {
                    }
                    continue
                }

                val viewW = surfaceView.width
                val viewH = surfaceView.height
                engine.update(dt, viewW, viewH)

                var canvas: Canvas? = null
                try {
                    canvas = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        runCatching { surfaceHolder.lockHardwareCanvas() }.getOrNull()
                            ?: surfaceHolder.lockCanvas()
                    } else {
                        surfaceHolder.lockCanvas()
                    }
                    if (canvas != null) {
                        val drawW = if (canvas.width > 0) canvas.width else viewW
                        val drawH = if (canvas.height > 0) canvas.height else viewH
                        engine.render(canvas, drawW, drawH)
                    }
                } finally {
                    if (canvas != null) {
                        runCatching { surfaceHolder.unlockCanvasAndPost(canvas) }
                    }
                }

                val elapsedNs = System.nanoTime() - frameStartNs
                val sleepNs = targetFrameNs - elapsedNs
                if (sleepNs > 1_000_000L) {
                    try {
                        sleep(sleepNs / 1_000_000L, (sleepNs % 1_000_000L).toInt())
                    } catch (_: InterruptedException) {
                    }
                }
            }
        }
    }
}
