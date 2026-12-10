package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.report

import app.morphe.patcher.Fingerprint

/** The post overflow sheet, where tapping Report opens Sync's empty box. */
internal val postMoreSheetFingerprint = Fingerprint(
    name = "onItemClicked",
    custom = { _, classDef -> classDef.sourceFile == "PostMoreBottomSheetFragment.java" },
)

internal const val SELECTION_OPTION_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/" +
            "AbstractSelectionDialogBottomSheet${'$'}h;"

/**
 * Where Sync's own reason sheet answers a tapped row. It is the moderator tools' sheet, so our
 * own rows are taken out of its way before it ever sees them.
 */
internal val reasonChosenFingerprint = Fingerprint(
    definingClass = "Lt9/z1;",
    name = "r0",
    parameters = listOf(SELECTION_OPTION_CLASS),
    returnType = "V",
)
