package com.flamencocompas.studio.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import com.flamencocompas.studio.model.BeatStep
import com.flamencocompas.studio.model.SoundKit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.tanh

data class PlaybackConfig(
    val steps: List<BeatStep>,
    val stepsPerBeat: Int,
    val bpm: Int,
    val kit: SoundKit,
    val contratiempo: Boolean,
    val bellCue: Boolean,
    val volume: Float,
    val subidaEnabled: Boolean,
    val subidaEvery: Int,
    val subidaStep: Int,
    val subidaMax: Int,
    val blindEnabled: Boolean,
    val resyncToken: Long
)

data class PlaybackVisualTick(
    val stepIdx: Int,
    val stepProgress: Float,
    val cycleCount: Int,
    val isBlindSilence: Boolean,
    val updatedBpm: Int? = null
)

class FlamencoAudioEngine(
    private val onVisualTick: (PlaybackVisualTick) -> Unit
) {
    private val sampleRate = 44100
    private val synth = FlamencoDspSynthesizer(sampleRate)

    @Volatile
    private var sampleBank: FlamencoDspSynthesizer.SampleBank? = null
    private val bankLock = Any()

    private val configRef = AtomicReference<PlaybackConfig?>()
    private val isRunning = AtomicBoolean(false)
    private var playbackThread: Thread? = null

    // 4-slot round-robin static AudioTrack pool for zero-latency one-shot tap previews
    private val previewTracks = arrayOfNulls<AudioTrack>(4)
    private var previewSlot = 0
    private val previewLock = Any()

    private fun ensureBank(): FlamencoDspSynthesizer.SampleBank {
        sampleBank?.let { return it }
        synchronized(bankLock) {
            sampleBank?.let { return it }
            val built = synth.buildSampleBank()
            sampleBank = built
            return built
        }
    }

    fun warmUpAsync() {
        Thread {
            ensureBank()
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun updateConfig(config: PlaybackConfig) {
        configRef.set(config)
    }

    fun start(initialConfig: PlaybackConfig) {
        configRef.set(initialConfig)
        if (isRunning.getAndSet(true)) {
            return
        }

        playbackThread = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
            runStreamLoop()
        }, "FlamencoAudioStream").apply {
            isDaemon = true
            start()
        }
    }

    fun stop() {
        isRunning.set(false)
        playbackThread?.let { thread ->
            try {
                thread.join(250)
            } catch (_: InterruptedException) {
            }
        }
        playbackThread = null
    }

    fun previewBeat(
        level: Int,
        kit: SoundKit,
        bellCue: Boolean,
        volume: Float,
        forceSordaTap: Boolean = false
    ) {
        if (level <= 0 && !forceSordaTap) return
        Thread {
            val bank = ensureBank()
            val primary = if (forceSordaTap) {
                bank.sordaAccent
            } else {
                bank.selectMainSample(kit, level) ?: return@Thread
            }
            val bell = if (!forceSordaTap && level == 3 && bellCue) bank.anchorBell else null
            val len = max(primary.size, bell?.size ?: 0)
            if (len <= 0) return@Thread

            val pcm = ShortArray(len)
            val gain = (volume * 1.25f).coerceIn(0f, 1.5f)
            for (i in 0 until len) {
                var sum = if (i < primary.size) primary[i] else 0f
                if (bell != null && i < bell.size) {
                    sum += bell[i]
                }
                val shaped = softLimit(sum * gain)
                pcm[i] = (shaped * 32767f).toInt().coerceIn(-32767, 32767).toShort()
            }

            synchronized(previewLock) {
                val idx = previewSlot
                previewSlot = (previewSlot + 1) % previewTracks.size
                try {
                    previewTracks[idx]?.let { old ->
                        try {
                            old.pause()
                            old.flush()
                            old.release()
                        } catch (_: Throwable) {}
                    }
                    val track = createStaticTrack(pcm.size)
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    previewTracks[idx] = track
                } catch (_: Throwable) {
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun release() {
        stop()
        synchronized(previewLock) {
            for (i in previewTracks.indices) {
                try {
                    previewTracks[i]?.release()
                } catch (_: Throwable) {}
                previewTracks[i] = null
            }
        }
    }

    private fun createStaticTrack(numSamples: Int): AudioTrack {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        return try {
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(numSamples * 2)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()
        } catch (_: Throwable) {
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(numSamples * 2)
                .build()
        }
    }

    private fun createStreamingTrack(): AudioTrack {
        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)
        // Small low-latency buffer (~23-46ms) for tight visual-to-audio sync
        val targetBufBytes = min(max(minBufBytes, 2048), 4096)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        return try {
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(targetBufBytes)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()
        } catch (_: Throwable) {
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(minBufBytes)
                .build()
        }
    }

    private class ActiveVoice(
        var samples: FloatArray = FloatArray(0),
        var position: Int = 0,
        var active: Boolean = false
    )

    private fun softLimit(x: Float): Float {
        if (abs(x) < 0.6f) return x
        return tanh(x.toDouble()).toFloat()
    }

    private fun runStreamLoop() {
        val bank = ensureBank()
        val track = try {
            createStreamingTrack()
        } catch (_: Throwable) {
            isRunning.set(false)
            return
        }

        val voices = Array(24) { ActiveVoice() }
        fun spawnVoice(sample: FloatArray?) {
            if (sample == null || sample.isEmpty()) return
            var chosen = voices.firstOrNull { !it.active }
            if (chosen == null) {
                // Steal oldest voice
                chosen = voices.maxByOrNull { it.position } ?: voices[0]
            }
            chosen.samples = sample
            chosen.position = 0
            chosen.active = true
        }

        val blockFrames = 256 // ~5.8 ms per block
        val mixFloat = FloatArray(blockFrames)
        val outPcm = ShortArray(blockFrames)

        var lastResyncToken = -1L
        var stepIdx = 0
        var cycleIndex = 0 // 0-based internal cycle counter
        var framesIntoStep = 0.0
        var halfStepTriggered = false
        var liveBpmOverride: Int? = null
        var lastConfigBpm = -1
        var visualFrameCounter = 0

        try {
            track.play()
        } catch (_: Throwable) {
            try { track.release() } catch (_: Throwable) {}
            isRunning.set(false)
            return
        }

        fun triggerCurrentStep(cfg: PlaybackConfig, effectiveBpm: Int, sIdx: Int, cIdx: Int) {
            val isBlind = cfg.blindEnabled && (cIdx % 4 == 3)
            if (isBlind || cfg.steps.isEmpty()) return
            val step = cfg.steps[sIdx % cfg.steps.size]
            if (step.level > 0) {
                spawnVoice(bank.selectMainSample(cfg.kit, step.level))
                if (step.level == 3 && cfg.bellCue) {
                    spawnVoice(bank.anchorBell)
                }
            } else if (cfg.contratiempo && cfg.stepsPerBeat == 2 && step.isSub) {
                spawnVoice(bank.selectOffbeatSample(cfg.kit))
            }
            val _unused = effectiveBpm
        }

        while (isRunning.get()) {
            val cfg = configRef.get()
            if (cfg == null || cfg.steps.isEmpty()) {
                Thread.sleep(10)
                continue
            }

            if (cfg.bpm != lastConfigBpm) {
                lastConfigBpm = cfg.bpm
                liveBpmOverride = null
            }

            // Instant live resync when Palo or Variation changes while playing
            if (cfg.resyncToken != lastResyncToken) {
                val isFirstStart = (lastResyncToken == -1L)
                lastResyncToken = cfg.resyncToken
                stepIdx = 0
                if (isFirstStart) {
                    cycleIndex = 0
                }
                framesIntoStep = 0.0
                halfStepTriggered = false
                val activeBpm = liveBpmOverride ?: cfg.bpm
                triggerCurrentStep(cfg, activeBpm, stepIdx, cycleIndex)

                val isBlind = cfg.blindEnabled && (cycleIndex % 4 == 3)
                onVisualTick(
                    PlaybackVisualTick(
                        stepIdx = stepIdx,
                        stepProgress = 0f,
                        cycleCount = cycleIndex + 1,
                        isBlindSilence = isBlind,
                        updatedBpm = null
                    )
                )
            }

            mixFloat.fill(0f)
            val totalSteps = cfg.steps.size
            var activeBpm = (liveBpmOverride ?: cfg.bpm).coerceIn(40, 280)
            var stepDurationFrames = (sampleRate * 60.0 / activeBpm) / cfg.stepsPerBeat.coerceAtLeast(1)
            var autoBpmChangedThisBlock: Int? = null

            for (frame in 0 until blockFrames) {
                framesIntoStep += 1.0

                // 12-beat Contratiempo halfway between beats (+0.5 step)
                if (!halfStepTriggered &&
                    cfg.contratiempo &&
                    cfg.stepsPerBeat == 1 &&
                    framesIntoStep >= stepDurationFrames * 0.5
                ) {
                    halfStepTriggered = true
                    val isBlind = cfg.blindEnabled && (cycleIndex % 4 == 3)
                    val curStep = cfg.steps[stepIdx % totalSteps]
                    if (!isBlind && (activeBpm <= 205 || curStep.level >= 2)) {
                        spawnVoice(bank.selectOffbeatSample(cfg.kit))
                    }
                }

                // Exact sample boundary for next beat step
                if (framesIntoStep >= stepDurationFrames) {
                    framesIntoStep -= stepDurationFrames
                    halfStepTriggered = false
                    stepIdx++
                    if (stepIdx >= totalSteps) {
                        stepIdx = 0
                        cycleIndex++
                        if (cfg.subidaEnabled && cycleIndex > 0 && cycleIndex % cfg.subidaEvery == 0) {
                            if (activeBpm < cfg.subidaMax) {
                                activeBpm = min(cfg.subidaMax, activeBpm + cfg.subidaStep)
                                liveBpmOverride = activeBpm
                                autoBpmChangedThisBlock = activeBpm
                                stepDurationFrames =
                                    (sampleRate * 60.0 / activeBpm) / cfg.stepsPerBeat.coerceAtLeast(1)
                            }
                        }
                    }

                    triggerCurrentStep(cfg, activeBpm, stepIdx, cycleIndex)
                }

                // Sum active percussion voices
                var sum = 0f
                for (vIdx in voices.indices) {
                    val v = voices[vIdx]
                    if (v.active) {
                        sum += v.samples[v.position]
                        v.position++
                        if (v.position >= v.samples.size) {
                            v.active = false
                        }
                    }
                }
                mixFloat[frame] = sum
            }

            val masterGain = (cfg.volume * 1.25f).coerceIn(0f, 1.5f)
            for (i in 0 until blockFrames) {
                val limited = softLimit(mixFloat[i] * masterGain)
                outPcm[i] = (limited * 32767f).toInt().coerceIn(-32767, 32767).toShort()
            }

            val written = try {
                track.write(outPcm, 0, blockFrames)
            } catch (_: Throwable) {
                -1
            }
            if (written < 0) {
                break
            }

            // Emit smooth ~86fps visual updates (every 2 blocks = ~11.6ms) or immediately on BPM change
            visualFrameCounter++
            if (visualFrameCounter >= 2 || autoBpmChangedThisBlock != null) {
                visualFrameCounter = 0
                val progress = (framesIntoStep / stepDurationFrames).toFloat().coerceIn(0f, 1f)
                val isBlind = cfg.blindEnabled && (cycleIndex % 4 == 3)
                onVisualTick(
                    PlaybackVisualTick(
                        stepIdx = stepIdx % totalSteps,
                        stepProgress = progress,
                        cycleCount = cycleIndex + 1,
                        isBlindSilence = isBlind,
                        updatedBpm = autoBpmChangedThisBlock
                    )
                )
            }
        }

        try {
            track.pause()
            track.flush()
            track.release()
        } catch (_: Throwable) {
        }
        isRunning.set(false)
    }
}
