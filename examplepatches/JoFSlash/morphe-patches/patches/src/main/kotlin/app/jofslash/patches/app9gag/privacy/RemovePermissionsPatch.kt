package app.jofslash.patches.app9gag.privacy

import app.jofslash.patches.app9gag.shared.Constants.COMPATIBILITY_NINE_GAG
import app.jofslash.patches.shared.AD_PERMISSIONS
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.removePermissions
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes the permissions that only serve ads: the advertising ID and Android's ad services.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_NINE_GAG)

    execute {
        editManifest { it.removePermissions(AD_PERMISSIONS) }
    }
}
