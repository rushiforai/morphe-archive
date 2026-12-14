package io.github.jordanwoodson.patches.kick.permissions

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.KICK
import io.github.jordanwoodson.patches.shared.apps.removeTrackingPermissions

@Suppress("unused")
val removeTrackingPermissionsPatch = resourcePatch(
    name = "Remove tracking permissions",
    description = "パッチ適用時に広告ID、広告アトリビューション、インストールリファラーの権限を削除します。",
) {
    removeTrackingPermissions(KICK)
}
