package io.github.jordanwoodson.patches.rumble.appname

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.changeAppName

@Suppress("unused")
val changeAppNamePatch = resourcePatch(
    name = "Rename app",
    description = "パッチ適用時に、ランチャーやAndroid設定に表示されるアプリ名を設定します。",
    default = false,
) {
    changeAppName(RUMBLE)
}
