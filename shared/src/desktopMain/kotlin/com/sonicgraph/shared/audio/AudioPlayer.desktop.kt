package com.sonicgraph.shared.audio

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.DataLine

class DesktopAudioPlayer : AudioPlayer {
    private var clip: Clip? = null

    override fun play(sampleRate: Int, buffer: FloatArray) {
        stop()
        
        try {
            val format = AudioFormat(sampleRate.toFloat(), 16, 1, true, true)
            val byteBuffer = ByteArray(buffer.size * 2)
            
            // Convert float to 16-bit PCM big-endian
            for (i in buffer.indices) {
                val sample = (buffer[i] * 32767).toInt().coerceIn(-32768, 32767)
                byteBuffer[i * 2] = (sample shr 8).toByte()
                byteBuffer[i * 2 + 1] = (sample and 0xFF).toByte()
            }
            
            val info = DataLine.Info(Clip::class.java, format)
            clip = AudioSystem.getLine(info) as Clip
            clip?.open(format, byteBuffer, 0, byteBuffer.size)
            clip?.loop(Clip.LOOP_CONTINUOUSLY)
            clip?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun stop() {
        clip?.stop()
        clip?.close()
        clip = null
    }
}

actual interface AudioPlayer {
    actual fun play(sampleRate: Int, buffer: FloatArray)
    actual fun stop()
}

actual fun createAudioPlayer(): AudioPlayer = DesktopAudioPlayer()
