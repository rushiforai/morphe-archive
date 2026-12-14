package app.fifix.audio

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.lang.ref.WeakReference

/**
 * Tracks Discord's dedicated voice-message MediaPlayer (`AudioPlayerManager`) and reads Fifix's voice playback
 * settings so voice messages can play at custom speed (1.0x-2.0x) without altering video players (`MediaView`).
 * Only Java/Android APIs are used here so obfuscated host symbols never leak into extension DEX.
 */
object VoiceSpeed {
    private const val PREFS = "fifix-settings.json"
    private const val MAX_PREFS = 4 * 1024 * 1024
    private const val KEY = "voicePlayback"
    private const val SPEED_KEY = "voicePlaybackSpeed"

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var voicePlayerRef: WeakReference<Any>? = null

    @Volatile
    private var modified = false

    @JvmStatic
    fun registerContext(context: Context?) {
        if (context != null) {
            appContext = context.applicationContext ?: context
        }
    }

    @JvmStatic
    fun registerVoicePlayer(player: Any?) {
        if (player != null && voicePlayerRef?.get() !== player) {
            voicePlayerRef = WeakReference(player)
        }
    }

    /**
     * Returns the speed to apply for [player], or `-1.0f` to leave the player untouched.
     * Non-voice players always receive `-1.0f`; disabling the feature emits `1.0f` once to reset the voice player.
     */
    @JvmStatic
    fun speedFor(player: Any?): Float {
        if (player == null || voicePlayerRef?.get() !== player) return -1.0f
        val speed = readTargetSpeed()
        if (speed <= 0.0f) {
            if (!modified) return -1.0f
            modified = false
            return 1.0f
        }
        modified = true
        return speed
    }

    private fun readTargetSpeed(): Float = try {
        val context = appContext
        val file = if (context == null) null else File(context.filesDir, PREFS)
        if (file == null || !file.isFile || file.length() > MAX_PREFS) -1.0f
        else {
            val text = String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8)
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "CAST_NEVER_SUCCEEDS")
            val raw = text as java.lang.String
            if (raw.indexOf("\"$KEY\":true") < 0) -1.0f
            else {
                val obj = JSONObject(text)
                if (!obj.optBoolean(KEY, false)) -1.0f
                else {
                    val rawVal = obj.opt(SPEED_KEY)
                    val parsed = if (rawVal is Number) rawVal.toFloat()
                    else if (rawVal is String) try { java.lang.Float.parseFloat(rawVal) } catch (_: Throwable) { 1.5f }
                    else 1.5f
                    if (!java.lang.Float.isFinite(parsed) || parsed < 0.5f || parsed > 3.0f) 1.5f else parsed
                }
            }
        }
    } catch (_: Throwable) { -1.0f }
}
