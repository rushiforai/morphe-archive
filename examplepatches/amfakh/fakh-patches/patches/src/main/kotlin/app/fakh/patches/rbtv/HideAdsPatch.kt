/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.rbtv

import app.fakh.patches.rbtv.shared.Constants.COMPATIBILITY_RBTV
import app.fakh.patches.fctv.shared.Constants.COMPATIBILITY_FCTV
import app.fakh.patches.rbtv.shared.fixSignatureCheckPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * `ADManager` is the app's own switch for ads (activated users get `disableAD()`). Its only reader is
 * `DirectLinkManager.handleAds`, which opens the ad link in a browser before a match plays. With the switch off it
 * returns "no ad" and the player goes straight on. The class keeps its name; R8 does not rename it.
 */
private object IsEnableAdFingerprint : Fingerprint(
    definingClass = "Lcom/rblive/common/manager/ADManager;",
    name = "isEnableAD",
    returnType = "Z",
)

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the ad link that opens in the browser before a match plays.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RBTV, COMPATIBILITY_FCTV)
    category("Ads & promotions")
    dependsOn(fixSignatureCheckPatch)

    execute {
        // The method only returns a field, so it has no local register: p0 holds the result.
        IsEnableAdFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return p0
            """,
        )
    }
}
