package io.github.jordanwoodson.patches.twitch.icon

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.TWITCH
import io.github.jordanwoodson.patches.shared.apps.lurkIcon
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch

@Suppress("unused")
val lurkIconPatch = resourcePatch(
    name = "Lurk icon",
    description = "Adds the Lurk launcher icon. Choose Lurk or the original icon in settings.",
) {
    lurkIcon(TWITCH, twitchSettingsPatch)
}
