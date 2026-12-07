package app.fyfix.patches.neofilm.tracking

import app.morphe.patcher.patch.resourcePatch
import app.fyfix.patches.neofilm.shared.Constants.COMPATIBILITY_NEOFILM
import org.w3c.dom.Element

/**
 * Manifest-level crash-reporting opt-outs for NeoFilm.
 *
 * NeoFilm bundles Firebase Crashlytics and Firebase Sessions, both of which
 * upload through Google's Data Transport layer. The opt-out `meta-data` sets
 * the collection default to off, and the Data Transport alarm receiver is
 * disabled so scheduled uploads are never armed.
 *
 * Crash-safe by construction: only `<meta-data>` is added and `android:enabled`
 * is flipped on a fixed allow-list of broadcast receivers. Activities and
 * services are left alone, so nothing the app starts explicitly can fail
 * because of this patch.
 */
private val CRASHLYTICS_OPT_OUTS = listOf(
    "firebase_crashlytics_collection_enabled"
)

/** Receivers that only exist to schedule telemetry uploads. */
private val TRACKING_RECEIVERS = setOf(
    // Google Data Transport: schedules Crashlytics / Firebase Sessions uploads.
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver"
)

@Suppress("unused")
val neoFilmManifestTrackingPatch = resourcePatch(
    name = "NeoFilm Reduce Tracking (manifest opt-outs)",
    description = "Adds the Firebase Crashlytics collection opt-out and disables " +
        "the Data Transport alarm receiver that schedules telemetry uploads. " +
        "Activities and services are left untouched, so this patch cannot crash " +
        "the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEOFILM)

    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement

            // Receivers and meta-data both live under <application>.
            val application = root.getElementsByTagName("application").item(0) as? Element
                ?: return@use

            // 1. Official Firebase Crashlytics collection opt-out.
            val existingMetaNames = mutableSetOf<String>()
            val metaNodes = application.getElementsByTagName("meta-data")
            for (i in 0 until metaNodes.length) {
                val meta = metaNodes.item(i) as? Element ?: continue
                existingMetaNames += meta.getAttribute("android:name")
            }
            CRASHLYTICS_OPT_OUTS.filterNot { it in existingMetaNames }.forEach { name ->
                application.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", "false")
                    }
                )
            }

            // 2. Disable the allow-listed tracking receivers.
            val children = application.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i) as? Element ?: continue
                if (node.nodeName != "receiver") continue
                val name = node.getAttribute("android:name")
                if (name.isEmpty()) continue
                if (name in TRACKING_RECEIVERS) {
                    node.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}
