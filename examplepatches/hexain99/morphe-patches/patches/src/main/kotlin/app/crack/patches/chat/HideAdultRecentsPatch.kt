package app.crack.patches.chat

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Blanks adult story chats in the Recents list while screenshots keep working.
 *
 * The Palace plugin `hide-adult-recents` in `crack/plugins` adds the switch and tells the
 * Palace extension (bridge method `hideRecents`) when an adult story chat is
 * open. The extension then sets FLAG_SECURE when the app pauses and clears it when it resumes.
 */
@Suppress("unused")
val hideAdultRecentsPatch = patch(
    name = "Hide adult story chats in Recents",
    description = "Adds \"성인 스토리 최근 앱 화면 가리기\" to blank adult story chats in Recents; screenshots still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("hide-adult-recents")
    }
}
