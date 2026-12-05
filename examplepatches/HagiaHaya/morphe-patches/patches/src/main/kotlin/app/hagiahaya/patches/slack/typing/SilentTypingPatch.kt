package app.hagiahaya.patches.slack.typing

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/SilentTypingPatch;"

@Suppress("unused")
val silentTypingPatch = patch(
    name = "Silent typing",
    description = "Adds an option to not show others that you are typing, while still showing when they are.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "hideTyping")
        addPatchedFeature("silentTyping")

        SendTypingMessageFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->hideTyping()Z
                    move-result v$register
                    if-eqz v$register, :send
                    return-void
                    :send
                    nop
                """
            )
        }
    }
}
