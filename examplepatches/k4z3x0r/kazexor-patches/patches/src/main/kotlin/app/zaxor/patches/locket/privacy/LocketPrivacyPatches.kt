/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/LocketPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 / Privacy & Security patches (8 patches) for Locket 2.6.0

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_PRIVACY
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installJpegCompressionAndExifHook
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

@Suppress("unused")
val locketStealthGhostModePatch = bytecodePatch(
    name = "Locket Stealth Moment & Chat Ghost",
    description = "Suppresses moment view and typing beacons and supports private Only-Me journal posting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GHOST_MODE)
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

@Suppress("unused")
val locketRecentsPushPrivacyPatch = bytecodePatch(
    name = "Locket Screen and Notification Privacy",
    description = "Restrict screenshots and mark public notifications as private.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.RECENTS_PUSH)
        installNotificationPrivacyHook()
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
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.EXIF_SCRUBBER)
        installJpegCompressionAndExifHook()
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
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FRIEND_DND)
        installNotificationPrivacyHook()
    }
}
