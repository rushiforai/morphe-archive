package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly

private val hermesPatch = patch {
    execute {
        FlameBuild.validate(packageMetadata)
        val bundle = resourceFile(FlameBuild.assetPath)
        if (!bundle.isFile) throw PatchException("Missing Flame Hermes bytecode asset.")
        val dex = resourceFile(FlameBuild.startupDexPath)
        if (!dex.isFile) throw PatchException("Missing Flame startup DEX.")
        FlameBuild.validateStartupDex(dex.readBytes())
        bundle.writeBytes(PremiumEdits.apply(bundle.readBytes()))
    }
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes paywall restrictions.",
    default = true,
) {
    compatibleWith(FlameBuild.compatibility)
    dependsOn(hermesPatch)
    execute {
        // Edited here, not in the raw DEX file: Morphe rebuilds every DEX file that a patch changes from its own
        // classes, which silently discards raw edits.
        CheckLicenseFingerprint.method.returnEarly()
    }
}
