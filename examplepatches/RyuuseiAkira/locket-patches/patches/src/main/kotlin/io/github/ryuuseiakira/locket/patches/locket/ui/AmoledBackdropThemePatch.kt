// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/AmoledBackdropThemePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live AMOLED pitch-black & custom backdrop theme
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (BackdropColorModule / ChromeRampViewManager / ColorFillViewManager override concept)

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_BACKDROP_THEME_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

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

/**
 * Attachment:
 * 1. `ChromeRampViewManager.setColor(View, Integer)`
 * 2. `ColorFillViewManager.setColor(View, Integer)`
 *
 * Mechanism:
 * Leaves `BackdropColorModule.getBackdropColor` untouched so JS always computes and caches each
 * photo's genuine backdrop color, while `LocketBackdropTheme.onManagerSetColor` records each
 * view's true stock color and paints the selected AMOLED / dark palette RGB channels (preserving
 * original alpha) live. Toggling OFF or enabling Master Pause immediately repaints real colors.
 * Constraint: Requires `0` local registers; live toggleable (default OFF).
 */
@Suppress("unused")
val amoledBackdropThemePatch = patch(
    name = "AMOLED black & custom backdrop theme",
    description = "Overrides Locket's dynamic feed & history backdrop colors live to Pure AMOLED Black (#000000) or 6 curated dark palettes with zero restart. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
        description = "Fixed dark color surface used when AMOLED backdrop theme is turned ON (live switchable in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value in ALLOWED_THEME_PRESETS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AMOLED_BACKDROP_THEME)
        val resolved = (backdropThemePreset ?: "amoled_black").takeIf { it in ALLOWED_THEME_PRESETS }
            ?: "amoled_black"
        applyPatchDefaultInMainApplication(PatchOptionId.BACKDROP_THEME_PRESET, resolved)

        // Override RGB on ChromeRampViewManager.setColor & ColorFillViewManager.setColor (zero local regs needed).
        // BackdropColorModule.getBackdropColor is intentionally left unhooked so JS caches genuine
        // photo colors and toggling AMOLED OFF / Master Pause restores real colors live.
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
                    invoke-static/range {p0 .. p2}, $LOCKET_BACKDROP_THEME_CLASS->onManagerSetColor(Ljava/lang/Object;Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object p2
                """.trimIndent(),
            )
        }
    }
}
