package app.bin0culars.patches.gboard.typing.noemojikitchensuggestions

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val noEmojiKitchenSuggestionsPatch =
    patch(
        name = "No Emoji Kitchen suggestions while typing",
        description = "Stops Gboard suggesting Emoji Kitchen stickers as you type.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "no_emoji_kitchen_suggestions",
                    section = GboardModsSection.TYPING,
                    title = "No Emoji Kitchen suggestions",
                    summary = "Gboard won't pop up Emoji Kitchen stickers while you type. Emoji Kitchen itself still works",
                    aiHint = "stickers, mashup, emoji mix, proactive suggestions, expression",
                    default = false,
                    order = 50,
                    flags = listOf(
                        GboardFlagOverride("enable_handle_expression_moment_standard_emoji_kitchen", false),
                        GboardFlagOverride("show_emoji_kitchen_mix_in_expression_moment", false),
                        GboardFlagOverride("show_contextual_emoji_kitchen_in_expression_moment", false),
                    ),
                ),
            )
        }
    }
