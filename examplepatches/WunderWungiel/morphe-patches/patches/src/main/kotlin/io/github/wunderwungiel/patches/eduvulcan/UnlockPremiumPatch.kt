package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes purchase prompts.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    execute {
        EduVulcanBuild.validate(packageMetadata)
        EduVulcanBuild.patchNative(get(EduVulcanBuild.nativePath), PremiumEdits::apply)
    }
}
