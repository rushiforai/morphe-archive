/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/feed/FbLiteWave4ApexPatches.kt
// Kotlin / Morphe Patcher / 5 Clean-Room Wave 4 Apex patches (Recalled Message Vault, Force SDR Anti-HDR, Shelf Hider, Anti-Phishing, Flip-to-Hide)

package app.zaxor.patches.fblite.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_PRIVACY
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_SECURITY
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied

@Suppress("unused")
val fbLiteRecalledMessageVaultPatch = bytecodePatch(
    name = "Facebook Lite Anti-Unsend And Recalled Message Vault",
    description = "Neutralizes msg.action.msyslite.GlobalMessageDelete inside unpacked Superpack secondary DEX files and captures visible chat messages into an offline 200-entry ring buffer viewable in Aurora Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.RECALLED_MESSAGE_VAULT) }
}

@Suppress("unused")
val fbLiteForceSdrAntiHdrBrightnessPatch = bytecodePatch(
    name = "Facebook Lite Force SDR Anti-HDR Brightness",
    description = "Locks window color mode to SDR and prevents HDR Reels videos from spiking screen brightness at night.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.FORCE_SDR_ANTI_HDR) }
}

@Suppress("unused")
val fbLiteStoriesAndReelsShelfHiderPatch = bytecodePatch(
    name = "Facebook Lite Stories And Reels Shelf Hider",
    description = "Hides top Stories and Reels shelves from the news feed for a distraction-free reading layout.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.STORIES_REELS_SHELF_HIDER) }
}

@Suppress("unused")
val fbLiteAntiPhishingPunycodeGuardPatch = bytecodePatch(
    name = "Facebook Lite Anti-Phishing Punycode Guard",
    description = "Detects xn-- Punycode homograph and lookalike phishing domains before opening external links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SECURITY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.ANTIPHISHING_PUNYCODE_GUARD) }
}

@Suppress("unused")
val fbLiteFlipToHidePanicShieldPatch = bytecodePatch(
    name = "Facebook Lite Flip-to-Hide Panic Shield",
    description = "Detects placing your phone face-down and immediately hides Facebook Lite to Home while engaging App Lock.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SECURITY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.FLIP_TO_HIDE_PANIC) }
}
