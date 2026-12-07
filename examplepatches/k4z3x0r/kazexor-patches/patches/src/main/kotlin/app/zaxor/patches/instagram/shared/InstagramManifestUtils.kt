// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramManifestUtils.kt
// Kotlin / Morphe Patcher 2.7 / Idempotent AndroidManifest.xml & styles.xml helpers for Instagram X0R

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.igManifestApplication(): Element =
    getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Instagram: AndroidManifest.xml missing <application> element.")

internal fun Document.igEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    children.forEach(::appendChild)
}

internal fun Document.igEnsureMetaData(name: String, value: String) {
    val app = igManifestApplication()
    val children = app.childNodes
    for (i in 0 until children.length) {
        val el = children.item(i) as? Element ?: continue
        if (el.tagName == "meta-data" && el.getAttribute("android:name") == name) {
            el.setAttribute("android:value", value)
            return
        }
    }
    app.appendChild(igEl("meta-data", "android:name" to name, "android:value" to value))
}

internal fun Document.igStripPermissions(blocked: Set<String>): Int {
    val root = documentElement ?: return 0
    val toRemove = ArrayList<Element>()
    val list = root.getElementsByTagName("uses-permission")
    for (i in 0 until list.length) {
        val el = list.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") in blocked) {
            toRemove.add(el)
        }
    }
    for (el in toRemove) {
        el.parentNode?.removeChild(el)
    }
    return toRemove.size
}

internal fun Document.igDisableComponents(componentNames: Set<String>): Int {
    val app = igManifestApplication()
    var count = 0
    for (tag in listOf("activity", "service", "receiver", "provider")) {
        val list = app.getElementsByTagName(tag)
        for (i in 0 until list.length) {
            val el = list.item(i) as? Element ?: continue
            val name = el.getAttribute("android:name")
            if (name in componentNames) {
                el.setAttribute("android:enabled", "false")
                count++
            }
        }
    }
    return count
}

internal fun Document.igEnsureStyleOverlay(styleName: String, attrsToValue: Map<String, String>) {
    val root = documentElement ?: return
    val styles = root.getElementsByTagName("style")
    for (i in 0 until styles.length) {
        val el = styles.item(i) as? Element ?: continue
        if (el.getAttribute("name") == styleName) return
    }
    val styleEl = createElement("style")
    styleEl.setAttribute("name", styleName)
    for ((k, v) in attrsToValue) {
        val item = createElement("item")
        item.setAttribute("name", k)
        item.textContent = v
        styleEl.appendChild(item)
    }
    root.appendChild(styleEl)
}
