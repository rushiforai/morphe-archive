package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Niagara Pro and skips the 7-day trial prompt.",
    default = true,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(originalDexCheck)

    execute {
        NiagaraBuild.validate(packageMetadata)
        PremiumEdits.apply { mutableClassDefBy(it) }
    }
}
