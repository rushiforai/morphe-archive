package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideSendAsPatch = patch(
    name = "Hide \"Send as\" button",
    description = "Adds an option to hide the button next to the text field that changes who you write as."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_hide_send_as",
            title = "Hide \"Send as\" button",
            summary = "It stays in groups where you already write as a channel"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/messages/HideSendAsPatch;")
    }
}
