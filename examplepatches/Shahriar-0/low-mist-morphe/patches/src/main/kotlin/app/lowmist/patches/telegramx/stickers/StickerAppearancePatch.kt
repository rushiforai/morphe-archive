package app.lowmist.patches.telegramx.stickers

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/stickers/StickerAppearancePatch;"

@Suppress("unused")
val stickerAppearancePatch = patch(
    name = "Sticker size and time",
    description = "Adds options to change the size of stickers in chats, and to hide the time on them."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_sticker_size",
            title = "Sticker size",
            summary = "How large stickers and single emoji are in chats"
        )
        addSetting(
            key = "lowmist_hide_sticker_time",
            title = "Hide time on stickers",
            summary = "It stays while a sticker is being sent, and if it has reactions. Only for chats with bubbles."
        )

        CalculateStickerSizeFingerprint.let {
            val result = it.instructionMatches.last()
            val register = result.instruction.registersUsed.first()
            it.method.addInstructions(
                result.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getSize(I)I
                    move-result v$register
                """
            )
        }

        DrawMessageTimeFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 t0, p0
                iget-object t0, t0, ${MessageFieldFingerprint.instructionMatches.single().fieldReference}
                invoke-static { t0 }, $EXTENSION_CLASS->isTimeHidden(Lorg/drinkless/tdlib/TdApi${'$'}Message;)Z
                move-result t0
                if-eqz t0, :original
                return-void
                :original
                nop
            """
        )
    }
}
