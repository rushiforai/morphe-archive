/*
 * Copyright (C) 2026 fyfixCOM
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.shopping

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.ijiami.editIjiamiPayload
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val SHOPPING_MARKER_ASSET = "assets/hx_hide_shopping"

private const val SHOP_LAUNCHER = "Lcom/transsion/player/longvideo/ecommerce/ECommerceShopLauncher;"
private const val SHOP_PROVIDER = "Lcom/transsion/home/adapter/trending/provider/EcommerceProvider;"

private val SHOP_LAUNCH_ENTRIES = listOf("e", "h")

private const val PROVIDER_BIND = "d"

@Suppress("unused")
val hideShoppingPatch = patch(
    name = "Hide shopping",
    description = "Removes the Online Shopping rail from the home feed and the " +
        "\"Shop While You Watch\" panel from the player.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        resourceFile(SHOPPING_MARKER_ASSET, copy = false).writeText("hidden")

        editIjiamiPayload {
            SHOP_LAUNCH_ENTRIES.forEach { entry ->
                methodOrNull(SHOP_LAUNCHER, entry)?.returnEarly()
            }
            methodOrNull(SHOP_PROVIDER, PROVIDER_BIND)?.returnEarly()
        }
    }
}
