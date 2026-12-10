package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.feedback

import app.morphe.patcher.Fingerprint

/** Where Sync shows its sheets from. Every one of them is handed a fragment manager. */
internal const val SHEET_HELPER_CLASS = "Ls9/g;"

internal const val FRAGMENT_MANAGER = "Landroidx/fragment/app/FragmentManager;"

/** The post menu, after its rows exist and after it has finished hiding the ones it hides. */
internal val postMenuBuiltFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/PostMoreBottomSheetFragment;",
    name = "o2",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

internal const val SELECTION_OPTION_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/" +
            "AbstractSelectionDialogBottomSheet${'$'}h;"

/**
 * Where the selection sheet answers a tapped row.
 *
 * <p>This is the same method `Offer reasons when reporting` hooks, and both inject at the top.
 * Whichever lands second is simply asked first, and each declines a row that is not its own —
 * which is why no two of our lists may ever offer the same words.
 */
internal val rowChosenFingerprint = Fingerprint(
    definingClass = "Lt9/z1;",
    name = "r0",
    parameters = listOf(SELECTION_OPTION_CLASS),
    returnType = "V",
)

/** The sheet's own heading, which says "Report reasons" and is wrong while ours is up. */
internal val sheetTitleFingerprint = Fingerprint(
    definingClass = "Lt9/z1;",
    name = "getTitle",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
)

/**
 * Where a comment's own menu puts its entries together.
 *
 * <p>Found by an entry the menu always declares rather than by the class, which has no name of
 * its own left. *View filtered comment* is written in exactly one method of the whole app.
 *
 * <p>Note that this menu is a list and not a layout: its entries are objects handed to the
 * sheet, so an entry of ours is registered the way Sync registers its own and a tap on it comes
 * back through the method below rather than through a listener.
 */
internal val commentMenuBuiltFingerprint = Fingerprint(
    parameters = emptyList(),
    returnType = "V",
    strings = listOf("View filtered comment"),
)

/**
 * The subreddit's own menu, found by its heading, which it is the only thing to write.
 *
 * <p>This is the way in from a feed: the problems a reader meets there — a banner that is wrong,
 * posts laid out oddly, a lost place — have no post to open a menu on.
 */
internal val subredditMenuFingerprint = Fingerprint(
    name = "getTitle",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("Subreddit options"),
)

internal const val SELECTION_SHEET_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/" +
            "AbstractSelectionDialogBottomSheet;"

/**
 * Where a selection sheet is built, which ends by asking itself for its entries.
 *
 * <p>This is the base of all of them, which is why what is injected here is guarded on being
 * the comment menu: the sheet this bundle's own list is drawn in is one of these too, and a
 * *Report a Sync problem* entry inside the list of things to report would be absurd.
 *
 * <p>Hooked here rather than at the end of the comment menu's own entry building, which looks
 * like the obvious place and is not: that method holds a single `return-void` shared with its
 * own catch handler, and the `goto` that ends the ordinary path jumps straight to it — so a
 * call placed in front of that return is reached only when Sync's own building has thrown.
 * Verified by reading the patched dex rather than by reasoning about it.
 */
internal val sheetBuiltFingerprint = Fingerprint(
    definingClass = SELECTION_SHEET_CLASS,
    name = "o2",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)
