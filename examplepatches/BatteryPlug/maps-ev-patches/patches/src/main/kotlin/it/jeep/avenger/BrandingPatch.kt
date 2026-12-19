package it.jeep.avenger

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

private val DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val ICONS = listOf("maps_2025", "maps_2025_round", "maps_2025_foreground")

/** "Maps EV": launcher/AA label and the Maps pin with a green EV badge (same resource names). */
@Suppress("unused")
val mapsEvBrandingPatch = resourcePatch(
    name = "Maps EV branding",
    description = "Labels the app \"Maps EV\" and badges the Maps icon with a green EV pill.",
) {
    compatibleWith(COMPATIBILITY_MAPS)
    execute {
        var copied = 0
        DENSITIES.forEach { d ->
            ICONS.forEach { n ->
                val src = "avenger/branding/mipmap-$d/$n.png"
                val stream = object {}.javaClass.classLoader.getResourceAsStream(src) ?: return@forEach
                val target = get("res/mipmap-$d/$n.png")
                if (!target.exists()) throw PatchException("res/mipmap-$d/$n.png missing in Maps")
                stream.use { input -> target.outputStream().use { input.copyTo(it) } }
                copied++
            }
        }
        if (copied == 0) throw PatchException("branding icons not bundled")
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element
            app.setAttribute("android:label", "Maps EV")
            listOf("activity", "activity-alias").forEach { tag ->
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val e = nodes.item(i) as Element
                    if (e.getAttribute("android:label") == "@string/MAPS_APP_NAME") e.setAttribute("android:label", "Maps EV")
                }
            }
        }
    }
}
