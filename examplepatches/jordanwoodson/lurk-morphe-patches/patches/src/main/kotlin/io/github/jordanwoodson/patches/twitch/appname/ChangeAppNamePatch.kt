package io.github.jordanwoodson.patches.twitch.appname

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.TWITCH
import io.github.jordanwoodson.patches.shared.apps.changeAppName

@Suppress("unused")
val changeAppNamePatch = resourcePatch(
    name = "Rename app",
    description = "Sets the name shown in the launcher and Android settings when you patch the app.",
    default = false,
) {
    changeAppName(TWITCH)
}
