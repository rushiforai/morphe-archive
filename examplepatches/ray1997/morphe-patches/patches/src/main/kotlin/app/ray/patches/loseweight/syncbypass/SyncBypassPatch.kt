package app.ray.patches.loseweight.syncbypass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.ray.patches.shared.Constants.COMPATIBILITY_LOSEWEIGHT

/**
 * The app only syncs its cloud backup when a Google (Firebase) account is signed in: every sync
 * path is gated on `S1.c.t()` ("is signed in") and the backup is namespaced by the account id
 * returned by `S1.c.s()`. This patch removes that requirement so the app syncs with a self-hosted
 * server without any sign-in.
 *
 * - `S1.c.t()` is forced to `true`, which unblocks the upload trigger and both workers at once.
 * - `S1.c.s()` is pinned to the stable id `local`, so the backup lives at
 *   `user_data/local/remote_backup.json` regardless of account state.
 *
 * The signed-in UI branches (profile screen, account activity) already tolerate a null Firebase
 * user, so forcing the gate on is safe there. Pair this with the Self-hosted sync patch, which
 * points the storage endpoint at your own server.
 */
@Suppress("unused")
val syncBypassPatch = bytecodePatch(
    name = "Sync without sign-in",
    description = "Syncs the cloud backup without signing in to Google. Forces the signed-in " +
        "check on and pins the backup id to \"local\". Use with a self-hosted sync server " +
        "(Self-hosted sync patch).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOSEWEIGHT)

    execute {
        val signedIn = SignedInFingerprint.method
        val signedInCount = signedIn.implementation?.instructions?.toList()?.size
            ?: throw PatchException("The signed-in gate has no body")
        signedIn.removeInstructions(0, signedInCount)
        signedIn.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        val userId = SyncUserIdFingerprint.method
        val userIdCount = userId.implementation?.instructions?.toList()?.size
            ?: throw PatchException("The sync user id method has no body")
        userId.removeInstructions(0, userIdCount)
        userId.addInstructions(0, "const-string v0, \"local\"\nreturn-object v0")
    }
}