package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * The account token still decides the flags; this only overrides the first two, Pro and account access. The third is
 * the trial or a missing claim. The token and billing stay as they are.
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

        // Niagara skips its copy protection without Pro. Otherwise it would find that the token has no Pro claim,
        // show a block of numbers on the home screen and slow down updates of the app list.
        val pro = ProTokenCheckFingerprint.instructionMatches.first()
        val register = pro.getInstruction<OneRegisterInstruction>().registerA
        ProTokenCheckFingerprint.method.replaceInstruction(pro.index, "const/16 v$register, 0x0")
    }
}
