package app.lowmist.patches.telegramx.hiding

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.menu.addMenuItem
import app.lowmist.patches.telegramx.misc.menu.addMessageMenuItem
import app.lowmist.patches.telegramx.misc.menu.menuHookPatch
import app.lowmist.patches.telegramx.misc.menu.messageMenuHookPatch
import app.lowmist.patches.telegramx.misc.settings.addId
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hidePeopleAndMessagesPatch = patch(
    name = "Hide people and messages",
    description = "Hides the people you block, and adds options to hide other people without blocking them, " +
            "and messages with words that you choose."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch,
        menuHookPatch,
        messageMenuHookPatch
    )

    execute {
        addId("lowmist_hide_person")
        addId("lowmist_hide_sender")
        addStrings(
            "lowmist_hide_person" to "Hide this person",
            "lowmist_stop_hiding" to "Stop hiding",
            "lowmist_person_hidden" to "Hidden. To undo this, open Settings > Low Mist > Hidden people.",
            "lowmist_person_not_hidden" to "Not hidden anymore. Open a chat again to see the messages.",
            "lowmist_hidden_people_search" to "Search people by name or username",
            "lowmist_hidden_people_empty" to "Nobody is hidden. Search for somebody here, or use \"Hide this person\" " +
                    "in the menu of a profile or message.",
            "lowmist_hidden_people_hidden" to "Hidden. Tap to show again.",
            "lowmist_hidden_words_hint" to "One word or phrase per line",
            "lowmist_hidden_words_message" to "Messages in groups and channels are hidden if they have one of these. " +
                    "Only whole words count, and capital letters do not matter.",
            "lowmist_hidden_message" to "Hidden message"
        )
        addSetting(
            key = "lowmist_hide_blocked_people",
            title = "Hide blocked people",
            summary = "Hides their messages in groups and their chat in the chat list"
        )
        addSetting(
            key = "lowmist_hidden_people",
            title = "Hidden people",
            summary = "Hide people the same way without blocking them. They cannot notice it, and the list stays on this device."
        )
        addSetting(
            key = "lowmist_hidden_words",
            title = "Hidden words",
            summary = "Hide messages in groups and channels that have certain words"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/hiding/HideMessagesPatch;")
        addMenuItem("$EXTENSION_PACKAGE/hiding/HidePersonMenuItem;")
        addMessageMenuItem("$EXTENSION_PACKAGE/hiding/HideSenderMenuItem;")
    }
}
