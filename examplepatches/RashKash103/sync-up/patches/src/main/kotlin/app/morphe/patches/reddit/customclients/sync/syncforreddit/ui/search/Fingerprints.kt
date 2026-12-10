package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.search

import app.morphe.patcher.Fingerprint

private const val SECTIONS = "Lcom/laurencedawson/reddit_sync/ui/"

/**
 * The search panel's results, rebuilt on every keystroke. It is the only thing in the app to log
 * `Subs changed!!!!`, and its `"https://"` is the test that decides between the single
 * *Open link* row and the pair offering a user and a subreddit.
 */
internal val searchResultsFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("Subs changed!!!!", "https://"),
)

/** The search panel's row, which says *Open link* for an address and draws no picture. */
internal val searchRowFingerprint = Fingerprint(
    definingClass = "${SECTIONS}viewholders/sections/search/SearchItemHolder;",
    returnType = "V",
    strings = listOf("Open link"),
)

/** The big button above the results, which says *Search all* or *Search* and a subreddit. */
internal val searchButtonFingerprint = Fingerprint(
    definingClass = "${SECTIONS}sections/concat/SearchOptionsSection\$SearchOptionsHolder;",
    name = "bind",
    returnType = "V",
    parameters = listOf(),
)

private const val SHEET = "${SECTIONS}fragment_dialogs/bottom/SubredditsBottomSheetFragment;"

private const val DRAWER = "${SECTIONS}views/drawer/DrawerEditText;"

/**
 * Where a search is carried out: the button and the keyboard's search key both arrive at one of
 * these four, by Sync's event bus. The names survive because the bus finds them by annotation.
 * The sheet is the panel a phone opens; the drawer's field is the one beside the feed.
 */
internal val sheetSearchFingerprint = Fingerprint(definingClass = SHEET, name = "submitSearch")

internal val sheetSearchAllFingerprint = Fingerprint(definingClass = SHEET, name = "submitSearchAll")

internal val drawerSearchFingerprint = Fingerprint(definingClass = DRAWER, name = "submitSearch")

internal val drawerSearchAllFingerprint = Fingerprint(definingClass = DRAWER, name = "submitSearchAll")
