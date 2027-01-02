package app.lowmist.patches.telegramx.player

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/player/PlayOnePatch;"

@Suppress("unused")
val playOnePatch = patch(
    name = "Play voice messages one at a time",
    description = "Adds an option to stop after a voice message or video message, instead of playing the next one."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_play_one_voice_message",
            title = "Play one voice message at a time",
            summary = "The next voice message or video message does not start by itself"
        )

        PlayNextMessageFingerprint.let {
            val (_, message, _, index) = it.instructionMatches
            val indexRegister = index.instruction.registersUsed.first()

            it.method.addInstructions(
                index.index + 1,
                """
                    iget-object t0, p0, ${message.fieldReference}
                    invoke-static { v$indexRegister, p2, t0 }, $EXTENSION_CLASS->getCurrentIndex(IZLorg/drinkless/tdlib/TdApi${'$'}Message;)I
                    move-result v$indexRegister
                """
            )
        }
    }
}
