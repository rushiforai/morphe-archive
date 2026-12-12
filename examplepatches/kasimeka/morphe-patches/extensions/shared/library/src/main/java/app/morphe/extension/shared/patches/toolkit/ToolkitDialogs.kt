package app.morphe.extension.shared.patches.toolkit

import android.app.Activity
import app.morphe.extension.shared.ui.Dialogs

/** The toolkit's small standalone dialogs: confirm, and choose between two actions. */
internal object ToolkitDialogs {
    @JvmStatic
    fun confirm(
        activity: Activity,
        title: String,
        message: String,
        confirmLabel: String,
        onConfirm: Runnable,
    ) {
        Dialogs.builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(confirmLabel) { _, _ -> onConfirm.run() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    /** Asks [title] with two ways forward and a cancel. */
    @JvmStatic
    @Suppress("LongParameterList") // the two actions each come with a label and a callback
    fun dualAction(
        activity: Activity,
        title: String,
        message: String,
        primaryLabel: String,
        onPrimary: Runnable,
        secondaryLabel: String,
        onSecondary: Runnable,
    ) {
        Dialogs.builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(primaryLabel) { _, _ -> onPrimary.run() }
            .setNeutralButton(secondaryLabel) { _, _ -> onSecondary.run() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
