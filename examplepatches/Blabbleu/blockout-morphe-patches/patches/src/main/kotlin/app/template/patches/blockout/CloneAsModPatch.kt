package app.template.patches.blockout

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants

private const val FACEBOOK_AUTHORITY = "com.facebook.app.FacebookContentProvider1245398380605728"
private const val APP_LABEL = "Block Out! MOD"

@Suppress("unused")
val cloneAsModPatch = patch(
    name = "Clone as Block Out! MOD",
    description = "Renames the package to com.grandgames.catblockjam.mod and the app to Block Out! MOD so it installs alongside the original.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_BLOCKOUT)

    execute {
        // Rename the package everywhere it appears in the manifest: the package attribute,
        // provider authorities and the dynamic receiver permission.
        resourceXml("AndroidManifest.xml").use { xml ->
            val root = xml.root
            val oldPackage = root.attribute("package") ?: "com.grandgames.catblockjam"
            val newPackage = "$oldPackage.mod"

            for (element in xml.elements()) {
                for (name in element.attributeNames) {
                    // The root package attribute is set once below, not by the generic replace
                    // (which would otherwise turn it into .mod.mod).
                    if (element.parent == null && name == "package") continue
                    val value = element.attribute(name) ?: continue
                    var newValue = value
                    if (newValue == FACEBOOK_AUTHORITY) newValue = "$value.mod"
                    if (newValue.contains(oldPackage)) {
                        newValue = newValue.replace(oldPackage, newPackage)
                    }
                    if (newValue != value) element.setAttribute(name, newValue)
                }
            }

            root.setAttribute("package", newPackage)
        }

        // Launcher label: app_name in every locale's strings.xml.
        val stringsFiles = listDecodableFiles("res/values*/strings.xml")
        stringsFiles.forEach { path ->
            resourceXml(path).use { xml ->
                xml.resourceOrNull("app_name")?.let { it.text = APP_LABEL }
            }
        }
    }
}
