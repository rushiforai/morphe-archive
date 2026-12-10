package app.bin0culars.patches.gboard.voice.ramblercustominstructions

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val ramblerCustomInstructionsPatch =
    patch(
        name = "Rambler custom instructions",
        description = "Give Rambler standing instructions, such as British spelling or no emoji.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_custom_instructions",
                    section = GboardModsSection.VOICE,
                    title = "Custom instructions",
                    summary = "Standing instructions Rambler follows every time you dictate",
                    aiHint = "prompt, style, tone, rules, always format",
                    default = false,
                    textPref = "pref_key_rambler_custom_instruction",
                    textTitle = "Custom instructions",
                    textHint = "For example: Use British spelling. Never add emoji.",
                    flags = listOf(
                        GboardFlagOverride("agentic_dictation_enable_custom_instruction", true),
                    ),
                ),
            )
        }
    }
