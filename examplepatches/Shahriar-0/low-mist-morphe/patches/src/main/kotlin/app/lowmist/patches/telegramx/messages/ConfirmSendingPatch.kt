package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val confirmSendingPatch = patch(
    name = "Ask before sending",
    description = "Adds options to ask before a sticker, GIF, voice message or video message is sent."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addStrings(
            "lowmist_confirm_sticker" to "Send this sticker?",
            "lowmist_confirm_gif" to "Send this GIF?",
            "lowmist_confirm_this" to "Send this?",
            "lowmist_confirm_voice" to "Send this voice message? It is deleted if you cancel.",
            "lowmist_confirm_video" to "Send this video message? It is deleted if you cancel.",
            "lowmist_confirm_send" to "Send"
        )
        addSetting(
            key = "lowmist_confirm_stickers",
            title = "Ask before sending stickers and GIFs",
            summary = "A wrong tap does not send anything"
        )
        addSetting(
            key = "lowmist_confirm_recordings",
            title = "Ask before sending recordings",
            summary = "For voice messages and video messages"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/messages/ConfirmSendingPatch;")
    }
}
