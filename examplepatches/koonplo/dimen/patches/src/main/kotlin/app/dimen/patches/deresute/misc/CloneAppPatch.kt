package app.dimen.patches.deresute.misc

import app.dimen.patches.deresute.shared.Constants.COMPATIBILITY_DERESUTE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.xml.XmlElement
import java.util.logging.Logger

private const val DEFAULT_CLONE_PACKAGE_NAME = "jp.co.bandainamcoent.BNEI0346"

/**
 * Android package name rules: at least two dot-separated segments, each starting with an ASCII
 * letter and containing only ASCII letters, digits, and underscores.
 */
private val VALID_PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val COMPONENT_TAGS = listOf(
    "application",
    "activity",
    "activity-alias",
    "service",
    "receiver",
    "provider",
    "instrumentation",
)

private val logger = Logger.getLogger("DeresuteCloneAppPatch")

/**
 * Changes the app's package name in `AndroidManifest.xml` (along with custom permissions, content
 * provider authorities—including `jp.co.cygames.stage.fileprovider`, Firebase, Play Games, and
 * AndroidX Startup—and package-scoped manifest attributes) so the patched game can be installed
 * alongside the original app or additional clones.
 */
@Suppress("unused")
val cloneAppPatch = patch(
    name = "Clone app",
    description = "Changes the app package name so the patched game can be installed alongside " +
        "the original app or another clone.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DERESUTE)

    val packageName by stringOption(
        key = "packageName",
        default = DEFAULT_CLONE_PACKAGE_NAME,
        title = "Package name",
        description = "Unique Android package name for the cloned app.",
        required = true,
    ) { candidate ->
        val trimmed = candidate?.trim() ?: return@stringOption false
        VALID_PACKAGE_NAME_REGEX.matches(trimmed) && trimmed != COMPATIBILITY_DERESUTE.packageName
    }

    finalize {
        val originalPackageName = packageMetadata.packageName
        val newPackageName = packageName?.trim().orEmpty()

        if (!VALID_PACKAGE_NAME_REGEX.matches(newPackageName)) {
            throw PatchException("\"$newPackageName\" is not a valid Android package name.")
        }
        if (newPackageName == originalPackageName) {
            throw PatchException(
                "Clone package name must differ from the original package name ($originalPackageName)."
            )
        }

        val providerStringResources = mutableSetOf<String>()

        resourceXml("AndroidManifest.xml").use { manifest ->
            // 1. Qualify any relative component class names before changing <manifest package>.
            COMPONENT_TAGS.forEach { tag ->
                manifest.elements(tag).forEach { element ->
                    qualifyRelativeClassName(element, "android:name", originalPackageName)
                    if (tag == "activity-alias") {
                        qualifyRelativeClassName(element, "android:targetActivity", originalPackageName)
                    }
                }
            }

            // 2. Rewrite root package attribute.
            manifest.root.setAttribute("package", newPackageName)

            // 3. Rewrite custom <permission> declarations and matching references to avoid
            //    INSTALL_FAILED_DUPLICATE_PERMISSION.
            val renamedPermissions = mutableMapOf<String, String>()
            manifest.elements("permission").forEach { permission ->
                val oldName = permission.attribute("android:name").orEmpty()
                if (oldName.isEmpty() || oldName.startsWith('.')) return@forEach

                val newName = rewriteIdentifier(oldName, originalPackageName, newPackageName)
                permission.setAttribute("android:name", newName)
                renamedPermissions[oldName] = newName
            }

            if (renamedPermissions.isNotEmpty()) {
                listOf("uses-permission", "uses-permission-sdk-23").forEach { tag ->
                    manifest.elements(tag).forEach { usesPermission ->
                        val oldName = usesPermission.attribute("android:name") ?: return@forEach
                        renamedPermissions[oldName]?.let { newName ->
                            usesPermission.setAttribute("android:name", newName)
                        }
                    }
                }

                COMPONENT_TAGS.forEach { tag ->
                    manifest.elements(tag).forEach { element ->
                        listOf(
                            "android:permission",
                            "android:readPermission",
                            "android:writePermission",
                        ).forEach { attr ->
                            val oldPerm = element.attribute(attr) ?: return@forEach
                            renamedPermissions[oldPerm]?.let { newPerm ->
                                element.setAttribute(attr, newPerm)
                            }
                        }
                    }
                }
            }

            // 4. Rewrite <provider android:authorities> to avoid INSTALL_FAILED_CONFLICTING_PROVIDER
            //    (including non-prefixed authorities such as jp.co.cygames.stage.fileprovider).
            manifest.elements("provider").forEach { provider ->
                val rawAuthorities = provider.attribute("android:authorities").orEmpty()
                if (rawAuthorities.isEmpty()) return@forEach

                val newAuthorities = rawAuthorities.split(';').mapNotNull { authority ->
                    if (authority.isEmpty()) return@mapNotNull null
                    when {
                        authority.startsWith("@string/") -> {
                            providerStringResources.add(authority.removePrefix("@string/"))
                            authority
                        }
                        authority.startsWith('@') -> authority
                        else -> rewriteIdentifier(authority, originalPackageName, newPackageName)
                    }
                }.distinct()

                provider.setAttribute("android:authorities", newAuthorities.joinToString(";"))
            }

            // 5. Update exact package references in intent categories, task affinities, and processes.
            manifest.elements("category").forEach { category ->
                if (category.attribute("android:name") == originalPackageName) {
                    category.setAttribute("android:name", newPackageName)
                }
            }

            listOf("application", "activity", "activity-alias").forEach { tag ->
                manifest.elements(tag).forEach { element ->
                    if (element.attribute("android:taskAffinity") == originalPackageName) {
                        element.setAttribute("android:taskAffinity", newPackageName)
                    }
                }
            }

            COMPONENT_TAGS.forEach { tag ->
                manifest.elements(tag).forEach { element ->
                    val process = element.attribute("android:process") ?: return@forEach
                    if (process == originalPackageName || process.startsWith("$originalPackageName:")) {
                        element.setAttribute(
                            "android:process",
                            process.replaceFirst(originalPackageName, newPackageName),
                        )
                    }
                }
            }
        }

        // 6. Update any @string/... provider authorities referenced by the manifest.
        if (providerStringResources.isNotEmpty()) {
            resourceXml("res/values/strings.xml").use { strings ->
                providerStringResources.forEach { name ->
                    val string = strings.resourceOrNull(name) ?: return@forEach
                    val authority = string.text
                    if (authority.isEmpty()) return@forEach
                    string.text = rewriteIdentifier(authority, originalPackageName, newPackageName)
                }
            }
        }

        logger.info("Cloned package $originalPackageName -> $newPackageName")
    }
}

private fun qualifyRelativeClassName(
    element: XmlElement,
    attributeName: String,
    originalPackageName: String,
) {
    val name = element.attribute(attributeName) ?: return
    if (name.isEmpty() || name.startsWith('@')) return
    val qualified = when {
        name.startsWith('.') -> "$originalPackageName$name"
        '.' !in name -> "$originalPackageName.$name"
        else -> return
    }
    element.setAttribute(attributeName, qualified)
}

private fun rewriteIdentifier(
    value: String,
    originalPackageName: String,
    newPackageName: String,
): String = when {
    value == originalPackageName -> newPackageName
    value.startsWith("$originalPackageName.") -> value.replaceFirst(originalPackageName, newPackageName)
    else -> "${newPackageName}_$value"
}
