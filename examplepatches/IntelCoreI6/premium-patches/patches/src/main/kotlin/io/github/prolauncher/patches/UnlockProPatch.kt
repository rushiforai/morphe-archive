package io.github.prolauncher.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.prolauncher.patches.shared.Constants.COMPATIBILITY_PRO_LAUNCHER

/**
 * Private owner-testing build of Pro Launcher with its Pro checks forced on.
 *
 * RevenueCat's responses are mapped into an immutable SubscriberInfo object,
 * and every premium feature gate reads its isPro() getter. Making that getter
 * return true also covers the initial default state and later refreshes, so no
 * paid entitlement, account, or network response is required.
 */
@Suppress("unused")
val unlockProLauncherPatch = patch(
    name = "Auto-unlock Pro membership",
    description = "Makes Pro Launcher treat the build as an active Pro member and removes split-required manifest flags so its standalone base APK installs. For private owner-testing builds only.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PRO_LAUNCHER)

    execute {
        // The getter is a two-instruction boolean read with one local register.
        // Returning true here leaves the RevenueCat integration, preferences,
        // and all other app behavior untouched.
        ProEntitlementGetterFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // The supplied v2.4.6 download is the base module of a split install.
        // Its manifest tells Android 12+ that ABI and density splits are
        // required, so a standalone re-signed base APK is rejected with
        // INSTALL_FAILED_MISSING_SPLIT. Dropping the requirements makes the
        // base pass installation on its own, as Morphe's split-archive merger
        // does. The complete launcher UI still needs the companion splits.
        // On a merged APK these attributes are absent, so this is a no-op.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.removeAttribute("android:requiredSplitTypes")
            manifest.root.removeAttribute("android:splitTypes")
        }
    }
}
