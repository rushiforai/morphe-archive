package app.bettercord.diag

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer

/**
 * BettercordVoiceDsp: opt-in Beta voice preset & EQ profile controller.
 * Stores active preset/pitch parameters and attaches lightweight Equalizer/BassBoost
 * effects when a valid Android audio session ID is supplied.
 *
 * NOTE: Live microphone PCM pitch-shifting inside WebRTC requires a native
 * AudioDeviceModule hook in libwebrtc; this helper cleanly manages preset state
 * and Android AudioEffect profiles without crashing or faking mic capture.
 */
object BettercordVoiceDsp {
    private const val PREFS_NAME = "bettercord_voice_dsp"
    private const val KEY_PRESET = "preset"
    private const val KEY_PITCH = "pitch"
    private const val KEY_ENABLED = "enabled"

    private var eq: Equalizer? = null
    private var bass: BassBoost? = null

    fun setConfig(context: Context, enabled: Boolean, preset: String, pitch: Double) {
        val safePitch = Math.max(0.5, Math.min(1.8, pitch))
        val safePreset = when (preset) {
            "deep", "chipmunk", "robot", "radio", "studio" -> preset
            else -> "off"
        }
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putString(KEY_PRESET, safePreset)
                .putFloat(KEY_PITCH, safePitch.toFloat())
                .apply()
        } catch (_: Throwable) {
        }
        if (!enabled || safePreset == "off") {
            release()
        }
    }

    fun getPreset(context: Context): String {
        return try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_PRESET, "off") ?: "off"
        } catch (_: Throwable) {
            "off"
        }
    }

    fun getPitch(context: Context): Float {
        return try {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getFloat(KEY_PITCH, 1.0f)
            Math.max(0.5f, Math.min(1.8f, raw))
        } catch (_: Throwable) {
            1.0f
        }
    }

    fun applyToSession(context: Context, sessionId: Int): Boolean {
        if (sessionId <= 0) return false
        val preset = getPreset(context)
        if (preset == "off") {
            release()
            return false
        }
        return try {
            release()
            val equalizer = Equalizer(0, sessionId)
            val bands = equalizer.numberOfBands.toInt()
            val range = equalizer.bandLevelRange
            val minDb = range[0].toInt()
            val maxDb = range[1].toInt()
            for (i in 0 until bands) {
                val frac = if (bands > 1) i.toDouble() / (bands - 1).toDouble() else 0.5
                val target = when (preset) {
                    "deep" -> if (frac < 0.35) maxDb / 2 else minDb / 3
                    "chipmunk" -> if (frac > 0.65) maxDb / 2 else minDb / 3
                    "radio" -> if (frac in 0.25..0.75) maxDb / 2 else minDb / 2
                    "robot" -> if (i % 2 == 0) maxDb / 2 else minDb / 2
                    "studio" -> if (frac < 0.2 || frac > 0.8) maxDb / 3 else 0
                    else -> 0
                }
                val clamped = Math.max(minDb, Math.min(maxDb, target))
                equalizer.setBandLevel(i.toShort(), clamped.toShort())
            }
            equalizer.enabled = true
            eq = equalizer

            if (preset == "deep" || preset == "studio") {
                val bb = BassBoost(0, sessionId)
                if (bb.strengthSupported) {
                    bb.setStrength(if (preset == "deep") 600.toShort() else 300.toShort())
                    bb.enabled = true
                    bass = bb
                } else {
                    bb.release()
                }
            }
            true
        } catch (_: Throwable) {
            release()
            false
        }
    }

    fun release() {
        try {
            eq?.release()
        } catch (_: Throwable) {
        }
        eq = null
        try {
            bass?.release()
        } catch (_: Throwable) {
        }
        bass = null
    }
}
