package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FONTS = "Lme/toidicakhia/extension/locket/LocketFonts;"

/**
 * Compose resolves every bundled `font/...` resource through one resolver
 * method. Returning the chosen system Typeface there replaces all of
 * Locket's text (defined from those bundled fonts) without touching each
 * component. Applies after restart because resolved faces are cached.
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
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markCustomFontPatchApplied()V")
        }

        LocketResourceFontFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p1}, $FONTS->overrideForResource(Ljava/lang/Object;)Landroid/graphics/Typeface;
                move-result-object v0
                if-eqz v0, :stock
                return-object v0
                :stock
                nop
            """.trimIndent()
        )
    }
}
