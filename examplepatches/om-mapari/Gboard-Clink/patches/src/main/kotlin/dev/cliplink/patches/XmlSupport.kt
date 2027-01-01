package dev.cliplink.patches

import org.w3c.dom.Element
import org.w3c.dom.Node

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** Direct child elements, optionally filtered by tag name. */
internal fun Element.childElements(name: String? = null): List<Element> {
    val result = mutableListOf<Element>()
    var node: Node? = firstChild
    while (node != null) {
        if (node.nodeType == Node.ELEMENT_NODE && (name == null || node.nodeName == name)) {
            result += node as Element
        }
        node = node.nextSibling
    }
    return result
}

/** All descendant elements in document order. */
internal fun Element.descendantElements(): List<Element> {
    val result = mutableListOf<Element>()
    fun walk(parent: Element) {
        parent.childElements().forEach { child ->
            result += child
            walk(child)
        }
    }
    walk(this)
    return result
}

internal fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) return namespaced
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

internal fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}
