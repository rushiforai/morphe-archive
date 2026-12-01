package io.github.jordanwoodson.patches.kick.clone

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.KICK
import io.github.jordanwoodson.patches.shared.apps.cloneApp

@Suppress("unused")
val cloneAppPatch = resourcePatch(
    name = "Clone app",
    description = "Choose a package name when patching to install a second copy with separate settings and sign-in.",
    default = false,
) {
    cloneApp(KICK)
}
