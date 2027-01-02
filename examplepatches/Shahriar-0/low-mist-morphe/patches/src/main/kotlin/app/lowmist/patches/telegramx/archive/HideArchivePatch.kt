package app.lowmist.patches.telegramx.archive

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/archive/HideArchivePatch;"

@Suppress("unused")
val hideArchivePatch = patch(
    name = "Hide archive",
    description = "Adds an option to remove the archive from the chat list, so it is not opened by accident."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_hide_archive_row",
            title = "Hide archive in the chat list",
            summary = "Pulling down does not show it either. To open it, slide your finger off the Chats tab " +
                    "and choose Archive, or turn on \"Archive as Folder\" in the chat folder settings."
        )

        val isNeededField = UpdateArchiveRowFingerprint.instructionMatches.first().fieldReference

        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = isNeededField.definingClass,
            name = isNeededField.name
        ).matchAllMethodIndicesForEach { index ->
            val register = getInstruction(index).registersUsed.first()
            addInstructions(
                index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->isArchiveRowNeeded(Z)Z
                    move-result v$register
                """
            )
        }
    }
}
