// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

/** The application's one `<provider>` of class [name], else a [PatchException]. */
internal fun Document.provider(name: String): Element {
    val providers = getElementsByTagName("provider").let { list -> (0 until list.length).map { list.item(it) as Element } }
    val found = providers.filter { (it.parentNode as? Element)?.tagName == "application" && it.getAttribute("android:name") == name }
    return found.singleOrNull() ?: throw PatchException("Expected one provider $name in the manifest, found ${found.size}")
}

/** Keeps a manifest provider from being made: Android makes every enabled one when the app's process starts. */
internal fun Element.disableProvider() = setAttribute("android:enabled", "false")
