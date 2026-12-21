package app.template.patches.truecaller.misc.gms

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.truecaller.shared.overrideReadFeatureToggles

// Truecaller has two Google sign-ins for Drive backup, picked by the Firebase toggle
// "backupGoogleLoginCredManager_61687" (default off). When on, the Drive client is built from a bare
// AuthorizationClient access token with no way to renew it (26.49.9): after about an hour every
// Drive call fails with 401, backup is switched off as "sign-in required", and the cached Drive
// client survives signing in again until the process dies (#268). Off keeps the GoogleSignIn path,
// whose credential asks MicroG RE for a token on each request and retries after a 401.
internal val driveBackupAuthPatch = bytecodePatch {
    execute {
        overrideReadFeatureToggles(listOf("backupGoogleLoginCredManager_61687"), false)
    }
}
