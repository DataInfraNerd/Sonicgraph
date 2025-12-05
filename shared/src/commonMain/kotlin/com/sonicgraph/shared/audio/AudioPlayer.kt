package com.sonicgraph.shared.audio

expect interface AudioPlayer {
    fun play(sampleRate: Int, buffer: FloatArray)
    fun stop()
}

expect fun createAudioPlayer(): AudioPlayer
