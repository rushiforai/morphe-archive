package io.github.jordanwoodson.patches.rumble.permissions

import app.morphe.patcher.patch.resourcePatch
import io.github.jordanwoodson.patches.shared.apps.RUMBLE
import io.github.jordanwoodson.patches.shared.apps.removeTrackingPermissions

@Suppress("unused")
val removeTrackingPermissionsPatch = resourcePatch(
    name = "Remove tracking permissions",
    description = "パッチ適用時に広告ID、広告測定、インストールリファラー、通話状態の権限を削除します。",
) {
    removeTrackingPermissions(RUMBLE)
}
