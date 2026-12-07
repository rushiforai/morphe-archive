/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.audible.upselling

import app.fyfix.patches.audible.shared.Constants.COMPATIBILITY_AUDIBLE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val hideMembershipUpsellingPatch = patch(
    name = "Hide membership upselling",
    description = "Hides the membership promotion on the Home screen and the free trial bottom sheet.",
) {
    compatibleWith(COMPATIBILITY_AUDIBLE)

    execute {
        BookwallSectionMapperFingerprint.method.returnEarly(null)

        AppHomeBottomSheetCoordinatorFingerprint.method
            .addInstruction(0, "const/4 p1, 0x1")
    }
}
