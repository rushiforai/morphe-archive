package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * The account token still decides the flags; this only overrides the first two, Pro and account access. The third is
 * the trial or a missing claim. Stored data and billing stay as they are.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Niagara Pro and skips the 7-day trial prompt.",
    default = true,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(analyzedBuildCheck)

    execute {
        AccountFlagsConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
            """,
        )
    }
}
