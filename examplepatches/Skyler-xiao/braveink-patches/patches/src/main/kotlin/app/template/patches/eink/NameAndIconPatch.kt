package app.template.patches.eink

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val APP_NAME = "Brave E-Ink"

// Name im Manifest als Klartext (die String-Ressource hat in Brave keinen Namen mehr).
// Icon: das adaptive Icon hat bereits eine einfarbige schwarze Löwen-Ebene (monochrome),
// die wir als Vordergrund nehmen -> schwarz auf weiß. Gefunden wird es am Inhalt (<adaptive-icon>).
@Suppress("unused")
val nameAndIconPatch = resourcePatch(
    name = "Name and icon",
    description = "Names the app \"$APP_NAME\" and uses a black-and-white icon.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("name"))

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("<application> not found")
            application.setAttributeNS(ANDROID_NS, "android:label", APP_NAME)
        }

        var icons = 0
        for (path in listApkEntries("res/").filter { it.endsWith(".xml") }) {
            document(path).use { doc ->
                val root = doc.documentElement
                if (root.tagName != "adaptive-icon") return@use
                val mono = root.getElementsByTagName("monochrome").item(0) as? Element ?: return@use
                val fore = root.getElementsByTagName("foreground").item(0) as? Element ?: return@use
                val drawable = mono.getAttributeNS(ANDROID_NS, "drawable")
                if (drawable.isEmpty()) return@use
                fore.setAttributeNS(ANDROID_NS, "android:drawable", drawable)
                // Das runde Icon hat als Hintergrund ein Bild mit dem orangen Löwen: durch Weiß ersetzen.
                (root.getElementsByTagName("background").item(0) as? Element)
                    ?.setAttributeNS(ANDROID_NS, "android:drawable", "@android:color/white")
                icons++
            }
        }
        println("Name and icon: set the label, changed $icons adaptive icons")
        if (icons == 0) throw PatchException("No adaptive icon with a monochrome layer found")
    }
}
