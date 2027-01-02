package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.menu.addMessageMenuItem
import app.lowmist.patches.telegramx.misc.menu.messageMenuHookPatch
import app.lowmist.patches.telegramx.misc.settings.addId
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val repeatMessagePatch = patch(
    name = "Repeat message",
    description = "Adds \"Repeat\" to the menu of a message, which sends the same message again."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        messageMenuHookPatch
    )

    execute {
        addId("lowmist_repeat_message")
        addStrings(
            "lowmist_repeat_message" to "Repeat",
            "lowmist_repeat_failed" to "The message was not repeated"
        )
        addMessageMenuItem("$EXTENSION_PACKAGE/messages/RepeatMessageItem;")
    }
}
