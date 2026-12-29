package dev.materialtidal.patches.tidal.playback.crossfade

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.CROSSFADE_CONFIG_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS

private val CROSSFADE_DURATION_CHOICES = mapOf(
    "Off (0 seconds — adjust in app)" to 0,
    "2 seconds" to 2,
    "3 seconds" to 3,
    "4 seconds" to 4,
    "5 seconds (Recommended)" to 5,
    "6 seconds" to 6,
    "8 seconds" to 8,
    "10 seconds" to 10,
    "12 seconds" to 12,
)

private val CROSSFADE_CURVE_CHOICES = mapOf(
    "Equal Power (Recommended)" to 0,
    "Smooth S-Curve" to 1,
    "Soft Dip" to 2,
    "DJ Blend" to 3,
)

private val CROSSFADE_STRENGTH_CHOICES = mapOf(
    "Gentle (25%)" to 25,
    "Balanced (50%, recommended)" to 50,
    "Strong (75%)" to 75,
    "Maximum (100%)" to 100,
)

@Suppress("unused")
val crossfadePlaybackPatch = patch(
    name = "Crossfade (classic)",
    description = "Classic dual-player crossfade (0–12 s) with four fade curves and gapless album playback.",
    default = true,
) {
    category("Audio")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val defaultSecondsOption by intOption(
        key = "crossfadeDefaultSeconds",
        default = 5,
        values = CROSSFADE_DURATION_CHOICES,
        title = "Default crossfade duration",
        description = "Initial crossfade length in seconds.",
        required = true,
    )

    val defaultCurveOption by intOption(
        key = "crossfadeDefaultCurve",
        default = 0,
        values = CROSSFADE_CURVE_CHOICES,
        title = "Default transition curve",
        description = "Volume curve used to blend outgoing and incoming tracks.",
        required = true,
    )

    val defaultStrengthOption by intOption(
        key = "crossfadeDefaultStrength",
        default = 50,
        values = CROSSFADE_STRENGTH_CHOICES,
        title = "Default blend intensity",
        description = "How strongly tracks overlap at the midpoint of a transition (0–100%).",
        required = true,
    )

    val preserveGaplessAlbumsOption by booleanOption(
        key = "crossfadePreserveGaplessAlbums",
        default = false,
        title = "Keep albums gapless by default",
        description = "Play consecutive tracks from the same album without crossfading.",
        required = true,
    )

    execute {
        mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
            .methods.single { it.name == "isCrossfadePatchInstalled" }.returnEarly(true)
        mutableClassDefBy(CROSSFADE_CONFIG_CLASS).apply {
            methods.single { it.name == "getDefaultDurationSeconds" }
                .returnEarly(defaultSecondsOption ?: 5)
            methods.single { it.name == "getDefaultCurveType" }
                .returnEarly(defaultCurveOption ?: 0)
            methods.single { it.name == "getDefaultStrengthPercent" }
                .returnEarly(defaultStrengthOption ?: 50)
            methods.single { it.name == "isDefaultPreserveGaplessAlbums" }
                .returnEarly(preserveGaplessAlbumsOption ?: false)
        }

        CrossfadeRuntimeHookHelper.ensureBaseCrossfadeHooks()
    }
}
