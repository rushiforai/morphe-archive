package app.template.patches.shared

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.getReference
import app.template.patches.shared.matchAllMethodIndicesForEach
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

/**
 * @param from Original string to replace.
 * @param to Replacement string or replacement substring when not using [StringComparisonType.EQUALS].
 * @param requireMatches If true and no matches exist, an exception is thrown.
 * @param comparison String comparison type. Defaults to [StringComparisonType.EQUALS].
 */
@Suppress("unused")
fun replaceStringPatch(
    from: String,
    to: String,
    requireMatches: Boolean = false,
    comparison: StringComparisonType = StringComparisonType.EQUALS,
) = bytecodePatch(
    description = "Replaces occurrences of '$from' with '$to' in String constants."
) {
    execute {
        string(from, comparison).matchAllMethodIndicesForEach(requireMatches = requireMatches) { index ->
            val instruction = getInstruction<Instruction>(index)
            val original = instruction.stringConstantOrNull()
                ?: throw PatchException(
                    "replaceStringPatch matched ${instruction.opcode} at index $index; " +
                        "expected const-string or const-string/jumbo.",
                )
            val replacement = when (comparison) {
                StringComparisonType.EQUALS -> to
                else -> original.replace(from, to)
            }

            // Preserve const-string/jumbo when the matched instruction is jumbo.
            replaceInstruction(index, instruction.stringConstantReplacement(replacement))
        }
    }
}
