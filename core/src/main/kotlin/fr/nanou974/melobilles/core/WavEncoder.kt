package fr.nanou974.melobilles.core

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Encode des échantillons 16 bits mono dans un fichier WAV (en mémoire). */
object WavEncoder {
    fun encode(samples: ShortArray, sampleRate: Int = ToneSynth.SAMPLE_RATE): ByteArray {
        val dataSize = samples.size * 2
        val buffer = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(36 + dataSize)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(16)
        buffer.putShort(1) // PCM
        buffer.putShort(1) // mono
        buffer.putInt(sampleRate)
        buffer.putInt(sampleRate * 2)
        buffer.putShort(2)
        buffer.putShort(16)
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(dataSize)
        for (s in samples) buffer.putShort(s)
        return buffer.array()
    }
}
