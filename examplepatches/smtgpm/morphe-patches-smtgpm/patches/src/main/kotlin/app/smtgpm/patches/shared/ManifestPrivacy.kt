/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Without these the advertising ID reads as zeros and the Android ad services refuse the app. */
internal val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
)

/**
 * Manifest flags that Firebase reads before the app's code runs. They turn off Analytics for good
 * (the app cannot turn it back on), the advertising ID in Analytics, Crashlytics reports,
 * Performance Monitoring and the Sessions SDK. Firebase Cloud Messaging is not affected.
 */
internal val FIREBASE_PRIVACY_FLAGS = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "firebase_inapp_messaging_auto_data_collection_enabled" to "false",
)

/**
 * Removes [components] (activities, services, receivers and providers, by class name) and
 * [permissions] from the manifest of [packageName], and sets the application meta-data [metaData].
 * Components that are missing are ignored, so the patch still works when an SDK goes away.
 */
internal fun manifestPrivacyPatch(
    packageName: String,
    components: Set<String> = emptySet(),
    permissions: Set<String> = emptySet(),
    metaData: Map<String, String> = emptyMap(),
) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            if (manifest.getAttribute("package") != packageName) {
                throw PatchException("Unexpected package ${manifest.getAttribute("package")}")
            }

            listOf("activity", "activity-alias", "service", "receiver", "provider").forEach { tag ->
                document.elements(tag)
                    .filter { it.getAttribute("android:name") in components }
                    .forEach { it.parentNode.removeChild(it) }
            }

            document.elements("uses-permission")
                .filter { it.getAttribute("android:name") in permissions }
                .forEach { it.parentNode.removeChild(it) }

            if (metaData.isNotEmpty()) {
                val application = document.elements("application").single()
                val existing = application.childNodes.let { nodes ->
                    (0 until nodes.length).map { nodes.item(it) }
                        .filterIsInstance<Element>()
                        .filter { it.tagName == "meta-data" }
                        .associateBy { it.getAttribute("android:name") }
                }
                metaData.forEach { (name, value) ->
                    val element = existing[name] ?: document.createElement("meta-data").also {
                        it.setAttribute("android:name", name)
                        application.appendChild(it)
                    }
                    element.removeAttribute("android:resource")
                    element.setAttribute("android:value", value)
                }
            }
        }
    }
}

private fun Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}
