package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks MobiOffice Premium and removes paywall restrictions.",
    default = true,
) {
    compatibleWith(MobiOfficeBuild.compatibility)
    dependsOn(originalDexCheck)

    execute {
        MobiOfficeBuild.validate(packageMetadata)
        val readers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (PremiumEdits.hasPremiumFlagRead(classDef)) readers += classDef.type
        }
        PremiumEdits.apply(::mutableClassDefBy, readers)
    }
}
