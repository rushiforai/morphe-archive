package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.patch.resourcePatch

/** Stops before any edit unless the app is the analyzed original. */
internal val originalDexCheck = resourcePatch {
    execute {
        MobiOfficeBuild.validate(packageMetadata)
        MobiOfficeBuild.dexSha256.keys.forEach { path -> MobiOfficeBuild.validateDex(path, get(path)) }
    }
}
