package app.template.patches.eink

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

// Die Adressleiste besteht aus der URL-Fläche (Rahmen per Java-Patch) und dahinter den Hintergründen
// der Brave-Symbole (Shields, Rewards). Brave wechselt dort zwischen zwei Shapes, die beide eine feste
// Farbe haben und den Rahmen der Leiste abdecken (Form: <solid> + Innenabstand 0/0/2dp/0, ohne Stroke).
// Wir machen beide durchsichtig. Gefunden werden sie an der Form, nicht am Namen.
@Suppress("unused")
val addressBarButtonsPatch = resourcePatch(
    name = "E-Ink: Address bar without icon background",
    description = "Makes the background of the Brave icons in the address bar transparent so the frame stays visible.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("buttons"))

    execute {
        var changed = 0
        for (path in listApkEntries("res/").filter { it.endsWith(".xml") }) {
            document(path).use { doc ->
                val shape = doc.documentElement
                if (shape.tagName != "shape") return@use
                val padding = shape.getElementsByTagName("padding").item(0) as? Element ?: return@use
                val solid = shape.getElementsByTagName("solid").item(0) as? Element ?: return@use
                if (shape.getElementsByTagName("stroke").length != 0 ||
                    shape.getElementsByTagName("gradient").length != 0) return@use
                fun side(name: String) = padding.getAttributeNS(ANDROID_NS, name)
                if (side("left") == "0.0dp" && side("top") == "0.0dp" &&
                    side("right") == "2.0dp" && side("bottom") == "0.0dp"
                ) {
                    solid.setAttributeNS(ANDROID_NS, "android:color", "#00000000")
                    changed++
                }
            }
        }
        println("Address bar icons: made $changed drawable(s) transparent")
        if (changed == 0) throw PatchException("No matching drawable found")
    }
}
