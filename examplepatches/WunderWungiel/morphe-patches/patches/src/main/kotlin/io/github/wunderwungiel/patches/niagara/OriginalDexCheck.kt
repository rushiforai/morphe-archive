package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import io.github.wunderwungiel.patches.shared.native.NativePatcher

/** Stops before any edit unless the app is the analyzed original. */
internal val originalDexCheck = resourcePatch {
    execute {
        NiagaraBuild.validate(packageMetadata)
        val dex = get("classes.dex")
        if (!dex.isFile || NativePatcher.sha256(dex.readBytes()) != NiagaraBuild.dexSha256) {
            throw PatchException("Niagara Launcher requires the original analyzed classes.dex.")
        }
    }
}
