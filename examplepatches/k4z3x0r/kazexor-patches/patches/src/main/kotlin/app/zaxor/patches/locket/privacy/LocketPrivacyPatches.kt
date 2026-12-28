/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/LocketPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 / Privacy & Security patches (8 patches) for Locket 2.6.0

package app.zaxor.patches.locket.privacy

import app.zaxor.patches.locket.shared.installPrivateUploadHook
import app.zaxor.patches.locket.shared.installReadReceiptHooks
import app.zaxor.patches.locket.shared.installChatHold
import app.zaxor.patches.locket.shared.installViewReceiptHook
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_PRIVACY
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.jpegEncodingPolicy
import app.zaxor.patches.locket.shared.installNotificationPrivacyHook
import app.zaxor.patches.locket.shared.installOkHttpPinningBypassHook
import app.zaxor.patches.locket.shared.installTelemetryShieldHooks
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketZeroTelemetryBlockerPatch = bytecodePatch(
    name = "Locket Limit Analytics",
    description = "Block selected analytics services at startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TELEMETRY_SHIELD)
        installTelemetryShieldHooks()
    }
}

@Suppress("unused")
val locketTlsIntegrityGuardPatch = bytecodePatch(
    // Quarantined from Morphe discovery. See engineering/catalog-review.json.
    name = null,
    description = "Optionally bypasses OkHttp CertificatePinner and Play Integrity checks for local inspection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TLS_INTEGRITY)
        installOkHttpPinningBypassHook()
    }
}

/** Shared so that Ghost Mode and Chat Peek hook the read request only once. */
private val locketReadReceiptHooksPatch = bytecodePatch {
    execute { installReadReceiptHooks() }
}

@Suppress("unused")
val locketChatPeekPatch = bytecodePatch(
    name = "Locket Chat Peek",
    description = "Read chats without sending read receipts, while moment views are still reported.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch, locketReadReceiptHooksPatch)
    execute {
        installChatHold()
        markLocketFeatureApplied(LocketFeatureId.CHAT_PEEK)
    }
}

@Suppress("unused")
val locketStealthGhostModePatch = bytecodePatch(
    name = "Locket Stealth Moment & Chat Ghost",
    description = "Stops moment view reports and chat read receipts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch, locketReadReceiptHooksPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GHOST_MODE)
        installViewReceiptHook()
    }
}

@Suppress("unused")
val locketBiometricPinLockPatch = bytecodePatch(
    name = "Locket Local PIN Prompt",
    description = "Ask for the configured PIN when returning to Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.APP_LOCK)
    }
}

private val notificationDelivery = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installNotificationPrivacyHook() }
}

@Suppress("unused")
val locketRecentsPushPrivacyPatch = bytecodePatch(
    name = "Locket Screen and Notification Privacy",
    description = "Restrict screenshots and mark public notifications as private.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(notificationDelivery)
    execute {
        markLocketFeatureApplied(LocketFeatureId.RECENTS_PUSH)
    }
}

@Suppress("unused")
val locketExifGpsScrubberPatch = bytecodePatch(
    name = "Locket JPEG Metadata Cleanup",
    description = "Remove EXIF data and comments when encoding JPEG images.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(jpegEncodingPolicy)
    execute {
        markLocketFeatureApplied(LocketFeatureId.EXIF_SCRUBBER)
    }
}

@Suppress("unused")
val locketFriendMuteQuietDndPatch = bytecodePatch(
    name = "Locket Notification Quiet Hours",
    description = "Suppress notifications during the hours set in advanced settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(notificationDelivery)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FRIEND_DND)
    }
}

@Suppress("unused")
val locketContactMaskPatch = bytecodePatch(
    name = "Locket Profile Contact Mask",
    description = "Hide phone and email on the profile screen.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(
            version = "2.6.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688),
            minSdk = 32,
        )),
    ))
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        installLocketContactMask()
        markLocketFeatureApplied(LocketFeatureId.CONTACT_MASK)
    }
}

@Suppress("unused")
val locketPrivateUploadPatch = bytecodePatch(
    name = "Locket Private Upload",
    description = "While on, new photos and videos are sent only to you, even when friends are selected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.PRIVATE_UPLOAD)
        installPrivateUploadHook()
    }
}
