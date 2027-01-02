package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val revealSpoilersPatch = patch(
    name = "Reveal spoilers",
    description = "Adds an option to always show text and media that is hidden as a spoiler."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_reveal_spoilers",
            title = "Reveal spoilers",
            summary = "Hidden text and media is always visible"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/messages/RevealSpoilersPatch;")
    }
}
