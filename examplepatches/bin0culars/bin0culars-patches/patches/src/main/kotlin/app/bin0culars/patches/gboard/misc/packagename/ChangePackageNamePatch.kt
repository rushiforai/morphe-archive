package app.bin0culars.patches.gboard.misc.packagename

import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.xml.XmlElement

private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

val changePackageNamePatch =
    patch(
        name = "Change package name",
        description = "Gives Gboard its own package name so the patched keyboard installs next to the stock Gboard. Always applied. Don't also use \"Clone app\".",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)

        val packageName by stringOption(
            key = "packageName",
            default = "com.google.android.inputmethod.latin.bin0culars",
            title = "Package name",
            description = "Package name of the patched Gboard. Each patched copy on one phone needs its own name.",
            required = true,
        ) {
            it != null && PACKAGE_NAME_REGEX.matches(it)
        }

        finalize {
            val oldPackageName = COMPATIBILITY_GBOARD.packageName
                ?: throw PatchException("Original package name is not set")
            val newPackageName = packageName
                ?: throw PatchException("Package name option is required")
            if (newPackageName == oldPackageName) {
                throw PatchException("Package name must differ from the original")
            }

            rewriteManifestPackage(oldPackageName, newPackageName)
        }
    }

private fun rewriteManifestPackage(oldPackageName: String, newPackageName: String) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.root.setAttribute("package", newPackageName)

        val queue = ArrayDeque(listOf(manifest.root))
        while (queue.isNotEmpty()) {
            val element = queue.removeFirst()
            queue.addAll(element.children)
            rewriteElement(element, oldPackageName, newPackageName)
        }
    }
}

private fun rewriteElement(element: XmlElement, oldPackageName: String, newPackageName: String) {
    if (element.tag == "permission" || element.tag == "uses-permission") {
        element.attribute("android:name")?.let {
            element.setAttribute("android:name", replacePackagePrefix(it, oldPackageName, newPackageName))
        }
    }

    element.attribute("android:permission")?.let {
        element.setAttribute("android:permission", replacePackagePrefix(it, oldPackageName, newPackageName))
    }

    if (element.tag == "provider") {
        element.attribute("android:authorities")?.let {
            element.setAttribute("android:authorities", rewriteAuthorities(it, oldPackageName, newPackageName))
        }
    }
}

private fun replacePackagePrefix(value: String, oldPackageName: String, newPackageName: String): String {
    val oldPrefix = "$oldPackageName."
    return if (value.startsWith(oldPrefix)) {
        "$newPackageName.${value.removePrefix(oldPrefix)}"
    } else {
        value
    }
}

private fun rewriteAuthorities(authorities: String, oldPackageName: String, newPackageName: String): String =
    authorities.split(';').joinToString(";") { authority ->
        if (authority == oldPackageName) {
            newPackageName
        } else {
            replacePackagePrefix(authority, oldPackageName, newPackageName)
        }
    }
