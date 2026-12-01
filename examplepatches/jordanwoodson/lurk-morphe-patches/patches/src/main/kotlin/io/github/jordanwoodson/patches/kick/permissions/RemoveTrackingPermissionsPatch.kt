package io.github.jordanwoodson.patches.kick.permissions

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.KICK
import io.github.jordanwoodson.patches.shared.apps.removeTrackingPermissions

@Suppress("unused")
val removeTrackingPermissionsPatch = resourcePatch(
    name = "Remove tracking permissions",
    description = "Removes advertising ID, ad attribution and install referrer permissions when patching.",
) {
    removeTrackingPermissions(KICK)
}
