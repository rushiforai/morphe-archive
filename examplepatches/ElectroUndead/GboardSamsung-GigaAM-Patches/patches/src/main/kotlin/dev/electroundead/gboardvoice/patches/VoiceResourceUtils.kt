package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal fun NodeList.elements(): Sequence<Element> =
    (0 until length).asSequence().mapNotNull { item(it) as? Element }

internal fun Element.childElements(tagName: String? = null): Sequence<Element> =
    childNodes.elements().filter { tagName == null || it.tagName == tagName }

internal fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) return namespaced
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

internal fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}

internal fun Element.removeAndroidAttribute(localName: String) {
    removeAttributeNS(ANDROID_NS, localName)
    removeAttribute("android:$localName")
}

internal fun ensureUsesPermission(document: Document, permissionName: String) {
    val manifest = document.documentElement
    val application = manifest.childElements("application").firstOrNull()
    val exists = manifest.childElements("uses-permission").any {
        it.androidAttribute("name") == permissionName
    }
    if (!exists) {
        val el = document.createElement("uses-permission")
        el.setAndroidAttribute("name", permissionName)
        if (application != null) {
            manifest.insertBefore(el, application)
        } else {
            manifest.appendChild(el)
        }
    }
}

internal fun upsertStringResource(document: Document, name: String, value: String) {
    val resources = document.documentElement
    check(resources != null && resources.tagName == "resources") {
        "Expected <resources> root element in strings.xml"
    }
    val existing = resources.childElements("string").firstOrNull { it.getAttribute("name") == name }
    val el = existing ?: document.createElement("string").also {
        it.setAttribute("name", name)
        resources.appendChild(it)
    }
    el.textContent = value
}

internal fun applyFeatureMarker(context: ResourcePatchContext, markerName: String) {
    context.document("AndroidManifest.xml").use { document ->
        val application = document.documentElement.childElements("application").firstOrNull()
            ?: error("Could not find application element in AndroidManifest.xml")
        val metaData = application.childElements("meta-data").firstOrNull {
            it.androidAttribute("name") == markerName
        } ?: document.createElement("meta-data").also { application.appendChild(it) }
        metaData.setAndroidAttribute("name", markerName)
        metaData.setAndroidAttribute("value", "true")
    }
}
