package app.morphe.extension.shared.patches.flags

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.ui.Dialogs

/** Dialog and window helpers shared by Morphe's screens. */
internal object DialogSupport {
    private const val LARGE_SCREEN_DP = 600
    private const val FALLBACK_ERROR_COLOR = 0xFFB3261E.toInt()

    /** The full-screen Morphe dialog showing now, if any. */
    @Volatile var openDialog: Dialog? = null

    fun isLargeScreen(activity: Activity?): Boolean =
        activity != null &&
            (activity.resources.configuration.smallestScreenWidthDp >= LARGE_SCREEN_DP ||
                Utils.isTablet())

    /** Sizes [dialog]'s window to a centred panel that suits the screen. */
    fun applyAdaptiveBounds(dialog: Dialog?, activity: Activity?) {
        val window = dialog?.window ?: return
        if (activity == null) {
            return
        }
        val metrics = activity.resources.displayMetrics
        val landscape =
            activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val screenClass =
            when {
                !isLargeScreen(activity) -> ScreenClass.COMPACT
                landscape -> ScreenClass.LARGE_LANDSCAPE
                else -> ScreenClass.LARGE_PORTRAIT
            }
        val size =
            screenClass.windowSize(
                ScreenSize(metrics.widthPixels, metrics.heightPixels, metrics.density)
            )
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.setLayout(size.width, size.height)
        window.setGravity(Gravity.CENTER)
    }

    /** One of Photos' own drawables by resource name, tinted; null when Photos lacks it. */
    fun stockDrawable(context: Context?, name: String?, tint: Int): Drawable? {
        if (context == null || name == null) {
            return null
        }
        return runCatching {
                // The name changes between Photos versions, so it is looked up rather than bound.
                @Suppress("DiscouragedApi")
                val id = context.resources.getIdentifier(name, "drawable", context.packageName)
                id.takeIf { it != 0 }
                    ?.let { context.getDrawable(it) }
                    ?.mutate()
                    ?.apply { setTint(tint) }
            }
            .onFailure { Logger.printException({ "Could not load stock drawable $name" }, it) }
            .getOrNull()
    }

    /** A plain dialog with [title] around [content], closed with Back or a tap outside. */
    fun container(activity: Activity, title: String?, content: View?): Dialog =
        Dialogs.builder(activity).setTitle(title).setView(content).create()

    /** A Cancel / action dialog for [request]. */
    fun confirm(activity: Activity, request: ConfirmRequest): AlertDialog {
        val builder =
            Dialogs.builder(activity)
                .setTitle(request.title)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(request.actionText) { _, _ -> request.onAction() }
        val dialog =
            when (val body = request.body) {
                is DialogBody.Custom -> builder.setView(body.view)
                is DialogBody.Message -> builder.setMessage(body.text)
                DialogBody.Empty -> builder
            }.create()
        when (request.tone) {
            ActionTone.NORMAL -> Unit
            ActionTone.DESTRUCTIVE ->
                dialog.setOnShowListener {
                    dialog
                        .getButton(AlertDialog.BUTTON_POSITIVE)
                        ?.setTextColor(errorColor(activity))
                }
        }
        return dialog
    }

    private fun errorColor(activity: Activity): Int {
        val value = TypedValue()
        val resolved = activity.theme.resolveAttribute(android.R.attr.colorError, value, true)
        return if (resolved) value.data else FALLBACK_ERROR_COLOR
    }
}

/** What a dialog shows between its title and its buttons. */
internal sealed interface DialogBody {
    data class Custom(val view: View) : DialogBody

    data class Message(val text: CharSequence) : DialogBody

    data object Empty : DialogBody

    companion object {
        fun ofView(view: View?): DialogBody = view?.let { Custom(it) } ?: Empty

        fun ofText(text: CharSequence?): DialogBody = text?.let { Message(it) } ?: Empty
    }
}

/** A Cancel / action dialog: [onAction] runs when [actionText] is tapped. */
internal data class ConfirmRequest(
    val title: String?,
    val actionText: String?,
    val body: DialogBody,
    val tone: ActionTone = ActionTone.NORMAL,
    val onAction: () -> Unit,
)
