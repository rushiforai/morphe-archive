package com.smartworldarafath.gboardpro.patches.gboard.shared

import com.smartworldarafath.gboardpro.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import com.smartworldarafath.gboardpro.patches.gboard.shared.runtimeabi.RuntimeCallId
import com.smartworldarafath.gboardpro.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.smartworldarafath.gboardpro.patches.shared.ExternalLabel
import com.smartworldarafath.gboardpro.patches.shared.addInstructionsWithLabels
import com.smartworldarafath.gboardpro.patches.shared.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHARING_SEND_DIALOG_LOG = "Sharing link send dialog shown from %s"

internal val gboardShareGboard ProApkPatch = bytecodePatch(
    description = "Redirect Gboard keyboard menu share action to direct Gboard Pro APK sharing in release APK builds.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        if (!java.lang.Boolean.getBoolean("gboardpro.includeUpdater")) {
            return@execute
        }

        val shareClass = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { method ->
                method.name == "run" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V" &&
                    method.implementation?.instructions?.any { instruction ->
                        instruction.isReference(SHARING_SEND_DIALOG_LOG)
                    } == true
            }
        } ?: return@execute

        val runMethod = shareClass.methods.firstOrNull { method ->
            method.name == "run" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.isReference(SHARING_SEND_DIALOG_LOG)
                } == true
        } ?: return@execute

        val implementation = runMethod.implementation ?: return@execute
        if (implementation.registerCount < 1) return@execute
        val instructions = implementation.instructions
        if (instructions.any { it.isReference("shareGboard ProApk") }) return@execute

        val contextGetter = instructions.firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@firstNotNullOfOrNull null
            if (ref.parameterTypes.isEmpty() && ref.returnType == "Landroid/content/Context;") {
                "${ref.definingClass}->${ref.name}()Landroid/content/Context;"
            } else {
                null
            }
        } ?: return@execute

        val firstInstruction = instructions.firstOrNull() ?: return@execute
        val runtimeCall = RuntimeCallEmitter.invoke(RuntimeCallId.SHARE_GBOARDPRO_APK, "v0")
        runMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $contextGetter
                move-result-object v0
                if-eqz v0, :stock_share
                $runtimeCall
                return-void
            """.trimIndent(),
            ExternalLabel("stock_share", firstInstruction),
        )
    }
}
