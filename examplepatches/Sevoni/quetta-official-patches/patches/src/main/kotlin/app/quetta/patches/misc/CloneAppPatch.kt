package app.quetta.patches.misc

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.xml.XmlElement
import app.quetta.patches.privacy.removeDebugInfoPatch
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import app.quetta.patches.shared.Constants.PACKAGE_NAME
import java.util.logging.Logger

private const val DEFAULT_CLONE_PACKAGE_NAME = "net.quetta.browser.clone"

// Android package name rules: at least two dot-separated segments, each starting with a letter.
private val VALID_PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val logger = Logger.getLogger("QuettaPatches")

private lateinit var packageNameOption: Option<String>

@Suppress("unused")
val cloneAppPatch = patch(
    name = "Clone app",
    description = "Changes the application ID, custom permission names, provider authorities and task affinities " +
        "so the patched Quetta can be installed alongside the original app. The clone gets its own fresh profile " +
        "(bookmarks, logins and settings are not shared with the original installation).",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    // Remove the custom "permission.DEBUG" declaration first, then rename whatever is left.
    dependsOn(removeDebugInfoPatch)

    packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_CLONE_PACKAGE_NAME,
        values = mapOf("Default ($DEFAULT_CLONE_PACKAGE_NAME)" to DEFAULT_CLONE_PACKAGE_NAME),
        title = "Package name",
        description = "New application ID of the cloned app. Must be a valid Android package name, " +
            "different from $PACKAGE_NAME. Every clone installed side by side needs its own package name.",
        required = true,
    ) {
        it != null && it.matches(VALID_PACKAGE_NAME_REGEX) && it != PACKAGE_NAME
    }

    finalize {
        val oldPackageName = packageMetadata.packageName
        val newPackageName = packageNameOption.value ?: DEFAULT_CLONE_PACKAGE_NAME

        require(newPackageName != oldPackageName) {
            "The clone package name must differ from the original package name ($oldPackageName)."
        }
        require(newPackageName.matches(VALID_PACKAGE_NAME_REGEX)) {
            "\"$newPackageName\" is not a valid Android package name."
        }

        fun renamePackagePrefixed(value: String): String = when {
            value == oldPackageName -> newPackageName
            value.startsWith("$oldPackageName.") -> newPackageName + value.removePrefix(oldPackageName)
            else -> value
        }

        var renamedPermissions = 0
        var renamedAuthorities = 0
        var renamedAffinities = 0
        var renamedPermissionRefs = 0

        fun XmlElement.selfAndDescendants(): Sequence<XmlElement> = sequence {
            yield(this@selfAndDescendants)
            children.forEach { yieldAll(it.selfAndDescendants()) }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", newPackageName)

            // Custom permissions declared by the app, together with their <uses-permission> entries.
            val usesPermissions = manifest.elements("uses-permission").toList()
            manifest.elements("permission").forEach { permission ->
                val oldName = permission.attribute("android:name") ?: return@forEach
                val newName = renamePackagePrefixed(oldName)
                if (newName == oldName) return@forEach
                permission.setAttribute("android:name", newName)
                renamedPermissions++
                usesPermissions
                    .filter { it.attribute("android:name") == oldName }
                    .forEach { it.setAttribute("android:name", newName) }
            }

            // Every component attribute that references an app-owned permission, e.g.
            // android:permission="<old package>.permission.CHILD_SERVICE" on the Chromium process services,
            // or android:readPermission / android:writePermission on providers.
            manifest.root.selfAndDescendants().forEach { element ->
                listOf("android:permission", "android:readPermission", "android:writePermission").forEach { attribute ->
                    val oldValue = element.attribute(attribute) ?: return@forEach
                    val newValue = renamePackagePrefixed(oldValue)
                    if (newValue != oldValue) {
                        element.setAttribute(attribute, newValue)
                        renamedPermissionRefs++
                    }
                }
            }

            // Content provider authorities (FileProvider, DownloadFileProvider, ChromeBrowserProvider, ...).
            manifest.elements("provider").forEach { provider ->
                val oldAuthorities = provider.attribute("android:authorities") ?: return@forEach
                val oldList = oldAuthorities.split(';')
                val newList = oldList.map { authority -> renamePackagePrefixed(authority) }
                if (newList != oldList) {
                    provider.setAttribute("android:authorities", newList.joinToString(";"))
                    renamedAuthorities += newList.zip(oldList).count { (new, old) -> new != old }
                }
            }

            // Task affinities that were derived from the old package name.
            manifest.root.selfAndDescendants().forEach { element ->
                val oldAffinity = element.attribute("android:taskAffinity") ?: return@forEach
                val newAffinity = renamePackagePrefixed(oldAffinity)
                if (newAffinity != oldAffinity) {
                    element.setAttribute("android:taskAffinity", newAffinity)
                    renamedAffinities++
                }
            }
        }

        logger.info(
            "Cloned app: package $oldPackageName -> $newPackageName " +
                "($renamedPermissions permissions, $renamedPermissionRefs component permission references, " +
                "$renamedAuthorities authorities, $renamedAffinities task affinities renamed)."
        )
    }
}
