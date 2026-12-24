package app.morphe.patches.googlephotos.misc.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import org.w3c.dom.Element

private val STRIP_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
)

private val STRIP_RECEIVERS = setOf(
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.apps.photos.analytics.install.InstallReceiver",
)

private val TELEMETRY_METADATA = mapOf(
    "android.net.http.EnableTelemetry" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
)

private val telemetryResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as? Element ?: return@use
            val application = doc.getElementsByTagName("application").item(0) as? Element ?: return@use

            val permissions = manifest.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val el = permissions.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in STRIP_PERMISSIONS) {
                    el.parentNode?.removeChild(el)
                }
            }

            val receivers = application.getElementsByTagName("receiver")
            for (i in receivers.length - 1 downTo 0) {
                val el = receivers.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in STRIP_RECEIVERS) {
                    el.parentNode?.removeChild(el)
                }
            }

            val existingMeta = mutableMapOf<String, Element>()
            val metaNodes = application.getElementsByTagName("meta-data")
            for (i in 0 until metaNodes.length) {
                val el = metaNodes.item(i) as? Element ?: continue
                if (el.parentNode === application) {
                    val key = el.getAttribute("android:name")
                    if (key.isNotEmpty()) existingMeta[key] = el
                }
            }

            for ((key, value) in TELEMETRY_METADATA) {
                val existing = existingMeta[key]
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    application.appendChild(
                        doc.createElement("meta-data").apply {
                            setAttribute("android:name", key)
                            setAttribute("android:value", value)
                        },
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val photosTelemetryPatch = bytecodePatch(
    name = "Remove telemetry & analytics",
    description = "Strips AD_ID permission and Primes/Install analytics receivers and disables " +
        "HTTP/Firebase telemetry metadata while keeping backups and notifications working.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(telemetryResourcePatch)
}
