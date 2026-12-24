package app.morphe.extension.shared.settings

import android.app.Activity
import android.widget.Toast
import app.morphe.extension.shared.patches.DeviceSpoofHelper
import app.morphe.extension.shared.patches.FloatingTabBarHelper
import app.morphe.extension.shared.patches.LocalCreationDownloader
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.ui.Dialogs

/** A choice in a single-choice settings dialog: the stored id, and how the dialog names it. */
private data class Choice(val id: String, val label: String)

private val BACKUP_PROFILES =
    listOf(
        Choice(
            DeviceSpoofHelper.PROFILE_AUTO,
            "Automatic: Pixel XL for Original quality, Pixel 5 for Storage saver",
        ),
        Choice(DeviceSpoofHelper.PROFILE_PIXEL_XL, "Pixel XL: unlimited Original quality"),
        Choice(DeviceSpoofHelper.PROFILE_PIXEL_5, "Pixel 5: unlimited Storage saver"),
        Choice(DeviceSpoofHelper.PROFILE_ORIGINAL, "This device: no spoofing"),
    )

private val NAVIGATION_BAR_STYLES =
    listOf(
        Choice(FloatingTabBarHelper.MODE_STOCK, "Labels on every tab"),
        Choice(FloatingTabBarHelper.MODE_COMPACT, "Label on the selected tab only"),
        Choice(FloatingTabBarHelper.MODE_ICON_ONLY, "Icons only"),
    )

private const val RESET = "Reset"

/** The settings screen's dialogs, all plain platform dialogs. */
internal object SettingsDialogs {
    fun backupProfile(activity: Activity, onChanged: Runnable) {
        val current = DeviceSpoofHelper.getSelectedProfile()
        choose(activity, "Backup profile", BACKUP_PROFILES, current) { picked ->
            if (picked != current) {
                DeviceSpoofHelper.setProfile(activity, picked)
                onChanged.run()
                Toast.makeText(
                        activity,
                        "Restarting Photos to apply the profile",
                        Toast.LENGTH_SHORT,
                    )
                    .show()
                DeviceSpoofHelper.restartApp(activity)
            }
        }
    }

    fun navigationBar(activity: Activity, onChanged: Runnable) {
        val current = FloatingTabBarHelper.getCurrentMode(activity)
        choose(activity, "Navigation bar", NAVIGATION_BAR_STYLES, current) { picked ->
            FloatingTabBarHelper.setBarMode(activity, picked)
            onChanged.run()
        }
    }

    fun resetFlags(activity: Activity) =
        confirm(
            activity,
            "Reset feature flags?",
            "Every override is cleared. Restart Photos to apply.",
            RESET,
        ) {
            PhenotypeFlagManager.resetAllFlags(activity) {
                Toast.makeText(activity, "Flags reset. Restart Photos to apply.", Toast.LENGTH_LONG)
                    .show()
            }
        }

    fun resetSavedCreations(activity: Activity) =
        confirm(
            activity,
            "Reset saved creations?",
            "Made for you cards show Save again. Saved files are kept.",
            RESET,
        ) {
            LocalCreationDownloader.clearMfySavedRegistry(activity)
        }

    fun resetSavedStories(activity: Activity) =
        confirm(
            activity,
            "Reset saved stories?",
            "Stories and memories show Save again. Saved files are kept.",
            RESET,
        ) {
            LocalCreationDownloader.clearStorySavedRegistry(activity)
        }

    private fun choose(
        activity: Activity,
        title: String,
        choices: List<Choice>,
        current: String,
        onPicked: (String) -> Unit,
    ) {
        val checked = choices.indexOfFirst { it.id.equals(current, ignoreCase = true) }
        Dialogs.builder(activity)
            .setTitle(title)
            .setSingleChoiceItems(choices.map(Choice::label).toTypedArray(), checked) {
                dialog,
                which ->
                dialog.dismiss()
                onPicked(choices[which].id)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun confirm(
        activity: Activity,
        title: String,
        message: String,
        action: String,
        onConfirm: () -> Unit,
    ) {
        Dialogs.builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(action) { _, _ -> onConfirm() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
