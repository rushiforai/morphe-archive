/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.ads

import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shopee.misc.network.networkHookPatch
import app.roveridev.patches.shopee.misc.settings.patchesMenuPatch
import app.roveridev.patches.shopee.misc.settings.registerWithPatchesMenu

@Suppress("unused")
val removeSponsoredItemsPatch = patch(
    name = "Remove sponsored items",
    description = "Removes paid placements (marked Anúncio or Ad) from search results, " +
        "the Home feed, search suggestions and recommendations.",
) {
    compatibleWith(SHOPEE_BR)

    dependsOn(networkHookPatch, patchesMenuPatch)

    execute {
        registerWithPatchesMenu("Lapp/roveridev/extension/shopee/ads/SponsoredItems;")
    }
}
