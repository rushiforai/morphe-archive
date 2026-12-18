package io.github.supsugam.patches.basel.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.supsugam.patches.shared.Constants

private const val EXTENSION_PATH = "extensions/extension.mpe"
private const val SIGNATURE_SPOOF_CLASS = "Lio/github/supsugam/extension/SignatureSpoof;"

@Suppress("unused")
val restoreTrustPatch = patch(
    name = "Restore Meta signature trust",
    description = "Spoofs Meta's signing certificate for re-signed Edits APKs to preserve app integrity and IG sharing.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BASEL)
    extendWith(EXTENSION_PATH)

    execute {
        val method = PackageSignaturesExtractFingerprint.method
        val instructions: List<Instruction> = method.implementation?.instructions?.toList()
            ?: error("Missing implementation for package signature extractor")

        val packageInfoField = instructions
            .asSequence()
            .filter { instr -> instr.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { instr -> (instr as ReferenceInstruction).reference as? FieldReference }
            .firstOrNull { field -> field.type == "Landroid/content/pm/PackageInfo;" }
            ?: error("Missing PackageInfo field in signature extractor")

        val signaturesWrapperType = method.returnType
        val listField = instructions
            .asSequence()
            .filter { instr -> instr.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { instr -> (instr as ReferenceInstruction).reference as? FieldReference }
            .firstOrNull { field -> field.definingClass == signaturesWrapperType && field.type == "Ljava/util/List;" }
            ?: error("Missing List<Signature> field on $signaturesWrapperType")

        val booleanFields: List<FieldReference> = instructions
            .asSequence()
            .filter { instr -> instr.opcode == Opcode.IPUT_BOOLEAN }
            .mapNotNull { instr -> (instr as ReferenceInstruction).reference as? FieldReference }
            .filter { field -> field.definingClass == signaturesWrapperType && field.type == "Z" }
            .distinctBy { field -> field.name }
            .toList()

        val smali = buildString {
            appendLine("iget-object v0, p0, $packageInfoField")
            appendLine("iget-object v0, v0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;")
            appendLine("invoke-static {v0}, $SIGNATURE_SPOOF_CLASS->isBaselPackage(Ljava/lang/String;)Z")
            appendLine("move-result v0")
            appendLine("if-eqz v0, :original_sig")
            appendLine("new-instance v0, $signaturesWrapperType")
            appendLine("invoke-direct {v0}, Ljava/lang/Object;-><init>()V")
            appendLine("invoke-static {}, $SIGNATURE_SPOOF_CLASS->getMetaSignatures()Ljava/util/List;")
            appendLine("move-result-object v1")
            appendLine("iput-object v1, v0, $listField")
            if (booleanFields.isNotEmpty()) {
                appendLine("const/4 v1, 0x0")
                for (boolField in booleanFields) {
                    appendLine("iput-boolean v1, v0, $boolField")
                }
            }
            appendLine("return-object v0")
        }

        val entryInstruction = method.getInstruction(0)
        method.addInstructions(
            0,
            smali,
            ExternalLabel("original_sig", entryInstruction),
        )
    }
}
