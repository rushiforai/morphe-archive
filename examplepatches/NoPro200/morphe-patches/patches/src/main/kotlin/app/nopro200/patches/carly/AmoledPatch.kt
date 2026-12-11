package app.nopro200.patches.carly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.nopro200.patches.shared.COMPATIBILITY_CARLY

/**
 * Compose packs a colour into a long as `colorSpaceId << 32 | argb`. The colour space id of sRGB is
 * 0, so an opaque colour is just `0x00000000` followed by its ARGB value.
 */
private const val BLACK = 0xFF00000000000000UL
private const val NEAR_BLACK = 0xFF0A0A0A00000000UL
private const val SURFACE_BLACK = 0xFF0D0D0D00000000UL
private const val SEPARATOR_BLACK = 0xFF2A2A2A00000000UL

/**
 * The app is dark already, but its surfaces are navy and grey rather than black. These getters are
 * only used for backgrounds (gradients, scaffolds, text fields, switches, separators); the text
 * colours (`CarlyFont*`, `CarlyGrey20`) are left alone so nothing becomes unreadable.
 */
private val AMOLED_COLOURS = mapOf(
    CarlyBackgroundDarkFingerprint to BLACK,
    CarlyBackgroundGreyLightFingerprint to NEAR_BLACK,
    CarlyBackgroundLightFingerprint to SURFACE_BLACK,
    CarlyGrey85Fingerprint to BLACK,
    CarlyGrey50Fingerprint to BLACK,
    CarlyGrey80Fingerprint to BLACK,
    CarlySeparatorBackgroundFingerprint to SEPARATOR_BLACK,
)

@Suppress("unused")
val amoledPatch = patch(
    name = "AMOLED dark theme",
    description = "Turns the app's navy and grey backgrounds, gradients and input fields pure black so " +
        "they use less power on OLED screens. Text and accent colours stay as they are.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CARLY)

    execute {
        AMOLED_COLOURS.forEach { (fingerprint, colour) ->
            fingerprint.method.addInstructions(
                0,
                """
                    const-wide v0, 0x${colour.toString(16)}L
                    return-wide v0
                """,
            )
        }
    }
}
