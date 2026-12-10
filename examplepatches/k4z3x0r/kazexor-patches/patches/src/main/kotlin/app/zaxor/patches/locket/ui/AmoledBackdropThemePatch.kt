/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/AmoledBackdropThemePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live AMOLED Pitch-Black & Custom Backdrop Theme

package app.zaxor.patches.locket.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_BACKDROP_THEME_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private const val BACKDROP_COLOR_MODULE_CLASS = "Lcom/locket/Locket/BackdropColor/BackdropColorModule;"
private const val CHROME_RAMP_MANAGER_CLASS = "Lcom/locket/Locket/ChromeRamp/ChromeRampViewManager;"
private const val COLOR_FILL_MANAGER_CLASS = "Lcom/locket/Locket/ColorFill/ColorFillViewManager;"

private val ALLOWED_THEME_PRESETS = setOf(
    "amoled_black",
    "midnight_navy",
    "obsidian_gray",
    "rose_noir",
    "emerald_night",
    "warm_espresso",
    "royal_indigo",
)

private val getBackdropColorFingerprint = Fingerprint(
    definingClass = BACKDROP_COLOR_MODULE_CLASS,
    name = "getBackdropColor",
    parameters = listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
    returnType = "V",
)

/**
 * Attachment:
 * 1. `BackdropColorModule.getBackdropColor(String, Promise)`
 * 2. `ChromeRampViewManager.setColor(View, Integer)`
 * 3. `ColorFillViewManager.setColor(View, Integer)`
 *
 * Mechanism:
 * When enabled live in Settings, immediately resolves `getBackdropColor` with the user's selected
 * AMOLED / dark palette hex (skipping Glide thumbnail decoding) and overrides `ChromeRamp` and
 * `ColorFill` RGB channels while preserving original alpha.
 */
@Suppress("unused")
val amoledBackdropThemePatch = patch(
    name = "AMOLED black & custom backdrop theme",
    description = "Overrides Locket's dynamic feed & history backdrop colors live to Pure AMOLED Black (#000000) or 6 curated dark palettes with zero restart. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val backdropThemePreset by stringOption(
        key = "backdropThemePreset",
        default = "amoled_black",
        values = mapOf(
            "AMOLED Pure Black (#000000)" to "amoled_black",
            "Midnight Navy (#070D19)" to "midnight_navy",
            "Obsidian Dark (#111216)" to "obsidian_gray",
            "Rose Noir (#170910)" to "rose_noir",
            "Emerald Night (#07140E)" to "emerald_night",
            "Warm Espresso (#160F0A)" to "warm_espresso",
            "Royal Indigo (#0E0A1D)" to "royal_indigo",
        ),
        title = "Default backdrop theme",
        description = "Fixed dark color surface used when AMOLED backdrop theme is turned ON (live switchable).",
        required = false,
    ) { value -> value in ALLOWED_THEME_PRESETS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AMOLED_BACKDROP_THEME)
        val resolved = (backdropThemePreset ?: "amoled_black").takeIf { it in ALLOWED_THEME_PRESETS }
            ?: "amoled_black"
        applyPatchDefaultInMainApplication(PatchOptionId.BACKDROP_THEME_PRESET, resolved)

        // 1. Short-circuit BackdropColorModule.getBackdropColor when theme is active.
        val backdropMethod = getBackdropColorFingerprint.method
        if (backdropMethod.localRegisterCount() < 1) {
            throw PatchException("BackdropColorModule.getBackdropColor needs >= 1 local register.")
        }
        backdropMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p2}, $LOCKET_BACKDROP_THEME_CLASS->tryResolveOverrideBackdrop(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_stock_backdrop
                return-void
                :cond_stock_backdrop
            """.trimIndent(),
        )

        // 2. Override RGB on ChromeRampViewManager.setColor & ColorFillViewManager.setColor (zero local regs needed).
        for (managerType in listOf(CHROME_RAMP_MANAGER_CLASS, COLOR_FILL_MANAGER_CLASS)) {
            val managerClass = mutableClassDefBy(managerType)
            val setColorMethod = managerClass.methods.singleOrNull { m ->
                m.name == "setColor" &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[1].toString() == "Ljava/lang/Integer;"
            } ?: throw PatchException("Could not locate setColor(*, Integer) on $managerType.")

            setColorMethod.addInstructions(
                0,
                """
                    invoke-static {p1, p2}, $LOCKET_BACKDROP_THEME_CLASS->overrideColorInt(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object p2
                """.trimIndent(),
            )
        }
    }
}
