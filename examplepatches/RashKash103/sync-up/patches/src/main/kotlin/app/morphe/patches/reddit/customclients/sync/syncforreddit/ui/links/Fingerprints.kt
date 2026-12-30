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

internal const val WIKI_SHEET_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/WikiBottomSheetFragment;"

/** `WikiBottomSheetFragment.onErrorResponse`: says "Error loading wiki" and closes the sheet. */
internal val wikiErrorFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/android/volley/VolleyError;"),
    strings = listOf("Error loading wiki"),
    custom = { method, classDef -> classDef.type == WIKI_SHEET_CLASS && method.name == "onErrorResponse" },
)
