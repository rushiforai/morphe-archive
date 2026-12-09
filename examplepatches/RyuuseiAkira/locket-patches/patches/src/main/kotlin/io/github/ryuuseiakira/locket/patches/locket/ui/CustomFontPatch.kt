// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CustomFontPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Icon-safe React Native custom system font override
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (commit 79ee42de: React Native Typeface loader override concept)

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_FONTS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

private val ALLOWED_FONT_FAMILIES = setOf(
    "default",
    "sans-serif",
    "serif",
    "monospace",
    "sans-serif-condensed",
    "sans-serif-light",
    "sans-serif-medium",
    "cursive",
)

/**
 * Structurally matches React Native's `ReactFontManager` asset font loader without relying on
 * obfuscated R8 class/method names: `(String, int, AssetManager) -> Typeface` referencing
 * `"fonts/"` and invoking `Typeface.createFromAsset`.
 */
private val reactFontLoaderFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "I", "Landroid/content/res/AssetManager;"),
    returnType = "Landroid/graphics/Typeface;",
    filters = listOf(
        string("fonts/"),
        methodCall(definingClass = "Landroid/graphics/Typeface;", name = "createFromAsset"),
    ),
)

/**
 * Attachment: React Native's `ReactFontManager` asset loader (`(String, int, AssetManager) -> Typeface`).
 * Mechanism: Delegates `(p1: familyName, p2: style)` to `LocketFonts.override(String, int)` at
 * instruction 0. Protected vector icon fonts (`Ionicons`, `MaterialIcons`, `FontAwesome`, etc.)
 * return `null` to stay crisp while UI text switches to the chosen Android system font family.
 * Constraint: Restart required after changing font family in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val customFontPatch = patch(
    name = "Custom font",
    description = "Replaces Locket's UI text with a chosen system font or your own imported .ttf / .otf font file in Akira Patches Settings while preserving all vector icon fonts. [Toggle in Settings: Restart, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultFontFamily by stringOption(
        key = "defaultFontFamily",
        default = "default",
        values = mapOf(
            "Default (Locket)" to "default",
            "Sans Serif" to "sans-serif",
            "Serif" to "serif",
            "Monospace" to "monospace",
            "Condensed" to "sans-serif-condensed",
            "Light" to "sans-serif-light",
            "Medium" to "sans-serif-medium",
            "Cursive" to "cursive",
        ),
        title = "Default system font family",
        description = "Initial Android system font family used when Custom font is enabled in Settings.",
        required = false,
    ) { value -> value == null || value.trim().lowercase() in ALLOWED_FONT_FAMILIES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_FONT)

        val resolvedFamily = (defaultFontFamily ?: "default").trim().lowercase()
            .takeIf { it in ALLOWED_FONT_FAMILIES } ?: "default"
        applyPatchDefaultInMainApplication(PatchOptionId.CUSTOM_FONT_FAMILY, resolvedFamily)

        val loaderMethod = reactFontLoaderFingerprint.method
        if (!loaderMethod.containsCallToMethod(LOCKET_FONTS_CLASS, "override")) {
            val locals = loaderMethod.localRegisterCount()
            if (locals < 1) {
                throw PatchException(
                    "ReactFontManager loader ${loaderMethod.definingClass}->${loaderMethod.name} has 0 local registers.",
                )
            }
            val invokeOp = if (locals + 3 <= 16) {
                "invoke-static {p1, p2}, $LOCKET_FONTS_CLASS->override(Ljava/lang/String;I)Landroid/graphics/Typeface;"
            } else {
                "invoke-static/range {p1 .. p2}, $LOCKET_FONTS_CLASS->override(Ljava/lang/String;I)Landroid/graphics/Typeface;"
            }
            loaderMethod.addInstructions(
                0,
                """
                    $invokeOp
                    move-result-object v0
                    if-eqz v0, :lp_stock_font
                    return-object v0
                    :lp_stock_font
                    nop
                """.trimIndent(),
            )
        }
    }
}
