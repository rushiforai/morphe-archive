package me.toidicakhia.patches.azota

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode

internal val azotaSettingsInitPatch = bytecodePatch(
    description = "Initializes AzotaRuntime when Application attaches its base context."
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val attachMethod = PairIpApplicationAttachBaseContextFingerprint.match().method
        val returnIdx = attachMethod.indexOfFirstInstructionOrThrow(Opcode.RETURN_VOID)
        attachMethod.addInstructions(
            returnIdx,
            "invoke-static/range {p0 .. p0}, Lme/toidicakhia/extension/azota/AzotaRuntime;->init(Landroid/app/Application;)V"
        )
    }
}
