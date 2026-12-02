/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.popups

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.fantalab.patches.hbc.HbcV96Patcher
import io.github.fantalab.patches.shared.COMPATIBILITY

/**
 * Hides the promotional React components and the live takeover hook in the Hermes bundle.
 * Rendering `null` or `false` from each removes the promo while alerts, navigation and the real
 * features keep working.
 */
val blockPromoPopupsPatch = patch(
    name = "Block promotional popups",
    description = "Suppresses the Manager-mode plan push and the live-stream promos shown over " +
        "FantaLab: the \"TRY THE MANAGER MODE\" dialog and banner, the premium upsell modal, " +
        "the floating \"GO TO THE LIVE\" widget and the Manager-mode live takeover. " +
        "Alerts, confirmations and the real live/Manager features keep working.",
) {
    compatibleWith(COMPATIBILITY)

    val blockUpsellPopupsOption = booleanOption(
        key = "blockUpsellPopups",
        default = true,
        title = "Block upsell popups",
        description = "Hide the Manager-mode plan push: the \"TRY THE MANAGER MODE\" dialog, " +
            "the contextual Manager banner and the premium upsell modal.",
    )

    val blockLivePromosOption = booleanOption(
        key = "blockLivePromos",
        default = true,
        title = "Block live promos",
        description = "Hide the floating \"GO TO THE LIVE\" widget, the automatic Manager-mode " +
            "live takeover and the demo live banner. The live screens stay reachable manually.",
    )

    val blockDynamicPopupsOption = booleanOption(
        key = "blockDynamicPopups",
        default = false,
        title = "Block server popups",
        description = "Hide the server-driven per-page pending modal. Off by default because " +
            "the same channel can carry non-promotional announcements.",
    )

    execute {
        val options = HbcV96Patcher.HbcOptions(
            blockUpsellPopups = blockUpsellPopupsOption.value!!,
            blockLivePromos = blockLivePromosOption.value!!,
            blockDynamicPopups = blockDynamicPopupsOption.value!!,
        )
        check(options.blockUpsellPopups || options.blockLivePromos || options.blockDynamicPopups) {
            "All popup families are disabled; deselect this patch instead"
        }

        val bundle = resourceFile("assets/index.android.bundle")
        val original = bundle.readBytes()
        val patched = HbcV96Patcher.patch(original, options)
        check(patched.size == original.size) {
            "The Hermes patcher changed the bundle size (${original.size} -> ${patched.size})"
        }
        bundle.writeBytes(patched)
        println("  [hbc] popup patches applied to ${patched.size} bytes of assets/index.android.bundle")
    }
}
