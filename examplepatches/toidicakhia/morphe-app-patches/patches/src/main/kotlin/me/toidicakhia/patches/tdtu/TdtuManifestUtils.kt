package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val TDTU_ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal fun Element.getAndroidAttr(localName: String): String {
    val prefixed = getAttribute("android:$localName")
    if (prefixed.isNotEmpty()) return prefixed
    return getAttributeNS(TDTU_ANDROID_NS, localName)
}

internal fun Element.setAndroidAttr(localName: String, value: String) {
    val root = ownerDocument?.documentElement
    val useNamespace = root?.lookupNamespaceURI("android") == TDTU_ANDROID_NS ||
        hasAttributeNS(TDTU_ANDROID_NS, localName)
    if (useNamespace) {
        setAttributeNS(TDTU_ANDROID_NS, "android:$localName", value)
    } else {
        setAttribute("android:$localName", value)
    }
}

internal fun Element.removeAndroidAttr(localName: String) {
    removeAttribute("android:$localName")
    removeAttributeNS(TDTU_ANDROID_NS, localName)
}

internal fun Document.requireApplicationElement(): Element =
    getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("AndroidManifest.xml has no application element.")

internal fun Element.hasDirectChildWithAndroidName(tagName: String, androidName: String): Boolean {
    for (i in 0 until childNodes.length) {
        val child = childNodes.item(i) as? Element ?: continue
        if (child.tagName == tagName && child.getAndroidAttr("name") == androidName) {
            return true
        }
    }
    return false
}
