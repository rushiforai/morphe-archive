// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/misc/ShowEmailLoginPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Keep email sign-in & sign-up visible on re-signed builds
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (androidAuthConfig email-first login override)

package io.github.ryuuseiakira.locket.patches.locket.misc

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidAuthConfig()` inside Hermes HBC v96 (`assets/index.android.bundle`).
 * Mechanism: Guards `androidAuthConfig()` behind `RNFBConfigModule["android_auth_config"]` to
 * return Locket's own bundled email-first `auth_config` JSON string so Remote Config cannot hide
 * email sign-in / sign-up on re-signed builds.
 * Constraint: Restart required after toggling in Akira Patches Settings.
 */
@Suppress("unused")
val showEmailLoginPatch = patch(
    name = "Always show email sign-in",
    description = "Keeps email sign-in and sign-up visible even when Remote Config switches login to phone-only. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
