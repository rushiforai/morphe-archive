package app.lowmist.patches.telegramx.restrictions

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val unlockRestrictedContentPatch = patch(
    name = "Unlock restricted content",
    description = "Allows saving, copying, forwarding and taking screenshots in channels and groups that restrict it."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addStrings(
            "lowmist_forward_started" to "Preparing copies of the messages",
            // Used with String.format().
            "lowmist_forward_failed" to "Could not forward %d of the messages"
        )
        addSetting(
            key = "lowmist_unlock_restricted_content",
            title = "Unlock restricted content",
            summary = "Save, copy, forward and take screenshots in channels and groups that restrict it. " +
                    "Forwarded messages are downloaded and sent as new messages."
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/restrictions/RestrictedContentPatch;")
    }
}
