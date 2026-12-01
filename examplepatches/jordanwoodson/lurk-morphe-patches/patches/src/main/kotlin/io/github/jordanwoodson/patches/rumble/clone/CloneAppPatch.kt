package io.github.jordanwoodson.patches.rumble.clone

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.cloneApp

@Suppress("unused")
val cloneAppPatch = resourcePatch(
    name = "Clone app",
    description = "Choose a package name when patching to install a second copy with separate settings and sign-in.",
    default = false,
) {
    cloneApp(
        RUMBLE,
        packageNameDescription = "The package name for the clone. Each install needs its own.",
        packageNameValues = mapOf("Rumble (Lurk)" to "${RUMBLE.packageName}.lurk"),
    )
}
