// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.shared.xml

import app.edbfi.behaviour.xml.nodes.XmlNode
import app.reseam.patch.XmlDocument
import app.reseam.patch.XmlElement
import app.reseam.patch.resourceRef

/** The document's root, for the rules in behaviour/patch/. */
fun XmlDocument.rootNode(): XmlNode = root.node()

fun XmlElement.node(): XmlNode = ElementNode(this)

private class ElementNode(private val element: XmlElement) : XmlNode {
    override fun tag() = element.tag

    override fun parent() = element.parent?.let(::ElementNode)

    override fun children() = element.children.map(::ElementNode)

    override fun get(attribute: String) = element[attribute]

    override fun set(attribute: String, value: String) {
        element[attribute] = value
    }

    override fun setBoolean(attribute: String, value: Boolean) = element.setBool(attribute, value)

    override fun removeAttribute(attribute: String) = element.removeAttribute(attribute)

    override fun rename(from: String, to: String) {
        val value = checkNotNull(element[from]) { "${element.tag} has no $from" }
        // Set as text, a reference would become a string; a literal such as 5.0dp stays a dimension.
        val reference = resourceRef(value)
        if (reference != null) element.setResourceRef(to, reference) else element[to] = value
        element.removeAttribute(from)
    }

    override fun remove() = element.remove()
}
