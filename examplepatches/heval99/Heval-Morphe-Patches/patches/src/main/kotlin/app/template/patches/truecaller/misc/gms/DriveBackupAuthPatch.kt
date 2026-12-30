package app.template.patches.truecaller.misc.gms

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.truecaller.shared.overrideReadFeatureToggles

// Truecaller has two Google sign-ins for Drive backup, picked by the Firebase toggle
// "backupGoogleLoginCredManager_61687" (default off). When on, the Drive client is built from a bare
// AuthorizationClient access token with no way to renew it (26.49.9): after about an hour every
// Drive call fails with 401, backup is switched off as "sign-in required", and the cached Drive
// client survives signing in again until the process dies (#268). Off keeps the GoogleSignIn path,
// whose credential asks MicroG RE for a token on each request and retries after a 401.
//
// Truecaller shows every other Drive failure as "check your internet connection" and logs nothing, so
// DriveBackupLog writes the exception to logcat under "Morphe-DriveBackup", where a user can find it (#268),
// without the request addresses: that of an upload works without signing in.
internal const val DRIVE_BACKUP_LOG = "Lapp/template/extension/truecaller/DriveBackupLog;"

internal val driveBackupAuthPatch = bytecodePatch {
    extendWith("extensions/truecaller.mpe")

    execute {
        overrideReadFeatureToggles(listOf("backupGoogleLoginCredManager_61687"), false)

        DriveBackupErrorFingerprint.method.apply {
            // The exception is the last parameter whether the method is static or not.
            val exception = implementation!!.registerCount - 1
            if (exception > 15) throw PatchException("Drive backup error mapper keeps its exception in v$exception")
            addInstructionsChecked(0, "invoke-static { v$exception }, $DRIVE_BACKUP_LOG->failed(Ljava/lang/Throwable;)V")
        }
    }
}
