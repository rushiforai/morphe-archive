package app.streetview.patches.profile

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.streetview.patches.shared.Constants.COMPATIBILITY_STREET_VIEW

@Suppress("unused")
val bypassProfileSignInPatch = patch(
    name = "Open local Photo Spheres without sign-in",
    description = "Hides the signed-out profile content scrim so local Photo Sphere cards can be opened from the profile tab without signing in to a Google account.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STREET_VIEW)

    execute {
        // Signed-out account observer: setVisibility(0) -> setVisibility(8) (GONE).
        val signedOutObserver = SignedOutProfileScrimObserverFingerprint.method
        signedOutObserver.replaceInstruction(
            SignedOutProfileScrimObserverFingerprint.instructionMatches[2].index,
            "const/16 v0, 0x8"
        )

        // Local items exist but account is empty: use v7 (8, GONE) instead of v6 (0, VISIBLE).
        val localItems = LocalItemsProfileScrimFingerprint.method
        localItems.replaceInstruction(
            LocalItemsProfileScrimFingerprint.instructionMatches[2].index,
            "invoke-virtual {v0, v7}, Landroid/view/View;->setVisibility(I)V"
        )
    }
}
