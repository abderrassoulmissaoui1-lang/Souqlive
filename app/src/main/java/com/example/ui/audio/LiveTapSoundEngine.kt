package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-dependency offline sound synthesizer for MissLive interactive tap coins
 * and milestone celebrations (100, 500, and 1000 taps).
 *
 * Uses short PCM tone envelopes played via AudioTrack on a background dispatcher
 * so sounds fire instantly with no external files or network latency.
 */
object LiveTapSoundEngine {
    private const val SAMPLE_RATE = 44100
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var lastPopTimeMs: Long = 0L

    /** Subtle crisp coin clink played on user taps (throttled so rapid tapping stays pleasant). */
    fun playTapPop(comboCount: Int = 1) {
        val now = System.currentTimeMillis()
        if (now - lastPopTimeMs < 55L) return
        lastPopTimeMs = now

        val pitchStep = (comboCount.coerceIn(1, 20) - 1) * 18.0
        val baseFreq = 980.0 + pitchStep
        scope.launch {
            playNotes(
                notes = listOf(
                    ToneNote(freqHz = baseFreq, startMs = 0, durationMs = 55, gain = 0.20, harmonics = true),
                    ToneNote(freqHz = baseFreq * 1.5, startMs = 18, durationMs = 65, gain = 0.14, harmonics = false),
                ),
            )
        }
    }

    /** 100 taps: Sparkling golden coin chime arpeggio. */
    fun playMilestone100() {
        scope.launch {
            playNotes(
                notes = listOf(
                    ToneNote(freqHz = 1046.50, startMs = 0, durationMs = 190, gain = 0.30, harmonics = true),   // C6
                    ToneNote(freqHz = 1318.51, startMs = 90, durationMs = 220, gain = 0.30, harmonics = true),  // E6
                    ToneNote(freqHz = 1567.98, startMs = 180, durationMs = 380, gain = 0.34, harmonics = true), // G6
                    ToneNote(freqHz = 2093.00, startMs = 290, durationMs = 500, gain = 0.22, harmonics = false),// C7 shimmer
                ),
            )
        }
    }

    /** 500 taps: Distinct warm heroic ascending fanfare chord. */
    fun playMilestone500() {
        scope.launch {
            playNotes(
                notes = listOf(
                    ToneNote(freqHz = 587.33, startMs = 0, durationMs = 180, gain = 0.26, harmonics = true),    // D5
                    ToneNote(freqHz = 783.99, startMs = 80, durationMs = 200, gain = 0.28, harmonics = true),   // G5
                    ToneNote(freqHz = 987.77, startMs = 160, durationMs = 240, gain = 0.30, harmonics = true),  // B5
                    ToneNote(freqHz = 1174.66, startMs = 240, durationMs = 300, gain = 0.32, harmonics = true), // D6
                    ToneNote(freqHz = 1567.98, startMs = 340, durationMs = 680, gain = 0.34, harmonics = true), // G6
                    ToneNote(freqHz = 1975.53, startMs = 360, durationMs = 660, gain = 0.24, harmonics = true), // B6
                    ToneNote(freqHz = 2349.32, startMs = 420, durationMs = 620, gain = 0.18, harmonics = false),// D7
                ),
            )
        }
    }

    /** 1000 taps: Grand epic multi-layer neon victory celebration fanfare. */
    fun playMilestone1000() {
        scope.launch {
            playNotes(
                notes = listOf(
                    // Opening triumph pulse
                    ToneNote(freqHz = 523.25, startMs = 0, durationMs = 240, gain = 0.28, harmonics = true),    // C5
                    ToneNote(freqHz = 659.25, startMs = 0, durationMs = 240, gain = 0.22, harmonics = true),    // E5
                    ToneNote(freqHz = 783.99, startMs = 95, durationMs = 220, gain = 0.28, harmonics = true),   // G5
                    // Rising climb
                    ToneNote(freqHz = 880.00, startMs = 210, durationMs = 200, gain = 0.28, harmonics = true),  // A5
                    ToneNote(freqHz = 987.77, startMs = 320, durationMs = 200, gain = 0.30, harmonics = true),  // B5
                    // Grand full neon chord climax
                    ToneNote(freqHz = 1046.50, startMs = 450, durationMs = 1050, gain = 0.34, harmonics = true),// C6
                    ToneNote(freqHz = 1318.51, startMs = 470, durationMs = 1020, gain = 0.28, harmonics = true),// E6
                    ToneNote(freqHz = 1567.98, startMs = 490, durationMs = 1000, gain = 0.28, harmonics = true),// G6
                    ToneNote(freqHz = 2093.00, startMs = 540, durationMs = 980, gain = 0.24, harmonics = false),// C7
                    // Sparkling cascade tail
                    ToneNote(freqHz = 2637.02, startMs = 700, durationMs = 480, gain = 0.14, harmonics = false),// E7
                    ToneNote(freqHz = 3135.96, startMs = 820, durationMs = 560, gain = 0.12, harmonics = false),// G7
                ),
            )
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val startMs: Int,
        val durationMs: Int,
        val gain: Double,
        val harmonics: Boolean,
    )

    private suspend fun playNotes(notes: List<ToneNote>) {
        if (notes.isEmpty()) return
        runCatching {
            val totalMs = notes.maxOf { it.startMs + it.durationMs } + 40
            val totalSamples = (SAMPLE_RATE * totalMs) / 1000
            val mix = DoubleArray(totalSamples)

            notes.forEach { note ->
                val startSample = (SAMPLE_RATE * note.startMs) / 1000
                val durSamples = ((SAMPLE_RATE * note.durationMs) / 1000).coerceAtLeast(1)
                val attackSamples = (SAMPLE_RATE * 0.008).toInt().coerceAtLeast(1)

                for (i in 0 until durSamples) {
                    val idx = startSample + i
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / SAMPLE_RATE.toDouble()
                    val attack = if (i < attackSamples) i.toDouble() / attackSamples.toDouble() else 1.0
                    val decay = exp(-3.4 * (i.toDouble() / durSamples.toDouble()))
                    val env = attack * decay

                    var wave = sin(2.0 * PI * note.freqHz * t)
                    if (note.harmonics) {
                        wave += 0.36 * sin(2.0 * PI * (note.freqHz * 2.0) * t) * exp(-2.0 * (i.toDouble() / durSamples.toDouble()))
                        wave += 0.14 * sin(2.0 * PI * (note.freqHz * 3.0) * t) * exp(-4.0 * (i.toDouble() / durSamples.toDouble()))
                        wave /= 1.45
                    }
                    mix[idx] += wave * note.gain * env
                }
            }

            // Soft limiter + convert to 16-bit PCM
            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val limited = mix[i].coerceIn(-0.95, 0.95)
                pcm[i] = (limited * Short.MAX_VALUE).toInt().toShort()
            }

            val byteSize = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize.coerceAtLeast(AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            kotlinx.coroutines.delay(totalMs.toLong() + 260L)
            runCatching {
                track.stop()
                track.release()
            }
        }
    }
}
