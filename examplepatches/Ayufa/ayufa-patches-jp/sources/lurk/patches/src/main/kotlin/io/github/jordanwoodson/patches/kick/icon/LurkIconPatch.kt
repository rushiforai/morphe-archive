package io.github.jordanwoodson.patches.kick.icon

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.shared.apps.KICK
import io.github.jordanwoodson.patches.shared.apps.lurkIcon

@Suppress("unused")
val lurkIconPatch = resourcePatch(
    name = "Lurk icon",
    description = "Lurkのランチャーアイコンを追加します。設定でLurkまたは元のアイコンを選べます。",
) {
    lurkIcon(KICK, kickSettingsPatch)
}
