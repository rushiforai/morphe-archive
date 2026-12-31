package app.template.patches.universal

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.packageMetadata // Info about the APK being patched.
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

// At least two parts separated by dots; each part starts with a letter
// and holds only letters, digits and underscores. Example: com.example.app
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Changes the package name (the app's unique ID), which lets you install a copy " +
        "next to the original. Does not work with every app: apps that check their own " +
        "package name or signature may crash.",
    default = false,
) {
    val packageName by stringOption(
        key = "packageName",
        default = "",
        title = "New package name",
        description = "For example com.example.myapp. Leave blank to change nothing.",
        validator = { value -> value.isNullOrBlank() || PACKAGE_NAME_REGEX.matches(value.trim()) },
    )

    val updatePermissions by booleanOption(
        key = "updatePermissions",
        default = true,
        title = "Update custom permissions",
        description = "Renames permissions the app declares itself. Prevents install conflicts " +
            "with the original, but can break features in some apps.",
    )

    val updateProviders by booleanOption(
        key = "updateProviders",
        default = true,
        title = "Update content providers",
        description = "Renames provider authorities. Prevents install conflicts with the " +
            "original, but can break features in some apps.",
    )

    execute {
        val newPackage = packageName?.trim().orEmpty()
        if (newPackage.isEmpty()) {
            println("Change package name: No package name entered, skipping")
            return@execute
        }

        val oldPackage = packageMetadata.packageName
        if (newPackage == oldPackage) {
            println("Change package name: New name equals the old one, skipping")
            return@execute
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            // 1. Make every class name complete BEFORE the package changes.
            manifest.expandClassNames(oldPackage)

            // 2. Custom permissions. A permission name must be unique on the device,
            //    so the copy needs different ones.
            if (updatePermissions == true) {
                val usesPermissions = manifest.elements("uses-permission").toList()
                manifest.elements("permission").forEach { permission ->
                    val oldName = permission.attribute("android:name") ?: return@forEach
                    val newName = if (oldName.startsWith("$oldPackage.")) {
                        newPackage + oldName.removePrefix(oldPackage)
                    } else {
                        "${newPackage}_$oldName"
                    }
                    permission.setAttribute("android:name", newName)
                    // The app also requests its own permission; keep both in sync.
                    usesPermissions
                        .filter { it.attribute("android:name") == oldName }
                        .forEach { it.setAttribute("android:name", newName) }
                    println("Change package name: Renamed permission $oldName -> $newName")
                }
            }

            // 3. Provider authorities must also be unique on the device.
            if (updateProviders == true) {
                manifest.elements("provider").forEach { provider ->
                    val authorities = provider.attribute("android:authorities") ?: return@forEach
                    val renamed = authorities.split(";").joinToString(";") { authority ->
                        when {
                            authority.startsWith("$oldPackage.") ->
                                newPackage + authority.removePrefix(oldPackage)
                            // "@string/..." lives in the resources, which this patch leaves alone.
                            authority.startsWith("@") -> authority
                            else -> "${newPackage}_$authority"
                        }
                    }
                    if (renamed != authorities) provider.setAttribute("android:authorities", renamed)
                    if (renamed.contains("@")) {
                        println("Change package name: A provider authority is a @string resource " +
                            "and was not changed; installing next to the original may fail")
                    }
                }
            }

            // 4. Finally the package name itself. Morphe renames the resource package to match.
            manifest.root.setAttribute("package", newPackage)
        }
        println("Change package name: $oldPackage -> $newPackage")
    }
}
