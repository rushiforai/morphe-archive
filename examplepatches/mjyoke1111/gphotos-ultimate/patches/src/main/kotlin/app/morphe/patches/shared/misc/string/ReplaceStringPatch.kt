/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/string/ReplaceStringPatch.kt
 */
package app.morphe.patches.shared.misc.string

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.transformation.transformInstructionsPatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.ReferenceType
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

fun replaceStringPatch(
    from: String,
    to: String
) = bytecodePatch(
    description = "Replaces occurrences of '$from' with '$to' in string references.",
) {
    dependsOn(
        transformInstructionsPatch(
            filterMap = filterMap@{ _, _, instruction, instructionIndex ->
                if (instruction.opcode.referenceType != ReferenceType.STRING) return@filterMap null

                val stringReference = instruction.getReference<StringReference>()!!.string
                if (from !in stringReference) return@filterMap null

                Triple(instructionIndex, instruction as OneRegisterInstruction, stringReference)
            },
            transform = transform@{ mutableMethod, entry ->
                val (instructionIndex, instruction, stringReference) = entry

                val newString = stringReference.replace(from, to)
                val replacement = when (instruction.opcode) {
                    Opcode.CONST_STRING -> BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        instruction.registerA,
                        ImmutableStringReference(newString),
                    )
                    Opcode.CONST_STRING_JUMBO -> BuilderInstruction31c(
                        Opcode.CONST_STRING_JUMBO,
                        instruction.registerA,
                        ImmutableStringReference(newString),
                    )
                    else -> return@transform
                }
                mutableMethod.replaceInstruction(instructionIndex, replacement)
            },
        )
    )
}
