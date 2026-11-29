/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.detik

import app.fakh.patches.detik.shared.Constants.COMPATIBILITY_DETIK
import app.fakh.patches.detik.shared.WEB_ADS
import app.fakh.patches.detik.shared.detikWebClientPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** Flag on each vertical video item that decides whether to show the floating product card and related-products button. */
private object ShortsProductFlagFingerprint : Fingerprint(
    definingClass = "Lorg/detikcom/rss/data/model/pojo/DataShorts;",
    name = "getProductFlag",
    returnType = "Ljava/lang/Boolean;",
)

/** Switch in the detik WebAds extension that hides related product overlays on 20.detik.com vertical videos. */
private object WebHideProductsFingerprint : Fingerprint(
    definingClass = WEB_ADS,
    name = "hideProducts",
    returnType = "Z",
)

@Suppress("unused")
val hideRelatedProductsPatch = patch(
    name = "Hide related products",
    description = "Removes the related product cards and buttons from vertical videos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DETIK)
    category("Ads")
    dependsOn(detikWebClientPatch)

    execute {
        ShortsProductFlagFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return-object p0
            """,
        )
        WebHideProductsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
