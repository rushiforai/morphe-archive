package app.jofslash.patches.steamchat.privacy

import app.jofslash.patches.steamchat.shared.Constants.COMPATIBILITY_STEAM_CHAT
import app.jofslash.patches.shared.editBundle
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val hideTypingPatch = resourcePatch(
    name = "Hide typing",
    description = "Doesn't tell a friend that you are typing a message to them. You still see when they type.",
    default = false
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_STEAM_CHAT)

    execute {
        // OnTyping sends the "is typing" message (chat entry type 2), at most every 10 seconds, and nothing
        // else. Group chats have an OnTyping too, which is already empty, so the friend one is told apart
        // by the field only it uses.
        editBundle { returnEarly("OnTyping", using = "m_tsLastSentTypingNotification") }
    }
}
