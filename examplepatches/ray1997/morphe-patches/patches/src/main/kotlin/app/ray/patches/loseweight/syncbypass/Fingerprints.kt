package app.ray.patches.loseweight.syncbypass

import app.morphe.patcher.Fingerprint

/**
 * `S1.c.t()` — whether a Firebase user is signed in. In 2.4.37 the obfuscated name is `t`.
 *
 * The upload trigger (`DataSyncHelper$a.c`), the upload worker gate (`h.e`) and the download
 * worker gate (`h.b`) all call it, so forcing it true unblocks every sync path at once without
 * a Google sign-in.
 */
internal object SignedInFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type == "LS1/c;" &&
            method.name == "t" &&
            method.returnType == "Z" &&
            method.parameterTypes.isEmpty()
    },
)

/**
 * `S1.c.s()` — the user id that namespaces the backup path (`user_data/<id>/remote_backup.json`,
 * `user_data/<id>/user_data.zip`) and the SharedPreferences sync keys. In 2.4.37 the obfuscated
 * name is `s`.
 *
 * Signed in it returns the Firebase uid, otherwise it falls back to an (empty) SharedPreferences
 * value. The patch pins it to the stable id `local` so the self-hosted server always sees the
 * same backup folder.
 */
internal object SyncUserIdFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type == "LS1/c;" &&
            method.name == "s" &&
            method.returnType == "Ljava/lang/String;" &&
            method.parameterTypes.isEmpty()
    },
)