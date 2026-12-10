/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/network/ShowEmailLoginPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Keep email sign-in & sign-up visible on re-signed builds
// Clean-room dynamic patch inspired by toidicakhia/morphe-app-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.locket.network

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `androidAuthConfig()` inside Hermes HBC v96.
 * Mechanism: Guards `androidAuthConfig()` behind `RNFBConfigModule["android_auth_config"]` to
 * return Locket's bundled email-first JSON configuration so Remote Config cannot hide the
 * "Use email instead" login/sign-up flow on patched non-root builds.
 */
@Suppress("unused")
val showEmailLoginPatch = patch(
    name = "Always show email sign-in",
    description = "Keeps email sign-in and sign-up visible even when Remote Config switches login to phone-only. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SHOW_EMAIL_LOGIN)

        queueBundleMutations(
            "Always show email sign-in",
            HermesMutation.ShowEmailLogin(
                configKey = "android_auth_config",
            ),
        )
    }
}
