// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Every element with this tag, `*` for all, in document order. */
internal fun Document.elements(tag: String): List<Element> = getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

/** The one preference of [key] on a settings screen, else a [PatchException]. The app's stock screens key with `android:key`. */
internal fun Document.preference(key: String): Element {
    val found = elements("*").filter { it.getAttribute("android:key") == key }
    return found.singleOrNull() ?: throw PatchException("Expected one preference $key, found ${found.size}")
}
