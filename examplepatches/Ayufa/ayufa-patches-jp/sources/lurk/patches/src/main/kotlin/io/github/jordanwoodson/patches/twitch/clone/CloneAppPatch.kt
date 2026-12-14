package io.github.jordanwoodson.patches.twitch.clone

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.TWITCH
import io.github.jordanwoodson.patches.shared.apps.cloneApp

@Suppress("unused")
val cloneAppPatch = resourcePatch(
    name = "Clone app",
    description = "パッチ適用時にパッケージ名を指定し、別の設定とログイン状態で2つ目のアプリをインストールします。",
    default = false,
) {
    cloneApp(TWITCH)
}
