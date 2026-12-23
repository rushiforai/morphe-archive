package app.template.patches.opera.manifest

import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_XML_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val AD_SERVICES_PROPERTY = "android.adservices.AD_SERVICES_CONFIG"

private val advertisingPermissions = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val additionalOperaPermissions = setOf(
    "android.permission.READ_BASIC_PHONE_STATE",
    "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA",
)

/**
 * Shared production DOM transform, independent of Morphe's resource decoder.
 * Mini has a narrower permission policy; do not alter carrier/phone-state or
 * store integration until their data-saver and device behavior are validated.
 * An unknown package is rejected before changing the document.
 */
internal fun removeTrackingManifestEntries(document: Document): List<String> {
    val manifest = document.documentElement
    require(manifest.tagName == "manifest") { "Expected AndroidManifest.xml" }
    val permissionNames = when (val packageName = manifest.getAttribute("package")) {
        "com.opera.mini.native" -> advertisingPermissions
        "com.opera.browser", "com.opera.browser.beta", "com.opera.gx" ->
            advertisingPermissions + additionalOperaPermissions
        else -> error("Unsupported manifest package: $packageName")
    }

    // Snapshot candidates before removing anything: DOM NodeLists may be live.
    val selected = mutableListOf<Pair<Element, String>>()
    val children = manifest.childNodes
    for (i in 0 until children.length) {
        val node = children.item(i) as? Element ?: continue
        val name = node.androidName()
        if (node.tagName in setOf("uses-permission", "uses-permission-sdk-23") && name in permissionNames) {
            selected += node to name
        }
    }
    val properties = document.getElementsByTagName("property")
    for (i in 0 until properties.length) {
        val node = properties.item(i) as? Element ?: continue
        val name = node.androidName()
        if (name == AD_SERVICES_PROPERTY) selected += node to name
    }

    // A recursive match must be removed from its actual parent.
    for ((node, _) in selected) {
        checkNotNull(node.parentNode) { "Matched manifest entry has no parent" }.removeChild(node)
    }
    return selected.map { it.second }
}

private fun Element.androidName() = getAttribute("android:name")
    .ifBlank { getAttributeNS(ANDROID_XML_NAMESPACE, "name") }
