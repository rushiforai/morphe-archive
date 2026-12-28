package app.schweizerle.patches.beeper.clone

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEREAL

private const val GROUP_SUFFIX = ".clone"

/**
 * "Clone app" renames the package, the permissions and the providers, but not the permission group.
 * Android refuses to install a second package that declares a group another package already owns.
 */
@Suppress("unused")
val renamePermissionGroupPatch = patch(
    name = "Rename permission group",
    description = "Renames the permission group of the app so a clone can be installed next to " +
        "the original. Enable it together with \"Clone app\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BEEPER, COMPATIBILITY_BEREAL)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val renamed = manifest.elements("permission-group").associate { group ->
                val oldName = group.attribute("android:name").orEmpty()
                val newName = oldName + GROUP_SUFFIX
                group.setAttribute("android:name", newName)
                oldName to newName
            }

            manifest.elements("permission").forEach { permission ->
                val newGroup = renamed[permission.attribute("android:permissionGroup")] ?: return@forEach
                permission.setAttribute("android:permissionGroup", newGroup)
            }
        }
    }
}
