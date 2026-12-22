/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

/** The [tag] elements in reverse document order, so they can be removed while iterating. */
internal fun Document.elements(tag: String): List<Element> {
    val list = getElementsByTagName(tag)
    return (list.length - 1 downTo 0).map { list.item(it) as Element }
}

/**
 * Removes the [tag] elements whose `android:name` is in [names]. Throws when none of them
 * is present, so a changed manifest fails the patch loudly instead of silently patching
 * half the surface.
 */
internal fun Document.removeNamed(tag: String, names: Set<String>): Set<String> {
    val found = mutableSetOf<String>()
    for (element in elements(tag)) {
        val name = element.getAttribute("android:name")
        if (name in names) {
            element.parentNode.removeChild(element)
            found += name
        }
    }
    if (found.isEmpty()) {
        throw PatchException("IMDb: none of $names found as <$tag> in AndroidManifest.xml")
    }
    return found
}
