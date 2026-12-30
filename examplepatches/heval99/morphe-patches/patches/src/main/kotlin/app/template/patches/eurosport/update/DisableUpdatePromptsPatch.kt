package app.template.patches.eurosport.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EUROSPORT
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Disable update prompts"

// Returns which store update dialog to show: 1 = blocking, 0 = optional, null = none.
internal object UpdateTypeFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("No update available"),
)

// 2026-12-23, 8.36.0: the app's config decides between a blocking and an optional update dialog. The optional
// one now answers "none", which the caller already handles. The blocking one stays.
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = PATCH,
    description = "Disables the optional update prompt.",
) {
    compatibleWith(COMPATIBILITY_EUROSPORT)

    execute {
        val method = UpdateTypeFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val boxes = insns.indices.filter {
            insns[it].opcode == Opcode.NEW_INSTANCE &&
                ((insns[it] as ReferenceInstruction).reference as TypeReference).type == "Ljava/lang/Integer;"
        }
        val optional = boxes.singleOrNull { (insns[it + 1] as? NarrowLiteralInstruction)?.narrowLiteral == 0 }
        if (boxes.size != 2 || optional == null) throw PatchException("$PATCH: the two update types were not found")
        val register = (insns[optional] as OneRegisterInstruction).registerA
        if (register > 15) throw PatchException("$PATCH: the update type is in v$register")

        method.addInstructionsAtControlFlowLabelChecked(
            optional,
            """
                const/4 v$register, 0x0
                return-object v$register
            """,
        )
    }
}
