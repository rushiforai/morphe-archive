package app.gngpatch.patches.oqee.update

import app.morphe.patcher.Fingerprint

/** Oldest version code that the backend accepts, from the `min_app_versions` response. */
internal object AppVersionGetMinVersionCodeFingerprint : Fingerprint(
    definingClass = "Lnet/oqee/core/repository/model/AppVersion;",
    name = "getMinVersionCode",
    returnType = "Ljava/lang/Integer;",
    parameters = listOf(),
)
