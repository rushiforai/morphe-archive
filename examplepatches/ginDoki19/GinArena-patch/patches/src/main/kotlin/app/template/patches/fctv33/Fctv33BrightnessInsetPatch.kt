package app.template.patches.fctv33

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import org.w3c.dom.Element

/** Keep the brightness indicator away from the edge of the player's dialog window. */
internal val fctv33BrightnessInsetPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_FCTV33)
    execute {
        check(packageMetadata.packageName == "com.fctv77.app" && packageMetadata.versionName == "3.0.324" && packageMetadata.versionCode == "324") { "Unsupported FCTV33 version." }
        val ns = "http://schemas.android.com/apk/res/android"
        // In build 324 resources.arsc maps layout/video_brightness to res/zw.xml.
        document("res/zw.xml").use { doc ->
            val root = doc.documentElement
            val texts = doc.getElementsByTagName("TextView")
            val text = (0 until texts.length).map { texts.item(it) as Element }
                .filter { it.getAttributeNS(ns, "id") == "@id/app_video_brightness" || it.getAttributeNS(ns, "id") == "@0x7f0b0063" }
            check(root.tagName == "LinearLayout" && text.size == 1) { "Unexpected brightness layout." }
            root.setAttributeNS(ns, "android:paddingEnd", "20.0dip")
        }
    }
}
