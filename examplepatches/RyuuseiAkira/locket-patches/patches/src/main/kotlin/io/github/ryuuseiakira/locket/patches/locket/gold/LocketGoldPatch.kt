// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/gold/LocketGoldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Locket Gold & cosmetics patch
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
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal val GOLD_COLOR_CHOICES = mapOf(
    "Locket yellow (Stock)" to "#FFD871",
    "Hot pink" to "#FF2D65",
    "Cyan" to "#19F1FF",
    "Lime" to "#88FF6A",
    "Lavender" to "#EAAAFF",
    "Amber" to "#FFB800",
    "White" to "#FFFFFF",
    "Black" to "#000000",
)

internal data class LocketGoldExecutionPlan(
    val appliedFeatures: List<String>,
    val mutations: List<HermesMutation>,
    val applyCustomGoldColor: Boolean,
)

/**
 * Resolves the exact features and Hermes mutations for [locketGoldPatch].
 *
 * When [rawGoldColor] is null or matches [HermesMutation.STOCK_GOLD_HEX] (`"#FFD871"`),
 * custom Gold accent recolouring is skipped (neither [PatchFeatureId.GOLD_COLOR] nor
 * [HermesMutation.ReplaceGoldAccentColor] is queued), preserving prior default-OFF behaviour.
 */
internal fun buildLocketGoldExecutionPlan(rawGoldColor: String?): LocketGoldExecutionPlan {
    val resolved = (rawGoldColor ?: HermesMutation.STOCK_GOLD_HEX).trim().uppercase()
    require(resolved in HermesMutation.ALLOWED_GOLD_HEX_COLORS) {
        "goldColor must be one of ${HermesMutation.ALLOWED_GOLD_HEX_COLORS} (got '$resolved')."
    }
    val applyCustomColor = resolved != HermesMutation.STOCK_GOLD_HEX

    val appliedFeatures = buildList {
        add(PatchFeatureId.UNLOCK_GOLD)
        add(PatchFeatureId.GOLD_RING)
        add(PatchFeatureId.GOLD_BADGE)
        if (applyCustomColor) {
            add(PatchFeatureId.GOLD_COLOR)
        }
    }

    val mutations = buildList {
        add(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGoldSubscriptionOverride",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        add(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "GoldSubscriptionWatcher",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
            ),
        )
        add(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidYearOfTheHorseIconEnabled",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        add(
            HermesMutation.ForceGoldAvatarRing(
                configKey = "withBorderInGold",
            ),
        )
        add(
            HermesMutation.ForceSelfGoldBadge(
                configKey = "gold_badge_enabled",
            ),
        )
        if (applyCustomColor) {
            add(HermesMutation.ReplaceGoldAccentColor(targetHex = resolved))
        }
    }

    return LocketGoldExecutionPlan(
        appliedFeatures = appliedFeatures,
        mutations = mutations,
        applyCustomGoldColor = applyCustomColor,
    )
}

/**
 * Consolidated Locket Gold subscription unlock, local Gold avatar ring & self-only heart badge,
 * and optional patch-time Gold palette accent colour customizer.
 *
 * Combines:
 * 1. Unlock Gold (`androidGoldSubscriptionOverride`, `GoldSubscriptionWatcher`, `androidYearOfTheHorseIconEnabled`).
 * 2. Locket Gold ring & badge (`ForceGoldAvatarRing`, `ForceSelfGoldBadge`; badge defaults OFF in Settings).
 * 3. Gold colour (`ReplaceGoldAccentColor` — active only when `goldColor` differs from stock `#FFD871`).
 */
@Suppress("unused")
val locketGoldPatch = patch(
    name = "Locket Gold & cosmetics",
    description = "Unlocks client-side Locket Gold features (custom app icons, widget frames, camera themes, seasonal Year of the Horse icon), shows the local Gold avatar ring and self-only Gold heart badge (badge defaults OFF), and optionally swaps Gold's #FFD871 accent colour to another built-in palette colour. [Toggle in Settings: Restart; Gold colour is a patch-time option]",
    default = true,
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
        val plan = buildLocketGoldExecutionPlan(goldColor)
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_GOLD)
        markFeatureAppliedInMainApplication(PatchFeatureId.GOLD_RING)
        markFeatureAppliedInMainApplication(PatchFeatureId.GOLD_BADGE)
        if (plan.applyCustomGoldColor) {
            markFeatureAppliedInMainApplication(PatchFeatureId.GOLD_COLOR)
        }

        queueBundleMutations(
            "Locket Gold & cosmetics",
            *plan.mutations.toTypedArray(),
        )
    }
}
