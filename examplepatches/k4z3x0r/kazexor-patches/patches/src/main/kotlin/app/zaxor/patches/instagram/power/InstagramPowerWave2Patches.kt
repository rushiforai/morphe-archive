/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramPowerWave2Patches.kt
// Kotlin / Morphe Patcher / 5 Clean-Room Instagram Wave 2 Patches

package app.zaxor.patches.instagram.power

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramReelsAutoMutePatch = bytecodePatch(
    name = "Instagram Reels Auto-Mute & Volume Guard",
    description = "Automatically starts Instagram sessions with media volume muted when toggled on in Aurora X0R so Reels never blast audio unexpectedly. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.REELS_AUTO_MUTE) }
}

@Suppress("unused")
val instagramHighResUploadBoostPatch = bytecodePatch(
    name = "Instagram High-Res Media Upload Enabler",
    description = "Unlocks high-bitrate Reels, Story, and 20-item carousel MobileConfig presets inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.HIGH_RES_UPLOAD_BOOST) }
}

@Suppress("unused")
val instagramClipboardLinkSanitizerPatch = bytecodePatch(
    name = "Instagram Clipboard Tracking Auto-Sanitizer",
    description = "Automatically strips igsh, igshid, utm_*, and fbclid tracking query parameters whenever an Instagram URL is copied to the clipboard. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.CLIPBOARD_LINK_SANITIZER) }
}

@Suppress("unused")
val instagramExploreSearchPurgePatch = bytecodePatch(
    name = "Instagram Explore & Search History Purge",
    description = "Blocks recent-search tracking pings at the Tigon network layer and declutters search recommendation clutter. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXPLORE_SEARCH_PURGE)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramHardwareAv1DecodePatch = bytecodePatch(
    name = "Instagram Hardware AV1 & HEVC Reels Decode",
    description = "Exposes hardware AV1/HEVC video decoding presets to reduce heat and battery drain during long Reels sessions. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.HARDWARE_AV1_DECODE) }
}
