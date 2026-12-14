package io.github.jordanwoodson.patches.rumble.icon

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.lurkIcon

@Suppress("unused")
val lurkIconPatch = resourcePatch(
    name = "Lurk icon",
    description = "Lurkのランチャーアイコンを追加します。設定でLurkまたは元のアイコンを選べます。",
) {
    lurkIcon(RUMBLE, settingsPatch)
}
