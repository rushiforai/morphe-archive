package app.geniusboard.patches.gboard

import app.geniusboard.patches.gboard.Constants.COMPATIBILITY_GBOARD
import app.geniusboard.patches.gboard.Constants.DEFAULT_CLONED_LABEL
import app.geniusboard.patches.gboard.Constants.DEFAULT_CLONED_PACKAGE
import app.geniusboard.patches.gboard.Constants.GBOARD_PACKAGE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val cloneGboardPatch = patch(
    name = "Install side-by-side (GeniusBoard)",
    description = "Renames Gboard's package, permissions, provider authorities, and app label so GeniusBoard installs alongside stock Gboard without root.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val newPackageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_CLONED_PACKAGE,
        title = "Package name",
        description = "New package name for side-by-side installation."
    )

    val newAppLabelOption = stringOption(
        key = "appLabel",
        default = DEFAULT_CLONED_LABEL,
        title = "App label",
        description = "Display name shown in Android keyboard settings."
    )

    execute {
        val newPkg = newPackageNameOption.value?.trim().orEmpty().ifEmpty { DEFAULT_CLONED_PACKAGE }
        val newLabel = newAppLabelOption.value?.trim().orEmpty().ifEmpty { DEFAULT_CLONED_LABEL }
        if (newPkg == GBOARD_PACKAGE) return@execute

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", newPkg)

            manifest.elements("application").firstOrNull()?.setAttribute("android:label", newLabel)

            // Track renamed custom permissions so we can update references on <uses-permission>, <receiver>, <service>, <provider>
            val renamedPermissions = mutableMapOf<String, String>()
            manifest.elements("permission").forEach { perm ->
                val oldName = perm.attribute("android:name").orEmpty()
                if (oldName.isEmpty() || oldName.startsWith(".")) return@forEach
                val newName = when {
                    oldName == GBOARD_PACKAGE -> newPkg
                    oldName.startsWith("$GBOARD_PACKAGE.") -> oldName.replaceFirst(GBOARD_PACKAGE, newPkg)
                    else -> "${newPkg}_$oldName"
                }
                perm.setAttribute("android:name", newName)
                renamedPermissions[oldName] = newName
            }

            manifest.elements("uses-permission").forEach { usesPerm ->
                val name = usesPerm.attribute("android:name").orEmpty()
                val renamed = renamedPermissions[name]
                if (renamed != null) {
                    usesPerm.setAttribute("android:name", renamed)
                }
            }

            for (tag in listOf("provider", "receiver", "service", "activity")) {
                manifest.elements(tag).forEach { el ->
                    val perm = el.attribute("android:permission").orEmpty()
                    val renamed = renamedPermissions[perm]
                    if (renamed != null) {
                        el.setAttribute("android:permission", renamed)
                    }
                }
            }

            // Rename all ContentProvider authorities to avoid INSTALL_FAILED_CONFLICTING_PROVIDER
            manifest.elements("provider").forEach { provider ->
                val authorities = provider.attribute("android:authorities").orEmpty()
                if (authorities.isEmpty()) return@forEach
                val updated = authorities.split(';').map { auth ->
                    when {
                        auth == GBOARD_PACKAGE -> newPkg
                        auth.startsWith("$GBOARD_PACKAGE.") -> auth.replaceFirst(GBOARD_PACKAGE, newPkg)
                        auth.startsWith("@") -> auth
                        else -> "${newPkg}_$auth"
                    }
                }.distinct().joinToString(";")
                provider.setAttribute("android:authorities", updated)
            }
        }
    }
}
