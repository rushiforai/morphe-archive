package app.v1b3harshal.patches.imou.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU

private const val SENSORS_PROVIDER = "com.sensorsdata.analytics.android.sdk.data.SensorsDataContentProvider"
private const val FACEBOOK_PROVIDER = "com.facebook.internal.FacebookInitProvider"

/**
 * Manifest-side tracker shutdown plus the root-only evidence receiver.
 * New manifest components are not seen by PackageManager under a Morphe mount,
 * so the runtime evidence trigger also routes through the stock WorkManager
 * DiagnosticsReceiver in the evidence bytecode patch.
 */
@Suppress("unused")
val imouManifestPatch = patch(
    name = "Disable tracker providers and register evidence receiver",
    description = "Disables SensorsData/Facebook manifest providers, adds Facebook auto-init "
        + "opt-out metadata and registers the DUMP-protected evidence trigger receiver.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            manifest.elements("provider").forEach { provider ->
                when (provider.attribute("android:name")) {
                    SENSORS_PROVIDER, FACEBOOK_PROVIDER -> {
                        provider.setAttribute("android:enabled", "false")
                    }
                }
            }

            val optOuts = listOf(
                "com.facebook.sdk.AutoInitEnabled",
                "com.facebook.sdk.AutoLogAppEventsEnabled",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled",
            )
            val existing = application.children("meta-data")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            for (name in optOuts) {
                if (name !in existing) {
                    application.appendChild("meta-data") {
                        setAttribute("android:name", name)
                        setAttribute("android:value", "false")
                    }
                }
            }

            if (application.children("receiver").none {
                    it.attribute("android:name") == "com.mm.android.evidence.EvidenceTriggerReceiver"
                }) {
                application.appendChild("receiver") {
                    setAttribute("android:name", "com.mm.android.evidence.EvidenceTriggerReceiver")
                    setAttribute("android:exported", "true")
                    setAttribute("android:permission", "android.permission.DUMP")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", "com.mm.android.evidence.ACTION_PROBE")
                        }
                        appendChild("action") {
                            setAttribute("android:name", "com.mm.android.evidence.ACTION_CAPTURE")
                        }
                    }
                }
            }
        }
    }
}
