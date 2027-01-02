package dev.roa.patches.github.misc.extension

import app.morphe.patches.all.misc.extension.activityOnCreateExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch

internal val sharedExtensionPatch = sharedExtensionPatch(
    "extension",
    activityOnCreateExtensionHook("Lcom/github/android/main/MainActivity;"),
    activityOnCreateExtensionHook("Lcom/github/android/settings/SettingsActivity;"),
    activityOnCreateExtensionHook("Lcom/github/android/activities/WebViewActivity;"),
)
