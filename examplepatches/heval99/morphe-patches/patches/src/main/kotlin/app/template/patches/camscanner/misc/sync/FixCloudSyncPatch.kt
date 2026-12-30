package app.template.patches.camscanner.misc.sync

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.camscanner.SyncSignatureGuardFingerprint
import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER

/**
 * SyncThread skips the whole document sync when the installed signing certificate is not one of
 * the two original ones, so a re-signed build shows an empty file list after sign-in. The guard
 * returns true to skip; forcing false lets the sync run.
 */
@Suppress("unused")
val fixCloudSyncPatch = bytecodePatch(
    name = "Fix cloud sync",
    description = "Lets the file list sync in a re-signed app.",
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    dependsOn(resignedBuildPatch)

    execute {
        SyncSignatureGuardFingerprint.method.returnEarly(false)
    }
}
