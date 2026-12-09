package app.template.patches.callrecorder

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.CALLRECORDER_SGS_COMPATIBILITY

@Suppress("unused")
val callRecorderSgsUnlockPatch = bytecodePatch(
    name = "Unlock Premium (Samsung)",
    description = "Unlocks Premium Features in Cube ACR Samsung (com.catalinagroup.callrecorder.sgs).",
    default = true
) {
    compatibleWith(CALLRECORDER_SGS_COMPATIBILITY)

    execute {
        // System A: Samsung IAP gates on Lk41; (h()Z and i()Z)
        SgsIabHasPurchaseFingerprint.method.apply {
            if (implementation == null) return@apply
            removeInstructions(0, instructions.count())
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        SgsIabHasPurchaseTokenFingerprint.method.apply {
            if (implementation == null) return@apply
            removeInstructions(0, instructions.count())
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        // System B: PremiumRewardState & limits
        RewardIsActiveInstanceFingerprint.method.apply {
            if (implementation == null) return@apply
            removeInstructions(0, instructions.count())
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        RewardIsActiveStaticFingerprint.method.apply {
            if (implementation == null) return@apply
            removeInstructions(0, instructions.count())
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        IsMaxViewsLimitReachedFingerprint.method.apply {
            if (implementation == null) return@apply
            removeInstructions(0, instructions.count())
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }

        // CallRecording.shouldDiscard(J)Z — HAS try/catch: prepend only
        SgsShouldDiscardFingerprint.method.apply {
            if (implementation == null) return@apply
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }

        // shouldShowPromo(Context, Preferences)Pair — HAS try/catch: prepend only
        ShouldShowPromoFingerprint.method.apply {
            if (implementation == null) return@apply
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }
    }
}