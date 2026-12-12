/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/ScreenshotPrivacyUnblockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor screenshot FLAG_SECURE unblock policy

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import app.zaxor.patches.locket.shared.PatchFeatureId

/**
 * Attachment: `MainActivity.onResume` -> `LocketDisplayRefresh.applyScreenshotPrivacy`.
 * Mechanism: Clears `WindowManager.LayoutParams.FLAG_SECURE` while Locket is active in the foreground
 * when enabled in Aurora X0R Settings, cleanly coordinated with `LocketAppLock` and `LocketPanicShield`.
 */
internal val screenshotPrivacyUnblockPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.SCREENSHOT_PRIVACY_UNBLOCK)
    }
}
