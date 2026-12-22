package com.flamencocompas.studio.audio

import com.flamencocompas.studio.model.SoundKit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin 44.1 kHz floating-point DSP synthesizer generating authentic Flamenco
 * Palmas Secas, Palmas Sordas, Cajón (Grave, Slap, Ghost), Woodblock, and Anchor Bell samples.
 */
class FlamencoDspSynthesizer(val sampleRate: Int = 44100) {

    class SampleBank(
        val conjuntoStrong: FloatArray,
        val conjuntoAccent: FloatArray,
        val conjuntoPulse: FloatArray,
        val secaStrong: FloatArray,
        val secaAccent: FloatArray,
        val secaPulse: FloatArray,
        val secaOffbeat: FloatArray,
        val sordaStrong: FloatArray,
        val sordaAccent: FloatArray,
        val sordaPulse: FloatArray,
        val sordaOffbeat: FloatArray,
        val cajonStrong: FloatArray,
        val cajonAccent: FloatArray,
        val cajonPulse: FloatArray,
        val cajonOffbeat: FloatArray,
        val woodStrong: FloatArray,
        val woodAccent: FloatArray,
        val woodPulse: FloatArray,
        val woodOffbeat: FloatArray,
        val anchorBell: FloatArray
    ) {
        fun selectMainSample(kit: SoundKit, level: Int): FloatArray? = when (kit) {
            SoundKit.CONJUNTO -> when (level) {
                3 -> conjuntoStrong
                2 -> conjuntoAccent
                1 -> conjuntoPulse
                else -> null
            }
            SoundKit.SECAS -> when (level) {
                3 -> secaStrong
                2 -> secaAccent
                1 -> secaPulse
                else -> null
            }
            SoundKit.SORDAS -> when (level) {
                3 -> sordaStrong
                2 -> sordaAccent
                1 -> sordaPulse
                else -> null
            }
            SoundKit.CAJON -> when (level) {
                3 -> cajonStrong
                2 -> cajonAccent
                1 -> cajonPulse
                else -> null
            }
            SoundKit.METRONOMO -> when (level) {
                3 -> woodStrong
                2 -> woodAccent
                1 -> woodPulse
                else -> null
            }
        }

        fun selectOffbeatSample(kit: SoundKit): FloatArray = when (kit) {
            SoundKit.SORDAS -> sordaOffbeat
            SoundKit.CAJON -> cajonOffbeat
            SoundKit.METRONOMO -> woodOffbeat
            SoundKit.CONJUNTO, SoundKit.SECAS -> secaOffbeat
        }
    }

    private val rng = Random(120312) // Deterministic crisp noise seed

    fun buildSampleBank(): SampleBank {
        val secaStrong = synthPalmaSeca(gain = 1.0f, pitchShift = 0.95f)
        val secaAccent = synthPalmaSeca(gain = 0.80f, pitchShift = 1.05f)
        val secaPulse = synthPalmaSeca(gain = 0.38f, pitchShift = 1.15f)
        val secaOffbeat = synthPalmaSeca(gain = 0.40f, pitchShift = 1.15f)

        val sordaStrong = synthPalmaSorda(gain = 1.0f)
        val sordaAccent = synthPalmaSorda(gain = 0.78f)
        val sordaPulse = synthPalmaSorda(gain = 0.42f)
        val sordaOffbeat = synthPalmaSorda(gain = 0.38f)

        val cajonStrong = synthCajonBass(gain = 1.0f)
        val cajonAccent = synthCajonSlap(gain = 0.90f)
        val cajonPulse = synthCajonGhost(gain = 0.68f)
        val cajonOffbeat = synthCajonGhost(gain = 0.60f)

        val woodStrong = synthWoodblock(freq = 1174.66f, gain = 0.92f)
        val woodAccent = synthWoodblock(freq = 880.0f, gain = 0.72f)
        val woodPulse = synthWoodblock(freq = 587.33f, gain = 0.42f)
        val woodOffbeat = synthWoodblock(freq = 540.0f, gain = 0.28f)

        val anchorBell = synthAnchorBell()

        val conjuntoStrong = mixBuffers(
            synthCajonBass(0.98f),
            synthPalmaSeca(0.88f, 1.0f)
        )
        val conjuntoAccent = mixBuffers(
            synthCajonSlap(0.82f),
            synthPalmaSeca(0.76f, 1.04f)
        )
        val conjuntoPulse = mixBuffers(
            synthPalmaSorda(0.46f),
            synthCajonGhost(0.45f)
        )

        return SampleBank(
            conjuntoStrong = conjuntoStrong,
            conjuntoAccent = conjuntoAccent,
            conjuntoPulse = conjuntoPulse,
            secaStrong = secaStrong,
            secaAccent = secaAccent,
            secaPulse = secaPulse,
            secaOffbeat = secaOffbeat,
            sordaStrong = sordaStrong,
            sordaAccent = sordaAccent,
            sordaPulse = sordaPulse,
            sordaOffbeat = sordaOffbeat,
            cajonStrong = cajonStrong,
            cajonAccent = cajonAccent,
            cajonPulse = cajonPulse,
            cajonOffbeat = cajonOffbeat,
            woodStrong = woodStrong,
            woodAccent = woodAccent,
            woodPulse = woodPulse,
            woodOffbeat = woodOffbeat,
            anchorBell = anchorBell
        )
    }

    private fun mixBuffers(a: FloatArray, b: FloatArray): FloatArray {
        val len = max(a.size, b.size)
        val out = FloatArray(len)
        for (i in 0 until len) {
            val va = if (i < a.size) a[i] else 0f
            val vb = if (i < b.size) b[i] else 0f
            out[i] = va + vb
        }
        return out
    }

    private fun expEnv(sampleIdx: Int, attackSamples: Int, decaySamples: Int, peak: Float): Float {
        if (sampleIdx < 0) return 0f
        if (sampleIdx <= attackSamples) {
            if (attackSamples <= 0) return peak
            val frac = sampleIdx.toFloat() / attackSamples.toFloat()
            return 0.0001f + (peak - 0.0001f) * frac
        }
        val decayIdx = sampleIdx - attackSamples
        if (decayIdx >= decaySamples) return 0f
        // Web Audio exponentialRampToValueAtTime(0.0001, t + decay)
        val ratio = (0.0001f / max(peak, 0.001f)).toDouble()
        val k = ln(ratio) / decaySamples.toDouble()
        return (peak * exp(k * decayIdx)).toFloat()
    }

    private fun triangleWave(phase: Double): Float {
        val p = phase - kotlin.math.floor(phase)
        return (4.0 * abs(p - 0.5) - 1.0).toFloat()
    }

    // Standard Audio EQ Cookbook Biquad Filter
    private class Biquad(
        private val b0: Double,
        private val b1: Double,
        private val b2: Double,
        private val a1: Double,
        private val a2: Double
    ) {
        private var x1 = 0.0
        private var x2 = 0.0
        private var y1 = 0.0
        private var y2 = 0.0

        fun process(x: Float): Float {
            val xd = x.toDouble()
            val y = b0 * xd + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = xd
            y2 = y1
            y1 = y
            return y.toFloat()
        }

        companion object {
            fun bandpass(sr: Int, freq: Float, q: Float): Biquad {
                val w0 = 2.0 * PI * freq / sr
                val alpha = sin(w0) / (2.0 * q)
                val b0 = alpha
                val b1 = 0.0
                val b2 = -alpha
                val a0 = 1.0 + alpha
                val a1 = -2.0 * cos(w0)
                val a2 = 1.0 - alpha
                return Biquad(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
            }

            fun lowpass(sr: Int, freq: Float, q: Float = 0.707f): Biquad {
                val w0 = 2.0 * PI * freq / sr
                val cosW = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val b0 = (1.0 - cosW) / 2.0
                val b1 = 1.0 - cosW
                val b2 = (1.0 - cosW) / 2.0
                val a0 = 1.0 + alpha
                val a1 = -2.0 * cosW
                val a2 = 1.0 - alpha
                return Biquad(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
            }

            fun highpass(sr: Int, freq: Float, q: Float = 0.707f): Biquad {
                val w0 = 2.0 * PI * freq / sr
                val cosW = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val b0 = (1.0 + cosW) / 2.0
                val b1 = -(1.0 + cosW)
                val b2 = (1.0 + cosW) / 2.0
                val a0 = 1.0 + alpha
                val a1 = -2.0 * cosW
                val a2 = 1.0 - alpha
                return Biquad(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
            }

            fun peaking(sr: Int, freq: Float, q: Float, gainDb: Float): Biquad {
                val a = 10.0.pow(gainDb / 40.0)
                val w0 = 2.0 * PI * freq / sr
                val cosW = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val b0 = 1.0 + alpha * a
                val b1 = -2.0 * cosW
                val b2 = 1.0 - alpha * a
                val a0 = 1.0 + alpha / a
                val a1 = -2.0 * cosW
                val a2 = 1.0 - alpha / a
                return Biquad(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
            }
        }
    }

    private fun synthPalmaSeca(gain: Float, pitchShift: Float): FloatArray {
        val totalSamples = (sampleRate * 0.095f).toInt()
        val out = FloatArray(totalSamples)
        val offsets = doubleArrayOf(0.0, 0.0045, 0.0095)

        offsets.forEachIndexed { idx, offsetSec ->
            val start = (offsetSec * sampleRate).toInt()
            val layerAmp = gain * (if (idx == 2) 1.0f else 0.6f)
            val attack = (0.0015f * sampleRate).toInt()
            val decay = ((if (idx == 2) 0.068f else 0.018f) * sampleRate).toInt()

            val bp1 = Biquad.bandpass(sampleRate, 1250f * pitchShift, 2.0f)
            val bp2 = Biquad.peaking(sampleRate, 2500f * pitchShift, 1.4f, 7.0f)

            for (i in start until minOf(totalSamples, start + attack + decay)) {
                val noise = rng.nextFloat() * 2f - 1f
                val filtered = bp2.process(bp1.process(noise))
                val env = expEnv(i - start, attack, decay, layerAmp)
                out[i] += filtered * env * 1.45f
            }
        }
        return out
    }

    private fun synthPalmaSorda(gain: Float): FloatArray {
        val totalSamples = (sampleRate * 0.095f).toInt()
        val out = FloatArray(totalSamples)

        val bp = Biquad.bandpass(sampleRate, 520f, 2.5f)
        val lp = Biquad.lowpass(sampleRate, 1550f)
        val attack = (0.002f * sampleRate).toInt()
        val decay = (0.078f * sampleRate).toInt()

        var phase = 0.0
        val thumpSamples = (0.048f * sampleRate).toInt()

        for (i in 0 until totalSamples) {
            val noise = rng.nextFloat() * 2f - 1f
            val cupNoise = lp.process(bp.process(noise))
            val nEnv = expEnv(i, attack, decay, gain * 1.25f)
            var sample = cupNoise * nEnv * 1.6f

            if (i < thumpSamples) {
                val progress = i.toDouble() / thumpSamples.toDouble()
                val freq = 260.0 * (145.0 / 260.0).pow(progress)
                phase += freq / sampleRate
                val oEnv = expEnv(i, 4, thumpSamples, gain * 0.55f)
                sample += triangleWave(phase) * oEnv
            }
            out[i] = sample
        }
        return out
    }

    private fun synthCajonBass(gain: Float): FloatArray {
        val totalSamples = (sampleRate * 0.18f).toInt()
        val out = FloatArray(totalSamples)

        var subPhase = 0.0
        var bodyPhase = 0.0
        val subAttack = (0.0025f * sampleRate).toInt()
        val subDecay = (0.16f * sampleRate).toInt()
        val subPitchLen = (0.08f * sampleRate).toDouble()

        val bodyAttack = (0.002f * sampleRate).toInt()
        val bodyDecay = (0.085f * sampleRate).toInt()
        val bodyPitchLen = (0.06f * sampleRate).toDouble()

        val bp = Biquad.bandpass(sampleRate, 420f, 1.7f)
        val noiseDecay = (0.038f * sampleRate).toInt()

        for (i in 0 until totalSamples) {
            // Sub fundamental 155 -> 56 Hz
            val subProg = minOf(1.0, i / subPitchLen)
            val subFreq = 155.0 * (56.0 / 155.0).pow(subProg)
            subPhase += subFreq / sampleRate
            val subSample = sin(2.0 * PI * subPhase).toFloat() * expEnv(i, subAttack, subDecay, gain * 1.05f)

            // Upper-bass body harmonic 250 -> 96 Hz for phone speakers
            var bodySample = 0f
            if (i < bodyAttack + bodyDecay) {
                val bodyProg = minOf(1.0, i / bodyPitchLen)
                val bodyFreq = 250.0 * (96.0 / 250.0).pow(bodyProg)
                bodyPhase += bodyFreq / sampleRate
                bodySample = triangleWave(bodyPhase) * expEnv(i, bodyAttack, bodyDecay, gain * 0.65f)
            }

            // Wood tapa transient
            var woodSample = 0f
            if (i < noiseDecay) {
                val n = bp.process(rng.nextFloat() * 2f - 1f)
                woodSample = n * expEnv(i, 3, noiseDecay, gain * 0.7f) * 1.4f
            }

            out[i] = subSample + bodySample + woodSample
        }
        return out
    }

    private fun synthCajonSlap(gain: Float): FloatArray {
        val totalSamples = (sampleRate * 0.095f).toInt()
        val out = FloatArray(totalSamples)

        val hp = Biquad.highpass(sampleRate, 1400f)
        val pk = Biquad.peaking(sampleRate, 3000f, 1.2f, 6.0f)
        val attack = (0.0015f * sampleRate).toInt()
        val decay = (0.078f * sampleRate).toInt()

        var knockPhase = 0.0
        val knockLen = (0.03f * sampleRate).toInt()

        for (i in 0 until totalSamples) {
            val snare = pk.process(hp.process(rng.nextFloat() * 2f - 1f))
            var sample = snare * expEnv(i, attack, decay, gain * 0.92f)

            if (i < knockLen) {
                val prog = i.toDouble() / knockLen.toDouble()
                val freq = 440.0 * (190.0 / 440.0).pow(prog)
                knockPhase += freq / sampleRate
                sample += triangleWave(knockPhase) * expEnv(i, 3, knockLen, gain * 0.52f)
            }
            out[i] = sample
        }
        return out
    }

    private fun synthCajonGhost(gain: Float): FloatArray {
        val totalSamples = (sampleRate * 0.036f).toInt()
        val out = FloatArray(totalSamples)
        val bp = Biquad.bandpass(sampleRate, 980f, 1.6f)
        val decay = (0.026f * sampleRate).toInt()

        for (i in 0 until totalSamples) {
            val n = bp.process(rng.nextFloat() * 2f - 1f)
            out[i] = n * expEnv(i, 3, decay, gain * 0.55f) * 1.4f
        }
        return out
    }

    private fun synthWoodblock(freq: Float, gain: Float): FloatArray {
        val totalSamples = (sampleRate * 0.068f).toInt()
        val out = FloatArray(totalSamples)
        var phase = 0.0
        val attack = (0.0015f * sampleRate).toInt()
        val decay = (0.058f * sampleRate).toInt()
        val pitchLen = (0.045f * sampleRate).toDouble()

        for (i in 0 until totalSamples) {
            val prog = minOf(1.0, i / pitchLen)
            val curFreq = freq * 0.88.pow(prog)
            phase += curFreq / sampleRate
            out[i] = sin(2.0 * PI * phase).toFloat() * expEnv(i, attack, decay, gain)
        }
        return out
    }

    private fun synthAnchorBell(): FloatArray {
        val totalSamples = (sampleRate * 0.11f).toInt()
        val out = FloatArray(totalSamples)
        var phase = 0.0
        val attack = (0.001f * sampleRate).toInt()
        val decay = (0.095f * sampleRate).toInt()

        for (i in 0 until totalSamples) {
            phase += 1567.98 / sampleRate
            out[i] = sin(2.0 * PI * phase).toFloat() * expEnv(i, attack, decay, 0.25f)
        }
        return out
    }
}
