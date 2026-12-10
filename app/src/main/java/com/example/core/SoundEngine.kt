package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class WaveType { SINE, SAWTOOTH, TRIANGLE }
enum class SfxKind { OK, NO, SOFT, WIN }

class SoundEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var soundEnabled: Boolean = true

    fun beep(
        freq: Double,
        durationSec: Double = 0.12,
        wave: WaveType = WaveType.SINE,
        volume: Float = 0.22f,
    ) {
        if (!soundEnabled) return
        scope.launch {
            playTone(freq, durationSec, wave, volume)
        }
    }

    fun sfx(kind: SfxKind) {
        if (!soundEnabled) return
        when (kind) {
            SfxKind.OK -> scope.launch {
                playTone(660.0, 0.10, WaveType.SINE, 0.22f)
                delay(90)
                playTone(880.0, 0.14, WaveType.SINE, 0.22f)
            }
            SfxKind.NO -> beep(160.0, 0.30, WaveType.SAWTOOTH, 0.24f)
            SfxKind.SOFT -> beep(300.0, 0.12, WaveType.TRIANGLE, 0.20f)
            SfxKind.WIN -> scope.launch {
                val notes = listOf(523.0, 659.0, 784.0, 1046.0)
                notes.forEachIndexed { idx, freq ->
                    launch {
                        delay(idx * 120L)
                        playTone(freq, 0.18, WaveType.SINE, 0.22f)
                    }
                }
            }
        }
    }

    fun vibrate() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(60L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(60L)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun playTone(freq: Double, durationSec: Double, wave: WaveType, volume: Float) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val phase = (t * freq) % 1.0
                val raw = when (wave) {
                    WaveType.SINE -> sin(2.0 * PI * phase)
                    WaveType.SAWTOOTH -> 2.0 * phase - 1.0
                    WaveType.TRIANGLE -> 4.0 * kotlin.math.abs(phase - 0.5) - 1.0
                }
                val env = exp(-5.0 * (i.toDouble() / count))
                val sample = (raw * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                samples[i] = sample.toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((durationSec * 1000).toLong() + 40L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
        }
    }
}
