/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramPrivacyPatches.kt
// Kotlin / Morphe Patcher / 9 Clean-Room Instagram Privacy & Security patches

package app.zaxor.patches.instagram.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.HOOKS_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramGhostStoryViewerPatch = bytecodePatch(
    name = "Instagram Ghost Story Viewer Shield",
    description = "Suppresses outbound Story seen-receipt pings while keeping Instagram Live broadcasts 100% untouched. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_STORY_VIEWER)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramGhostDmReadReceiptPatch = bytecodePatch(
    name = "Instagram Ghost DM Read-Receipt Blocker",
    description = "Prevents Direct Message threads from sending seen/read watermarks when active. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_DM_READ_RECEIPT)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramStealthDmTypingPatch = bytecodePatch(
    name = "Instagram Stealth DM Typing Blocker",
    description = "Suppresses outbound Direct Message typing activity indicators when active. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STEALTH_DM_TYPING)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramEphemeralScreenshotShieldPatch = bytecodePatch(
    name = "Instagram Ephemeral Screenshot Alert Shield",
    description = "Suppresses ephemeral media screenshot notification pings when active. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EPHEMERAL_SCREENSHOT_SHIELD)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramCleanShareUrlsPatch = bytecodePatch(
    name = "Instagram Clean Share Tracking URLs",
    description = "Strips igsh, igshid, utm_*, and fbclid tracking query parameters from shared Instagram links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.CLEAN_SHARE_URLS) }
}

@Suppress("unused")
val instagramZeroAdIdTelemetryPatch = bytecodePatch(
    name = "Instagram Zero Advertising ID & Telemetry Guard",
    description = "Neutralizes Google Advertising ID lookups inside Instagram for enhanced privacy hygiene.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ZERO_AD_ID_TELEMETRY)
        // Structural hook on AdvertisingIdClient.getAdvertisingIdInfo(Context) -> return null when enabled
        val adIdClient = classDefByOrNull("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;")
        if (adIdClient != null && !adIdClient.type.startsWith(EXTENSION_PREFIX)) {
            val mut = mutableClassDefBy(adIdClient.type)
            mut.methods.firstOrNull {
                it.name == "getAdvertisingIdInfo" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
                    it.implementation != null &&
                    (it.implementation!!.registerCount - 1) >= 1
            }?.let { m ->
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldSuppressAdvertisingId()Z
                        move-result v0
                        if-eqz v0, :allow_ad_id
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("allow_ad_id", m.getInstruction(0)),
                )
            }
        }
    }
}

@Suppress("unused")
val instagramBiometricPinLockPatch = bytecodePatch(
    name = "Instagram Biometric & PBKDF2 PIN Lock",
    description = "Locks Instagram behind a local PBKDF2-HMAC-SHA256 PIN prompt when resuming from background.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.BIOMETRIC_PIN_LOCK) }
}

@Suppress("unused")
val instagramRecentsPrivacyShieldPatch = bytecodePatch(
    name = "Instagram Recents Thumbnail Privacy Shield",
    description = "Applies FLAG_SECURE to mask Instagram thumbnails in the Android Recents overview.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.RECENTS_PRIVACY_SHIELD) }
}

@Suppress("unused")
val instagramProxyRouterPatch = bytecodePatch(
    name = "Instagram Per-App HTTP & SOCKS5 Proxy Router",
    description = "Routes Instagram JVM network traffic through a user-configured HTTP or SOCKS5 proxy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.PROXY_ROUTER) }
}
