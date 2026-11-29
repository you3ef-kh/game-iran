package com.example.core.game

import android.content.Context
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameSurfaceView(
    context: Context,
    private val engine: GameEngine
) : SurfaceView(context), SurfaceHolder.Callback {

    private var gameThread: GameLoopThread? = null
    private var surfaceReady = false

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        stopLoop()
    }

    fun resumeLoop() {
        if (surfaceReady) {
            startLoop()
        }
    }

    fun pauseLoop() {
        stopLoop()
    }

    private fun startLoop() {
        if (gameThread?.running == true) return
        val thread = GameLoopThread(holder, engine, this)
        thread.running = true
        thread.start()
        gameThread = thread
    }

    private fun stopLoop() {
        val thread = gameThread ?: return
        thread.running = false
        var retry = true
        while (retry) {
            try {
                thread.join(400)
                retry = false
            } catch (_: InterruptedException) {
            }
        }
        gameThread = null
    }

    private class GameLoopThread(
        private val surfaceHolder: SurfaceHolder,
        private val engine: GameEngine,
        private val surfaceView: SurfaceView
    ) : Thread("IranAdventureGameLoop") {

        @Volatile
        var running: Boolean = false

        override fun run() {
            val targetFrameNs = 16_666_667L // 60 FPS
            var lastTimeNs = System.nanoTime()

            while (running) {
                val frameStartNs = System.nanoTime()
                val dt = ((frameStartNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                lastTimeNs = frameStartNs

                val width = surfaceView.width
                val height = surfaceView.height
                engine.update(dt, width, height)

                var canvas: android.graphics.Canvas? = null
                try {
                    canvas = surfaceHolder.lockCanvas()
                    if (canvas != null) {
                        engine.render(canvas, width, height)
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
