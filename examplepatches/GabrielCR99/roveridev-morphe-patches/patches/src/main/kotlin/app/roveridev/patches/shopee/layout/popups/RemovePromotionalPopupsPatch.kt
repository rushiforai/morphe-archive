/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.layout.popups

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shopee.misc.network.networkHookPatch
import app.roveridev.patches.shopee.misc.settings.patchesMenuPatch
import app.roveridev.patches.shopee.misc.settings.registerWithPatchesMenu

/**
 * The Home screen method that opens the campaign popup over the feed: it adds a full-screen layer
 * with the popup, built by Shopee's DRE engine (page "popup" of the "homepageBanners" bundle)
 * or, on older configurations, by the React Native module "HOME_POPUP".
 */
private const val EXTENSION_CLASS = "Lapp/roveridev/extension/shopee/popups/PromotionalBanners;"

internal object HomePopupFingerprint : Fingerprint(
    definingClass = "Lcom/shopee/app/ui/home/native_home/NativeHomeView;",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("HOME_POPUP", "homepageBanners", "popup"),
)

@Suppress("unused")
val removePromotionalPopupsPatch = patch(
    name = "Remove promotional popups",
    description = "Stops the campaign popup that opens over the Home screen, " +
        "and hides the promotional banner strip under Home's shortcuts.",
) {
    compatibleWith(SHOPEE_BR)

    dependsOn(networkHookPatch, patchesMenuPatch)

    execute {
        // Return before the popup opens while the switch is on. The method takes no parameters
        // and has free registers, so v0 is a local.
        HomePopupFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->hidePopup()Z
                move-result v0
                if-eqz v0, :show_popup
                return-void
                :show_popup
                nop
            """,
        )

        registerWithPatchesMenu(EXTENSION_CLASS)
    }
}
