package app.brokenn.patches.tageditor.license

import app.brokenn.patches.tageditor.shared.COMPATIBILITY_TAGEDITOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val UNLICENSED_FIELD = "app_unlicensed"
private const val DIALOG_SCAN_WINDOW = 20

private val licenseCheckFingerprint = Fingerprint(
    definingClass = "Lactivities/MainActivity;",
    filters = listOf(
        InstructionFilter { _, instruction ->
            (instruction as? ReferenceInstruction)?.reference
                .let { it is FieldReference && it.name == UNLICENSED_FIELD }
        },
    ),
)

@Suppress("unused")
val removeLicenseCheckPatch = bytecodePatch(
    name = "Bypass signature check",
    description = "Bypasses the license verification that blocks the app after installing a modified build.",
) {
    compatibleWith(COMPATIBILITY_TAGEDITOR)

    execute {
        val method = licenseCheckFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        var patched = 0
        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode != Opcode.IF_NEZ) return@forEachIndexed

            val windowEnd = minOf(instructions.size, index + DIALOG_SCAN_WINDOW)
            val leadsToDialog = (index + 1 until windowEnd).any { next ->
                instructions[next].referencesField(UNLICENSED_FIELD)
            }
            if (!leadsToDialog) return@forEachIndexed

            val target = (instruction as? BuilderInstruction21t)?.target ?: return@forEachIndexed
            method.replaceInstruction(index, BuilderInstruction30t(Opcode.GOTO_32, target))
            patched++
        }

        check(patched > 0) { "License dialog branch not found" }
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.referencesField(name: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return reference.name == name
}
