package io.github.jordanwoodson.patches.rumble.icon

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.lurkIcon

@Suppress("unused")
val lurkIconPatch = resourcePatch(
    name = "Lurk icon",
    description = "Adds the Lurk launcher icon. Choose Lurk or the original icon in settings.",
) {
    lurkIcon(RUMBLE, settingsPatch)
}
