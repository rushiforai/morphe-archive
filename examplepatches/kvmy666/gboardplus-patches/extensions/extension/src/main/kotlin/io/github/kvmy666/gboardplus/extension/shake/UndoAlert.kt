package io.github.kvmy666.gboardplus.extension.shake

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.selection.GbpUi
import io.github.kvmy666.gboardplus.extension.undo.UndoEngine

/**
 * "Undo delete" confirmation: a dim scrim plus a centered OLED card with Cancel | Undo.
 *
 * Port of the module's `showUndoAlert` (`GboardPlusHook.kt:906-980`). The card only opens
 * when the undo stack is non-empty, the keyboard is visible and its toolbar anchor is still
 * shown. The preview text is rendered on screen and never logged.
 */
object UndoAlert {
    @Volatile
    private var showing = false

    internal fun isShowing(): Boolean = showing

    @JvmStatic
    fun show(context: Context, service: InputMethodService, anchor: View) {
        if (showing) return
        val preview = UndoEngine.lastDeletedPreview() ?: return
        showing = true
        try {
            hapticHeavy(context)

            val dp = context.resources.displayMetrics.density
            val scrim = FrameLayout(context).apply {
                setBackgroundColor(AndroidColor.parseColor("#99000000"))
            }
            val popup = PopupWindow(
                scrim,
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                false,
            ).apply {
                setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
                isClippingEnabled = false
                isOutsideTouchable = true
            }

            fun close() {
                try {
                    popup.dismiss()
                } catch (t: Throwable) {
                    logOnce("dismiss", t)
                }
                showing = false
            }

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = GbpUi.roundRect(GbpUi.ELEVATED, 22f * dp, GbpUi.DIVIDER, (1f * dp).toInt())
                isClickable = true // absorb taps so they don't fall through to the scrim
                val px = (22f * dp).toInt()
                setPadding(px, (18f * dp).toInt(), px, 0)
            }
            card.addView(TextView(context).apply {
                text = "Undo delete"
                setTextColor(GbpUi.TEXT)
                textSize = 17f
                gravity = Gravity.CENTER
                setTypeface(typeface, Typeface.BOLD)
            })
            val snippet = preview.replace("\n", " ").let { if (it.length > 60) it.take(60) + "…" else it }
            card.addView(TextView(context).apply {
                text = "Put back “$snippet”?"
                setTextColor(GbpUi.TEXT_DIM)
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(0, (8f * dp).toInt(), 0, (16f * dp).toInt())
            })
            card.addView(View(context).apply {
                setBackgroundColor(GbpUi.DIVIDER)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (1f * dp).toInt(),
                )
            })

            fun alertBtn(label: String, bold: Boolean, color: Int, onClick: () -> Unit) =
                TextView(context).apply {
                    text = label
                    setTextColor(color)
                    textSize = 16f
                    gravity = Gravity.CENTER
                    if (bold) setTypeface(typeface, Typeface.BOLD)
                    minHeight = (52f * dp).toInt()
                    background = GbpUi.ripple(null, 0f)
                    setOnClickListener {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onClick()
                    }
                }

            val btnRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            btnRow.addView(
                alertBtn("Cancel", false, GbpUi.TEXT_DIM) { close() },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
            )
            btnRow.addView(View(context).apply {
                setBackgroundColor(GbpUi.DIVIDER)
                layoutParams = LinearLayout.LayoutParams(
                    (1f * dp).toInt(),
                    LinearLayout.LayoutParams.MATCH_PARENT,
                )
            })
            btnRow.addView(
                alertBtn("Undo", true, GbpUi.ACCENT) {
                    UndoEngine.undo(service)
                    close()
                },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
            )
            card.addView(btnRow)

            scrim.addView(
                card,
                FrameLayout.LayoutParams(
                    (300f * dp).toInt(),
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER,
                ),
            )
            scrim.setOnClickListener { close() } // tap outside the card = Cancel

            try {
                popup.showAtLocation(anchor, Gravity.CENTER, 0, 0)
            } catch (t: Throwable) {
                showing = false
                logOnce("show", t)
            }
        } catch (t: Throwable) {
            showing = false
            logOnce("build", t)
        }
    }

    /** Strength-scaled heavy click; 100 = device-tuned predefined effect. */
    private fun hapticHeavy(context: Context) {
        val strength = try {
            GbpPrefs.int(context, "vibration_strength").coerceIn(0, 100)
        } catch (t: Throwable) {
            logOnce("prefs", t)
            return
        }
        if (strength == 0) return
        val vibrator = try {
            if (Build.VERSION.SDK_INT >= 31) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (t: Throwable) {
            logOnce("vibrator", t)
            null
        } ?: return
        try {
            when {
                strength >= 100 ->
                    vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
                vibrator.hasAmplitudeControl() -> {
                    val amp = Math.round(strength / 100f * 255f).coerceIn(1, 255)
                    vibrator.vibrate(VibrationEffect.createOneShot(40L, amp))
                }
                else -> {
                    val dur = (40L * strength / 100f).toLong().coerceAtLeast(1L)
                    vibrator.vibrate(VibrationEffect.createOneShot(dur, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            }
        } catch (t: Throwable) {
            logOnce("vibrate", t)
        }
    }

    private fun logOnce(what: String, t: Throwable) {
        GbpLog.once("undoalert:$what:${t.javaClass.name}", "undo alert $what failed: ${t.javaClass.simpleName}")
    }
}
