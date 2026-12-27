package io.github.slyakotdev.patches.childgrowthtracker.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.childgrowthtracker.shared.overrideBooleanPreferences

/**
 * Suspend function that compares the signing certificate and package name with the original ones
 * (`au8.k` in A.2026.11.12, `qi9.j` in A.2026.12.15).
 */
internal object InstallValidationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("App is not valid", "fail_signature", "fail_package"),
)

/**
 * Internal patch: skips the app's own check for re-signed installs.
 *
 * On a mismatch the app reports the install to the developer and, depending on a remote setting,
 * switches to trial mode (1 child, 3 measurements), which takes priority over every purchase. The
 * setting defaults to "on", so an install that starts offline is limited as well.
 */
internal val installValidationBypassPatch = patch(
    description = "Skips the app's signature check, which can switch a re-signed install to trial mode.",
) {
    dependsOn(pairIpBypassPatch)

    execute {
        // The only caller compares the result with COROUTINE_SUSPENDED and otherwise ignores it.
        InstallValidationFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Installs that were already limited have the flag stored on the device.
        overrideBooleanPreferences(false, "trial_mode")
    }
}
