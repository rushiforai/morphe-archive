package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.patch

@Suppress("unused")
val fixSearchKeyboardPatch = patch(
    name = "Fix search keyboard",
    description = "Shows the keyboard when search is opened right after swiping home, where Niagara sometimes leaves it hidden.",
    default = true,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(analyzedBuildCheck)
    extendWith("extensions/niagara.mpe")

    execute {
        SearchKeyboardEdits.watchRequests()
        SearchKeyboardEdits.hookHome()
    }
}
