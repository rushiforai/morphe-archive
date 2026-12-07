package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketReactFontLoaderFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FONTS = "Lme/toidicakhia/extension/locket/LocketFonts;"

/**
 * React Native loads every family and style through one companion method.
 * Returning a custom Typeface there changes all of Locket's text without
 * touching each React component.
 */
@Suppress("unused")
val locketCustomFontPatch = bytecodePatch(
    name = "Custom font",
    description = "Replaces Locket's text with a system font chosen in Locket Extra. " +
        "Applies after restart.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markCustomFontPatchApplied()V")
        }

        LocketReactFontLoaderFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p2}, $FONTS->override(I)Landroid/graphics/Typeface;
                move-result-object v0
                if-eqz v0, :stock
                return-object v0
                :stock
            """.trimIndent()
        )
    }
}
