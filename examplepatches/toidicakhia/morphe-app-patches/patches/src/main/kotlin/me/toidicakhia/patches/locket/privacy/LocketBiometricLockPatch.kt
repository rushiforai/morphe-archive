package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.addPermission

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val BIOMETRIC_LOCK =
    "Lme/toidicakhia/extension/locket/lock/LocketBiometricLock;"

/**
 * BiometricPrompt.authenticate() throws SecurityException without the
 * USE_BIOMETRIC permission, which stock Locket never declares.
 */
private val locketBiometricPermissionPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            manifest.addPermission("android.permission.USE_BIOMETRIC")
        }
    }
}

/**
 * Locks Locket behind fingerprint, face, or device PIN after the
 * configured timeout in the background (default 1 minute, adjustable
 * in Locket Extra). Off by default until enabled in Locket Extra.
 * Requires Android 8.1+ with biometric support; no-op below that.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketBiometricLockPatch = bytecodePatch(
    name = "App biometric lock",
    description = "Locks Locket behind fingerprint, face, or device PIN after a " +
        "timeout in the background. Off by default; enable it in Locket Extra.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketBiometricPermissionPatch)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markBiometricLockPatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $BIOMETRIC_LOCK->apply(Landroid/app/Activity;)V")
        }
    }
}
