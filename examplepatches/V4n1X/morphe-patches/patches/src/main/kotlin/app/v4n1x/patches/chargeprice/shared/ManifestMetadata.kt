package app.v4n1x.patches.chargeprice.shared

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

private fun Element.setAndroidAttribute(localName: String, value: String) {
    val androidNamespace = ownerDocument?.documentElement?.lookupNamespaceURI("android")
    if (hasAttributeNS(ANDROID_NAMESPACE, localName) || androidNamespace == ANDROID_NAMESPACE) {
        setAttributeNS(ANDROID_NAMESPACE, "android:$localName", value)
    } else {
        setAttribute("android:$localName", value)
    }
}

internal fun Document.metaDataElements(): List<Element> =
    applicationElement().childElements().filter { it.tagName == "meta-data" }

internal fun Document.metaDataElement(name: String): Element? =
    metaDataElements().singleOrNull { it.androidAttribute("name") == name }

/** Updates an existing meta-data value or adds the entry when the build does not declare it yet. */
internal fun Document.ensureMetaDataValue(name: String, value: String) {
    val existing = metaDataElements().filter { it.androidAttribute("name") == name }
    check(existing.size <= 1) { "Duplicate manifest meta-data entry: $name" }
    val element = existing.singleOrNull() ?: createElement("meta-data").also {
        it.setAndroidAttribute("name", name)
        applicationElement().appendChild(it)
    }
    element.setAndroidAttribute("value", value)
}
