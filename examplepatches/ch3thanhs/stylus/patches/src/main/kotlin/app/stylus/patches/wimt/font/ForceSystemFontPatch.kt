package app.stylus.patches.wimt.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.stylus.patches.wimt.shared.Constants.COMPATIBILITY_WIMT

private const val EXTENSION_CLASS =
    "Lapp/stylus/extension/wimt/patches/ForceSystemFontPatch;"

@Suppress("unused")
val forceSystemFontWimtPatch = patch(
    name = "Force system font",
    description = "Uses the device's system font for UI text.",
    default = true,
) {
    category("Font")

    compatibleWith(COMPATIBILITY_WIMT)

    extendWith("extensions/extension.mpe")

    execute {
        val fontLoader = ResourcesCompatGetFontFingerprint.method
        val successCallback = resolveFontSuccessCallback(fontLoader)
        fontLoader.addInstructions(
            0,
            """
                invoke-static { p0, p1, p3 }, $EXTENSION_CLASS->getSystemTypeface(Landroid/content/Context;II)Landroid/graphics/Typeface;
                move-result-object t0
                if-eqz t0, :original
                if-eqz p4, :skip_callback
                invoke-virtual { p4, t0 }, $successCallback
                :skip_callback
                return-object t0
                :original
                nop
            """.trimIndent(),
        )
    }
}
