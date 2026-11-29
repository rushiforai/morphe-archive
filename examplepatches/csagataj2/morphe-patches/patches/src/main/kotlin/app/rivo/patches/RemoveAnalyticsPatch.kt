package app.rivo.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.rivo.patches.shared.Constants.COMPATIBILITY_RIVO
import org.w3c.dom.Element

@Suppress("unused")
val removeAnalyticsPatch = patch(
    name = "Remove analytics",
    description = "Disables Aptabase and Firebase/AdMob analytics collection in Rivo.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RIVO)

    dependsOn(bypassPairipPatch)

    execute {
        // Stop Aptabase initialization and the app_started event.
        RivoAptabaseInitFingerprint.method.addInstructions(0, "return-void")

        // Disable Firebase Analytics / AdMob measurement collection.
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element

            fun setMetaData(name: String, value: String) {
                val children = application.childNodes
                for (index in 0 until children.length) {
                    val node = children.item(index)
                    if (node is Element &&
                        node.tagName == "meta-data" &&
                        node.getAttribute("android:name") == name
                    ) {
                        node.setAttribute("android:value", value)
                        return
                    }
                }

                val metaData = document.createElement("meta-data")
                metaData.setAttribute("android:name", name)
                metaData.setAttribute("android:value", value)
                application.appendChild(metaData)
            }

            setMetaData("firebase_analytics_collection_enabled", "false")
            setMetaData("google_analytics_adid_collection_enabled", "false")
            setMetaData("firebase_crashlytics_collection_enabled", "false")
        }
    }
}
