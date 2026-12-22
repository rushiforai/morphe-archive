package app.template.patches.stamina

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Fail-closed DOM helpers shared by the Stamina manifest patches.
 *
 * Every helper throws a [PatchException] naming the missing element instead of
 * silently doing nothing, so an app update that renames a component, meta-data
 * key or permission fails the build rather than shipping a half-applied patch.
 */

/** All elements of [tagName] (or every element when null) as a snapshot list. */
internal fun Document.androidElements(tagName: String? = null): List<Element> {
    val nodes = if (tagName == null) getElementsByTagName("*") else getElementsByTagName(tagName)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

/** The qualified `android:name` attribute, matching how the manifest is decoded. */
internal fun androidName(element: Element): String? =
    element.attributes?.getNamedItem("android:name")?.nodeValue

/** The single `<application>` element. */
internal fun Document.requireApplication(): Element =
    androidElements("application").singleOrNull()
        ?: throw PatchException("Stamina manifest: expected exactly one <application> element")

/** Sets `android:value` on an existing `<meta-data android:name=...>` entry. */
internal fun Document.setMetaData(name: String, value: String) {
    val element = androidElements("meta-data").singleOrNull { androidName(it) == name }
        ?: throw PatchException("Stamina manifest: meta-data $name not found")
    element.setAttribute("android:value", value)
}

/** Disables each named component; fails when any name is absent from the manifest. */
internal fun Document.disableComponents(names: Collection<String>) {
    val remaining = names.toMutableSet()
    for (element in androidElements()) {
        val name = androidName(element) ?: continue
        if (name in remaining) {
            element.setAttribute("android:enabled", "false")
            element.setAttribute("android:exported", "false")
            remaining -= name
        }
    }
    if (remaining.isNotEmpty()) {
        throw PatchException("Stamina manifest: components not found: ${remaining.joinToString(", ")}")
    }
}

/** Removes each named `<uses-permission>` declaration; fails when any name is absent. */
internal fun Document.removePermissions(names: Collection<String>) {
    val remaining = names.toMutableSet()
    for (element in androidElements("uses-permission")) {
        val name = androidName(element) ?: continue
        if (name in remaining) {
            element.parentNode.removeChild(element)
            remaining -= name
        }
    }
    if (remaining.isNotEmpty()) {
        throw PatchException("Stamina manifest: permissions not found: ${remaining.joinToString(", ")}")
    }
}
