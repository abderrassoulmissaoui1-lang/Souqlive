package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.ui.components.GiftPriority
import com.example.ui.components.LiveGiftOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synchronized live-gift audio engine supporting:
 * 1) Remote MP3 / AAC CDN streaming via MediaPlayer when gift.audioUrl is configured.
 * 2) Rich offline synthesized effects (lion roar, dragon roar, supercar rev, rocket rumble,
 *    chimes & fanfares) when audioUrl is blank or unreachable.
 * 3) Strict user mute control & guaranteed stop/release when leaving or closing a stream.
 */
object GiftAudioManager {
    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    @Volatile
    private var activeAudioTrack: AudioTrack? = null

    @Volatile
    private var activeJob: Job? = null

    /** Immediately stops and releases any currently playing gift sound. */
    fun stopAll() {
        activeJob?.cancel()
        activeJob = null

        val mp = activeMediaPlayer
        activeMediaPlayer = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }

        val track = activeAudioTrack
        activeAudioTrack = null
        if (track != null) {
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
    }

    /** Gifts are configured as silent small gifts — always ensures no gift audio plays. */
    fun playGiftSound(gift: LiveGiftOption, isMuted: Boolean) {
        stopAll()
    }

    private fun playRemoteAudio(url: String, fallbackGift: LiveGiftOption) {
        scope.launch(Dispatchers.Main) {
            runCatching {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(url)
                    setOnPreparedListener { ready ->
                        if (activeMediaPlayer === ready) {
                            ready.start()
                        } else {
                            runCatching { ready.release() }
                        }
                    }
                    setOnCompletionListener { finished ->
                        if (activeMediaPlayer === finished) {
                            activeMediaPlayer = null
                        }
                        runCatching { finished.release() }
                    }
                    setOnErrorListener { failed, _, _ ->
                        if (activeMediaPlayer === failed) {
                            activeMediaPlayer = null
                        }
                        runCatching { failed.release() }
                        playSynthesizedGiftSound(fallbackGift)
                        true
                    }
                    prepareAsync()
                }
                activeMediaPlayer = mp
            }.onFailure {
                playSynthesizedGiftSound(fallbackGift)
            }
        }
    }

    private fun playSynthesizedGiftSound(gift: LiveGiftOption) {
        activeJob = scope.launch {
            val id = gift.id.lowercase()
            val pcm = when {
                id.contains("lion") || id.contains("tiger") || id.contains("panther") ||
                    id.contains("leopard") || id.contains("cheetah") || id.contains("gorilla") ||
                    id.contains("bear") || id.contains("rhino") || id.contains("hippo") ->
                    synthesizeRoar(durationMs = 2100, basePitch = 105.0, dragon = false)
                id.contains("dragon") || id.contains("crocodile") ->
                    synthesizeRoar(durationMs = 2700, basePitch = 78.0, dragon = true)
                id.contains("elephant") ->
                    synthesizeElephantTrumpet(durationMs = 1900)
                id.contains("wolf") || id.contains("hyena") ->
                    synthesizeWolfHowl(durationMs = 1800)
                id.contains("horse") || id.contains("stallion") || id.contains("mare") ||
                    id.contains("gazelle") || id.contains("oryx") || id.contains("stag") ->
                    synthesizeHorseNeigh(durationMs = 1500)
                id.contains("helicopter") || id.contains("copter") || id.contains("drone") ->
                    synthesizeRotorChop(durationMs = 2000)
                id.contains("taxi") || id.contains("bus") || id.contains("minibus") || id.contains("coach") ->
                    synthesizeHornAndEngine(durationMs = 1800)
                id.contains("supercar") || id.contains("sportscar") || id.contains("race_car") ||
                    id.contains("formula") || id.contains("bike") || id.contains("moto") ||
                    id.contains("scooter") || id.contains("trike") || id.contains("truck") ||
                    id.contains("suv") || id.contains("coupe") || id.contains("cabriolet") ||
                    id.contains("van") || id.contains("ev") || id.contains("hatchback") ||
                    id.contains("fighter_jet") || id.contains("private_jet") ||
                    id.contains("futuristic_jet") || id.contains("airliner") ||
                    id.contains("plane") || id.endsWith("_jet") || id.contains("classic_car") || id.endsWith("_car") ->
                    synthesizeEngineSweep(durationMs = 1750)
                id.contains("shuttle") || id.contains("rocket") || id.contains("spaceship") ||
                    id.contains("train") || id.contains("zeppelin") || id.contains("airship") ->
                    synthesizeRocketRumble(durationMs = 2100)
                id.contains("coin") || id.contains("diamond") || id.contains("treasure") || id.contains("bell") ->
                    synthesizeChimeArpeggio(listOf(1046.5, 1318.5, 1568.0, 2093.0), 150)
                id.contains("falcon") || id.contains("eagle") || id.contains("wings") || id.contains("peacock") ->
                    synthesizeFalconSwoop(durationMs = 1200)
                else -> when (gift.priority) {
                    GiftPriority.LEGENDARY -> synthesizeChimeArpeggio(listOf(523.3, 659.3, 784.0, 1046.5, 1318.5, 1568.0), 130)
                    GiftPriority.MEGA -> synthesizeChimeArpeggio(listOf(587.3, 784.0, 987.8, 1174.7, 1568.0), 120)
                    GiftPriority.NORMAL -> synthesizeChimeArpeggio(listOf(880.0, 1174.7, 1568.0), 90)
                }
            }
            playPcm(pcm)
        }
    }

    /** Deep growling lion/dragon roar synthesized with layered sub-bass, modulated harmonics + breath rasp. */
    private fun synthesizeRoar(durationMs: Int, basePitch: Double, dragon: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var noiseState = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            // Double-swell booming roar contour (initial surge + echoing power crest)
            val env = when {
                p < 0.09 -> p / 0.09
                p < 0.48 -> 1.0 - 0.14 * sin(2.0 * PI * 3.2 * p)
                p < 0.72 -> 0.86 + 0.14 * sin(PI * ((p - 0.48) / 0.24))
                else -> exp(-3.4 * ((p - 0.72) / 0.28))
            }
            val pitchMod = basePitch * (1.0 + 0.36 * sin(PI * p) - 0.20 * p + 0.09 * sin(2.0 * PI * 19.0 * t))
            val subChest = sin(2.0 * PI * (pitchMod * 0.52) * t) * 0.46
            val growl = (sin(2.0 * PI * pitchMod * t) +
                0.58 * sin(2.0 * PI * pitchMod * 1.98 * t) +
                0.34 * sin(2.0 * PI * pitchMod * 3.03 * t)) / 1.92
            val white = Random.nextDouble(-1.0, 1.0)
            noiseState = noiseState * 0.70 + white * 0.30
            val shimmer = if (dragon) 0.20 * sin(2.0 * PI * (440.0 + 420.0 * p) * t) * p else 0.0
            val mixed = (growl * 0.58 + subChest + noiseState * 0.44 + shimmer) * env * 0.88
            pcm[i] = (mixed.coerceIn(-0.96, 0.96) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /** Bold brassy elephant trumpet call. */
    private fun synthesizeElephantTrumpet(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val freq = 320.0 + 360.0 * sin(PI * p.coerceIn(0.0, 1.0)) + 28.0 * sin(2.0 * PI * 15.0 * t)
            phase += 2.0 * PI * freq / SAMPLE_RATE.toDouble()
            val env = when {
                p < 0.08 -> p / 0.08
                p < 0.70 -> 1.0
                else -> exp(-4.2 * ((p - 0.70) / 0.30))
            }
            val brass = (sin(phase) + 0.62 * sin(phase * 2.0) + 0.35 * sin(phase * 3.0) + 0.12 * Random.nextDouble(-1.0, 1.0)) / 2.09
            pcm[i] = (brass * env * 0.82).coerceIn(-0.95, 0.95).let { (it * Short.MAX_VALUE).toInt().toShort() }
        }
        return pcm
    }

    /** Rising & falling eerie wolf howl. */
    private fun synthesizeWolfHowl(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val freq = when {
                p < 0.25 -> 300.0 + 340.0 * (p / 0.25)
                p < 0.70 -> 640.0 - 40.0 * ((p - 0.25) / 0.45)
                else -> 600.0 - 240.0 * ((p - 0.70) / 0.30)
            }
            phase += 2.0 * PI * freq / SAMPLE_RATE.toDouble()
            val env = sin(PI * p).coerceIn(0.0, 1.0)
            val tone = (sin(phase) + 0.35 * sin(phase * 2.0)) / 1.35
            pcm[i] = (tone * env * 0.68).coerceIn(-0.95, 0.95).let { (it * Short.MAX_VALUE).toInt().toShort() }
        }
        return pcm
    }

    /** Quick expressive horse neigh vibrato. */
    private fun synthesizeHorseNeigh(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val freq = (950.0 - 380.0 * p) * (1.0 + 0.09 * sin(2.0 * PI * 14.0 * t))
            phase += 2.0 * PI * freq / SAMPLE_RATE.toDouble()
            val env = sin(PI * p) * (1.0 - 0.2 * p)
            val tone = (sin(phase) + 0.4 * sin(phase * 2.0) + 0.1 * Random.nextDouble(-1.0, 1.0)) / 1.5
            pcm[i] = (tone * env * 0.65).coerceIn(-0.95, 0.95).let { (it * Short.MAX_VALUE).toInt().toShort() }
        }
        return pcm
    }

    /** Rhythmic helicopter rotor thump + turbine whine. */
    private fun synthesizeRotorChop(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var smooth = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val env = sin(PI * p).coerceIn(0.0, 1.0)
            val chop = (0.55 + 0.45 * sin(2.0 * PI * 12.5 * t))
            smooth = smooth * 0.80 + Random.nextDouble(-1.0, 1.0) * 0.20
            val turbine = 0.22 * sin(2.0 * PI * 210.0 * t)
            pcm[i] = ((smooth * 0.68 + turbine) * chop * env * 0.82).coerceIn(-0.95, 0.95).let { (it * Short.MAX_VALUE).toInt().toShort() }
        }
        return pcm
    }

    /** Playful double car/taxi/bus horn beep followed by engine pass-by. */
    private fun synthesizeHornAndEngine(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val engineFreq = 85.0 + 180.0 * sin(PI * p)
            phase += 2.0 * PI * engineFreq / SAMPLE_RATE.toDouble()
            val engine = sin(phase) * 0.30 * sin(PI * p)
            val hornOn = (p in 0.10..0.22) || (p in 0.28..0.44)
            val horn = if (hornOn) (sin(2.0 * PI * 420.0 * t) + sin(2.0 * PI * 525.0 * t)) * 0.28 else 0.0
            pcm[i] = ((engine + horn).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /** Dynamic turbo engine rev & pass-by sweep for supercars, jets, and F1 gifts. */
    private fun synthesizeEngineSweep(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val freq = 95.0 + 390.0 * sin(PI * p.coerceIn(0.0, 1.0)) + 45.0 * sin(2.0 * PI * 28.0 * p)
            phase += 2.0 * PI * freq / SAMPLE_RATE.toDouble()
            val env = sin(PI * p).coerceIn(0.0, 1.0)
            val tone = (sin(phase) + 0.45 * sin(phase * 2.0) + 0.2 * Random.nextDouble(-1.0, 1.0)) / 1.65
            pcm[i] = ((tone * env * 0.72).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /** Deep thrumming ignition rumble for Space Shuttle / Steam Train. */
    private fun synthesizeRocketRumble(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var smooth = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val env = if (p < 0.18) p / 0.18 else exp(-1.8 * ((p - 0.18) / 0.82))
            val white = Random.nextDouble(-1.0, 1.0)
            smooth = smooth * 0.86 + white * 0.14
            val sub = sin(2.0 * PI * (56.0 + 34.0 * p) * t)
            val sample = (smooth * 0.70 + sub * 0.48) * env * 0.85
            pcm[i] = (sample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    /** High rushing glide + crisp eagle/falcon cry. */
    private fun synthesizeFalconSwoop(durationMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val p = i.toDouble() / totalSamples.toDouble()
            val freq = 2400.0 - 1150.0 * p + 90.0 * sin(2.0 * PI * 14.0 * p)
            phase += 2.0 * PI * freq / SAMPLE_RATE.toDouble()
            val env = sin(PI * p) * (1.0 - 0.3 * p)
            val sample = (sin(phase) * 0.55 + Random.nextDouble(-0.08, 0.08)) * env
            pcm[i] = (sample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun synthesizeChimeArpeggio(freqs: List<Double>, stepMs: Int): ShortArray {
        val noteDurMs = 460
        val totalMs = (freqs.size - 1) * stepMs + noteDurMs + 40
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)
        freqs.forEachIndexed { idx, freq ->
            val start = (SAMPLE_RATE * idx * stepMs) / 1000
            val dur = (SAMPLE_RATE * noteDurMs) / 1000
            for (i in 0 until dur) {
                val pos = start + i
                if (pos >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE.toDouble()
                val rel = i.toDouble() / dur.toDouble()
                val attack = if (rel < 0.03) rel / 0.03 else 1.0
                val decay = exp(-3.5 * rel)
                mix[pos] += (sin(2.0 * PI * freq * t) + 0.28 * sin(2.0 * PI * freq * 2.0 * t)) * 0.28 * attack * decay
            }
        }
        return ShortArray(totalSamples) { i ->
            (mix[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private suspend fun playPcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val byteSize = (pcm.size * 2).coerceAtLeast(minBuf)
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
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            activeAudioTrack = track
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size.toLong() * 1000L) / SAMPLE_RATE.toLong()) + 220L
            delay(durationMs)
            if (activeAudioTrack === track) {
                activeAudioTrack = null
            }
            runCatching {
                track.stop()
                track.release()
            }
        }
    }
}
