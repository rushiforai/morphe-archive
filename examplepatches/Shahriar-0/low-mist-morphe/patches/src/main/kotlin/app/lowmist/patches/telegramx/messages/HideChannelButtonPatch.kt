package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.registersUsed

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/messages/HideChannelButtonPatch;"

@Suppress("unused")
val hideChannelButtonPatch = patch(
    name = "Hide channel button",
    description = "Adds an option to hide the mute or discuss button at the bottom of channels."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_hide_channel_button",
            title = "Hide channel button",
            summary = "No \"Mute\" or \"Discuss\" button over the messages of a channel. The button to join one stays."
        )

        ShowBottomButtonFingerprint.let {
            val actionField = it.instructionMatches.first().fieldReference
            val setVisible = it.instructionMatches.last()
            // The registers are the object, a view, if it's visible, and if it's animated.
            val isVisible = setVisible.instruction.registersUsed[2]

            it.method.addInstructionsAtControlFlowLabel(
                setVisible.index,
                """
                    iget-byte t0, p0, $actionField
                    invoke-static { t0 }, $EXTENSION_CLASS->isVisible(I)Z
                    move-result v$isVisible
                """
            )
        }
    }
}
