package app.ray.patches.ricoh.suppresswarning

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * The MFP screen's permission check. It builds a list of runtime permissions and shows the
 * "not permitted to use all functions" dialog when one is denied. The permission below is only
 * added on Android 16+, and the literal is unique to this method.
 */
internal object PermissionWarningFingerprint : Fingerprint(
    filters = listOf(
        string("android.permission.ACCESS_LOCAL_NETWORK"),
    ),
)
