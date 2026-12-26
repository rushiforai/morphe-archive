package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.links

import app.morphe.patcher.Fingerprint

/** `LinkHelper.X`: opens an address outside Sync with a bare `ACTION_VIEW`. */
internal val viewOutsideFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("Opening link externally: "),
)

/** `LinkHelper.W`: opens an address in a Custom Tab. */
internal val openInCustomTabFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("com.google.android.apps.chrome.EXTRA_OPEN_NEW_INCOGNITO_TAB"),
)
