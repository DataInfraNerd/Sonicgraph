package com.sonicgraph.features.composer.domain

import kotlin.math.PI
import kotlin.math.sin

enum class WaveType {
    SINE, SQUARE, SAWTOOTH, TRIANGLE
}

class Oscillator {
    fun generate(
        frequency: Float,
        durationSeconds: Float,
        sampleRate: Int = 44100,
        waveType: WaveType = WaveType.SINE
    ): FloatArray {
        val numSamples = (durationSeconds * sampleRate).toInt()
        val buffer = FloatArray(numSamples)
        
        for (i in 0 until numSamples) {
            val time = i.toDouble() / sampleRate
            val angle = 2.0 * PI * frequency * time
            
            buffer[i] = when (waveType) {
                WaveType.SINE -> sin(angle).toFloat()
                WaveType.SQUARE -> if (sin(angle) >= 0) 1f else -1f
                WaveType.SAWTOOTH -> (2 * (time * frequency - kotlin.math.floor(time * frequency + 0.5))).toFloat()
                WaveType.TRIANGLE -> (2 * kotlin.math.abs(2 * (time * frequency - kotlin.math.floor(time * frequency + 0.5))) - 1).toFloat()
            }
        }
        return buffer
    }
}
