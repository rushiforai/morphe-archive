/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/privacy/FbLiteTier2SecondaryDexPatches.kt
// Kotlin / Morphe Patcher / 6 Clean-Room Tier-2 Secondary DEX Micro-Patcher patches (Ghost Read/Typing, Protocol Ads, C2PA, PYMK, Meta AI, Impression Telemetry)

package app.zaxor.patches.fblite.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_PRIVACY
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied

@Suppress("unused")
val fbLiteProtocolGhostReadReceiptShieldPatch = bytecodePatch(
    name = "Facebook Lite Protocol Ghost Read And Typing Shield",
    description = "Reversibly neutralizes msg.action.msyslite.MarkThreadAsRead and SendTypingIndication inside unpacked Superpack secondary DEX files before ART loads them (100% non-root, Android 14+ DCL read-only safe).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.TIER2_GHOST_SEEN) }
}

@Suppress("unused")
val fbLiteProtocolReelsAndFeedAdShieldPatch = bytecodePatch(
    name = "Facebook Lite Protocol Reels And Feed Ad Shield",
    description = "Reversibly neutralizes FB_FEED_ADS_DELIVERY and Reels VPV ad actions inside unpacked Superpack secondary DEX files.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.TIER2_PROTOCOL_ADS) }
}

@Suppress("unused")
val fbLiteC2paGenAiProvenanceStripperPatch = bytecodePatch(
    name = "Facebook Lite C2PA GenAI Provenance Stripper",
    description = "Reversibly neutralizes com.meta.genai.c2pa.ProvenanceSignerFactory and C2paJni inside unpacked Superpack secondary DEX files.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.TIER2_C2PA_STRIPPER) }
}

@Suppress("unused")
val fbLiteProtocolPymkAndUpsellBlockerPatch = bytecodePatch(
    name = "Facebook Lite Protocol PYMK And Upsell Blocker",
    description = "Reversibly neutralizes FBLitePYMKQuery and FBLiteEncryptedBackupsAutoEBUpsellQuery inside unpacked Superpack secondary DEX files.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.TIER2_PROTOCOL_PYMK) }
}

@Suppress("unused")
val fbLiteProtocolMetaAiConsentBlockerPatch = bytecodePatch(
    name = "Facebook Lite Protocol Meta AI Consent Blocker",
    description = "Reversibly neutralizes FBLiteGenAINuxConsentStatusQuery and FBLiteGenAIWriteConsentMutation inside unpacked Superpack secondary DEX files.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.TIER2_PROTOCOL_META_AI) }
}

@Suppress("unused")
val fbLiteProtocolImpressionTelemetryShieldPatch = bytecodePatch(
    name = "Facebook Lite Protocol Impression Telemetry Shield",
    description = "Reversibly neutralizes FBLiteSafetyNoticeImpressionReportMutation and UpdateSharedLinkMetaDataMutation inside unpacked Superpack secondary DEX files.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.TIER2_IMPRESSION_TELEMETRY) }
}
