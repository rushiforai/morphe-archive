package com.turboready.service

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.turboready.data.AppSettings

/** Krátka vibrácia + pípnutie na konci odpočtu turba. */
object Alerts {
    fun play(ctx: Context, s: AppSettings) {
        if (s.vibrate) runCatching {
            val v: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
                ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (v?.hasVibrator() == true) v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 250, 150, 250), -1))
        }
        if (s.sound) runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            tg.startTone(ToneGenerator.TONE_PROP_ACK, 600)
            Handler(Looper.getMainLooper()).postDelayed({ runCatching { tg.release() } }, 1000)
        }
    }
}
