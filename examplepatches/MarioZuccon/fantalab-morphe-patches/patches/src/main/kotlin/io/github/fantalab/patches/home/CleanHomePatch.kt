/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.home

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.fantalab.patches.hbc.HbcV96Patcher
import io.github.fantalab.patches.shared.COMPATIBILITY

/**
 * Hides the promotional cards of the Asta dashboard. Each flag nulls one React component in the
 * Hermes bundle; the dashboard layout, the Data Center and Serie A tiles, the bottom navigation
 * and the auction screens themselves are not touched.
 */
val cleanHomePatch = patch(
    name = "Clean home screen",
    description = "Hides the promotional cards from the FantaLab Asta dashboard: the Magic " +
        "Auction card with its FREE ACCESS badge and x/10 counter, the Live Auctions strip and " +
        "the news cards row. The Data Center and Serie A tiles, the bottom navigation and the " +
        "auction screens themselves are not modified.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)

    val hideMagicAuctionCardOption = booleanOption(
        key = "hideMagicAuctionCard",
        default = true,
        title = "Hide Magic Auction card",
        description = "Hide the Magic Auction card with its FREE ACCESS badge and x/10 " +
            "participant counter.",
    )

    val hideLiveAuctionsCardOption = booleanOption(
        key = "hideLiveAuctionsCard",
        default = true,
        title = "Hide Live Auctions strip",
        description = "Hide the \"Live Auctions\" section, with its count and auction cards, " +
            "from the Asta dashboard.",
    )

    val hideNewsCardsOption = booleanOption(
        key = "hideNewsCards",
        default = true,
        title = "Hide news cards",
        description = "Hide the news cards row on the Asta and Stagione tabs, including its " +
            "\"All News\" header. The full news page is not modified.",
    )

    execute {
        val options = HbcV96Patcher.HbcOptions(
            hideMagicAuctionCard = hideMagicAuctionCardOption.value!!,
            hideLiveAuctionsCard = hideLiveAuctionsCardOption.value!!,
            hideNewsCards = hideNewsCardsOption.value!!,
        )
        check(options.hideMagicAuctionCard || options.hideLiveAuctionsCard || options.hideNewsCards) {
            "All home cards are still shown; deselect this patch instead"
        }

        val bundle = resourceFile("assets/index.android.bundle")
        val original = bundle.readBytes()
        val patched = HbcV96Patcher.patch(original, options)
        check(patched.size == original.size) {
            "The Hermes patcher changed the bundle size (${original.size} -> ${patched.size})"
        }
        bundle.writeBytes(patched)
        println("  [hbc] home cleanup applied to ${patched.size} bytes of assets/index.android.bundle")
    }
}
