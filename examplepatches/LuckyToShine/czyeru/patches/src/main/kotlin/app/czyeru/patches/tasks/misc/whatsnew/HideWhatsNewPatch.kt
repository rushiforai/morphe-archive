package app.czyeru.patches.tasks.misc.whatsnew

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.czyeru.patches.tasks.misc.upgrade.skipBannerBranch
import app.czyeru.util.getReference
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideWhatsNewPatch = bytecodePatch(
    name = "Hide what's new",
    description = "Hides the \"What's new\" banner that the task list shows after an app update.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TASKS)

    execute {
        // Upgrader: never set p_just_updated.
        UpgraderFingerprint.method.apply {
            val keyIndex = instructions.indexOfFirst { insn ->
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == P_JUST_UPDATED
            }
            if (keyIndex < 0) throw PatchException("The p_just_updated preference was not found in Upgrader.")

            val setIndex = (keyIndex until instructions.size).firstOrNull { i ->
                instructions[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    instructions[i].getReference<MethodReference>()?.let {
                        it.definingClass == PREFERENCES && it.name == "setBoolean"
                    } == true
            } ?: throw PatchException("Preferences.setBoolean for p_just_updated not found in Upgrader.")

            removeInstruction(setIndex)
        }

        // Task list: skip Banner.AppUpdated, so a flag the stock app already set is ignored too.
        AppUpdatedBannerFingerprint.method.skipBannerBranch(BANNER_APP_UPDATED)
    }
}
