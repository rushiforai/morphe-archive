package app.lowmist.patches.telegramx.archive

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.menu.addMenuItem
import app.lowmist.patches.telegramx.misc.menu.menuHookPatch
import app.lowmist.patches.telegramx.misc.settings.addId
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val autoArchivePatch = patch(
    name = "Auto archive",
    description = "Adds options to return archived chats to the archive when there is a new message, and to archive " +
            "whole types of chats with exceptions."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch,
        menuHookPatch
    )

    execute {
        addId("lowmist_archive_exception")
        addStrings(
            "lowmist_archive_never" to "Never auto archive",
            "lowmist_archive_allow" to "Auto archive again",
            "lowmist_archive_excluded" to "This chat stays in the chat list",
            "lowmist_archive_allowed" to "Goes to the archive with the next message",
            "lowmist_archive_choices_search" to "Search",
            "lowmist_archive_choices_empty" to "No chats yet. Chats that you archive appear here, and so do the ones " +
                    "that you take out of the archive although their type is archived.",
            "lowmist_archive_choices_always" to "Always archived. Tap to move it to the chat list.",
            "lowmist_archive_choices_never" to "Never archived. Tap to remove this exception."
        )
        addSetting(
            key = "lowmist_keep_archived",
            title = "Keep chats archived",
            summary = "Chats in the archive return to it when there is a new message, even after you removed them. " +
                    "To stop this for a chat, unarchive it in this app."
        )
        addSetting(
            key = "lowmist_archive_contacts",
            title = "Archive contacts",
            summary = "The chat with a contact goes to the archive when they write to you"
        )
        addSetting(
            key = "lowmist_archive_non_contacts",
            title = "Archive other people",
            summary = "The same for people who are not in your contacts"
        )
        addSetting(
            key = "lowmist_archive_bots",
            title = "Archive bots",
            summary = "A bot goes to the archive when it writes to you"
        )
        addSetting(
            key = "lowmist_archive_groups",
            title = "Archive groups",
            summary = "A group goes to the archive when somebody writes in it"
        )
        addSetting(
            key = "lowmist_archive_channels",
            title = "Archive channels",
            summary = "A channel goes to the archive when it has a new post"
        )
        addSetting(
            key = "lowmist_archive_choices",
            title = "Archived chats and exceptions",
            summary = "To make an exception, unarchive the chat, or use \"Never auto archive\" in its menu"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/archive/AutoArchivePatch;")
        addMenuItem("$EXTENSION_PACKAGE/archive/ArchiveExceptionMenuItem;")
    }
}
