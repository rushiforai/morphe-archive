package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.profile

import app.morphe.patcher.Fingerprint

internal const val PROFILE_CHIP_GROUP_CLASS =
    "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/chip_groups/ProfileChipGroup;"

internal const val CHIP_GROUP_CLASS =
    "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/chip_groups/AbstractChipGroup;"

/**
 * Where a profile's chip row is dressed, which is both when the profile is opened and whenever
 * what it is showing changes.
 *
 * <p>Its three parameters are the feed, the sort, and the span the sort covers — established by
 * reading `AbstractChipGroup.z`, which hands the second and third to `t7.i0.a`, and that method
 * matches its <em>second</em> against `Hour`, `Day`, `Week` and `Month`. So the first of the two
 * is the sort and the other is the span, whatever the app's own log line beside them says: it
 * prints them as `ACCESS:` and `SORT:`, which is simply wrong and cost a round to disbelieve.
 *
 * <p>The first names the feed, as `user###Overview###<name>###null`, and `ProfileChipGroup` uses
 * it for the section chip's own words.
 */
internal val profileChipsDressedFingerprint = Fingerprint(
    definingClass = PROFILE_CHIP_GROUP_CLASS,
    name = "y",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

/**
 * Where any chip row writes its sort chip, which is the one place every change of sort on every
 * feed goes through.
 *
 * <p>Hooked as well as the method above because a sort being changed does not always dress the
 * row again, and the chip has to stop claiming that anything is merged in the moment the
 * listing stops being ordered by time. This is the base of every chip row there is, so what is
 * injected here is handed the row and asks whether it is one it has been told about.
 */
internal const val SORT_SHEET_CLASS = "Lt9/o2;"

internal const val SELECTION_OPTION_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/" +
            "AbstractSelectionDialogBottomSheet${'$'}h;"

/**
 * Where the sort sheet is told which of its rows was tapped.
 *
 * <p>The sheet itself is one of Sync's selection sheets — `AbstractChipGroup.onSort` shows it
 * through the same reflective helper every other one goes through — so a tap can be answered
 * before Sync acts on it, exactly as the report list does. It is shared by subreddits, search
 * and profiles alike, which is why what is injected asks the sheet's own window what it is
 * looking at rather than assuming.
 *
 * <p>Found by the heading it is the only thing to write, rather than by a name the minifier
 * chose.
 */
internal val sortChosenFingerprint = Fingerprint(
    definingClass = SORT_SHEET_CLASS,
    name = "r0",
    parameters = listOf(SELECTION_OPTION_CLASS),
    returnType = "V",
)

/** The heading the sort sheet draws, which is how the class above is confirmed to be it. */
internal val sortSheetTitleFingerprint = Fingerprint(
    definingClass = SORT_SHEET_CLASS,
    strings = listOf("Profile sort"),
)

internal val chipSortWrittenFingerprint = Fingerprint(
    definingClass = CHIP_GROUP_CLASS,
    name = "z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)
