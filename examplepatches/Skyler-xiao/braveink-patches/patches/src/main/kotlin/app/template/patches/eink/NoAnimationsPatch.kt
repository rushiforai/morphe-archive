package app.template.patches.eink

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

// Brave hat Ressourcennamen UND Pfade verkürzt (res/-1s.xml). Daher erkennen wir Animationen
// am Inhalt: Tag-Name plus vorhandenes android:duration.
private val ANIMATION_TAGS = listOf(
    "objectAnimator", "animator", "alpha", "translate", "scale", "rotate",
    "set", "transition", "changeBounds", "fade", "slide",
)

@Suppress("unused")
val noAnimationsPatch = resourcePatch(
    name = "E-Ink: No animations",
    description = "Sets the duration of all animations to 0 (less ghosting on E-Ink).",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("anim"))

    execute {
        var changedElements = 0
        var changedFiles = 0

        for (path in listApkEntries("res/").filter { it.endsWith(".xml") }) {
            document(path).use { doc ->
                var changed = false
                for (tag in ANIMATION_TAGS) {
                    val nodes = doc.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val element = nodes.item(i) as? Element ?: continue
                        if (element.hasAttributeNS(ANDROID_NS, "duration")) {
                            element.setAttributeNS(ANDROID_NS, "android:duration", "0")
                            changed = true
                            changedElements++
                        }
                    }
                }
                if (changed) changedFiles++
            }
        }

        println("No animations: set $changedElements animations in $changedFiles files to duration 0")
        if (changedElements == 0) throw PatchException("No animations found, patch has no effect")
    }
}
