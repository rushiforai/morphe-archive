package app.dutchpharaoh.patches.gearslip.theme

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/FixedColorsPatch;"

/** Material's `dynamicDarkColorScheme(context)`, `dynamicLightColorScheme(context)` and `dynamicTonalPalette(context)`. */
private fun dynamicColorFingerprint(function: String, returnType: String) = object : Fingerprint(
    name = function,
    returnType = returnType,
    parameters = listOf("Landroid/content/Context;"),
) {}

@Suppress("unused")
val fixedColorsPatch = patch(
    name = "Fixed colors",
    description = "Keeps Gearslip in its own blue colours, on the phone and the car screen, whatever palette " +
        "the phone's wallpaper or style setting gives Material You.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        listOf(
            dynamicColorFingerprint("dynamicDarkColorScheme", "Landroidx/compose/material3/ColorScheme;"),
            dynamicColorFingerprint("dynamicLightColorScheme", "Landroidx/compose/material3/ColorScheme;"),
            dynamicColorFingerprint("dynamicTonalPalette", "Landroidx/compose/material3/TonalPalette;"),
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->context(Landroid/content/Context;)Landroid/content/Context;
                    move-result-object p0
                """,
            )
        }
    }
}
