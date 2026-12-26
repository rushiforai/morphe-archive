package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val fixTouchDelayPatch = bytecodePatch(
    name = "Fix One UI touch delay",
    description = "Shortens the time Samsung phones ignore touches after swiping home. Works best with Niagara's accessibility service on.",
    default = false,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(originalDexCheck, shizukuClient, resourcePatch {
        execute {
            document("AndroidManifest.xml").use {
                TouchLockoutEdits.addActivity(it)
                TouchLockoutEdits.addSettingsPermission(it)
            }
        }
    })
    extendWith("extensions/niagara/runtime.rve")

    execute {
        NiagaraBuild.validate(packageMetadata)
        TouchLockoutEdits.hookTouches { mutableClassDefBy(it) }
        ReturnSpringEdits.apply({ mutableClassDefBy(it) }, { classDefByOrNull(it) })
    }
}
