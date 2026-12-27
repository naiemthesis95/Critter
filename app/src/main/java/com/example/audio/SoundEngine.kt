package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AnimalTheme
import com.example.model.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight, zero-asset procedural sound synthesizer producing warm, playful
 * marimba pops, animal-inspired chirps, bloops, victory fanfares, and chimes.
 */
class SoundEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var released = false

    private val buttonClickPcm by lazy {
        synthTone(startFreq = 620.0, endFreq = 480.0, durationMs = 48, volume = 0.28, harmonic = 0.15)
    }

    private val hintSparklePcm by lazy {
        concat(
            synthTone(startFreq = 784.0, endFreq = 820.0, durationMs = 70, volume = 0.24, harmonic = 0.25),
            synthTone(startFreq = 1046.5, endFreq = 1175.0, durationMs = 110, volume = 0.26, harmonic = 0.30)
        )
    }

    private val undoPopPcm by lazy {
        synthTone(startFreq = 540.0, endFreq = 310.0, durationMs = 95, volume = 0.28, harmonic = 0.12)
    }

    private val resetCascadePcm by lazy {
        concat(
            synthTone(659.25, 659.25, 55, 0.22, 0.2),
            synthTone(523.25, 523.25, 55, 0.22, 0.2),
            synthTone(783.99, 820.0, 95, 0.26, 0.25)
        )
    }

    private val themeSwooshPcm by lazy {
        concat(
            synthTone(440.0, 523.25, 55, 0.18, 0.25),
            synthTone(523.25, 659.25, 55, 0.20, 0.25),
            synthTone(659.25, 880.0, 110, 0.24, 0.30)
        )
    }

    private val winFanfarePcm by lazy {
        concat(
            synthTone(523.25, 523.25, 95, 0.30, 0.30),  // C5
            synthTone(659.25, 659.25, 95, 0.30, 0.30),  // E5
            synthTone(783.99, 783.99, 105, 0.32, 0.32), // G5
            synthChord(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 420, 0.34) // Sparkling C major
        )
    }

    private val drawTunePcm by lazy {
        concat(
            synthTone(493.88, 466.16, 110, 0.25, 0.18),
            synthTone(440.0, 415.30, 120, 0.24, 0.18),
            synthTone(523.25, 587.33, 210, 0.26, 0.24)
        )
    }

    fun playPlace(theme: AnimalTheme, player: Player) {
        if (released) return
        val pcm = buildAnimalPlaceSound(theme, player)
        playPcm(pcm)
    }

    fun playButton() {
        if (released) return
        playPcm(buttonClickPcm)
    }

    fun playHint() {
        if (released) return
        playPcm(hintSparklePcm)
    }

    fun playUndo() {
        if (released) return
        playPcm(undoPopPcm)
    }

    fun playReset() {
        if (released) return
        playPcm(resetCascadePcm)
    }

    fun playThemeSwitch() {
        if (released) return
        playPcm(themeSwooshPcm)
    }

    fun playWin() {
        if (released) return
        playPcm(winFanfarePcm)
    }

    fun playDraw() {
        if (released) return
        playPcm(drawTunePcm)
    }

    fun release() {
        released = true
        scope.cancel()
    }

    private fun buildAnimalPlaceSound(theme: AnimalTheme, player: Player): ShortArray =
        when (theme) {
            AnimalTheme.SAFARI -> if (player == Player.ONE) {
                // Warm bouncy lion purr-pop
                concat(
                    synthTone(330.0, 460.0, 65, 0.30, 0.28),
                    synthTone(460.0, 392.0, 80, 0.24, 0.22)
                )
            } else {
                // Joyful elephant trumpet-toot
                concat(
                    synthTone(392.0, 587.33, 95, 0.28, 0.35),
                    synthTone(587.33, 523.25, 65, 0.22, 0.20)
                )
            }

            AnimalTheme.OCEAN -> if (player == Player.ONE) {
                // Bubbly octopus bloop-bloop
                concat(
                    synthTone(360.0, 720.0, 62, 0.28, 0.08),
                    synthTone(480.0, 880.0, 68, 0.26, 0.08)
                )
            } else {
                // Gentle water drop plink for turtle
                synthTone(680.0, 410.0, 105, 0.28, 0.14)
            }

            AnimalTheme.FARM -> if (player == Player.ONE) {
                // Playful piggy boop-oink
                concat(
                    synthTone(290.0, 410.0, 65, 0.30, 0.35),
                    synthTone(340.0, 490.0, 75, 0.26, 0.30)
                )
            } else {
                // Happy chick peep-chirp
                concat(
                    synthTone(880.0, 1180.0, 55, 0.24, 0.12),
                    synthTone(987.77, 1318.5, 65, 0.22, 0.12)
                )
            }

            AnimalTheme.FOREST -> if (player == Player.ONE) {
                // Crisp woodland fox chime-yap
                concat(
                    synthTone(587.33, 783.99, 60, 0.26, 0.22),
                    synthTone(783.99, 659.25, 70, 0.22, 0.20)
                )
            } else {
                // Cute frog ribbit-boop
                concat(
                    synthTone(220.0, 350.0, 58, 0.30, 0.32),
                    synthTone(260.0, 430.0, 68, 0.26, 0.28)
                )
            }
        }

    private fun playPcm(pcm: ShortArray) {
        scope.launch {
            runCatching {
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate
                Thread.sleep(durationMs + 40L)
                track.stop()
                track.release()
            }
        }
    }

    private fun synthTone(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double,
        harmonic: Double
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        val attackSamples = (sampleRate * 0.006).coerceAtLeast(1.0)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val attack = (i / attackSamples).coerceAtMost(1.0)
            val decay = exp(-3.4 * t)
            val env = attack * decay
            val sample = (sin(phase) + harmonic * sin(phase * 2.0)) / (1.0 + harmonic)
            out[i] = (sample * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun synthChord(freqs: DoubleArray, durationMs: Int, volume: Double): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        val attackSamples = (sampleRate * 0.010).coerceAtLeast(1.0)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val attack = (i / attackSamples).coerceAtMost(1.0)
            val decay = exp(-2.8 * t)
            val env = attack * decay
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * i / sampleRate)
            }
            val sample = sum / freqs.size
            out[i] = (sample * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun concat(vararg parts: ShortArray): ShortArray {
        val total = parts.sumOf { it.size }
        val out = ShortArray(total)
        var offset = 0
        for (part in parts) {
            part.copyInto(out, offset)
            offset += part.size
        }
        return out
    }
}
