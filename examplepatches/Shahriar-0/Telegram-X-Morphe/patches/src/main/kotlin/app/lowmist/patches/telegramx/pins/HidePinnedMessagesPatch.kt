package app.lowmist.patches.telegramx.pins

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/pins/HidePinnedMessagesPatch;"

@Suppress("unused")
val hidePinnedMessagesPatch = patch(
    name = "Hide pinned messages",
    description = "Adds an option to hide the pinned messages of every chat until they are opened from the chat menu."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_hide_pinned_messages",
            title = "Hide pinned messages",
            summary = "Show them for a single chat with \"Pinned message\" in the menu of the chat"
        )

        val reads = GetClosedPinnedMessageFingerprint.matchAll()
        // One decides if the bar is shown when a chat opens, and the other when a message is pinned or closed.
        if (reads.size != 2) throw PatchException("Expected 2 methods but found ${reads.size}")

        reads.forEach { match ->
            val call = match.instructionMatches.last()
            val registers = call.instruction.registersUsed
            // LevelDB implements SharedPreferences, so the extension can use it without knowing the class.
            match.method.replaceInstruction(
                call.index,
                "invoke-static { ${registers.joinToString { "v$it" }} }, " +
                        "$EXTENSION_CLASS->getClosedMessageId(Landroid/content/SharedPreferences;Ljava/lang/String;J)J"
            )
        }

        fun Fingerprint.callExtension(extensionMethod: String) {
            val call = instructionMatches.last()
            val keyRegister = call.instruction.registersUsed.last()
            method.addInstructions(
                call.index,
                "invoke-static/range { v$keyRegister .. v$keyRegister }, " +
                        "$EXTENSION_CLASS->$extensionMethod(Ljava/lang/String;)V"
            )
        }

        ClosePinnedMessagesFingerprint.callExtension("onPinnedMessagesClosed")
        OpenPinnedMessagesFingerprint.callExtension("onPinnedMessagesOpened")
    }
}
