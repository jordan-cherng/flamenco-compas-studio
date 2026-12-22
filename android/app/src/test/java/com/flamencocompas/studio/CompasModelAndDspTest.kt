package com.flamencocompas.studio

import com.flamencocompas.studio.audio.FlamencoDspSynthesizer
import com.flamencocompas.studio.model.PaloRepository
import com.flamencocompas.studio.model.SoundKit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CompasModelAndDspTest {

    @Test
    fun allElevenPalosAndVariationsHaveValidClockGeometry() {
        val palos = PaloRepository.palos
        assertEquals(11, palos.size)

        for (palo in palos) {
            assertTrue("Palo ${palo.id} must have variations", palo.variations.isNotEmpty())
            assertTrue(palo.defaultBpm in 40..280)
            for (variation in palo.variations) {
                val n = variation.steps.size
                assertTrue("Step count must be 6, 8, or 12", n == 6 || n == 8 || n == 12)
                val slots = variation.steps.map { it.clockSlot }.toSet()
                assertEquals("Every clock slot 0..N-1 must be unique", n, slots.size)
                assertTrue(variation.steps.all { it.level in 0..3 })
            }
        }

        // Verify Bulerías starts on Beat 12 (clockSlot 0) and Seguiriya starts on Beat 8 (clockSlot 8)
        val bulerias = palos.first { it.id == "bulerias" }
        assertEquals("12", bulerias.variations.first().steps.first().label)
        assertEquals(0, bulerias.variations.first().steps.first().clockSlot)

        val seguiriya = palos.first { it.id == "seguiriya" }
        assertEquals("8", seguiriya.variations.first().steps.first().label)
        assertEquals("一", seguiriya.variations.first().steps.first().subLabel)
    }

    @Test
    fun dspSynthesizerProducesFiniteAudiblePercussionSamples() {
        val synth = FlamencoDspSynthesizer(44100)
        val bank = synth.buildSampleBank()

        for (kit in SoundKit.entries) {
            for (level in 1..3) {
                val buf = bank.selectMainSample(kit, level)
                assertNotNull("Sample missing for $kit level $level", buf)
                val samples = buf!!
                assertTrue("Sample empty for $kit level $level", samples.size > 500)
                assertTrue("NaN/Inf detected in $kit level $level", samples.all { it.isFinite() })
                val peak = samples.maxOf { abs(it) }
                assertTrue("Sample silent for $kit level $level (peak=$peak)", peak > 0.05f)
            }
            val off = bank.selectOffbeatSample(kit)
            assertTrue(off.all { it.isFinite() })
            assertTrue(off.maxOf { abs(it) } > 0.03f)
        }

        assertTrue(bank.anchorBell.all { it.isFinite() })
        assertTrue(bank.anchorBell.maxOf { abs(it) } > 0.1f)
    }
}
