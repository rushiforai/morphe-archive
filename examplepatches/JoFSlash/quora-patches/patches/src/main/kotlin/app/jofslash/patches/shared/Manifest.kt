package app.jofslash.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Edits AndroidManifest.xml. */
internal fun ResourcePatchContext.editManifest(block: (Document) -> Unit) {
    document("AndroidManifest.xml").use(block)
}

/** The elements called [tag], as a list that stays the same while they are removed. */
internal fun Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

/** Removes the permissions in [names]. Throws when the app asks for none of them. */
internal fun Document.removePermissions(names: Set<String>) {
    val found = (elements("uses-permission") + elements("uses-permission-sdk-23"))
        .filter { it.getAttribute("android:name") in names }
    if (found.isEmpty()) throw PatchException("Couldn't find any of $names in the manifest")
    found.forEach { it.parentNode.removeChild(it) }
}

/** Sets the application's meta-data [name] to [value], adding it when the app has none. */
internal fun Document.setMetaData(name: String, value: String) {
    val application = getElementsByTagName("application").item(0) as Element
    val element = elements("meta-data").firstOrNull {
        it.parentNode == application && it.getAttribute("android:name") == name
    } ?: createElement("meta-data").also {
        it.setAttribute("android:name", name)
        application.appendChild(it)
    }
    element.removeAttribute("android:resource")
    element.setAttribute("android:value", value)
}
