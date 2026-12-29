package app.crack.patches.memory

import app.crack.patches.palace.AI_PLUGIN
import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedEncoderLibrary
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

/**
 * Adds Hyperthymesia, a memory plugin a story chat can use next to the lore injector or without it.
 *
 * The feature is the Palace plugin `hyperthymesia` in `crack/plugins`. A chat opts in from its own
 * settings screen, which changes nothing for the lore injector. Without the lore injector in
 * the build, every story chat uses it and there is no opt-in. The plugin keeps the chat's
 * choice and the rules the player writes for it, in its own database, and previews above the chat's
 * input which of them a draft calls for. A chat can also allow reminders in its messages, and allow
 * a model to read its completed turns through the `ai` plugin, which this patch embeds too.
 */
@Suppress("unused")
val hyperthymesiaPatch = patch(
    name = "Hyperthymesia",
    description = "Adds a memory plugin with rules, reminders, and background AI learning. Opt-in per chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Long-term memory")

    dependsOn(palacePatch)

    val encoderPacksUrl by stringOption(
        key = "encoderPacksUrl",
        default = "https://assets.hyperthymesia.cc/models",
        title = "Encoder packs URL",
        description = "Base HTTPS URL for downloading on-device encoder models. Leave empty to disable downloads.",
        validator = { it.isNullOrEmpty() || it.startsWith("https://") },
    )

    execute {
        embedPalacePlugin("hyperthymesia", encoderPacksUrl.takeUnless { it.isNullOrEmpty() }?.let { mapOf("encoderPacksUrl" to it) } ?: emptyMap())
        embedPalacePlugin(AI_PLUGIN)
        embedPalacePlugin(CHAT_PLUGIN)
        // The on-device text encoders the plugin runs semantic search with, once the player downloads a model.
        embedEncoderLibrary()
    }
}
