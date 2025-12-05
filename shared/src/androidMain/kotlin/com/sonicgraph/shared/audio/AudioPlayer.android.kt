package com.sonicgraph.shared.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

class AndroidAudioPlayer : AudioPlayer {
    private var audioTrack: AudioTrack? = null

    override fun play(sampleRate: Int, buffer: FloatArray) {
        stop()
        
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT
        )
        
        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBufferSize, buffer.size * 4))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack?.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING)
        
        // Set loop points to loop the entire buffer indefinitely
        audioTrack?.setLoopPoints(0, buffer.size, -1)
        
        audioTrack?.play()
    }

    override fun stop() {
        try {
            if (audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                audioTrack?.stop()
            }
            audioTrack?.release()
        } catch (e: Exception) {
            // Ignore errors during stop
        }
        audioTrack = null
    }
}

actual interface AudioPlayer {
    actual fun play(sampleRate: Int, buffer: FloatArray)
    actual fun stop()
}

actual fun createAudioPlayer(): AudioPlayer = AndroidAudioPlayer()
