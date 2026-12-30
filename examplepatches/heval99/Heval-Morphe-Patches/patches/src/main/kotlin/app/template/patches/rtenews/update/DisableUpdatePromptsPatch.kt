package app.template.patches.rtenews.update

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_RTENEWS
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Disable update prompts"

/**
 * "Update RTÉ News App?" with "No Thanks" is hidden. The app has one check for both dialogs, and the server marks the
 * update as forced or not: one that is not forced now counts as no update at all, which the check has its own path for.
 * A required update ("Update Required") still shows.
 */
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = PATCH,
    description = "Disables the optional update prompt.",
) {
    compatibleWith(COMPATIBILITY_RTENEWS)

    execute {
        val info = AppUpdateInfoFingerprint.classDef
        val forced = info.fields.singleOrNull { it.type == "Z" }
            ?: throw PatchException("$PATCH: ${info.type} has more or less than one flag")

        UpdateCheckFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            // info = response.update; if (info == null) return null
            val read = code.indices.singleOrNull {
                code[it].opcode == Opcode.IGET_OBJECT && ((code[it] as ReferenceInstruction).reference as FieldReference).type == info.type
            } ?: throw PatchException("$PATCH: the check does not read the update once")
            val update = (code[read] as TwoRegisterInstruction).registerA
            val none = code[read + 1]
            val answer = (none as? OneRegisterInstruction)?.registerA
            if (none.opcode != Opcode.CONST_4 || (none as NarrowLiteralInstruction).narrowLiteral != 0 || answer == update ||
                code[read + 2].opcode != Opcode.IF_NEZ || (code[read + 2] as OneRegisterInstruction).registerA != update ||
                code[read + 3].opcode != Opcode.RETURN_OBJECT || (code[read + 3] as OneRegisterInstruction).registerA != answer
            ) {
                throw PatchException("$PATCH: the check answers \"no update\" differently")
            }
            requireNoBranchTargetAt(read + 1, PATCH)

            // The app sets the answer register right behind this, so it is free here.
            addInstructionsWithLabelsChecked(
                read + 1,
                """
                    if-eqz v$update, :stock
                    iget-boolean v$answer, v$update, ${info.type}->${forced.name}:Z
                    if-nez v$answer, :stock
                    const/4 v$update, 0x0
                """,
                ExternalLabel("stock", getInstruction(read + 1)),
            )
        }
    }
}
