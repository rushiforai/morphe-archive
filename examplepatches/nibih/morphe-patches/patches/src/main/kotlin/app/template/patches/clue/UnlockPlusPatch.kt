package app.template.patches.clue

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY

/**
 * Unlocks Clue Plus (com.clue.android).
 *
 * Two gates patched:
 *
 * Gate 1 – ProductTier.<init>(ZLjava/lang/String;)V → force hasCluePlus (p1) = true
 *   Root gate. Sets the backing field on construction, covering ProductTier.a()Z
 *   and all R8-inlined direct iget-boolean reads (paywall gate, session init, etc.).
 *
 * Gate 2 – UserPreference.getIsSubscribed()Z → always true
 *   Proto accessor read by the User domain mapper. Ensures User.isSubscribed
 *   is always true even before /initialize runs or if ProductTier is absent.
 */
@Suppress("unused")
val clueUnlockPlusPatch = bytecodePatch(
    name = "Unlock Plus",
    description = "Forces Clue Plus subscription active, unlocking all premium features.",
    default = true,
) {
    compatibleWith(CLUE_COMPATIBILITY)

    execute {
        // Gate 1: force ProductTier.hasCluePlus (p1) = true in <init>(Z, String)V
        ProductTierConstructorFingerprint.method.addInstructions(0, "const/4 p1, 0x1")

        // Gate 2: UserPreference.getIsSubscribed() → always true
        UserPreferenceIsSubscribedFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }
    }
}
