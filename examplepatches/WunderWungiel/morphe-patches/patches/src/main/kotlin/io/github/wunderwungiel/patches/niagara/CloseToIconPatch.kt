package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.patch

@Suppress("unused")
val closeToIconPatch = patch(
    name = "Close apps into their icon",
    description = "On Samsung phones, makes apps shrink towards their icon when swiping home. Needs Shizuku.",
    default = false,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(analyzedBuildCheck, shizukuClient)
    extendWith("extensions/niagara.mpe")

    execute {
        CloseToIconEdits.openIconSearch()
        CloseToIconEdits.hookHome()
    }
}
