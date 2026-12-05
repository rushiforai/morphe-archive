/*
 * Copyright 2025 Morphe.
 * https://github.com/MorpheApp/morphe-patches-template
 */

package app.template.patches.shared.patching

import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** The `android:name` of this element, tolerant of the namespace being declared or not. */
internal fun Element.androidName(): String =
    getAttributeNS(ANDROID_NS, "name").ifEmpty { getAttribute("android:name") }

/** Sets `android:<localName>` on this element, using the namespace when it is already declared. */
internal fun Element.setAndroidAttr(localName: String, value: String) {
    if (hasAttributeNS(ANDROID_NS, localName)) {
        setAttributeNS(ANDROID_NS, "android:$localName", value)
    } else {
        setAttribute("android:$localName", value)
    }
}

/** Removes every [tagName] element whose `android:name` is in [targets]. */
internal fun Document.removeByAndroidName(tagName: String, targets: Set<String>) {
    if (targets.isEmpty()) return
    val nodes = getElementsByTagName(tagName)
    val toRemove = ArrayList<Element>()
    for (i in 0 until nodes.length) {
        val el = nodes.item(i) as? Element ?: continue
        if (el.androidName() in targets) {
            toRemove.add(el)
        }
    }
    for (el in toRemove) {
        el.parentNode?.removeChild(el)
    }
}
