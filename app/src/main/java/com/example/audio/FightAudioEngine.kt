package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class FightSfx(val label: String) {
    RING_BELL("Ring Bell"),
    TRIPLE_BELL("Triple Bell"),
    TEN_SEC_CLAP("10-Sec Clap"),
    WALKOUT_BOOM("Walkout Boom"),
    CROWD_ROAR("Arena Roar"),
    AIR_HORN("Round Horn"),
    OCTAGON_THUD("Canvas Slam"),
}

enum class VoiceStyle(val pitch: Float, val rate: Float, val badge: String) {
    UFC_ANNOUNCER(pitch = 0.72f, rate = 0.95f, badge = "UFC"),
    JOE_ROGAN_STYLE(pitch = 0.88f, rate = 1.14f, badge = "JOE ROGAN"),
    DANA_WHITE_STYLE(pitch = 0.78f, rate = 1.04f, badge = "DANA WHITE"),
}

/**
 * Offline synthesized MMA arena sound effects engine (PCM 16-bit 44.1 kHz via AudioTrack)
 * paired with a deep male on-device TextToSpeech announcer voice.
 * Uses original synthesized audio — no copyrighted broadcast recordings bundled.
 */
class FightAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 44_100

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _activeClipLabel = MutableStateFlow<String?>(null)
    val activeClipLabel: StateFlow<String?> = _activeClipLabel.asStateFlow()

    @Volatile
    private var ttsReady = false

    @Volatile
    private var pendingCallout: Pair<String, VoiceStyle>? = null

    private val tts: TextToSpeech? = runCatching {
        TextToSpeech(appContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                runCatching {
                    val engine = ttsRef ?: return@runCatching
                    engine.language = Locale.US
                    selectBestMaleVoice(engine)
                    engine.setPitch(VoiceStyle.UFC_ANNOUNCER.pitch)
                    engine.setSpeechRate(VoiceStyle.UFC_ANNOUNCER.rate)
                    val pending = pendingCallout
                    pendingCallout = null
                    if (pending != null && _soundEnabled.value) {
                        engine.setPitch(pending.second.pitch)
                        engine.setSpeechRate(pending.second.rate)
                        engine.speak(pending.first, TextToSpeech.QUEUE_FLUSH, null, "ufc_clip_${System.currentTimeMillis()}")
                    }
                }
            }
        }
    }.getOrNull()

    private val ttsRef: TextToSpeech?
        get() = tts

    private fun selectBestMaleVoice(engine: TextToSpeech) {
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        if (voices.isEmpty()) return

        val knownMaleHints = listOf("male", "-tpd", "-iom", "-iol", "-iog", "-rjs", "-dfm", "-gba", "-sfg")
        val knownFemaleHints = listOf("female", "-tpf", "-iob", "-iof", "-sfb", "-fis", "-tpc", "-iog-local-f")

        val englishVoices = voices.filter { v ->
            v.locale?.language.equals("en", ignoreCase = true)
        }
        val best = englishVoices
            .sortedByDescending { v ->
                val name = v.name.lowercase(Locale.US)
                var score = 0
                if (v.locale?.country.equals("US", ignoreCase = true)) score += 3
                if (!v.isNetworkConnectionRequired) score += 2
                if (knownMaleHints.any { name.contains(it) }) score += 10
                if (knownFemaleHints.any { name.contains(it) }) score -= 10
                score
            }
            .firstOrNull()

        if (best != null) {
            runCatching { engine.voice = best }
        }
    }

    fun toggleSound() {
        val next = !_soundEnabled.value
        _soundEnabled.value = next
        if (!next) {
            pendingCallout = null
            runCatching { tts?.stop() }
            _activeClipLabel.value = null
        }
    }

    fun playClip(
        sfx: FightSfx,
        callout: String? = null,
        label: String = sfx.label,
        voiceStyle: VoiceStyle = VoiceStyle.UFC_ANNOUNCER,
    ) {
        if (!_soundEnabled.value) return
        _activeClipLabel.value = label

        scope.launch {
            val pcm = when (sfx) {
                FightSfx.RING_BELL -> synthesizeBellStrike(durationSec = 1.65)
                FightSfx.TRIPLE_BELL -> synthesizeTripleBell()
                FightSfx.TEN_SEC_CLAP -> synthesizeTenSecondClapper()
                FightSfx.WALKOUT_BOOM -> synthesizeWalkoutBoom()
                FightSfx.CROWD_ROAR -> synthesizeCrowdRoar()
                FightSfx.AIR_HORN -> synthesizeRoundHorn()
                FightSfx.OCTAGON_THUD -> synthesizeCanvasSlam()
            }
            playPcm(pcm)
            if (_activeClipLabel.value == label) {
                _activeClipLabel.value = null
            }
        }

        if (!callout.isNullOrBlank()) {
            if (ttsReady) {
                runCatching {
                    tts?.setPitch(voiceStyle.pitch)
                    tts?.setSpeechRate(voiceStyle.rate)
                    tts?.speak(callout, TextToSpeech.QUEUE_FLUSH, null, "ufc_clip_${System.currentTimeMillis()}")
                }
            } else {
                pendingCallout = callout to voiceStyle
            }
        }
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteSize = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(byteSize)

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val waitMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 80L
            Thread.sleep(waitMs.coerceIn(150L, 4_000L))
        } catch (_: Throwable) {
            // Gracefully ignore audio hardware errors on headless/muted devices
        } finally {
            runCatching { track?.stop() }
            runCatching { track?.release() }
        }
    }

    private fun synthesizeBellStrike(durationSec: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        // Classic inharmonic brass boxing/octagon bell partials
        val freqs = doubleArrayOf(824.0, 1656.0, 2498.0, 3315.0, 4120.0)
        val amps = doubleArrayOf(0.55, 0.34, 0.22, 0.14, 0.08)
        val decays = doubleArrayOf(2.1, 2.9, 3.8, 4.9, 6.2)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var v = 0.0
            for (k in freqs.indices) {
                v += amps[k] * sin(2.0 * PI * freqs[k] * t) * exp(-decays[k] * t)
            }
            // Crisp metallic hammer transient in the first 12 ms
            if (t < 0.012) {
                val noise = (Random.nextDouble() * 2.0 - 1.0) * (1.0 - t / 0.012)
                v += noise * 0.45
            }
            out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return out
    }

    private fun synthesizeTripleBell(): ShortArray {
        val strikeLen = (sampleRate * 0.26).toInt()
        val tail = synthesizeBellStrike(durationSec = 1.05)
        val total = strikeLen * 2 + tail.size
        val out = ShortArray(total)
        val single = synthesizeBellStrike(durationSec = 0.42)

        fun mix(src: ShortArray, offset: Int) {
            for (i in src.indices) {
                val idx = offset + i
                if (idx < out.size) {
                    val mixed = out[idx].toInt() + src[i].toInt()
                    out[idx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }
        mix(single, 0)
        mix(single, strikeLen)
        mix(tail, strikeLen * 2)
        return out
    }

    private fun synthesizeTenSecondClapper(): ShortArray {
        val total = (sampleRate * 0.48).toInt()
        val out = ShortArray(total)
        val offsets = intArrayOf(0, (sampleRate * 0.16).toInt())

        offsets.forEach { start ->
            val len = (sampleRate * 0.09).toInt()
            for (i in 0 until len) {
                val idx = start + i
                if (idx >= total) break
                val t = i.toDouble() / sampleRate
                val env = exp(-48.0 * t)
                val wood = sin(2.0 * PI * 1480.0 * t) * 0.45 +
                    sin(2.0 * PI * 2380.0 * t) * 0.35 +
                    (Random.nextDouble() * 2.0 - 1.0) * 0.55
                val mixed = out[idx].toInt() + (wood * env * Short.MAX_VALUE * 0.9).toInt()
                out[idx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun synthesizeWalkoutBoom(): ShortArray {
        val duration = 1.65
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        var lp = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = 42.0 + 78.0 * exp(-5.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val sub = sin(phase) * exp(-2.2 * t) * 0.85

            val white = Random.nextDouble() * 2.0 - 1.0
            lp += 0.06 * (white - lp)
            val crowdEnv = (t / 0.25).coerceAtMost(1.0) * exp(-1.1 * (t - 0.25).coerceAtLeast(0.0))
            val v = sub + lp * crowdEnv * 1.4
            out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.88).toInt().toShort()
        }
        return out
    }

    private fun synthesizeCrowdRoar(): ShortArray {
        val duration = 1.85
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var lp1 = 0.0
        var lp2 = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val white = Random.nextDouble() * 2.0 - 1.0
            lp1 += 0.14 * (white - lp1)
            lp2 += 0.025 * (lp1 - lp2)
            val shaped = lp1 - lp2 * 0.65
            val attack = (t / 0.28).coerceAtMost(1.0)
            val release = exp(-1.05 * (t - 0.45).coerceAtLeast(0.0))
            val mod = 0.88 + 0.12 * sin(2.0 * PI * 3.7 * t)
            val v = shaped * attack * release * mod * 2.6
            out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return out
    }

    private fun synthesizeRoundHorn(): ShortArray {
        val duration = 0.9
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (t / 0.03).coerceAtMost(1.0) * ((duration - t) / 0.12).coerceIn(0.0, 1.0)
            val h1 = sin(2.0 * PI * 220.0 * t)
            val h2 = sin(2.0 * PI * 277.0 * t) * 0.6
            val h3 = sin(2.0 * PI * 440.0 * t) * 0.45
            val h4 = sin(2.0 * PI * 660.0 * t) * 0.25
            val v = ((h1 + h2 + h3 + h4) / 2.2) * env
            out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return out
    }

    private fun synthesizeCanvasSlam(): ShortArray {
        val duration = 0.55
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = 38.0 + 70.0 * exp(-18.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val thud = sin(phase) * exp(-8.5 * t)
            val white = Random.nextDouble() * 2.0 - 1.0
            lp += 0.22 * (white - lp)
            val smack = lp * exp(-22.0 * t) * 0.75
            val v = (thud * 0.9 + smack).coerceIn(-1.0, 1.0)
            out[i] = (v * Short.MAX_VALUE * 0.9).toInt().toShort()
        }
        return out
    }
}
