package io.github.ayushtnm.microg.core

import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

internal const val MANIFEST = "AndroidManifest.xml"

/** The tag path of an account or sync adapter registration: metadata of a service. */
internal const val REGISTRATION_PATH = "manifest/application/service/meta-data"

/** The component element tags of a manifest. */
internal val COMPONENT_TAGS = frozenSet("activity", "activity-alias", "service", "receiver", "provider")

/** All elements of the document in document order, the root included. */
internal fun Document.allElements(): List<Element> {
    val elements = mutableListOf<Element>()
    fun visit(element: Element) {
        elements += element
        element.childElements().forEach(::visit)
    }
    documentElement?.let(::visit)
    return elements
}

/** The child elements of this element, in order. */
internal fun Element.childElements(): List<Element> {
    val children = mutableListOf<Element>()
    var child: Node? = firstChild
    while (child != null) {
        if (child is Element) children += child
        child = child.nextSibling
    }
    return children
}

/** The child elements named [tag], in order. */
internal fun Element.childElements(tag: String): List<Element> = childElements().filter { it.tagName == tag }

/** The value of the attribute named [name] as the decoded XML spells it, such as `android:name`, or null if absent. */
internal fun Element.attributeOrNull(name: String): String? = getAttributeNode(name)?.value

/** The tag names from the document root down to this element, joined by `/`, such as `manifest/application/service`. */
internal fun Element.tagPath(): String {
    val tags = mutableListOf<String>()
    var node: Node? = this
    while (node is Element) {
        tags += node.tagName
        node = node.parentNode
    }
    return tags.asReversed().joinToString("/")
}

/** All elements at the exact tag path [path] from the document root, in document order. */
internal fun Document.elementsAt(path: String): List<Element> = allElements().filter { it.tagPath() == path }

/** The number of elements at each tag path from the document root. */
internal fun Document.pathTotals(): Map<String, Int> = allElements().groupingBy { it.tagPath() }.eachCount()

/** The tag path of a component of the manifest: an element of [COMPONENT_TAGS] directly under the application. */
internal fun componentPath(tag: String) = "manifest/application/$tag"

/**
 * The component this element is or belongs to: the element itself or its nearest ancestor at the tag path of a
 * component ([componentPath]), or null.
 */
internal fun Element.component(): Element? {
    var node: Node? = this
    while (node is Element) {
        if (node.tagName in COMPONENT_TAGS && node.tagPath() == componentPath(node.tagName)) return node
        node = node.parentNode
    }
    return null
}

/** Every attribute of every element, in document order, as (element, attribute name, value). */
internal fun Document.attributeRows(): List<Triple<Element, String, String>> = allElements().flatMap { element ->
    (0 until element.attributes.length).map { index ->
        val attribute = element.attributes.item(index) as Attr
        Triple(element, attribute.name, attribute.value)
    }
}
