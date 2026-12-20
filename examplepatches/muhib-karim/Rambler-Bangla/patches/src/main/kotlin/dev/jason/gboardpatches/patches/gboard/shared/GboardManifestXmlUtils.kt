package dev.jason.gboardpatches.patches.gboard.shared

import org.w3c.dom.*

internal fun ensureManifestUsesPermission(document: Document, manifest: Element, permissionName: String) {
    val permission = manifest.childElements("uses-permission").firstOrNull { it.manifestAndroidAttribute("name") == permissionName }
        ?: document.createElement("uses-permission").also { created ->
            manifest.childElements("application").firstOrNull()?.let { manifest.insertBefore(created, it) } ?: manifest.appendChild(created)
        }
    permission.setManifestAndroidAttribute("name", permissionName)
}

internal fun ensureManifestComponent(document: Document, application: Element, tagName: String, className: String): Element =
    (application.childElements(tagName).firstOrNull { it.manifestAndroidAttribute("name") == className }
        ?: document.createElement(tagName).also(application::appendChild)).apply { setManifestAndroidAttribute("name", className) }

internal fun ensureManifestIntentFilter(document: Document, component: Element, actionName: String, categoryName: String? = null) {
    val filter = component.childElements("intent-filter").firstOrNull { f -> f.childElements("action").any { it.manifestAndroidAttribute("name") == actionName } }
        ?: document.createElement("intent-filter").also(component::appendChild)
    ensureNamedManifestChild(document, filter, "action", actionName)
    categoryName?.let { ensureNamedManifestChild(document, filter, "category", it) }
}

internal fun ensureManifestMetaData(document: Document, component: Element, name: String, value: String) =
    ensureNamedManifestChild(document, component, "meta-data", name).setManifestAndroidAttribute("value", value)

internal fun Element.manifestAndroidAttribute(localName: String): String? =
    getAttributeNS(ANDROID_NS, localName).takeIf { it.isNotBlank() } ?: getAttribute("android:$localName").takeIf { it.isNotBlank() }

internal fun Element.setManifestAndroidAttribute(localName: String, value: String) = setAttributeNS(ANDROID_NS, "android:$localName", value)

internal fun Element.removeManifestAndroidAttribute(localName: String) {
    removeAttributeNS(ANDROID_NS, localName); removeAttribute("android:$localName")
}

private fun ensureNamedManifestChild(document: Document, parent: Element, tagName: String, name: String): Element =
    (parent.childElements(tagName).firstOrNull { it.manifestAndroidAttribute("name") == name } ?: document.createElement(tagName).also(parent::appendChild))
        .apply { setManifestAndroidAttribute("name", name) }
