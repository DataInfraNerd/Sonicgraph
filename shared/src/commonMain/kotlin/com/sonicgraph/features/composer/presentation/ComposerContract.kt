package com.sonicgraph.features.composer.presentation

import com.sonicgraph.features.composer.domain.WaveType

enum class GenerationMode {
    SIMPLE, MATH
}

data class ComposerState(
    val frequency: Float = 440f,
    val isPlaying: Boolean = false,
    val waveType: WaveType = WaveType.SINE,
    val generationMode: GenerationMode = GenerationMode.SIMPLE,
    val equation: String = "sin(440 * 2 * PI * t)",
    val waveform: FloatArray = FloatArray(0) // For visualization
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as ComposerState

        if (frequency != other.frequency) return false
        if (isPlaying != other.isPlaying) return false
        if (waveType != other.waveType) return false
        if (generationMode != other.generationMode) return false
        if (equation != other.equation) return false
        if (!waveform.contentEquals(other.waveform)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = frequency.hashCode()
        result = 31 * result + isPlaying.hashCode()
        result = 31 * result + waveType.hashCode()
        result = 31 * result + generationMode.hashCode()
        result = 31 * result + equation.hashCode()
        result = 31 * result + waveform.contentHashCode()
        return result
    }
}

sealed interface ComposerEvent {
    data class OnFrequencyChange(val newFreq: Float) : ComposerEvent
    data class OnWaveTypeChange(val newType: WaveType) : ComposerEvent
    data class OnEquationChange(val newEquation: String) : ComposerEvent
    data class OnModeChange(val newMode: GenerationMode) : ComposerEvent
    data object TogglePlay : ComposerEvent
}
