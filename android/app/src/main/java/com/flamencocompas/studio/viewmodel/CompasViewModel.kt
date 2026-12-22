package com.flamencocompas.studio.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import com.flamencocompas.studio.audio.FlamencoAudioEngine
import com.flamencocompas.studio.audio.PlaybackConfig
import com.flamencocompas.studio.audio.PlaybackVisualTick
import com.flamencocompas.studio.model.BeatStep
import com.flamencocompas.studio.model.Palo
import com.flamencocompas.studio.model.PaloFamily
import com.flamencocompas.studio.model.PaloRepository
import com.flamencocompas.studio.model.SoundKit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

data class CompasUiState(
    val selectedFamily: PaloFamily = PaloFamily.ALL,
    val currentPalo: Palo = PaloRepository.palos.first(),
    val variationIdx: Int = 0,
    val steps: List<BeatStep> = PaloRepository.palos.first().variations.first().steps,
    val bpm: Int = PaloRepository.palos.first().defaultBpm,
    val isPlaying: Boolean = false,
    val currentStepIdx: Int = -1,
    val stepProgress: Float = 0f,
    val cycleCount: Int = 0,
    val isBlindMutedCycle: Boolean = false,
    val kit: SoundKit = SoundKit.CONJUNTO,
    val contratiempo: Boolean = PaloRepository.palos.first().defaultContratiempo,
    val bellCue: Boolean = true,
    val volume: Float = 0.90f,
    val subidaEnabled: Boolean = false,
    val subidaEvery: Int = 4,
    val subidaStep: Int = 5,
    val subidaMax: Int = 220,
    val blindEnabled: Boolean = false,
    val darkThemeOverride: Boolean? = null // null = follow system
) {
    val filteredPalos: List<Palo>
        get() = if (selectedFamily == PaloFamily.ALL) {
            PaloRepository.palos
        } else {
            PaloRepository.palos.filter { it.family == selectedFamily }
        }

    val allMuted: Boolean
        get() = steps.isNotEmpty() && steps.all { it.level == 0 }
}

class CompasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CompasUiState())
    val uiState: StateFlow<CompasUiState> = _uiState.asStateFlow()

    private var resyncCounter = 1L
    private val tapTimestamps = mutableListOf<Long>()

    private val audioEngine = FlamencoAudioEngine { tick ->
        handleAudioTick(tick)
    }

    init {
        audioEngine.warmUpAsync()
    }

    private fun handleAudioTick(tick: PlaybackVisualTick) {
        _uiState.update { cur ->
            if (!cur.isPlaying) return@update cur
            cur.copy(
                currentStepIdx = tick.stepIdx,
                stepProgress = tick.stepProgress,
                cycleCount = tick.cycleCount,
                isBlindMutedCycle = tick.isBlindSilence,
                bpm = tick.updatedBpm ?: cur.bpm
            )
        }
        if (tick.updatedBpm != null) {
            pushAudioConfig(resync = false)
        }
    }

    private fun buildConfig(state: CompasUiState, token: Long): PlaybackConfig {
        return PlaybackConfig(
            steps = state.steps,
            stepsPerBeat = state.currentPalo.stepsPerBeat,
            bpm = state.bpm,
            kit = state.kit,
            contratiempo = state.contratiempo,
            bellCue = state.bellCue,
            volume = state.volume,
            subidaEnabled = state.subidaEnabled,
            subidaEvery = state.subidaEvery,
            subidaStep = state.subidaStep,
            subidaMax = state.subidaMax,
            blindEnabled = state.blindEnabled,
            resyncToken = token
        )
    }

    private fun pushAudioConfig(resync: Boolean) {
        if (resync) {
            resyncCounter++
        }
        val cur = _uiState.value
        if (cur.isPlaying) {
            audioEngine.updateConfig(buildConfig(cur, resyncCounter))
        }
    }

    fun selectFamily(family: PaloFamily) {
        _uiState.update { it.copy(selectedFamily = family) }
    }

    fun selectPalo(paloId: String) {
        val palo = PaloRepository.palos.find { it.id == paloId } ?: return
        val initialSteps = palo.variations.first().steps
        _uiState.update { cur ->
            cur.copy(
                currentPalo = palo,
                variationIdx = 0,
                steps = initialSteps,
                bpm = palo.defaultBpm,
                contratiempo = palo.defaultContratiempo,
                currentStepIdx = if (cur.isPlaying) 0 else -1,
                stepProgress = 0f,
                cycleCount = if (cur.isPlaying) cur.cycleCount else 0
            )
        }
        pushAudioConfig(resync = true)
    }

    fun selectVariation(idx: Int) {
        val palo = _uiState.value.currentPalo
        val variation = palo.variations.getOrNull(idx) ?: return
        _uiState.update { cur ->
            cur.copy(
                variationIdx = idx,
                steps = variation.steps,
                currentStepIdx = if (cur.isPlaying) 0 else -1,
                stepProgress = 0f
            )
        }
        pushAudioConfig(resync = true)
    }

    fun resetPattern() {
        val cur = _uiState.value
        val defaultSteps = cur.currentPalo.variations.getOrNull(cur.variationIdx)?.steps ?: return
        _uiState.update { it.copy(steps = defaultSteps) }
        pushAudioConfig(resync = false)
    }

    fun cycleBeatLevel(stepIdx: Int) {
        val cur = _uiState.value
        if (stepIdx !in cur.steps.indices) return
        val updatedStep = cur.steps[stepIdx].nextLevel()
        val newList = cur.steps.toMutableList().apply { set(stepIdx, updatedStep) }
        _uiState.update { it.copy(steps = newList) }

        if (cur.isPlaying) {
            pushAudioConfig(resync = false)
        } else if (updatedStep.level > 0) {
            audioEngine.previewBeat(
                level = updatedStep.level,
                kit = cur.kit,
                bellCue = cur.bellCue,
                volume = cur.volume
            )
        }
    }

    fun togglePlay() {
        val cur = _uiState.value
        if (cur.isPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        resyncCounter++
        _uiState.update {
            it.copy(
                isPlaying = true,
                currentStepIdx = 0,
                stepProgress = 0f,
                cycleCount = 1,
                isBlindMutedCycle = false
            )
        }
        val stateNow = _uiState.value
        audioEngine.start(buildConfig(stateNow, resyncCounter))
    }

    fun stopPlayback() {
        audioEngine.stop()
        _uiState.update {
            it.copy(
                isPlaying = false,
                currentStepIdx = -1,
                stepProgress = 0f,
                isBlindMutedCycle = false
            )
        }
    }

    fun setBpm(newBpm: Int) {
        val clamped = newBpm.coerceIn(40, 280)
        _uiState.update { it.copy(bpm = clamped) }
        pushAudioConfig(resync = false)
    }

    fun adjustBpm(delta: Int) {
        setBpm(_uiState.value.bpm + delta)
    }

    fun applyDefaultBpm() {
        setBpm(_uiState.value.currentPalo.defaultBpm)
    }

    fun tapTempo() {
        val now = SystemClock.elapsedRealtime()
        val cur = _uiState.value
        audioEngine.previewBeat(
            level = 2,
            kit = cur.kit,
            bellCue = false,
            volume = cur.volume,
            forceSordaTap = true
        )

        synchronized(tapTimestamps) {
            tapTimestamps.removeAll { now - it > 2500L }
            tapTimestamps.add(now)
            if (tapTimestamps.size >= 2) {
                var sum = 0L
                for (i in 1 until tapTimestamps.size) {
                    sum += tapTimestamps[i] - tapTimestamps[i - 1]
                }
                val avgMs = sum.toDouble() / (tapTimestamps.size - 1)
                if (avgMs > 0) {
                    val tappedBpm = (60000.0 / avgMs).roundToInt()
                    setBpm(tappedBpm)
                }
            }
        }
    }

    fun selectKit(kit: SoundKit) {
        _uiState.update { it.copy(kit = kit) }
        val cur = _uiState.value
        if (cur.isPlaying) {
            pushAudioConfig(resync = false)
        } else {
            audioEngine.previewBeat(
                level = 2,
                kit = kit,
                bellCue = cur.bellCue,
                volume = cur.volume
            )
        }
    }

    fun testSound() {
        val cur = _uiState.value
        audioEngine.previewBeat(
            level = 3,
            kit = cur.kit,
            bellCue = cur.bellCue,
            volume = cur.volume
        )
    }

    fun setContratiempo(enabled: Boolean) {
        _uiState.update { it.copy(contratiempo = enabled) }
        pushAudioConfig(resync = false)
    }

    fun setBellCue(enabled: Boolean) {
        _uiState.update { it.copy(bellCue = enabled) }
        pushAudioConfig(resync = false)
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _uiState.update { it.copy(volume = clamped) }
        pushAudioConfig(resync = false)
    }

    fun setSubidaEnabled(enabled: Boolean) {
        _uiState.update { it.copy(subidaEnabled = enabled) }
        pushAudioConfig(resync = false)
    }

    fun setSubidaEvery(cycles: Int) {
        _uiState.update { it.copy(subidaEvery = cycles) }
        pushAudioConfig(resync = false)
    }

    fun setSubidaStep(stepBpm: Int) {
        _uiState.update { it.copy(subidaStep = stepBpm) }
        pushAudioConfig(resync = false)
    }

    fun setSubidaMax(maxBpm: Int) {
        val clamped = maxBpm.coerceIn(50, 280)
        _uiState.update { it.copy(subidaMax = clamped) }
        pushAudioConfig(resync = false)
    }

    fun setBlindEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(
                blindEnabled = enabled,
                isBlindMutedCycle = if (!enabled) false else it.isBlindMutedCycle
            )
        }
        pushAudioConfig(resync = false)
    }

    fun toggleTheme(currentlyDark: Boolean) {
        _uiState.update { it.copy(darkThemeOverride = !currentlyDark) }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
