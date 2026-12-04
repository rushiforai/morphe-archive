package app.fyfix.patches.vneditor.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Hides the two nags shown after every export:
 *
 *  - the "rate VN" review dialog (ReviewEvaluateDialog) that pops up over the
 *    export-success screen, and
 *  - the "inspiring tips" guidance banner injected into the export-ad section.
 *
 * Ported from riky-dev/morphe-patches (GPL-3.0), reworked for this bundle.
 */
@Suppress("unused")
val hideExportNagsPatch = bytecodePatch(
    name = "Hide export nags",
    description = "Hides the post-export review dialog and the inspiring-tips guidance banner.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        // Skip DialogFragment.show for ReviewEvaluateDialog (instruction after the tag string).
        val reviewShowIndex = ExportReviewDialogFingerprint.stringMatches.first().index + 1
        ExportReviewDialogFingerprint.method.removeInstruction(reviewShowIndex)

        // Force showGuidanceBanner = false in the ExportAdSectionConfig constructor.
        ExportGuidanceBannerFingerprint.method.addInstructions(
            0,
            """
                const/4 p5, 0x0
            """
        )
    }
}
