package io.github.jordanwoodson.patches.rumble.chat

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_CHAT
import io.github.jordanwoodson.patches.rumble.shared.fieldGetter
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.invokeStatic

/**
 * Passes every live chat message list through the extension before Rumble builds chat rows from it: the
 * live messages of each chat event and the history sent on joining. Hide chat clutter and Chat keywords
 * filter there; with none of their switches on, the extension returns the list unchanged.
 */
internal val liveChatHookPatch = bytecodePatch(
    description = "Lets the chat patches filter live chat messages.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        listOf(
            Triple(LiveChatMessagesFingerprint, "live chat messages getter", "messages_getter"),
            Triple(LiveChatHistoryFingerprint, "live chat history getter", "history_getter"),
        ).forEach { (fingerprint, what, locator) ->
            fingerprint.single(what).method.apply {
                Locators.record("rumble.chat.$locator", this)
                val getter = fieldGetter(what)
                val list = getter.value
                addInstructions(
                    1,
                    """
                        ${invokeStatic("$RUMBLE_CHAT->messages(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;", list, getter.self)}
                        move-result-object v$list
                    """,
                )
            }
        }
    }
}
