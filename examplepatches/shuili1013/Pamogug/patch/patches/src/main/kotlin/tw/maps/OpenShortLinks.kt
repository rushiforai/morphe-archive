package tw.maps

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val ACTIVITY = "tw.maps.ShortLinkActivity"
private const val LABEL = "tw_open_in_maps"

/** By the qualifier of their values directory. A plain "zh" would mean simplified letters only. */
private val labels = mapOf("" to "Open in Maps", "-zh-rTW" to "在地圖開啟", "-zh-rHK" to "在地圖開啟", "-zh-rCN" to "在地图中打开")

/**
 * Google Maps shares places as `https://maps.app.goo.gl/...`, a host its manifest does not declare:
 * Play services claims it and forwards the link to `com.google.android.apps.maps`. A renamed Maps is
 * never asked, and has no such address to tick under "Open by default" either. This declares the host
 * and resolves the link inside the app.
 *
 * Android cannot verify the host for a re-signed app, and refuses to let the user tick it while Play services is
 * verified for it and opens links. `pm set-app-links` over adb approves it all the same, but only takes hosts declared
 * with autoVerify. The manager's check page does so with Shizuku or shows the command.
 *
 * The same activity takes shared text, which needs no approval at all.
 */
@Suppress("unused")
val openShortLinksPatch = resourcePatch(
    name = "Open maps.app.goo.gl links",
    description = "Lets the patched Maps open shared Google Maps links (maps.app.goo.gl), and adds \"Open in Maps\" to " +
        "the share sheet for any text with a Google Maps address, which works at once. For links to open on a tap, " +
        "Android has to be told once: where Google Play services holds the address, App info > Open by default > Add " +
        "link refuses it. Pamogug's check page does it with Shizuku, or shows the command for a computer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch)
    execute {
        for ((qualifier, label) in labels) {
            val path = "res/values$qualifier/strings.xml"
            // Not decoded: what is written this way is added to what Maps has there. Decoded by another patch, it is a full file.
            val file = this[path, false]
            if (file.exists()) document(path).use { doc ->
                doc.documentElement.appendChild(doc.createElement("string").apply { setAttribute("name", LABEL); textContent = label })
            } else {
                file.parentFile.mkdirs()
                file.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources><string name=\"$LABEL\">$label</string></resources>\n")
            }
        }
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            val data = doc.getElementsByTagName("data")
            if ((0 until data.length).any {
                    (data.item(it) as Element).getAttributeNS(ANDROID, "host") == "maps.app.goo.gl"
                }) throw PatchException("Maps now declares maps.app.goo.gl itself")

            fun Element.child(tag: String, vararg attributes: Pair<String, String>) =
                doc.createElement(tag).also { child ->
                    attributes.forEach { (name, value) -> child.setAttributeNS(ANDROID, "android:$name", value) }
                    appendChild(child)
                }

            application.child(
                "activity",
                "name" to ACTIVITY,
                "exported" to "true",
                "excludeFromRecents" to "true",
                "taskAffinity" to "",
                "configChanges" to "orientation|screenSize|smallestScreenSize|screenLayout|uiMode",
                "theme" to "@android:style/Theme.Translucent.NoTitleBar",
            ).apply {
                child("intent-filter", "autoVerify" to "true").apply {
                    child("action", "name" to "android.intent.action.VIEW")
                    child("category", "name" to "android.intent.category.DEFAULT")
                    child("category", "name" to "android.intent.category.BROWSABLE")
                    child("data", "scheme" to "https")
                    child("data", "scheme" to "http")
                    child("data", "host" to "maps.app.goo.gl")
                }
                child("intent-filter", "label" to "@string/$LABEL").apply {
                    child("action", "name" to "android.intent.action.SEND")
                    child("category", "name" to "android.intent.category.DEFAULT")
                    child("data", "mimeType" to "text/plain")
                }
            }
        }
    }
}
