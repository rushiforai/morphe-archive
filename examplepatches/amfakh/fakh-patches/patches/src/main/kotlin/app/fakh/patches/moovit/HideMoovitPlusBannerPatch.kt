/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

/** The Ad-Free Version item has no code that shows it again, so its layout is hidden. */
private val adFreeItemPatch = resourcePatch {
    execute {
        val path = "res/layout/ad_free_menu_fragment.xml"
        decode(path)
        document(path).use { it.documentElement.setAttribute("android:visibility", "gone") }
    }
}

/** The menu banner's (View, boolean) method, which makes the banner's root visible once its state is known. */
private val bannerShowFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/app/plus/MoovitSubscriptionMenuItemFragment;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Z"),
)

@Suppress("unused")
val hideMoovitPlusBannerPatch = bytecodePatch(
    name = "Hide Moovit+ banner",
    description = "Removes the My Moovit+ banner and the Ad-Free Version item from the menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Ads & promotions")
    dependsOn(adFreeItemPatch)

    execute {
        bannerShowFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual { p1, v0 }, Landroid/view/View;->setVisibility(I)V
                return-void
            """,
        )
    }
}
