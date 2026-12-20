/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.splitwise.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.jigar.patches.universal.addMenuFlag
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.jigar.patches.universal.menuPatch
import app.splitwise.patches.shared.Constants.COMPATIBILITY_SPLITWISE
import app.splitwise.patches.shared.overrideFeatures

/**
 * The Account tab draws the big "Do more with Splitwise Pro" card and the Pro card whenever these two objects are
 * non-null, and never looks at the feature's visible flag: forcing visible=false leaves both on screen. Returning
 * null is the only thing the screen respects.
 */
private val proAdConfig = Fingerprint(
    definingClass = "Lcom/Splitwise/SplitwiseMobile/data/ProAccountCardFeatureStatus;",
    name = "getProAdConfiguration",
    returnType = "Lcom/Splitwise/SplitwiseMobile/data/ProAccountCardFeatureStatus" + '$' + "ProAdConfiguration;",
    parameters = listOf(),
)

private val proSubscriptionConfig = Fingerprint(
    definingClass = "Lcom/Splitwise/SplitwiseMobile/data/ProAccountCardFeatureStatus;",
    name = "getProSubscriptionConfiguration",
    returnType = "Lcom/Splitwise/SplitwiseMobile/data/ProAccountCardFeatureStatus" + '$' + "ProSubscriptionConfiguration;",
    parameters = listOf(),
)

/** Tells the Jigar Morphe screen this patch was applied. */
private val proAdsFlag = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.proads") }
    }
}

@Suppress("unused")
val hideProAdsPatch = bytecodePatch(
    name = "Hide Pro ads and upsells",
    description = "Removes Splitwise's ads, the Pro upsells and cards, the Pro tour, the hiring promo and the " +
        "rate-the-app prompt.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPLITWISE)
    dependsOn(menuPatch, proAdsFlag)
    extendWith("extensions/extension.mpe")

    execute {
        // The Account tab's Pro cards ignore the feature flag and check these two objects instead.
        for (card in listOf(proAdConfig, proSubscriptionConfig)) {
            card.matchOrNull()?.method?.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """
            )
        }

        overrideFeatures(exit = "exitAds")
    }
}
