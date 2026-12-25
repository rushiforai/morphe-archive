package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val closeToIconPatch = bytecodePatch(
    name = "Close apps into their icon",
    description = "On Samsung phones, makes apps shrink towards their icon when swiping home. Needs Shizuku.",
    default = false,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(originalDexCheck, shizukuClient)
    extendWith("extensions/niagara/runtime.rve")

    execute {
        CloseToIconEdits.checkIconSearch { classDefByOrNull(it) }
        CloseToIconEdits.hookHome { mutableClassDefBy(it) }
    }
}
