package io.github.shreeyansb.patches.solidexplorer.archive

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.COMPATIBILITY_SOLID_EXPLORER
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.EXTENSION_PACKAGE
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.EXTENSION_PATH
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

internal const val ARCHIVE_EXTENSION_CLASS = "$EXTENSION_PACKAGE/ArchivePatch;"

/**
 * The registers of an invoke instruction, as a smali register list.
 */
internal fun Instruction.invokeRegisters(): String = when (this) {
    is RegisterRangeInstruction ->
        if (registerCount == 0) "" else "v$startRegister .. v${startRegister + registerCount - 1}"
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG)
            .take(registerCount)
            .joinToString { "v$it" }
    else -> throw IllegalArgumentException("Not an invoke instruction: $opcode")
}

@Suppress("unused")
val fixArchiveExtractPatch = patch(
    name = "Fix archive extract button",
    description = "Fixes the extract button shown inside an opened archive, " +
        "which fails with an error for any chosen folder."
) {
    compatibleWith(COMPATIBILITY_SOLID_EXPLORER)

    extendWith(EXTENSION_PATH)

    execute {
        ArchiveBrowserExtractFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.last().index
                val registers = getInstruction(index).invokeRegisters()

                // The same parameters, so the extension can call the original method.
                replaceInstruction(
                    index,
                    "invoke-static/range { $registers }, $ARCHIVE_EXTENSION_CLASS->enqueueExtractJob(" +
                        "Ljava/lang/Class;Ljava/util/Collection;$FILE_SYSTEM_CLASS$SE_FILE_CLASS" +
                        "${FILE_SYSTEM_CLASS}Landroid/content/Intent;Landroidx/work/Data;)$OPERATION_JOB_CLASS"
                )
            }
        }
    }
}
