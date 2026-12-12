package app.morphe.extension.shared.patches

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import app.morphe.extension.shared.patches.flags.ActionTone
import app.morphe.extension.shared.patches.flags.ConfirmRequest
import app.morphe.extension.shared.patches.flags.DialogBody
import app.morphe.extension.shared.patches.flags.DialogSupport
import app.morphe.extension.shared.patches.flags.FlagDialogs
import app.morphe.extension.shared.patches.flags.FlagManagerScreen
import app.morphe.extension.shared.patches.flags.FlagStore
import app.morphe.extension.shared.patches.flags.SettingsEntryHooks

/**
 * Entry points of the Phenotype flag manager patch and the dialog helpers other screens share.
 * Patches call these by JVM name, and bind the `getBound*` ids and the two `Boolean` switches at
 * patch time.
 */
// The patch and other screens reach each function by name; the constant ones are rewritten at
// patch time.
@Suppress("TooManyFunctions", "FunctionOnlyReturningConstant")
object PhenotypeFlagManager {
    const val CUSTOM_FLAGS_KEY = "_morphe_custom_flag_ids"
    const val DOCK_TAB_TOOLKIT = 1
    const val DOCK_TAB_LOGS = 2

    @JvmStatic fun isPatchIncluded(): Boolean = false

    @JvmStatic fun shouldApplyCuratedPresets(): Boolean = false

    /** The `photos_settings_internal` string id, or 0 when not bound at patch time. */
    @JvmStatic fun getBoundInternalStringResId(): Int = 0

    /**
     * The tune icon's drawable id, or 0. Nothing reads it, as the patch rewrites the settings icon
     * itself; it exists so the patch's name lookup finds a method to bind.
     */
    @JvmStatic fun getBoundTuneIconResId(): Int = 0

    /** The `action_bar_container` view id, or 0 when not bound at patch time. */
    @JvmStatic fun getBoundActionBarContainerId(): Int = 0

    @JvmStatic
    fun injectSettingsCardBoth(activity: Activity) = SettingsEntryHooks.onSettingsCreated(activity)

    @JvmStatic
    fun resolveSettingsString(resId: Int): String? = SettingsEntryHooks.resolveString(resId)

    @JvmStatic
    fun hookInternalActivity(activity: Activity) = SettingsEntryHooks.onInternalCreated(activity)

    @JvmStatic
    fun hookAboutActivity(activity: Activity) = SettingsEntryHooks.onAboutCreated(activity)

    @JvmStatic
    fun showFlagManagerDialog(activity: Activity?) {
        if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
            FlagManagerScreen(activity).show()
        }
    }

    @JvmStatic
    fun showCuratedPresetsDialog(activity: Activity, onComplete: Runnable?) =
        FlagDialogs.presets(activity, onComplete)

    /**
     * Clears every override back to the official baseline off the main thread, then runs
     * [onComplete].
     */
    @JvmStatic
    fun resetAllFlags(activity: Activity, onComplete: Runnable?) =
        FlagStore.async({ FlagStore.reset(activity) }) { onComplete?.run() }

    @JvmStatic
    fun setCurrentOpenDialog(dialog: Dialog?) {
        DialogSupport.openDialog = dialog
    }

    @JvmStatic fun getCurrentOpenDialog(): Dialog? = DialogSupport.openDialog

    /** Does nothing: no screen builds the dock this highlighted. Callers reach it by name. */
    @JvmStatic
    @Suppress("UnusedParameter")
    fun updateDockTabState(activity: Activity?, activeTab: Int) {
        // A patch reaches this by name; nothing builds the dock it highlighted.
    }

    @JvmStatic
    fun isLargeScreen(activity: Activity?): Boolean = DialogSupport.isLargeScreen(activity)

    @JvmStatic
    fun applyAdaptiveDialogBounds(dialog: Dialog?, activity: Activity?) =
        DialogSupport.applyAdaptiveBounds(dialog, activity)

    @JvmStatic
    fun getStockDrawable(context: Context?, name: String?, tintColor: Int): Drawable? =
        DialogSupport.stockDrawable(context, name, tintColor)

    /** A plain dialog with [title] around [customView], which callers may keep filling. */
    @JvmStatic
    fun createM3Dialog(activity: Activity, title: String?, customView: View?): Dialog =
        DialogSupport.container(activity, title, customView)

    @JvmStatic
    fun createM3ActionDialog(
        activity: Activity,
        title: String?,
        customView: View?,
        actionText: String?,
        onAction: Runnable?,
    ): Dialog =
        DialogSupport.confirm(
            activity,
            ConfirmRequest(
                title = title,
                actionText = actionText,
                body = DialogBody.ofView(customView),
                onAction = { onAction?.run() },
            ),
        )

    @JvmStatic
    @Suppress("LongParameterList") // the shape existing callers use
    fun createM3MessageDialog(
        activity: Activity,
        title: String?,
        message: CharSequence?,
        actionText: String?,
        onAction: Runnable?,
        tone: ActionTone,
    ): Dialog =
        DialogSupport.confirm(
            activity,
            ConfirmRequest(
                title = title,
                actionText = actionText,
                body = DialogBody.ofText(message),
                tone = tone,
                onAction = { onAction?.run() },
            ),
        )
}
