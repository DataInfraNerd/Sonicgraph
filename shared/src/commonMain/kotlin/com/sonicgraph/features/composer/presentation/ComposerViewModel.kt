package com.sonicgraph.features.composer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonicgraph.features.composer.domain.AudioUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ComposerViewModel(
    private val audioUseCase: AudioUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ComposerState())
    val state = _state.asStateFlow()

    init {
        updateWaveform()
    }

    fun onEvent(event: ComposerEvent) {
        when (event) {
            is ComposerEvent.TogglePlay -> togglePlay()
            
            is ComposerEvent.OnFrequencyChange -> {
                _state.update { it.copy(frequency = event.newFreq) }
                updateWaveform()
                if (_state.value.isPlaying) playAudio()
            }
            
            is ComposerEvent.OnWaveTypeChange -> {
                _state.update { it.copy(waveType = event.newType) }
                updateWaveform()
                if (_state.value.isPlaying) playAudio()
            }
            
            is ComposerEvent.OnEquationChange -> {
                _state.update { it.copy(equation = event.newEquation) }
                updateWaveform()
                if (_state.value.isPlaying) playAudio()
            }
            
            is ComposerEvent.OnModeChange -> {
                _state.update { it.copy(generationMode = event.newMode) }
                updateWaveform()
                if (_state.value.isPlaying) playAudio()
            }
        }
    }

    private fun togglePlay() {
        _state.update { it.copy(isPlaying = !it.isPlaying) }
        if (_state.value.isPlaying) {
            playAudio()
        } else {
            audioUseCase.stop()
        }
    }

    private fun playAudio() {
        viewModelScope.launch {
            val s = _state.value
            if (s.generationMode == GenerationMode.MATH) {
                audioUseCase.playEquation(s.equation)
            } else {
                audioUseCase.playTone(s.frequency, waveType = s.waveType)
            }
        }
    }

    private fun updateWaveform() {
        val s = _state.value
        val wave = audioUseCase.generatePreview(
            frequency = s.frequency,
            waveType = s.waveType,
            equation = s.equation,
            isMathMode = s.generationMode == GenerationMode.MATH,
            duration = 0.02f
        )
        _state.update { it.copy(waveform = wave) }
    }
}
