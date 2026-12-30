package app.southstar21.patches.youtube.shared

import app.morphe.patcher.Fingerprint

private const val MAIN_ACTIVITY = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

/** MainActivity.onCreate, a real override that keeps its name. */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** MainActivity.onWindowFocusChanged, a real override too. It runs once the main layout is up. */
internal object MainActivityWindowFocusFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onWindowFocusChanged",
    returnType = "V",
    parameters = listOf("Z"),
)

/** SettingsActivity.startActivity, which every row of YouTube's settings with an intent goes through. */
internal object SettingsStartActivityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/settings/SettingsActivity;",
    name = "startActivity",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)
