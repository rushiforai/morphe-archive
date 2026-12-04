package app.morphe.patches.epicon.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/epicon/patches/AccessContentPatch;"

fun accessContentPatch(
    compatibility: Compatibility,
    vararg patches: Patch,
    showURLMethodCallFingerprint: Fingerprint,
    methodName: String? = null,
) = patch(
    name = "Access content",
    description = "Enables access to content.",
    default = true,
) {
    compatibleWith(compatibility)

    dependsOn(*patches)

    execute {
        showURLMethodCallFingerprint.matchAllMethodIndicesForEach {
            val instruction = getInstruction<FiveRegisterInstruction>(it)
            val reference = instruction.getReference<MethodReference>()!!

            replaceInstruction(
                it,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    instruction.registerCount,
                    instruction.registerC,
                    instruction.registerD,
                    instruction.registerE,
                    instruction.registerF,
                    instruction.registerG,
                    ImmutableMethodReference(
                        EXTENSION_CLASS,
                        methodName ?: reference.name,
                        listOf(reference.definingClass) + reference.parameterTypes,
                        reference.returnType,
                    ),
                ),
            )
        }
    }
}
