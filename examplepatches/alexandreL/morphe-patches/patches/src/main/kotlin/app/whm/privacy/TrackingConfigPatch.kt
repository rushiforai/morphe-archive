package app.whm.privacy

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.whm.shared.Constants.COMPATIBILITY_WHM
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private fun Document.application(): Element =
    getElementsByTagName("application").item(0) as Element

/** Ajoute ou met à jour un `<meta-data>` direct de `<application>`. */
private fun Document.setMetaData(name: String, value: String) {
    val app = application()
    val nodes = app.getElementsByTagName("meta-data")
    for (i in 0 until nodes.length) {
        val el = nodes.item(i) as Element
        if (el.getAttributeNS(ANDROID_NS, "name") == name) {
            el.setAttributeNS(ANDROID_NS, "android:value", value)
            return
        }
    }
    val el = createElement("meta-data")
    el.setAttributeNS(ANDROID_NS, "android:name", name)
    el.setAttributeNS(ANDROID_NS, "android:value", value)
    app.appendChild(el)
}

/**
 * Coupe les collectes côté configuration, là où les SDK lisent leurs valeurs par défaut :
 *
 * - `firebase_analytics_collection_enabled` / `_deactivated` : GA (Firebase Analytics)
 * - `firebase_crashlytics_collection_enabled` : Crashlytics
 * - `com.facebook.sdk.AutoLogAppEventsEnabled` / `AdvertiserIDCollectionEnabled` : events
 *   Facebook automatiques et identifiant publicitaire
 * - suppression de `com.google.android.gms.permission.AD_ID`
 *
 * Les appels explicites émis par Dart (`setAnalyticsCollectionEnabled(true)`, events
 * Facebook de `facebook_app_events`) sont traités par les patches bytecode associés.
 */
@Suppress("unused")
val trackingConfigPatch = patch(
    name = "Disable tracking defaults",
    description = "Désactive Firebase Analytics, Crashlytics et les events Facebook par défaut, " +
        "et retire la permission AD_ID.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WHM)

    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.setMetaData("firebase_analytics_collection_enabled", "false")
            doc.setMetaData("firebase_analytics_collection_deactivated", "true")
            doc.setMetaData("firebase_crashlytics_collection_enabled", "false")
            doc.setMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            doc.setMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")

            val permissions = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val el = permissions.item(i) as Element
                if (el.getAttributeNS(ANDROID_NS, "name") ==
                    "com.google.android.gms.permission.AD_ID"
                ) {
                    toRemove += el
                }
            }
            toRemove.forEach { it.parentNode.removeChild(it) }
        }
    }
}
