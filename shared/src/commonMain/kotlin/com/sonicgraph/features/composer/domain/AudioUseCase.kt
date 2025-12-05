package com.sonicgraph.features.composer.domain

import com.sonicgraph.shared.audio.AudioPlayer

class AudioUseCase(
    private val audioPlayer: AudioPlayer,
    private val oscillator: Oscillator,
    private val equationParser: EquationParser
) {
    fun playTone(frequency: Float, duration: Float = 1.0f, waveType: WaveType = WaveType.SINE) {
        val buffer = oscillator.generate(frequency, duration, waveType = waveType)
        audioPlayer.play(44100, buffer)
    }

    fun playEquation(equation: String, duration: Float = 3.0f) {
        // Generate buffer from equation (3 seconds by default for math mode to allow evolution)
        val buffer = equationParser.parseAndGenerate(equation, duration, 44100)
        audioPlayer.play(44100, buffer)
    }

    fun generatePreview(
        frequency: Float, 
        waveType: WaveType, 
        equation: String, 
        isMathMode: Boolean,
        duration: Float = 0.02f
    ): FloatArray {
        return if (isMathMode) {
            equationParser.parseAndGenerate(equation, duration, 44100)
        } else {
            oscillator.generate(frequency, duration, waveType = waveType)
        }
    }

    fun stop() {
        audioPlayer.stop()
    }
}
