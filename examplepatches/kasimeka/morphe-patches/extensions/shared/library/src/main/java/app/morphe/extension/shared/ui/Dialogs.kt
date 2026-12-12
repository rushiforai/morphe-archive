package app.morphe.extension.shared.ui

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.view.View
import app.morphe.extension.shared.settings.MorpheUiPrimitives

/**
 * Builders for Morphe's dialogs. A plain AlertDialog.Builder(activity) mixes Photos' theme text
 * colours with the framework's dialog background (white text on white in dark mode), so every
 * dialog takes the device's own dialog theme for the current mode and tints its action buttons
 * from Morphe's active palette so they stay legible on dark surfaces.
 */
object Dialogs {
    private const val DISABLED_ALPHA = 0x66
    private const val RGB_MASK = 0x00FFFFFF
    private const val ALPHA_SHIFT = 24

    @JvmStatic
    fun builder(context: Context): AlertDialog.Builder {
        val palette = MorpheUiPrimitives.Theme.get(context)
        return object : AlertDialog.Builder(context, theme(context)) {
            override fun create(): AlertDialog =
                super.create().also { dialog -> attachButtonStyling(dialog, palette) }

            override fun show(): AlertDialog =
                super.show().also { dialog -> styleButtons(dialog, palette) }
        }
    }

    /** The device's dialog theme for the current mode, for pickers built outside [builder]. */
    @JvmStatic
    fun theme(context: Context): Int =
        if (MorpheUiPrimitives.isDarkTheme(context)) {
            android.R.style.Theme_DeviceDefault_Dialog_Alert
        } else {
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        }

    // Styling on decorView attach covers dialogs built with create() + setOnShowListener() without
    // replacing the caller's OnShowListener.
    private fun attachButtonStyling(dialog: AlertDialog, palette: MorpheUiPrimitives.Theme) {
        val decor = dialog.window?.decorView ?: return
        decor.addOnAttachStateChangeListener(
            object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    styleButtons(dialog, palette)
                }

                override fun onViewDetachedFromWindow(v: View) = Unit
            }
        )
    }

    private fun styleButtons(dialog: AlertDialog, palette: MorpheUiPrimitives.Theme) {
        val disabled = (palette.textSecondary and RGB_MASK) or (DISABLED_ALPHA shl ALPHA_SHIFT)
        val states = arrayOf(intArrayOf(-android.R.attr.state_enabled), IntArray(0))
        val positiveColors = ColorStateList(states, intArrayOf(disabled, palette.primary))
        val secondaryColors = ColorStateList(states, intArrayOf(disabled, palette.textSecondary))
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(positiveColors)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(secondaryColors)
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setTextColor(secondaryColors)
    }
}
