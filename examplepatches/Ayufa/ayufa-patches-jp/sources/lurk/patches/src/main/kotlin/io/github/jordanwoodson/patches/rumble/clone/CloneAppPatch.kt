package io.github.jordanwoodson.patches.rumble.clone

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.cloneApp

@Suppress("unused")
val cloneAppPatch = resourcePatch(
    name = "Clone app",
    description = "パッチ適用時にパッケージ名を指定し、別の設定とログイン状態で2つ目のアプリをインストールします。",
    default = false,
) {
    cloneApp(
        RUMBLE,
        packageNameDescription = "The package name for the clone. Each install needs its own.",
        packageNameValues = mapOf("Rumble (Lurk)" to "${RUMBLE.packageName}.lurk"),
    )
}
