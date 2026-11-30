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
            // Scales inspired by Iranian regional & Dastgah modes (0..6 original, 7=Tehran, 8=Alborz, 9=Khorasan, 10=Kohgiluyeh, 11=Lorestan)
            val scale = when (regionMode) {
                0 -> doubleArrayOf(293.66, 329.63, 349.23, 392.00, 440.00, 466.16, 554.37, 587.33) // Isfahan
                1 -> doubleArrayOf(293.66, 311.13, 349.23, 392.00, 440.00, 466.16, 523.25, 587.33) // Yazd Shur
                2 -> doubleArrayOf(261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25) // Shiraz Mahour
                3 -> doubleArrayOf(293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25, 587.33) // Gilan Dashti pastoral
                4 -> doubleArrayOf(246.94, 293.66, 329.63, 369.99, 392.00, 440.00, 493.88, 587.33) // Khuzestan / Southern Shushtari
                5 -> doubleArrayOf(261.63, 277.18, 329.63, 349.23, 392.00, 415.30, 493.88, 523.25) // Kerman Chahargah mystic
                6 -> doubleArrayOf(293.66, 329.63, 369.99, 392.00, 440.00, 493.88, 554.37, 587.33) // Hormozgan Bandari upbeat
                7 -> doubleArrayOf(261.63, 293.66, 311.13, 349.23, 392.00, 440.00, 493.88, 523.25) // Tehran Chaharmezrab urban
                8 -> doubleArrayOf(293.66, 329.63, 369.99, 392.00, 440.00, 493.88, 523.25, 587.33) // Alborz mountain breeze
                9 -> doubleArrayOf(293.66, 329.63, 349.23, 392.00, 415.30, 466.16, 523.25, 587.33) // Khorasan Nava heritage
                10 -> doubleArrayOf(261.63, 293.66, 349.23, 392.00, 440.00, 466.16, 523.25, 587.33) // Kohgiluyeh Zagros spring
                else -> doubleArrayOf(246.94, 277.18, 329.63, 369.99, 392.00, 440.00, 493.88, 554.37) // Lorestan Lori epic
            }
            val pattern = when (regionMode) {
                3 -> intArrayOf(0, 2, 4, 5, 4, 2, 3, 2, 1, 2, 4, 7, 5, 4, 3, 2)
                4 -> intArrayOf(0, 3, 4, 2, 3, 5, 4, 3, 2, 4, 6, 5, 4, 2, 1, 0)
                5 -> intArrayOf(0, 1, 3, 4, 5, 4, 3, 1, 2, 4, 5, 6, 5, 3, 1, 0)
                6 -> intArrayOf(0, 4, 2, 4, 5, 4, 3, 2, 0, 4, 5, 7, 5, 4, 2, 0)
                7 -> intArrayOf(0, 2, 4, 7, 5, 4, 2, 3, 1, 4, 5, 6, 4, 2, 1, 0)
                8 -> intArrayOf(0, 2, 5, 4, 3, 2, 4, 7, 5, 4, 2, 3, 4, 2, 1, 0)
                9 -> intArrayOf(0, 1, 3, 4, 5, 6, 4, 3, 2, 4, 5, 4, 3, 1, 2, 0)
                10 -> intArrayOf(0, 3, 4, 5, 7, 5, 4, 3, 2, 4, 5, 6, 4, 3, 1, 0)
                11 -> intArrayOf(0, 2, 4, 6, 4, 3, 2, 4, 5, 7, 5, 4, 2, 3, 1, 0)
                else -> intArrayOf(0, 2, 4, 3, 2, 4, 5, 4, 2, 1, 0, 2, 3, 5, 4, 2)
            }
            val tempoMs = when (regionMode) {
                6 -> 275L // Lively 6/8 Bandari groove
                7 -> 295L // Tehran upbeat pulse
                3, 8, 10 -> 315L
                else -> 340L
            }
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = scale[pattern[idx % pattern.size]]
                playPluckedTone(freq = freq, durationMs = 240, volume = 0.085f)
                idx++
                delay(tempoMs)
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

    fun playFountainBoost() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 240.0, endFreq = 860.0, durationMs = 160, volume = 0.20f) }
    }

    fun playSpringBounce() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 220.0, endFreq = 840.0, durationMs = 140, volume = 0.24f) }
    }

    fun playSwitchToggle() {
        if (!sfxEnabled) return
        scope.launch {
            playPluckedTone(440.0, 75, 0.22f)
            delay(45)
            playPluckedTone(660.0, 110, 0.22f)
        }
    }

    fun playBridgeCrack() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 290.0, endFreq = 110.0, durationMs = 135, volume = 0.22f) }
    }

    fun playWindGust() {
        if (!sfxEnabled) return
        scope.launch { playSweep(startFreq = 170.0, endFreq = 310.0, durationMs = 170, volume = 0.14f) }
    }

    fun playRelicDiscovery() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = doubleArrayOf(587.33, 783.99, 987.77, 1174.66)
            for (n in notes) {
                playPluckedTone(n, 140, 0.25f)
                delay(75)
            }
        }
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
