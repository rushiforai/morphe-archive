package app.ray.patches.ricoh.filebackup

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.ray.patches.shared.Constants.COMPATIBILITY_RICOH
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val CLOUD_BACKUP_ACTIVITY =
    "Lcom/ricoh/smartdeviceconnector/view/activity/RSIBackUpActivity;"
private const val CLOUD_RESTORE_ACTIVITY =
    "Lcom/ricoh/smartdeviceconnector/view/activity/RSIRestoreActivity;"
private const val FILE_BACKUP_ACTIVITY =
    "Lcom/ricoh/smartdeviceconnector/view/activity/BackupRestoreActivity;"

@Suppress("unused")
val fileBackupPatch = bytecodePatch(
    name = "Use file-based Backup / Restore",
    description = "Opens the app's own file-based Backup / Restore screen instead of the RICOH " +
        "Smart Integration cloud Backup Settings and Restore Settings pages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RICOH)

    execute {
        val method = RsiBackupRestoreMapFingerprint.method
        val cloudTypes = setOf(CLOUD_BACKUP_ACTIVITY, CLOUD_RESTORE_ACTIVITY)
        var replaced = 0
        val instructions = method.implementation?.instructions
            ?: throw PatchException("The backup map has no body")
        // The list is materialized, so replacing instructions while walking it is safe.
        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode != Opcode.CONST_CLASS) return@forEachIndexed
            val constClass = instruction as BuilderInstruction21c
            if (constClass.reference.toString() in cloudTypes) {
                method.replaceInstruction(
                    index,
                    BuilderInstruction21c(
                        Opcode.CONST_CLASS,
                        constClass.registerA,
                        ImmutableTypeReference(FILE_BACKUP_ACTIVITY),
                    ),
                )
                replaced++
            }
        }
        if (replaced != 2) {
            throw PatchException("Expected two cloud activities in the map, found $replaced")
        }
    }
}
