package app.crack.patches.chat

import app.crack.patches.palace.AI_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Fills in the footer of a story chat's reply, such as a status panel, when the length limit cut it off.
 *
 * The feature is the Palace plugin `footer-fill` in `crack/plugins`. When a reply is finished, a decision model of
 * one of the `ai` plugin's connections compares its end with the replies before it, and when the footer is likely
 * cut off, a text model writes the rest and the plugin stores the reply with it. It is off in every story chat until
 * the user turns it on for that chat from the chat's settings screen. Character chats are left alone.
 */
@Suppress("unused")
val footerFillPatch = patch(
    name = "Fill cut-off footers",
    description = "Uses your AI connection to finish cut-off reply footers, such as status panels. Off by default per chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(AI_PLUGIN)
        embedPalacePlugin("footer-fill")
    }
}
