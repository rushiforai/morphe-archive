package app.crack.patches.memory

import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Adds a switch to story chats' 요약 메모리 screen that turns Crack's own summary memory off.
 *
 * The feature is the Palace plugin `disable-native-memory` in `crack/plugins`. In a chat that turned the memory off,
 * it wipes what Crack wrote each time Crack updates the memory, which the `chat` plugin, embedded too, tells it of.
 */
@Suppress("unused")
val disableNativeMemoryPatch = patch(
    name = "Disable native memory",
    description = "Adds a switch to story chats' 요약 메모리 screen that turns Crack's own summary memory off, by wiping it every time Crack updates it. On until you turn it off in a chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Long-term memory")

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(CHAT_PLUGIN)
        embedPalacePlugin("disable-native-memory")
    }
}
