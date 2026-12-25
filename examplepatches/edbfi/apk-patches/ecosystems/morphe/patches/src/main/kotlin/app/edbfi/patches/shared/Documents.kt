// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.edbfi.behaviour.xml.dom.DomNode
import app.edbfi.behaviour.xml.nodes.XmlNode
import app.morphe.patcher.patch.document
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Runs [edit] on the root of the app's XML file at [path]. */
internal fun editXml(
    path: String,
    edit: (XmlNode) -> Unit,
) = document(path).use { edit(DomNode(it.documentElement)) }

/** Every element with this tag, `*` for all, in document order. */
internal fun Document.elements(tag: String): List<Element> = getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
