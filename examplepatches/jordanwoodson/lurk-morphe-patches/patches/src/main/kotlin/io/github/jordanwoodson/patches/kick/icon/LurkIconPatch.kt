package io.github.jordanwoodson.patches.kick.icon

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.shared.apps.KICK
import io.github.jordanwoodson.patches.shared.apps.lurkIcon

@Suppress("unused")
val lurkIconPatch = resourcePatch(
    name = "Lurk icon",
    description = "Adds the Lurk launcher icon. Choose Lurk or the original icon in settings.",
) {
    lurkIcon(KICK, kickSettingsPatch)
}
