package app.template.patches.eink

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val HEX_COLOR = Regex("^#([0-9a-fA-F]{8}|[0-9a-fA-F]{6})$")

// Wandelt eine Farbe in Graustufen mit hartem Kontrast um: dunkel -> Schwarz, hell -> Weiß,
// dazwischen die Helligkeit als Grau. Der Alpha-Kanal bleibt erhalten.
internal fun toEinkGray(color: String): String? {
    val m = HEX_COLOR.matchEntire(color) ?: return null
    val hex = m.groupValues[1]
    val alpha = if (hex.length == 8) hex.substring(0, 2) else ""
    val rgb = hex.takeLast(6)
    val r = rgb.substring(0, 2).toInt(16)
    val g = rgb.substring(2, 4).toInt(16)
    val b = rgb.substring(4, 6).toInt(16)
    val luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
    val gray = when {
        luma < 0.45 -> 0
        luma > 0.80 -> 255
        else -> (luma * 255).toInt()
    }
    return "#$alpha" + "%02x%02x%02x".format(gray, gray, gray)
}

@Suppress("unused")
val grayscalePatch = resourcePatch(
    name = "E-Ink: Greyscale and contrast",
    description = "Turns all fixed colours into black, white and grey.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("gray"))

    execute {
        var values = 0
        var selectors = 0

        // 1) Farbwerte in values/colors (ohne Namen, nur nach Inhalt)
        document("res/values/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as? Element ?: continue
                val gray = toEinkGray(element.textContent.trim()) ?: continue
                element.textContent = gray
                values++
            }
        }

        // 2) Farb-Selektoren (res/color*/...), android:color="#..."
        for (path in listApkEntries("res/").filter { it.startsWith("res/color") && it.endsWith(".xml") }) {
            document(path).use { doc ->
                val all = doc.getElementsByTagName("*")
                for (i in 0 until all.length) {
                    val element = all.item(i) as? Element ?: continue
                    if (!element.hasAttributeNS(ANDROID_NS, "color")) continue
                    val gray = toEinkGray(element.getAttributeNS(ANDROID_NS, "color")) ?: continue
                    element.setAttributeNS(ANDROID_NS, "android:color", gray)
                    selectors++
                }
            }
        }

        println("Greyscale: converted $values colours and $selectors selector entries")
        if (values == 0) throw PatchException("No colours found, patch has no effect")
    }
}
