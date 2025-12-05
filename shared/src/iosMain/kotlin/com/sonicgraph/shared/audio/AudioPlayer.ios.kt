package com.sonicgraph.shared.audio

// Placeholder implementation for iOS
class IosAudioPlayer : AudioPlayer {
    override fun play(sampleRate: Int, buffer: FloatArray) {
        // TODO: Implement AVAudioEngine logic
    }

    override fun stop() {
        // TODO: Implement stop logic
    }
}

actual interface AudioPlayer {
    actual fun play(sampleRate: Int, buffer: FloatArray)
    actual fun stop()
}

actual fun createAudioPlayer(): AudioPlayer = IosAudioPlayer()
