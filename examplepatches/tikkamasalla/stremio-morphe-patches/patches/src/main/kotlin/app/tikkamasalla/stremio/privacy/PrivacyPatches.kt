package app.tikkamasalla.stremio.privacy

import app.morphe.patcher.patch.resourcePatch
import app.tikkamasalla.stremio.introskip.Constants
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private val TRACKING_META_DATA = listOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
    "com.facebook.sdk.AutoInitEnabled" to "false",
)

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private fun attrValue(el: Element, localName: String): String {
    val attrs = el.attributes ?: return ""
    for (i in 0 until attrs.length) {
        val attr = attrs.item(i)
        val local = attr.localName ?: attr.nodeName.substringAfter(':')
        if (local == localName) return attr.nodeValue ?: ""
    }
    return ""
}

/**
 * Sets or updates an application <meta-data> tag. Existing attributes are edited in place via
 * nodeValue (Morphe's manifest document only applies setAttributeNS cleanly to new elements).
 */
private fun setAppMetaData(application: Element, name: String, value: String) {
    val existing = application.getElementsByTagName("meta-data")
    for (i in 0 until existing.length) {
        val el = existing.item(i) as? Element ?: continue
        if (attrValue(el, "name") == name) {
            val attrs = el.attributes
            if (attrs != null) {
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j)
                    val local = attr.localName ?: attr.nodeName.substringAfter(':')
                    if (local == "value") {
                        attr.nodeValue = value
                        return
                    }
                }
            }
            el.setAttributeNS(ANDROID_NS, "android:value", value)
            return
        }
    }
    val meta = application.ownerDocument.createElement("meta-data")
    meta.setAttributeNS(ANDROID_NS, "android:name", name)
    meta.setAttributeNS(ANDROID_NS, "android:value", value)
    application.appendChild(meta)
}

/** Disables Firebase Analytics and Facebook SDK automatic event collection via AndroidManifest meta-data. */
@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase and the Facebook SDK's automatic events.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.documentElement.getElementsByTagName("application").item(0) as? Element
                ?: return@execute
            for ((name, value) in TRACKING_META_DATA) {
                setAppMetaData(application, name, value)
            }
        }
    }
}

/** Removes ad-only permissions (Advertising ID and Android AdServices) from AndroidManifest.xml. */
@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes permissions that only serve ads: the advertising ID, Android's ad services, and the Play install referrer.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val toRemove = mutableListOf<Element>()
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (attrValue(el, "name") in AD_PERMISSIONS) {
                        toRemove.add(el)
                    }
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}
