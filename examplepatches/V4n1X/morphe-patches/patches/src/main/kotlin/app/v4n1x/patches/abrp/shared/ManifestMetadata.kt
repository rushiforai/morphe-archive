package app.v4n1x.patches.abrp.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

internal fun Document.applicationElement(): Element {
    val applications = getElementsByTagName("application")
    check(applications.length == 1) { "Expected one application declaration, found ${applications.length}." }
    return applications.item(0) as Element
}

internal fun Element.childElements(): List<Element> =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }

internal fun Element.androidAttribute(localName: String): String? = when {
    hasAttributeNS(ANDROID_NAMESPACE, localName) -> getAttributeNS(ANDROID_NAMESPACE, localName)
    hasAttribute("android:$localName") -> getAttribute("android:$localName")
    else -> null
}

internal fun Element.setAndroidAttribute(localName: String, value: String) {
    if (hasAttributeNS(ANDROID_NAMESPACE, localName)) {
        setAttributeNS(ANDROID_NAMESPACE, "android:$localName", value)
    } else {
        setAttribute("android:$localName", value)
    }
}

internal fun Document.metaDataElements(): List<Element> =
    applicationElement().childElements().filter { it.tagName == "meta-data" }

internal fun Document.metaDataElement(name: String): Element? =
    metaDataElements().singleOrNull { it.androidAttribute("name") == name }

internal fun Document.requireMetaDataElement(name: String): Element =
    metaDataElement(name) ?: error("ABRP manifest meta-data entry not found: $name")
