package app.jofslash.patches.vsco.privacy

import app.jofslash.patches.shared.AD_PERMISSIONS
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.removePermissions
import app.jofslash.patches.vsco.shared.Constants.COMPATIBILITY_VSCO
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes the permissions that only serve ads: the advertising ID and Android's ad services.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_VSCO)

    execute {
        editManifest { it.removePermissions(AD_PERMISSIONS) }
    }
}
