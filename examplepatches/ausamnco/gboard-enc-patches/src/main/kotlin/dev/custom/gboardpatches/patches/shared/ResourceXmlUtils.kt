package dev.custom.gboardpatches.patches.shared

import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * Loads `@string/<name> -> <value>` mappings read-only from `res/values/strings.xml`
 * without marking `strings.xml` modified for recompilation.
 *
 * This lets resource patches match Gboard preferences by their permanent, unobfuscated
 * preference keys (e.g. "vibration_duration", "pref_gesture_preview_trail") instead of
 * version-specific obfuscated hex IDs (0x7f14xxxx).
 */
internal fun ResourcePatchContext.loadStringTableReadOnly(): Map<String, String> {
    val map = HashMap<String, String>(4096)
    try {
        val stringsFile = get("res/values/strings.xml", copy = false)
        if (!stringsFile.exists()) return map
        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = false
        val doc = factory.newDocumentBuilder().parse(stringsFile)
        val nodes = doc.getElementsByTagName("string")
        for (i in 0 until nodes.length) {
            val item = nodes.item(i) as? Element ?: continue
            val name = item.getAttribute("name")
            if (name.isNotEmpty()) {
                val value = item.textContent ?: ""
                map["@string/$name"] = value
                map[name] = value
            }
        }
    } catch (_: Throwable) {
        // Fallback gracefully if strings.xml cannot be parsed; callers also check tag/fallback heuristics
    }
    return map
}

internal fun resolveStringRef(raw: String, stringTable: Map<String, String>): String {
    if (raw.isEmpty()) return ""
    return stringTable[raw] ?: raw
}

internal fun getAllElements(root: Element): List<Element> {
    val list = mutableListOf<Element>()
    fun traverse(node: Element) {
        list.add(node)
        val children = node.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i)
            if (child is Element) {
                traverse(child)
            }
        }
    }
    traverse(root)
    return list
}

internal fun findPreferenceByKey(root: Element, targetKey: String): Element? {
    return getAllElements(root).firstOrNull { it.getAndroidAttr("key") == targetKey }
}

internal fun Element.getAndroidAttr(localName: String): String {
    val nsVal = getAttributeNS(ANDROID_NS, localName)
    if (nsVal.isNotEmpty()) return nsVal
    val direct = getAttribute("android:$localName")
    if (direct.isNotEmpty()) return direct
    for (i in 0 until attributes.length) {
        val attr = attributes.item(i)
        if (attr.localName == localName || attr.nodeName.substringAfterLast(':') == localName) {
            return attr.nodeValue ?: ""
        }
    }
    return ""
}
