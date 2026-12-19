package app.template.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

/** Helpers for the small AndroidManifest.xml edits the weather bridge patches make. */

internal fun Document.application(): Element =
    getElementsByTagName("application").item(0) as? Element
        ?: throw IllegalStateException("AndroidManifest.xml has no <application>")

/** The <queries> element, created when the manifest has none. */
internal fun Document.queries(): Element =
    getElementsByTagName("queries").item(0) as? Element
        ?: createElement("queries").also { documentElement.appendChild(it) }

internal fun Element.childElements(tag: String): List<Element> =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
        .filter { it.tagName == tag }

/** Lets the app see [packageName] (package visibility, Android 11+). */
internal fun Document.allowPackageVisibility(packageName: String) {
    val queries = queries()
    if (queries.childElements("package").any { it.getAttribute("android:name") == packageName }) return
    queries.appendChild(createElement("package").apply { setAttribute("android:name", packageName) })
}

/** Adds a component element to <application> unless one with the same class name exists. */
internal fun Document.addComponent(
    tag: String,
    className: String,
    exported: Boolean,
    actions: List<String> = emptyList()
) {
    val application = application()
    if (application.childElements(tag).any { it.getAttribute("android:name") == className }) return

    val component = createElement(tag).apply {
        setAttribute("android:name", className)
        setAttribute("android:exported", exported.toString())
    }
    if (actions.isNotEmpty()) {
        val filter = createElement("intent-filter")
        actions.forEach { action ->
            filter.appendChild(createElement("action").apply { setAttribute("android:name", action) })
        }
        component.appendChild(filter)
    }
    application.appendChild(component)
}
