package app.lowmist.patches.telegramx.misc.extension

import app.morphe.patches.all.misc.extension.activityOnCreateExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch

/**
 * Adds the extension code to the app, and gives it the context of the app.
 */
internal val sharedExtensionPatch = sharedExtensionPatch(
    "extension",
    // A message can arrive while no activity is open, so the context is needed as soon as the app starts.
    // The function works for everything that has onCreate(), and not only for an activity.
    activityOnCreateExtensionHook("/BaseApplication;"),
    // Dialogs need the activity. Setting the context to an activity also does that.
    activityOnCreateExtensionHook("/MainActivity;")
)
