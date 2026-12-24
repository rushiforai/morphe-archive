// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Runs [use] on the app's XML files at [paths], in that order, and closes every one opened, whatever fails. */
internal fun withDocuments(
    paths: List<String>,
    use: (List<Document>) -> Unit,
) {
    fun open(opened: List<Document>) {
        val path = paths.getOrNull(opened.size) ?: return use(opened)
        document(path).use { open(opened + it) }
    }
    open(emptyList())
}

/** Every element with this tag, `*` for all, in document order. */
internal fun Document.elements(tag: String): List<Element> = getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

/** The one preference of [key] on a settings screen, else a [PatchException]. The app's stock screens key with `android:key`. */
internal fun Document.preference(key: String): Element {
    val found = elements("*").filter { it.getAttribute("android:key") == key }
    return found.one("preference $key")
}
