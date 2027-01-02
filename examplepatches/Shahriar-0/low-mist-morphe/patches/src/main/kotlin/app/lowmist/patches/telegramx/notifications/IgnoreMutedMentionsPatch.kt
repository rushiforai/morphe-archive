package app.lowmist.patches.telegramx.notifications

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val ignoreMutedMentionsPatch = patch(
    name = "Ignore mentions in muted chats",
    description = "Adds an option to get no notification for mentions, replies and pinned messages in chats you muted."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_ignore_muted_mentions",
            title = "Ignore mentions in muted chats",
            summary = "No notification for mentions, replies and pinned messages in groups and channels you muted"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/notifications/IgnoreMutedMentionsPatch;")
    }
}
