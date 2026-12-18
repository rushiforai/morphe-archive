/*
 * Based on the "Force English locale" patch from ReVanced Patches.
 * https://gitlab.com/ReVanced/revanced-patches
 */

package app.d3vv3.patches.mifitness.locale

import app.d3vv3.patches.mifitness.login.fixLoginPatch
import app.d3vv3.patches.mifitness.shared.Constants.COMPATIBILITY_MI_FITNESS
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val forceEnglishLocalePatch = patch(
    name = "Force English locale",
    description = "Forces the watch to use the English locale.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MI_FITNESS)

    dependsOn(fixLoginPatch)

    execute {
        SyncBluetoothLanguageFingerprint.let {
            val index = it.instructionMatches.last().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA

            it.method.replaceInstruction(index, "const-string v$register, \"en_gb\"")
        }
    }
}
