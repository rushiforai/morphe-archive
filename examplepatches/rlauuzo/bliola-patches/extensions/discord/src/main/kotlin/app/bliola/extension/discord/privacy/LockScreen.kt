// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("DEPRECATION")

package app.bliola.extension.discord.privacy

import android.app.Activity
import android.app.Dialog
import android.app.Fragment
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import app.bliola.extension.discord.settings.BLURPLE
import app.bliola.extension.discord.settings.Theme
import app.bliola.extension.discord.settings.fill
import app.bliola.extension.discord.settings.isNight
import kotlin.math.roundToInt

/**
 * Covers the activity it is added to and asks for the phone's screen lock, until it is removed. Android gives a
 * fragment its answer without a change to the activity, also when it remade both while it asked.
 */
class LockScreen : Fragment() {
    private lateinit var chats: View
    private lateinit var cover: Dialog
    private var answered = false

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        chats = activity.findViewById(android.R.id.content)
        // The activity's window can show a frame before the dialog's.
        chats.alpha = 0f
        cover = Cover(activity, Theme.of(emptyList(), isNight()))
        cover.show()
        shown += this
    }

    // The answer arrives before the activity resumes. Asking again after a refusal would never let the user leave.
    override fun onResume() {
        super.onResume()
        if (answered) answered = false else ask()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        answered = true
        if (resultCode == Activity.RESULT_OK) unlock(activity)
    }

    override fun onDestroy() {
        shown -= this
        chats.alpha = 1f
        cover.dismiss()
        super.onDestroy()
    }

    /** Android asks on a screen of its own, which takes a fingerprint or face too and needs no permission. */
    private fun ask() {
        val screen = activity.getSystemService(KeyguardManager::class.java)
            .createConfirmDeviceCredentialIntent("Unlock Discord", null)
        val asking = screen != null && runCatching { startActivityForResult(screen, 0) }.isSuccess
        // Without a screen lock, or a screen that asks for it, nothing could ever unlock the chats.
        if (!asking) unlock(activity)
    }

    private inner class Cover(private val locked: Activity, theme: Theme) : Dialog(locked, theme.style) {
        init {
            setContentView(content(context, theme))
            window!!.fill(theme)
        }

        // Back and Escape end here.
        override fun cancel() {
            locked.moveTaskToBack(true)
        }
    }

    companion object {
        private val shown = mutableSetOf<LockScreen>()
        private val main = Handler(Looper.getMainLooper())

        /** Call it as a dialog of the app opens, which Android puts above the lock screens shown before it. */
        internal fun raise() {
            val raise = Message.obtain(main) {
                shown.forEach { screen ->
                    screen.cover.dismiss()
                    screen.cover.show()
                }
            }
            // Runs once the dialog is open but, unlike an ordinary message, before its first frame.
            raise.isAsynchronous = true
            main.sendMessage(raise)
        }
    }

    private fun content(context: Context, theme: Theme) = LinearLayout(context).apply {
        fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        addView(TextView(context).apply {
            text = "Discord is locked"
            textSize = 18f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(theme.text.toInt())
        }, WRAP_CONTENT, WRAP_CONTENT)
        addView(Button(context).apply {
            text = "Unlock"
            textSize = 15f
            isAllCaps = false
            setTextColor(Color.WHITE)
            stateListAnimator = null
            background = RippleDrawable(ColorStateList.valueOf(theme.press.toInt()), GradientDrawable().apply {
                setColor(BLURPLE)
                cornerRadius = dp(14).toFloat()
            }, null)
            setOnClickListener { ask() }
        }, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { topMargin = dp(16) })
    }
}
