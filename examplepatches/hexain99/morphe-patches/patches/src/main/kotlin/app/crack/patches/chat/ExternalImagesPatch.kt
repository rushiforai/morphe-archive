package app.crack.patches.chat

import app.crack.patches.palace.AI_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Browses the images a story's author hosts outside Crack, from a URL template the user keeps per chat.
 *
 * The feature is the Palace plugin `external-images` in `crack/plugins`. A chat's settings screen and the menu of a
 * story's page get a row that opens the template editor and the gallery, which Crack's own image component draws.
 * For a story, a text model of one of the `ai` plugin's connections can draft the template from the story author's
 * pinned comment and their replies to it, when the user asks for it.
 */
@Suppress("unused")
val externalImagesPatch = patch(
    name = "External image gallery",
    description = "Adds \"외부 이미지\" to chat settings and the menu of a story's page: a gallery of a story's " +
        "externally hosted images from a URL template, which your " +
        "AI connection can draft from the author's pinned comment and replies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(AI_PLUGIN)
        embedPalacePlugin("external-images")
    }
}
