package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removeFirebaseGtmTrackingPatch = patch(
    name = "Remove Firebase/GTM tracking",
    description = "Also turns off Google's analytics inside the app. Push notifications and " +
            "the basics the app needs to start are left alone, because they depend on the " +
            "same Google services."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)

    execute {
        // 1) Official, supported switches that make FirebaseAnalytics drop all
        //    collection (auto-collected lifecycle/session events included) and stop
        //    reading the advertising ID. These are read by the SDK itself at init, so
        //    no Firebase internals need to be patched - patching those broke the app
        //    before, because Firebase messaging/remote config are load-bearing here.
        val androidNs = "http://schemas.android.com/apk/res/android"

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
            for ((name, value) in listOf(
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false"
            )) {
                val existing = mutableListOf<org.w3c.dom.Element>()
                var node = application.firstChild
                while (node != null) {
                    if (node is org.w3c.dom.Element && node.tagName == "meta-data" &&
                        node.getAttributeNS(androidNs, "name") == name
                    ) {
                        existing.add(node)
                    }
                    node = node.nextSibling
                }
                for (old in existing) application.removeChild(old)

                val metaData = manifest.createElement("meta-data")
                metaData.setAttributeNS(androidNs, "android:name", name)
                metaData.setAttributeNS(androidNs, "android:value", value)
                application.appendChild(metaData)
            }
        }

        // 2) The app's own Firebase Analytics logger: every AnalyticsEvent the app
        //    tracks would be forwarded to FirebaseAnalytics here.
        FirebaseAnalyticsEventTrackerLogEventFingerprint.method.addInstruction(0, "return-void")

        // 3) GTM custom tag provider: GTM-container tags call this to push events into
        //    the DPG tracking SDK (already no-op'd by 'Remove tracking'); dropping it
        //    also removes the event building/queueing work on the GTM side.
        GtmTrackingEventsTransmitterExecuteFingerprint.method.addInstruction(0, "return-void")
    }
}
