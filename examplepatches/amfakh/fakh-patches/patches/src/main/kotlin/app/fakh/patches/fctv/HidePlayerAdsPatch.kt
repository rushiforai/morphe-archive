/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.fctv

import app.fakh.patches.fctv.shared.Constants.COMPATIBILITY_FCTV
import app.fakh.patches.rbtv.shared.Constants.COMPATIBILITY_RBTV
import app.fakh.patches.rbtv.shared.fixSignatureCheckPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val AD_MANAGER = "Lcom/rblive/common/manager/AdMavenManager;"

private val showPlayerAd = Fingerprint(
    definingClass = AD_MANAGER,
    name = "showPlayerInterstitial",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lsc/l;"),
)

private val preloadPlayerAd = Fingerprint(
    definingClass = AD_MANAGER,
    name = "preloadPlayerInterstitial",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

@Suppress("unused")
val hidePlayerAdsPatch = bytecodePatch(
    name = "Hide player ads",
    description = "Skips AdMaven player interstitials on mobile and TV.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV, COMPATIBILITY_RBTV)
    category("Ads & promotions")
    dependsOn(fixSignatureCheckPatch)

    execute {
        preloadPlayerAd.method.addInstructions(0, "return-void")
        // The player resumes through this callback when no interstitial is shown.
        showPlayerAd.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface { p2, v0 }, Lsc/l;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
        )
    }
}
