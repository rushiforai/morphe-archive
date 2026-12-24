package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed

@Suppress("unused")
val chatUnreadPatch = patch(
    name = "Mark chat messages unread",
    description = "Lets you mark messages unread from the message menu and customize unread indicators in Chats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(chatCorePatch)

    executeNamed("Mark chat messages unread") {
        installReadActions(VisibleMessageFingerprint.match().instructionMatches[1].fieldReference.definingClass)
        enablePatch("chatUnread")
    }
}
