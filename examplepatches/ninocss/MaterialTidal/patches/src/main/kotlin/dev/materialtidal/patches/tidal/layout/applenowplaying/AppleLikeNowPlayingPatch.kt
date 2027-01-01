package dev.materialtidal.patches.tidal.layout.applenowplaying

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS
import dev.materialtidal.patches.tidal.layout.player.expressivePlayerPatch

private val APPLE_BLUR_STRENGTH_CHOICES = mapOf(
    "Subtle" to 0,
    "Balanced (Recommended)" to 1,
    "Strong" to 2,
)

@Suppress("unused")
val appleLikeNowPlayingPatch = patch(
    name = "Apple like now playing",
    description = "Redesigns the full-screen player with a full-bleed album cover, multi-tier progressive blur, frosted floating controls, and an Apple Music-inspired layout.",
    default = true,
) {
    category("Layout")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    dependsOn(expressivePlayerPatch)

    val blurStrengthOption by intOption(
        key = "appleBlurStrength",
        default = 1,
        values = APPLE_BLUR_STRENGTH_CHOICES,
        title = "Progressive blur strength",
        description = "Controls the blur depth and softness behind the track title and playback controls.",
        required = true,
    )

    val contrastScrimOption by booleanOption(
        key = "appleBackdropDim",
        default = true,
        title = "Extra text contrast scrim",
        description = "Adds a soft adaptive gradient scrim behind white text and controls so bright covers stay crisp.",
        required = true,
    )

    execute {
        val configClass = mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
        configClass.methods.single { it.name == "isAppleLikeNowPlayingPatchInstalled" }
            .returnEarly(true)
        configClass.methods.single { it.name == "defaultAppleLikeNowPlayingEnabled" }
            .returnEarly(true)
        configClass.methods.single { it.name == "defaultAppleBlurStrength" }
            .returnEarly(blurStrengthOption ?: 1)
        configClass.methods.single { it.name == "defaultAppleBackdropDimEnabled" }
            .returnEarly(contrastScrimOption ?: true)
    }
}
