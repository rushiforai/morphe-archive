/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/RecentsPrivacyShieldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Standalone Hide Locket in Recents (App Switcher) patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `MainActivity.onResume` (`LocketPatchesEntry.applyWindowPreferences`) and
 * `LocketLifecycle.onActivityPaused` (`LocketDisplayRefresh.applyRecentsPrivacy` / `onActivityPaused`).
 * Mechanism: On Android 13+ (API 33+), calls `Activity.setRecentsScreenshotEnabled(false)` to keep
 * Locket's App Switcher card blank without disabling in-app screenshots; on Android 8–12 (API 26–32),
 * applies a pause-time `FLAG_SECURE` snapshot shield cleanly coordinated with `LocketAppLock`.
 * Constraint: Standalone live toggle in Zaxor Locket Settings (default OFF).
 */
@Suppress("unused")
val recentsPrivacyShieldPatch = patch(
    name = "Hide Locket in Recents",
    description = "Blanks Locket's thumbnail in Android's Recent Apps switcher without requiring biometric lock and without breaking in-app screenshots on Android 13+. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.RECENTS_PRIVACY_SHIELD)
    }
}
