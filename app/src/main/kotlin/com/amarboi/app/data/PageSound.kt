package com.amarboi.app.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

/**
 * পাতা উল্টানোর হালকা শব্দ — রানটাইমে তৈরি ~১৬০ মিলিসেকেন্ডের শব্দ
 * (কোনো অডিও ফাইল ছাড়াই, AudioTrack দিয়ে)।
 */
object PageSound {
    fun play(enabled: Boolean) {
        if (!enabled) return
        Thread {
            try {
                val rate = 22050
                val n = (rate * 0.16).toInt()
                val buf = ShortArray(n)
                for (i in 0 until n) {
                    val env = 1f - i.toFloat() / n
                    buf[i] = ((Math.random() * 2 - 1) * env * 0.22 * Short.MAX_VALUE).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(rate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(buf.size * 2)
                    .build()
                track.write(buf, 0, buf.size)
                track.play()
                Thread.sleep(220)
                track.release()
            } catch (_: Exception) {
            }
        }.start()
    }
}
