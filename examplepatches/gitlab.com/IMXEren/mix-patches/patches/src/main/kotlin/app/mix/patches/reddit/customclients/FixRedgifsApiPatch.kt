/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.customclients

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchDefinition
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

fun fixRedgifsApiPatch(
    extensionPatch: Patch,
    block: PatchDefinition.() -> Unit = {},
) = patch(
    name = "Fix Redgifs API",
    default = true
) {
    dependsOn(
        extensionPatch,
        patch {
            execute {
                Fingerprint(
                    definingClass = "Lapp/mix/extension/shared/fixes/redgifs/BaseFixRedgifsApiPatch;",
                    name = "isPatchIncluded",
                ).method.returnEarly(true)
            }
        }
    )

    block()
}
