package io.github.supsugam.patches.basel.fonts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.supsugam.patches.basel.shared.overrideMobileConfigFlags
import io.github.supsugam.patches.shared.Constants

private val FONT_FEATURE_FLAGS: Map<Long, Boolean> = mapOf(
    FLAG_IMPORT_FONT to true,
    FLAG_FONT_BENGUIAT to true,
    FLAG_FONT_GHOST to true,
    FLAG_FONT_NEW_YEAR to true,
    FLAG_FONT_STRANGER_THINGS to true,
    FLAG_FONT_TAB_SEASONAL to true,
    FLAG_FONT_TAB_SAVED to true,
    FLAG_FONT_TAB_FEATURED to true,
    FLAG_FONT_COLLECTION_A to true,
    FLAG_FONT_COLLECTION_B to true,
)

@Suppress("unused")
val unlockFontsPatch = patch(
    name = "Unlock custom font import and gated fonts",
    description = "Enables importing custom .ttf/.otf fonts and unlocks MobileConfig-gated fonts and font tabs.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BASEL)

    execute {
        val patchedProviderFlags = FontProviderCreateFingerprint.method.overrideMobileConfigFlags(FONT_FEATURE_FLAGS)
        check(patchedProviderFlags >= 5) {
            "Expected at least 5 font flags in font provider factory, patched $patchedProviderFlags"
        }

        SeasonalFontCategoryMethodFingerprint.method.overrideMobileConfigFlags(FONT_FEATURE_FLAGS)

        val returnTrueSmali = """
            const/4 v0, 0x1
            return v0
        """.trimIndent()
        SavedFontTabFlagFingerprint.method.addInstructions(0, returnTrueSmali)
        FeaturedFontTabFlagFingerprint.method.addInstructions(0, returnTrueSmali)
    }
}
