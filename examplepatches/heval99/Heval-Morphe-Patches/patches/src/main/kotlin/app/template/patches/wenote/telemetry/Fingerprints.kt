package app.template.patches.wenote.telemetry

import app.morphe.patcher.Fingerprint

internal const val APP_ACCESS_COUNT_KEY = "SHARED_PREFERENCES_APP_ACCESS_DONE_COUNT"

// The main screen's onCreate starts the a.wenote.me/app_access ping (the install's random unique id
// and its hash) while the saved success count is below a threshold (4 in 6.95); each answered ping
// adds one. MainActivity keeps its name (manifest entry); the preference key is the anchor.
internal object AppAccessGateFingerprint : Fingerprint(
    definingClass = "Lcom/yocto/wenote/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(APP_ACCESS_COUNT_KEY),
)
