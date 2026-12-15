package local.moovit

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList

internal fun NodeList.asSequence(): Sequence<Node> = (0 until length).asSequence().map(::item)

internal fun Node.childElementsSequence(): Sequence<Element> =
    childNodes.asSequence().filterIsInstance<Element>()

internal fun Document.getNode(tagName: String): Node = getElementsByTagName(tagName).item(0)
