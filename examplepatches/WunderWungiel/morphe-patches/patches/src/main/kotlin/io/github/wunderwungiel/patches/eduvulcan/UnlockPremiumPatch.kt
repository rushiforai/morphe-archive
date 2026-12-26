package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.rawResourcePatch
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.arm64Only

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes purchase prompts.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    availability(arm64Only)
    execute {
        EduVulcanBuild.validate(packageMetadata)
        EduVulcanBuild.patchNative(get(EduVulcanBuild.nativePath), PremiumEdits::apply)
        NativeLibraries.otherAbiDirectories(EduVulcanBuild.nativePath, listApkEntries("lib/"), get("lib")).forEach { delete(it) }
    }
}
