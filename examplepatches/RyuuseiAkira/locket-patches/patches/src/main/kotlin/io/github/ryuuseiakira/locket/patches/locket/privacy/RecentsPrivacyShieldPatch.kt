// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/RecentsPrivacyShieldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Standalone Hide Locket in Recents (App Switcher) patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Recents screenshot privacy toggle concept)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `LocketLifecycle.onActivityResumed` / `LocketLifecycle.applyRecentsPrivacy(Activity)`.
 * Mechanism: On Android 13+ (API 33+), calls `Activity.setRecentsScreenshotEnabled(!active)` to
 * keep Locket's App Switcher card blank without setting `FLAG_SECURE` or blocking in-app
 * screenshots (no-op on API 26–32 to avoid `FLAG_SECURE` conflicts).
 * Constraint: Standalone live toggle in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val recentsPrivacyShieldPatch = patch(
    name = "Hide Locket in Recents",
    description = "Blanks Locket's thumbnail in Android's Recent Apps switcher on Android 13+ without requiring biometric lock and without breaking in-app screenshots. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.RECENTS_PRIVACY_SHIELD)
    }
}
