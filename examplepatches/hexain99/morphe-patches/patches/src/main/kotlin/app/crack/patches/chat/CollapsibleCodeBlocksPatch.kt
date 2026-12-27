package app.crack.patches.chat

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Makes the code blocks of AI replies collapsible.
 */
@Suppress("unused")
val collapsibleCodeBlocksPatch = patch(
    name = "Collapsible code blocks",
    description = "Makes AI reply code blocks collapsible, with a setting for their default state.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("collapsible-code-blocks")
    }
}
