package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.sort

import app.morphe.patcher.Fingerprint

internal const val COMMENTS_FRAGMENT =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"

/**
 * Where the comments screen writes its sort into the toolbar: handed the reader's sort and the
 * post's suggestion, it writes the suggestion as Reddit spelled it or "Top" where there is none.
 */
internal val toolbarSortFingerprint = Fingerprint(
    definingClass = COMMENTS_FRAGMENT,
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("suggested", "Top"),
)

/** The comments screen's toolbar menu, which opens the sort sheet with the sort to select. */
internal val sortMenuFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment\$d;",
    name = "onMenuItemClick",
)

/** Where the sort sheet builds its entries, the only thing to write " (suggested) ". */
internal val sortSheetEntriesFingerprint = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(" (suggested) "),
)
