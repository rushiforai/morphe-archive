package io.github.jordanwoodson.patches.rumble.permissions

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.removeTrackingPermissions

@Suppress("unused")
val removeTrackingPermissionsPatch = resourcePatch(
    name = "Remove tracking permissions",
    description = "Removes advertising ID, ad measurement, install referrer and phone state permissions when " +
        "patching.",
) {
    removeTrackingPermissions(RUMBLE)
}
