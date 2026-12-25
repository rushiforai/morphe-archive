package app.template.patches.eink

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

// Brave-Orange: viel Rot, wenig Grün und Blau (#ff5601, #ff4000, #ff1f01, #ff452a ...).
private fun isBraveOrange(color: String): Boolean {
    if (!color.startsWith("#") || color.length !in listOf(7, 9)) return false
    val rgb = color.takeLast(6).toIntOrNull(16) ?: return false
    return (rgb shr 16) >= 0xf0 && (rgb shr 8 and 0xff) < 0x60 && (rgb and 0xff) < 0x40
}

// Der Löwe (Adressleiste, Menü "Standardbrowser") bekommt sein Orange aus Farbverlauf-Dateien.
// Schwarz statt Grau, weil Brave den grauen Löwen schon für "Schutz aus" verwendet.
// Angefasst werden nur Verläufe, die ganz aus Brave-Orange bestehen.
@Suppress("unused")
val blackLionPatch = resourcePatch(
    name = "E-Ink: Black Brave lion",
    description = "Draws the orange Brave lion black. Grey still means that Shields are off.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("lion"))

    execute {
        var changed = 0
        for (path in listApkEntries("res/").filter { it.endsWith(".xml") }) {
            document(path).use { doc ->
                val root = doc.documentElement
                if (root.tagName != "gradient") return@use
                val items = root.getElementsByTagName("item")
                val stops = (0 until items.length).map { items.item(it) as Element }
                if (stops.isEmpty() || !stops.all { isBraveOrange(it.getAttributeNS(ANDROID_NS, "color")) }) return@use
                stops.forEach { it.setAttributeNS(ANDROID_NS, "android:color", "#ff000000") }
                changed++
            }
        }
        println("Black lion: blackened $changed gradients")
        if (changed == 0) throw PatchException("No orange gradient found")
    }
}
