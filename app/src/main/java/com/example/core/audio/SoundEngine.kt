package com.example.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural native Android AudioTrack synthesizer for zero-copyright SFX
 * and regional Iranian-inspired Dastgah background melodies.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var musicEnabled: Boolean = true
    @Volatile var sfxEnabled: Boolean = true
    private var currentRegionMode: Int = 0

    private val sampleRate = 22050

    fun updateSettings(music: Boolean, sfx: Boolean) {
        val musicChanged = musicEnabled != music
        musicEnabled = music
        sfxEnabled = sfx
        if (musicChanged) {
            if (music) startRegionMusic(currentRegionMode) else stopMusic()
        }
    }

    fun startRegionMusic(regionMode: Int) {
        currentRegionMode = regionMode
        if (!musicEnabled) return
        musicJob?.cancel()
        musicJob = scope.launch {
            // Scales inspired by Iranian classical modes (Esfahan, Shur, Mahour)
            val scale = when (regionMode) {
                0 -> doubleArrayOf(293.66, 329.63, 349.23, 392.00, 440.00, 466.16, 554.37, 587.33) // Isfahan-like
                1 -> doubleArrayOf(293.66, 311.13, 349.23, 392.00, 440.00, 466.16, 523.25, 587.33) // Shur-like
                else -> doubleArrayOf(261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25) // Mahour-like
            }
            val pattern = intArrayOf(0, 2, 4, 3, 2, 4, 5, 4, 2, 1, 0, 2, 3, 5, 4, 2)
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = scale[pattern[idx % pattern.size]]
                playPluckedTone(freq = freq, durationMs = 260, volume = 0.09f)
                idx++
                delay(340L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playJump() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 260.0, endFreq = 560.0, durationMs = 110, volume = 0.22f) }
    }

    fun playAirBoost() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 380.0, endFreq = 780.0, durationMs = 115, volume = 0.20f) }
    }

    fun playStoneImpact() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 135.0, endFreq = 55.0, durationMs = 125, volume = 0.24f) }
    }

    fun playLanding() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 150.0, endFreq = 75.0, durationMs = 65, volume = 0.18f) }
    }

    fun playDash() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 520.0, endFreq = 220.0, durationMs = 95, volume = 0.20f) }
    }

    fun playTrapTelegraph() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 210.0, endFreq = 310.0, durationMs = 55, volume = 0.12f) }
    }

    fun playCheckpoint() {
        if (!sfxEnabled) return
        scope.launch {
            playPluckedTone(523.25, 95, 0.20f)
            delay(60)
            playPluckedTone(783.99, 130, 0.20f)
        }
    }

    fun playTrapActivate() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 420.0, endFreq = 690.0, durationMs = 80, volume = 0.20f) }
    }

    fun playCollectGem() {
        if (!sfxEnabled) return
        scope.launch {
            playPluckedTone(659.25, 110, 0.24f)
            delay(55)
            playPluckedTone(987.77, 150, 0.24f)
        }
    }

    fun playDeath() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 340.0, endFreq = 95.0, durationMs = 210, volume = 0.28f) }
    }

    fun playVictory() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            for (n in notes) {
                playPluckedTone(n, 130, 0.24f)
                delay(85)
            }
        }
    }

    fun playClick() {
        if (!sfxEnabled) return
        scope.launch { playPluckedTone(580.0, 45, 0.16f) }
    }

    private fun playSweep(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float) {
        runCatching {
            val numSamples = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / numSamples
                val freq = startFreq + (endFreq - startFreq) * t
                val env = (1.0 - t)
                phase += 2.0 * PI * freq / sampleRate
                val sample = sin(phase) * env * volume
                buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            writeAudio(buffer)
        }
    }

    private fun playPluckedTone(freq: Double, durationMs: Int, volume: Float) {
        runCatching {
            val numSamples = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 9.5)
                val wave = 0.72 * sin(2.0 * PI * freq * t) + 0.28 * sin(4.0 * PI * freq * t)
                val sample = wave * env * volume
                buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            writeAudio(buffer)
        }
    }

    private fun writeAudio(buffer: ShortArray) {
        val minSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = maxOf(minSize, buffer.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        val sleepMs = (buffer.size * 1000L) / sampleRate + 30L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }

    fun release() {
        stopMusic()
    }
}
