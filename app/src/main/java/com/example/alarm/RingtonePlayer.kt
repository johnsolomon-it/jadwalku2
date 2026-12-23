package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.data.RingtoneType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pemutar nada dering asli Android yang meniru sintesis Web Audio API dari JadwalKu HTML:
 * - classic: [587, 880] Hz sine
 * - chime:   [523, 659, 784] Hz sine
 * - pulse:   [440, 440, 587] Hz square
 * - device:  memutar file audio lokal yang dipilih pengguna lewat MediaPlayer
 */
class RingtonePlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    fun play(
        type: RingtoneType,
        audioPath: String,
        onError: (String) -> Unit = {}
    ) {
        stop()
        if (type == RingtoneType.DEVICE && audioPath.isNotBlank()) {
            val file = File(audioPath)
            if (!file.exists()) {
                onError("Gagal memutar audio device")
                return
            }
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    setOnCompletionListener { releaseMediaPlayer() }
                    setOnErrorListener { _, _, _ ->
                        releaseMediaPlayer()
                        onError("Gagal memutar audio device")
                        true
                    }
                    prepare()
                    start()
                }
            } catch (_: Exception) {
                releaseMediaPlayer()
                onError("Gagal memutar audio device")
            }
            return
        }

        val freqs = when (type) {
            RingtoneType.CHIME -> listOf(523.0, 659.0, 784.0)
            RingtoneType.PULSE -> listOf(440.0, 440.0, 587.0)
            RingtoneType.CLASSIC, RingtoneType.DEVICE -> listOf(587.0, 880.0)
        }
        val useSquare = type == RingtoneType.PULSE

        synthJob = scope.launch {
            try {
                playSynthesizedTones(freqs, useSquare)
            } catch (_: Exception) {
                onError("Audio tidak tersedia")
            }
        }
    }

    private fun playSynthesizedTones(freqs: List<Double>, square: Boolean) {
        val sampleRate = 44100
        val noteDurationSec = 0.16
        val samplesPerNote = (sampleRate * noteDurationSec).toInt()
        val totalSamples = samplesPerNote * freqs.size
        val pcm = ShortArray(totalSamples)

        freqs.forEachIndexed { noteIdx, freq ->
            val offset = noteIdx * samplesPerNote
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / sampleRate
                val rawWave = sin(2.0 * PI * freq * t)
                val wave = if (square) if (rawWave >= 0.0) 1.0 else -1.0 else rawWave
                // Exponential decay matching Web Audio gain envelope
                val envelope = 0.25 * exp(-28.0 * t)
                val sample = (wave * envelope * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[offset + i] = sample.toShort()
            }
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((noteDurationSec * freqs.size * 1000).toLong() + 80L)
        } finally {
            try {
                track.stop()
            } catch (_: Exception) {
            }
            track.release()
        }
    }

    fun stop() {
        synthJob?.cancel()
        synthJob = null
        releaseMediaPlayer()
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
            } catch (_: Exception) {
            }
            try {
                it.release()
            } catch (_: Exception) {
            }
        }
        mediaPlayer = null
    }
}
