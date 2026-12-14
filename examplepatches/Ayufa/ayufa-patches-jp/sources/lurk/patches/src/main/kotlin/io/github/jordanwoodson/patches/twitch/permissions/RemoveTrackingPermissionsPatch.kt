package io.github.jordanwoodson.patches.twitch.permissions

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.TWITCH
import io.github.jordanwoodson.patches.shared.apps.removeTrackingPermissions

@Suppress("unused")
val removeTrackingPermissionsPatch = resourcePatch(
    name = "Remove tracking permissions",
    description = "パッチ適用時に広告IDとGoogle Playインストールリファラーの権限を削除します。",
) {
    removeTrackingPermissions(TWITCH)
}
