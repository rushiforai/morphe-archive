package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val keepDeletedMessagesPatch = patch(
    name = "Keep deleted messages",
    description = "Adds an option to keep showing messages after the sender deletes them."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_keep_deleted_messages",
            title = "Keep deleted messages",
            summary = "Messages that others delete stay until the chat is loaded again, and are marked with 🗑"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/messages/KeepDeletedMessagesPatch;")
    }
}
