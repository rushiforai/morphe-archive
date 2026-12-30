package io.gitlab.resurfacegroup.patches.shared

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val LABEL = "android:label"
private const val NAME = "android:name"
private const val AUTHORITIES = "android:authorities"

/**
 * A patch that gives the app its own package name and the name [appName], so it installs next to the
 * original and can be told apart from it.
 *
 * It has no package name option on purpose: Morphe Manager marks an app as a clone when the user
 * selects a patch with that option.
 */
internal fun installNextToOriginalPatch(appName: String, vararg compatibility: Compatibility) = patch(
    name = "Install next to the original",
    description = "Changes the package name and names the app \"$appName\", so it installs next to the original app.",
) {
    compatibleWith(*compatibility)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.renamePackage()
            manifest.renameApp(appName)
        }
    }
}

/**
 * Renames the package with the permissions and the provider authorities the app declares, which have to
 * be unique on the device.
 */
private fun Document.renamePackage() {
    val originalPackage = documentElement.getAttribute("package")
    val patchedPackage = "$originalPackage.morphe"
    fun rename(name: String) =
        if (name.startsWith("$originalPackage.")) patchedPackage + name.removePrefix(originalPackage) else name

    documentElement.setAttribute("package", patchedPackage)
    (elements("permission") + elements("uses-permission")).forEach { it.setAttribute(NAME, rename(it.getAttribute(NAME))) }
    elements("provider").forEach { provider ->
        val authorities = provider.getAttribute(AUTHORITIES).split(';')
        provider.setAttribute(AUTHORITIES, authorities.joinToString(";", transform = ::rename))
    }
}

/** The launcher shows the label of the launch activity, the system settings that of the application. */
private fun Document.renameApp(appName: String) {
    val labeled = (elements("application") + elements("activity")).filter { it.hasAttribute(LABEL) }
    if (labeled.isEmpty()) throw PatchException("No $LABEL in the manifest")
    labeled.forEach { it.setAttribute(LABEL, appName) }
}

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { nodes -> List(nodes.length) { nodes.item(it) as Element } }
