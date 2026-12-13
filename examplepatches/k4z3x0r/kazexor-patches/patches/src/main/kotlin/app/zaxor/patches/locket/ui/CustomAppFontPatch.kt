/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/CustomAppFontPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Global React Native & Studio Custom Font + .TTF/.OTF Importer

package app.zaxor.patches.locket.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_CUSTOM_FONT_MANAGER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureNative223FontAndScaleHookInstalled
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.AccessFlags

private val ALLOWED_FONT_PRESETS = setOf(
    "system", "serif", "monospace", "sans_condensed", "casual", "sans_thin", "cursive", "sans_light", "sans_black", "custom_file",
)

/**
 * Dynamically fingerprints React Native's companion asset-font loader
 * `(String, int, AssetManager) -> Typeface` containing `"fonts/"` (zero hardcoded obfuscated class names).
 */
private val reactFontLoaderFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "Landroid/content/res/AssetManager;",
    ),
    strings = listOf("fonts/"),
)

/**
 * Attachment: React Native's global Typeface loader companion method + `LocketTheme`.
 * Mechanism: Returns `LocketCustomFontManager.resolveOverride(style)` when a custom built-in
 * typeface or imported `.ttf`/`.otf` file is selected, cleanly falling through to stock fonts otherwise.
 */
internal val customAppFontPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultFont by stringOption(
        key = "defaultFont",
        default = "system",
        values = mapOf(
            "Locket Default (Off)" to "system",
            "Elegant Serif" to "serif",
            "Tech Monospace" to "monospace",
            "Condensed Sans" to "sans_condensed",
            "Casual Rounded" to "casual",
            "Thin Editorial" to "sans_thin",
            "Handwritten Cursive" to "cursive",
            "Modern Light" to "sans_light",
            "Bold Display" to "sans_black",
        ),
        title = "Default app font",
        description = "Initial custom font family (also live-previewable and customizable with .ttf/.otf files in Locket Aurora Font Studio).",
        required = false,
    ) { it in ALLOWED_FONT_PRESETS }

    val boldWeight by booleanOption(
        key = "boldWeight",
        default = false,
        title = "Crisp bold weight",
        description = "Applies bolder weight to the custom font for higher contrast legibility.",
        required = false,
    )

    val fontScalePct by intOption(
        key = "fontScalePct",
        default = 100,
        title = "UI text size scale (%)",
        description = "Scales Jetpack Compose text size across Locket (85–125%).",
        required = false,
    ) { it != null && it in 85..125 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_APP_FONT)

        val resolvedFont = (defaultFont ?: "system").takeIf { it in ALLOWED_FONT_PRESETS } ?: "system"
        applyPatchDefaultInMainApplication(PatchOptionId.CUSTOM_FONT_PRESET, resolvedFont)
        applyPatchDefaultInMainApplication(PatchOptionId.CUSTOM_FONT_WEIGHT_BOLD, (boldWeight ?: false).toString())
        val resolvedScale = (fontScalePct ?: 100).coerceIn(85, 125)
        applyPatchDefaultInMainApplication(PatchOptionId.CUSTOM_FONT_SCALE_PCT, resolvedScale.toString())

        // Native 2.2.3+ Jetpack Compose & Widget Canvas font + text-scale interceptor.
        ensureNative223FontAndScaleHookInstalled()

        val loader = reactFontLoaderFingerprint.methodOrNull ?: return@execute
        if (loader.localRegisterCount() < 1) {
            throw PatchException(
                "${loader.definingClass}->${loader.name} needs >= 1 local register for CustomAppFont hook.",
            )
        }
        loader.addInstructions(
            0,
            """
                invoke-static {p2}, $LOCKET_CUSTOM_FONT_MANAGER_CLASS->resolveOverride(I)Landroid/graphics/Typeface;
                move-result-object v0
                if-eqz v0, :cond_stock_font
                return-object v0
                :cond_stock_font
            """.trimIndent(),
        )
    }
}
