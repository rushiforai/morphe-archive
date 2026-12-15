package local.moovit.misc.permissions

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.MOOVIT_DEFAULT_PATCHED_PACKAGE_NAME
import local.moovit.asSequence
import org.w3c.dom.Element

internal val packageNameOption = stringOption(
    key = "packageName",
    title = "Package name",
    description = "The new package name for the app.",
    default = MOOVIT_DEFAULT_PATCHED_PACKAGE_NAME,
    required = true,
) { it?.matches(Regex("[a-z][a-zA-Z0-9_]*(\\.[a-z][a-zA-Z0-9_]*)+")) == true }

internal val updateProvidersOption = booleanOption(
    key = "updateProviders",
    title = "Update providers",
    description = "Update provider authorities when changing the package name.",
    default = false,
)

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Changes Moovit's package name for a side-by-side installation.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    packageNameOption()
    updateProvidersOption()

    val updatePermissions by booleanOption(
        key = "updatePermissions",
        title = "Update permissions",
        description = "Update Android receiver permissions when changing the package name.",
        default = false,
    )

    finalize {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val originalPackage = manifest.getAttribute("package")
            val newPackage = packageNameOption.value!!
            manifest.setAttribute("package", newPackage)

            if (updatePermissions == true) {
                val receiverPermission = "DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
                val permissions = manifest.getElementsByTagName("permission").asSequence()
                val usesPermissions = manifest.getElementsByTagName("uses-permission").asSequence()
                (permissions + usesPermissions)
                    .filterIsInstance<Element>()
                    .filter { it.getAttribute("android:name") == "$originalPackage.$receiverPermission" }
                    .forEach { it.setAttribute("android:name", "$newPackage.$receiverPermission") }
            }

            if (updateProvidersOption.value == true) {
                manifest.getElementsByTagName("provider").asSequence()
                    .filterIsInstance<Element>()
                    .forEach { provider ->
                        if (provider.hasAttribute("android:authorities")) {
                            val authorities = provider.getAttribute("android:authorities").split(";")
                            val updated = authorities.joinToString(";") { authority ->
                                if (authority.startsWith("$originalPackage.")) {
                                    newPackage + authority.removePrefix(originalPackage)
                                } else {
                                    authority
                                }
                            }
                            provider.setAttribute("android:authorities", updated)
                        }
                    }
            }
        }
    }
}
