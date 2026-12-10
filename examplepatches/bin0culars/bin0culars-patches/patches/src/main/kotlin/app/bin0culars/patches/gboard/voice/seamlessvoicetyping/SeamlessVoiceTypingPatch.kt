package app.bin0culars.patches.gboard.voice.seamlessvoicetyping

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val seamlessVoiceTypingPatch =
    patch(
        name = "Seamless voice typing",
        description = "Shows Gboard's hidden option to start voice typing when the keyboard opens.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "seamless_voice_typing",
                    section = GboardModsSection.VOICE,
                    title = "Seamless voice typing",
                    summary = "Shows Gboard's own \"Seamless voice typing\" switch in Voice typing settings: voice typing starts when the keyboard opens",
                    aiHint = "dictation, auto start, microphone, hands free, speak, direct to dictation",
                    default = false,
                    order = 100,
                    flags = listOf(
                        GboardFlagOverride("config_global_direct_to_dictation", true),
                        GboardFlagOverride("show_direct_to_dictation_access_point", true),
                    ),
                ),
            )
        }
    }
