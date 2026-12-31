package io.github.forsigh.waze

import app.morphe.patcher.patch.resourcePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE_529
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val LUFOP_ACTIVITY = "io.github.forsigh.waze.extension.audioapps.radars.LufopImportActivity"

/**
 * Lufop's danger zones on top of the speed cameras: choose Lufop's "Zones de danger EU ASC" zip in Forsigh
 * Patches -> Alerts -> Lufop (or open it with Waze, or share it to Waze) and its points join
 * Radarbot's on the map and in the alerts. The import and the merge live in the extension
 * (`LufopImportActivity`, `Radars`); this row only declares the activity that receives the zip.
 */
@Suppress("unused")
val lufopPatch = resourcePatch(
    name = "Lufop danger zones",
    description = "Adds Lufop's danger zones to the speed cameras, on the map and in the alerts. Import its zip in " +
        "Forsigh Patches -> Alerts -> Lufop, again now and then to update.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    category("Map & Alerts")

    // The cameras, their map icons and the extension dex come from the speed-camera row.
    dependsOn(radarbotPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", LUFOP_ACTIVITY)
                setAttribute("android:exported", "true")
                setAttribute("android:label", "Radars Lufop")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                appendChild(filter(document, "android.intent.action.VIEW"))
                appendChild(filter(document, "android.intent.action.SEND"))
            })
            println("lufopPatch: zip import activity declared")
        }
    }
}

/** Zip files, under the types browsers and file managers give them. */
private fun filter(document: Document, action: String): Element =
    document.createElement("intent-filter").apply {
        appendChild(document.createElement("action").apply { setAttribute("android:name", action) })
        appendChild(document.createElement("category").apply {
            setAttribute("android:name", "android.intent.category.DEFAULT")
        })
        for (mime in listOf("application/zip", "application/x-zip-compressed", "application/x-zip")) {
            appendChild(document.createElement("data").apply {
                if (action.endsWith("VIEW")) setAttribute("android:scheme", "content")
                setAttribute("android:mimeType", mime)
            })
        }
    }
