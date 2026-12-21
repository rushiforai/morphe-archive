package app.template.patches.aquamail.links

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_AQUAMAIL
import app.template.patches.shared.addInstructionsChecked

internal const val LINK_CLEANER = "Lapp/template/extension/aquamail/LinkCleaner;"

@Suppress("unused")
val cleanTrackingLinksPatch = bytecodePatch(
    name = "Clean tracking links",
    description = "Removes tracking parameters from links you open in emails."
) {
    compatibleWith(COMPATIBILITY_AQUAMAIL)
    extendWith("extensions/aquamail.mpe")

    execute {
        // Mandatory anchor: the patch fails when the dispatcher is not found.
        val dispatcher = LinkDispatcherFingerprint.method

        // The link (p3) is replaced by the cleaned one before the dispatcher reads it: Safe Links
        // and Google redirects unwrapped, marketing parameters removed, non-web links unchanged.
        // The range form and move-result-object (8-bit) fit any register number.
        dispatcher.addInstructionsChecked(
            0,
            """
                invoke-static/range { p3 .. p3 }, $LINK_CLEANER->clean(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p3
            """,
        )
    }
}
