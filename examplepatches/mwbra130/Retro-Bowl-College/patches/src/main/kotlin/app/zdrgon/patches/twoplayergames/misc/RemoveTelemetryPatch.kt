package app.zdrgon.patches.twoplayergames.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.twoplayergames.shared.Constants.COMPATIBILITY_TWO_PLAYER_GAMES
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Turns off the data collection services and tracking permissions in the app's manifest. " +
        "Reporting built into the game engine itself cannot be removed this way.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWO_PLAYER_GAMES)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val transportTargets = setOf(
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            "com.google.firebase.sessions.SessionLifecycleService",
        )

        val trackingPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )

        val collectionFlags = listOf(
            "app_data_collection_default_enabled",
            "firebase_analytics_collection_enabled",
            "firebase_crashlytics_collection_enabled",
        )

        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element

            for (flag in collectionFlags) {
                var meta: Element? = null
                val children = application.childNodes
                for (i in 0 until children.length) {
                    val node = children.item(i)
                    if (node is Element && node.tagName == "meta-data" &&
                        node.getAttribute("android:name") == flag
                    ) {
                        meta = node
                        break
                    }
                }
                val element = meta ?: doc.createElement("meta-data").also {
                    it.setAttribute("android:name", flag)
                    application.appendChild(it)
                }
                element.removeAttribute("android:resource")
                element.setAttribute("android:value", "false")
            }
            logger.info("2 Player Games telemetry: Firebase data collection flags set to false (${collectionFlags.joinToString()}).")

            var disabled = 0
            for (tag in listOf("service", "receiver", "activity", "provider")) {
                val elements = doc.getElementsByTagName(tag)
                for (i in 0 until elements.length) {
                    val element = elements.item(i) as Element
                    if (element.getAttribute("android:name") in transportTargets) {
                        element.setAttribute("android:enabled", "false")
                        disabled++
                    }
                }
            }
            if (disabled != transportTargets.size) {
                throw PatchException(
                    "2 Player Games telemetry: disabled $disabled of ${transportTargets.size} upload " +
                        "components in the manifest; refusing to ship with the upload plumbing " +
                        "partly enabled.",
                )
            }
            logger.info("2 Player Games telemetry: all ${transportTargets.size} upload components disabled in the manifest.")

            val permissions = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val element = permissions.item(i) as Element
                if (element.getAttribute("android:name") in trackingPermissions) {
                    toRemove.add(element)
                }
            }
            if (toRemove.size != trackingPermissions.size) {
                throw PatchException(
                    "2 Player Games telemetry: found ${toRemove.size} of ${trackingPermissions.size} tracking " +
                        "permissions in the manifest; refusing to ship with them partly present.",
                )
            }
            for (element in toRemove) {
                element.parentNode.removeChild(element)
            }
            logger.info("2 Player Games telemetry: AD_ID and install-referrer permissions removed from the manifest.")
        }
    }
}
