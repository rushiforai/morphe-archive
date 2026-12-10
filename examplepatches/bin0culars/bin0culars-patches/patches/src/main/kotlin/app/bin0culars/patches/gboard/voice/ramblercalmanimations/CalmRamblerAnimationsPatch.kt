package app.bin0culars.patches.gboard.voice.ramblercalmanimations

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val calmRamblerAnimationsPatch =
    patch(
        name = "Calmer Rambler animations",
        description = "Turns off Rambler's moving dots, colour glow and toolbar animations.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_calm_animations",
                    section = GboardModsSection.VOICE,
                    title = "Calmer animations",
                    summary = "No moving dots, colour glow or toolbar animations while Rambler listens",
                    aiHint = "motion, reduce animation, glow, dots, distracting",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("enable_rambler_motion_dots", false),
                        GboardFlagOverride("rambler_motion_with_gradient_color", false),
                        GboardFlagOverride("enable_rambler_al_teleporting_animation", false),
                        GboardFlagOverride("enable_rambler_al_show_hide_new_animation", false),
                    ),
                ),
            )
        }
    }
