/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/LocketPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 / Independent Privacy & Security patches (8 patches) for Locket 2.6.0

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
    name = "Locket Zero-Telemetry & Sentry Blocker",
    description = "Disables AppsFlyer attribution, Sentry crash uploaders, and background analytics beacons.",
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
    name = "Locket TLS Pinning & Integrity Guard",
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
    name = "Locket Biometric & PIN Vault Lock",
    description = "Locks Locket behind a local PIN gate when returning from background with panic blur protection.",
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
    name = "Locket Recents Veil & Push Privacy",
    description = "Applies FLAG_SECURE in Recent Apps and masks sender previews on lockscreen push notifications.",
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
    name = "Locket EXIF & GPS Metadata Scrubber",
    description = "Losslessly strips GPS coordinates, camera serials, and EXIF metadata before photo upload.",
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
val locketScreenshotPiiMaskerPatch = bytecodePatch(
    name = "Locket Screenshot Unblock & PII Masker",
    description = "Allows screenshots cleanly and masks personal email and phone rows inside Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_PRIVACY)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.SCREENSHOT_PII)
    }
}

@Suppress("unused")
val locketFriendMuteQuietDndPatch = bytecodePatch(
    name = "Locket Friend Mute, Lookup & Quiet DND",
    description = "Mutes per-friend streak nudges, schedules quiet-hours DND, and enhances @username lookup.",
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
