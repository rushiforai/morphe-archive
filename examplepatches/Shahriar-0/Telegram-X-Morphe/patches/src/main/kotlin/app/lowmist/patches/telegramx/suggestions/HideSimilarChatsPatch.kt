package app.lowmist.patches.telegramx.suggestions

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideSimilarChatsPatch = patch(
    name = "Hide similar channels and bots",
    description = "Adds an option to hide the similar channels and bots in profiles."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_hide_similar_chats",
            title = "Hide similar channels and bots",
            summary = "Profiles of channels and bots do not recommend others"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/suggestions/HideSimilarChatsPatch;")
    }
}
