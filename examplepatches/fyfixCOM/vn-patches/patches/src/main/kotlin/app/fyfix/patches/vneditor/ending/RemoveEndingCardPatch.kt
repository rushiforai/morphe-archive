package app.fyfix.patches.vneditor.ending

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Removes the "Made with VN" ending card (issue #4).
 *
 * VN appends a branded trailer ("Made with VN" + nickname) at the end of
 * projects and gates removing it behind VN Pro ("Discard ending is a VN Pro
 * privilege"). This patch suppresses the card at every layer that renders it:
 *
 *  - [DraftHasTrailerFingerprint]: drafts report no trailer, so the player
 *    and export never arm the ending overlay.
 *  - [SetUserNicknameForTrailerFingerprint] and [SetTrailerDrawableFingerprint]:
 *    the NewTrailerDrawable is never built or stored, so the export pipeline
 *    has no ending card to burn into the video.
 *  - [SetHasEndingFingerprint] and [SetShowTrailerFingerprint]: the player
 *    cover never shows the overlay while scrubbing or playing.
 *
 * Drafts that carry the ending as a timeline clip (template/iOS imports with
 * a TYPE_TRAILER slice) keep the clip in the timeline; it shows as an empty
 * segment that can be deleted like any other clip. Deleting it does not
 * require Pro once Unlock VN Premium is applied.
 */
@Suppress("unused")
val removeEndingCardPatch = bytecodePatch(
    name = "Remove ending card",
    description = "Removes the \"Made with VN\" ending card from preview and export. " +
        "Drafts that carry the ending as a timeline clip keep an empty segment " +
        "that can be deleted like any other clip.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        // Drafts never report a trailer.
        DraftHasTrailerFingerprint.method.returnEarly(false)

        // The trailer drawable is never built or stored.
        SetUserNicknameForTrailerFingerprint.method.returnEarly()
        SetTrailerDrawableFingerprint.method.returnEarly()

        // The player cover never shows the ending overlay.
        SetHasEndingFingerprint.method.returnEarly()
        SetShowTrailerFingerprint.method.addInstructions(0, """
            const/4 p1, 0x0
        """)
    }
}
