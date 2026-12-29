package app.crack.patches.lore

import app.crack.patches.palace.AI_PLUGIN
import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Adds the lore injector: a lorebook kept on the device, injected into the messages the user sends.
 *
 * The feature is the Palace plugin `lore-injector` in `crack/plugins`, which calls models through the `ai` plugin,
 * with one of the credentials that plugin holds for all plugins. The `palace.native` file, database,
 * binary, and crypto methods they call are part of the Palace extension.
 */
@Suppress("unused")
val loreInjectorPatch = patch(
    name = "Lore injector",
    description = "Adds an AI-extracted lorebook injected into chat messages, synced with 에리의 크랙 로어 인젝터.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Long-term memory")

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(AI_PLUGIN)
        embedPalacePlugin(CHAT_PLUGIN)
        embedPalacePlugin("lore-injector")
    }
}
