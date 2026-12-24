package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed

@Suppress("unused")
val chatPrivacyPatch = patch(
    name = "Hide chat typing indicator",
    description = "Adds a privacy option to stop Reddit from sending typing indicators in chats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)

    executeNamed("Hide chat typing indicator") {
        installChatPrivacy()
        enablePatch("chatPrivacy")
    }
}
