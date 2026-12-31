package io.github.kvmy666.gboardplus.extension.trackpad

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs

/**
 * Process-wide trackpad state shared by the toolbar build and the lifecycle hooks.
 *
 * The toolbar is rebuilt on every `setInputView`, so the controller itself cannot be the
 * carrier of state: the selection anchor, the select-mode toggle and the multi-line flag
 * live here and are copied into each new controller. This is the module's `selAnchor` /
 * `selectModeOn` / `editorIsMultiLine` / `trackpad` static set (`GboardPlusHook.kt:156-171`).
 */
object TrackpadState {
    /** True when the current field was opened with TYPE_TEXT_FLAG_MULTI_LINE. */
    @Volatile
    var isMultiLine: Boolean = false

    /** The select-mode toggle; the toolbar button is its state readout. */
    @Volatile
    var selectModeOn: Boolean = false

    /** The fixed selection end carried between gestures; -1 = none. */
    @Volatile
    var selAnchor: Int = -1

    /** The controller of the most recently built toolbar, for the lifecycle hooks. */
    @Volatile
    var controller: TrackpadController? = null
}

/**
 * Strength-scaled vibrator for the trackpad, ported from the module's haptic helpers
 * (`GboardPlusHook.kt:1300-1355`).
 *
 * At 100% it fires the device-tuned predefined effect (the exact original feel); below
 * 100% it scales the amplitude where the vibrator supports it, else the duration. 0% is
 * silent. [trackpad_haptics_enabled][GbpPrefs] gates every call; the values are captured
 * when the toolbar is built, the same lifetime as the controller that owns them.
 *
 * Every failure is logged once and swallowed: a missing vibrator must never reach the
 * host keyboard.
 */
class TrackpadHapticsImpl(context: Context) : TrackpadHaptics {
    private val appContext = context.applicationContext ?: context
    private val enabled: Boolean = GbpPrefs.bool(context, "trackpad_haptics_enabled")
    private val strength: Int = GbpPrefs.int(context, "vibration_strength").coerceIn(0, 100)

    private var vibrator: Vibrator? = null
    private var lastTickMs = 0L

    override fun grab() {
        if (!enabled) return
        effect(VibrationEffect.EFFECT_HEAVY_CLICK, 40L)
    }

    override fun tick() {
        if (!enabled) return
        val now = SystemClock.uptimeMillis()
        if (now - lastTickMs < 14L) return
        lastTickMs = now
        effect(VibrationEffect.EFFECT_TICK, 12L)
    }

    override fun boundary() {
        if (!enabled) return
        effect(VibrationEffect.EFFECT_DOUBLE_CLICK, 60L)
    }

    private fun effect(predefined: Int, baseDurationMs: Long) {
        if (strength == 0) return
        val vibrator = vibrator() ?: return
        try {
            when {
                strength >= 100 -> vibrator.vibrate(VibrationEffect.createPredefined(predefined))
                vibrator.hasAmplitudeControl() -> {
                    val amplitude = Math.round(strength / 100f * 255f).coerceIn(1, 255)
                    vibrator.vibrate(VibrationEffect.createOneShot(baseDurationMs, amplitude))
                }
                else -> {
                    val duration = (baseDurationMs * strength / 100f).toLong().coerceAtLeast(1L)
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                }
            }
        } catch (t: Throwable) {
            GbpLog.once(
                "trackpad:haptic:${t.javaClass.name}",
                "trackpad haptic failed: ${t.javaClass.simpleName}",
            )
        }
    }

    private fun vibrator(): Vibrator? {
        vibrator?.let { return it }
        val resolved = try {
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (t: Throwable) {
            GbpLog.once(
                "trackpad:vibrator:${t.javaClass.name}",
                "trackpad vibrator lookup failed: ${t.javaClass.simpleName}",
            )
            null
        }
        vibrator = resolved
        return resolved
    }
}
