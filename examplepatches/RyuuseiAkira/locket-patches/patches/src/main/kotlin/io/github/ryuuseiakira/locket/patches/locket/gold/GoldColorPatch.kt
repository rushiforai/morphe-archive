// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/gold/GoldColorPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Customize Locket Gold theme accent colour
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (commit 79ee42de: Gold colour object-value buffer palette swap)

package io.github.ryuuseiakira.locket.patches.locket.gold

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val GOLD_COLOR_CHOICES = mapOf(
    "Locket yellow (Stock)" to "#FFD871",
    "Hot pink" to "#FF2D65",
    "Cyan" to "#19F1FF",
    "Lime" to "#88FF6A",
    "Lavender" to "#EAAAFF",
    "Amber" to "#FFB800",
    "White" to "#FFFFFF",
    "Black" to "#000000",
)

/**
 * Attachment: Gold theme object entry (`#FFD871` identity & accent string IDs) structurally
 * located inside the HBC v96 object-value buffer of `assets/index.android.bundle`.
 * Mechanism: Points both `#FFD871` string references at another built-in Locket palette hex string
 * without altering the string table (leaving bundled icon-font hashes intact).
 * Constraint: Patch-time option (default OFF; choose `goldColor` when patching).
 */
@Suppress("unused")
val goldColorPatch = patch(
    name = "Gold colour",
    description = "Changes Locket Gold's yellow theme, badge, and profile accent to another built-in colour from Locket's palette. [Patch-time option]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val goldColor by stringOption(
        key = "goldColor",
        default = HermesMutation.STOCK_GOLD_HEX,
        values = GOLD_COLOR_CHOICES,
        title = "Gold accent colour",
        description = "Accent colour used by the Gold theme, badge, and profile.",
        required = false,
    ) { value -> value == null || value.trim().uppercase() in HermesMutation.ALLOWED_GOLD_HEX_COLORS }

    execute {
        val resolved = (goldColor ?: HermesMutation.STOCK_GOLD_HEX).trim().uppercase()
        if (resolved != HermesMutation.STOCK_GOLD_HEX) {
            markFeatureAppliedInMainApplication(PatchFeatureId.GOLD_COLOR)
            queueBundleMutations(
                "Gold colour",
                HermesMutation.ReplaceGoldAccentColor(targetHex = resolved),
            )
        }
    }
}
