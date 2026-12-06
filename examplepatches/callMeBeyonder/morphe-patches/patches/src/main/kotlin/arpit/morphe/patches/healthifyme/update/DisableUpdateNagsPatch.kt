package arpit.morphe.patches.healthifyme.update

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.healthifyme.shared.Constants.COMPATIBILITY_HEALTHIFYME

/**
 * Disables both of the app's update nags.
 *
 * `shouldForceUpdateApp()` is the hard gate: when its `"updt_app"` preference is set
 * (FCM `force_update_app` handler or the version check), `AppRedirectionHelper` launches
 * the non-dismissible `ForceUpdateApkActivity` instead of the app. `canRequestUpdate()`
 * is the soft gate used by the in-app update helper to decide whether to show the Play
 * Core prompt. Both are pure local SharedPreferences reads, so forcing them `false`
 * disables the two surfaces while leaving the normal update paths and the stored
 * preferences untouched.
 */
@Suppress("unused")
val disableUpdateNagsPatch = bytecodePatch(
    name = "Disable update nags",
    description = "Disables the hard force-update screen and the soft Play Core update " +
        "prompt, so the app no longer blocks or asks for updates. Users may miss " +
        "security updates.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEALTHIFYME)

    execute {
        // Hard update gate — the only caller launches `ForceUpdateApkActivity`.
        LocalUtilsShouldForceUpdateAppFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Soft Play Core update prompt gate.
        LocalUtilsCanRequestUpdateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
