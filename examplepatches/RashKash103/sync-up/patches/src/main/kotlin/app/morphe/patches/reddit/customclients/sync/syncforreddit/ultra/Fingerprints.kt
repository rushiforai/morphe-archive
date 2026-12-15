package app.morphe.patches.reddit.customclients.sync.syncforreddit.ultra

import app.morphe.patcher.Fingerprint

/**
 * The hint in the search field of Sync's list of painted users, which nothing else writes.
 *
 * <p>The list is `UltraManagePaintSelectionBottomSheet` in Sync's own logging, a searchable
 * selection sheet of every painted name with its colour beside it.
 */
internal val paintsListFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Search user paints"),
)

/** The same, for the list of tagged users. */
internal val tagsListFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Search user tags"),
)
