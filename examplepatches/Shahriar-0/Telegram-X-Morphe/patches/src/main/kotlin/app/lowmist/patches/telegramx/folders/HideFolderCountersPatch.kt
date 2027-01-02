package app.lowmist.patches.telegramx.folders

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/folders/HideFolderCountersPatch;"

@Suppress("unused")
val hideFolderCountersPatch = patch(
    name = "Hide folder counters",
    description = "Adds an option to hide the number of unread chats on the tabs of the chat list."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_hide_folder_counters",
            title = "Hide folder counters",
            summary = "The tabs above the chat list have no number of unread chats"
        )

        UpdateFolderCounterFingerprint.let {
            it.instructionMatches.asReversed().forEach { call ->
                // The first register is the counter, and the number uses the next two.
                val count = call.instruction.registersUsed[1]
                it.method.addInstructions(
                    call.index,
                    """
                        invoke-static/range { v$count .. v${count + 1} }, $EXTENSION_CLASS->getCount(J)J
                        move-result-wide v$count
                    """
                )
            }
        }
    }
}
