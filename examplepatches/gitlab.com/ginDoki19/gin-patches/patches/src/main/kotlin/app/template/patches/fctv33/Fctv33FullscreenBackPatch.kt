package app.template.patches.fctv33

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import org.w3c.dom.Element

/** Reuse GSY's top controls and the activity's existing embedded-player back action. */
@Suppress("unused")
val fctv33FullscreenBackPatch = resourcePatch(
    name = "Add fullscreen back button",
    description = "Adds a fullscreen back button and hides the embedded back arrow along with the player controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV33)
    execute {
        check(packageMetadata.packageName == "com.fctv77.app" && packageMetadata.versionName == "3.0.324" && packageMetadata.versionCode == "324") { "Unsupported FCTV33 version." }
        val ns = "http://schemas.android.com/apk/res/android"
        fun nodes(root: org.w3c.dom.Document, id: String, numeric: String): List<Element> {
            val all = root.getElementsByTagName("*")
            return (0 until all.length).map { all.item(it) as Element }.filter {
                it.getAttributeNS(ns, "id").let { value -> value == "@id/$id" || value == "@$numeric" }
            }
        }
        // On build 324: layout_hls_video = res/jE.xml, activity_player = res/Sn.xml.
        document("res/Sn.xml").use { activity ->
            document("res/jE.xml").use { player ->
                val root = player.documentElement
                check(root.tagName == "RelativeLayout") { "Unexpected phone player layout." }
                val tops = nodes(player, "layout_top", "0x7f0b01c0")
                val backs = nodes(player, "back", "0x7f0b006e")
                val embedded = nodes(player, "iv_player_back", "0x7f0b01b4")
                val original = nodes(activity, "iv_player_back", "0x7f0b01b4")
                if (tops.size == 1 && backs.size == 1 && embedded.size == 1 && original.isEmpty()) {
                    check(tops.single().parentNode == root && backs.single().parentNode == tops.single() &&
                        embedded.single().parentNode == tops.single() && backs.single().tagName == "ImageView" &&
                        embedded.single().tagName == "ImageView") { "Unexpected patched back controls." }
                    return@use
                }
                check(original.size == 1 && original.single().tagName == "ImageView" && embedded.isEmpty()) { "Unexpected embedded back control." }
                val top: Element
                if (tops.isEmpty() && backs.isEmpty()) {
                    top = player.createElement("FrameLayout")
                    top.setAttributeNS(ns, "android:id", "@id/layout_top")
                    top.setAttributeNS(ns, "android:layout_width", "56.0dip")
                    top.setAttributeNS(ns, "android:layout_height", "56.0dip")
                    top.setAttributeNS(ns, "android:layout_alignParentTop", "true")
                    top.setAttributeNS(ns, "android:layout_alignParentLeft", "true")
                    top.setAttributeNS(ns, "android:visibility", "invisible")
                    val button = player.createElement("ImageView")
                    button.setAttributeNS(ns, "android:id", "@id/back")
                    button.setAttributeNS(ns, "android:layout_width", "48.0dip")
                    button.setAttributeNS(ns, "android:layout_height", "48.0dip")
                    button.setAttributeNS(ns, "android:layout_gravity", "center")
                    button.setAttributeNS(ns, "android:padding", "12.0dip")
                    button.setAttributeNS(ns, "android:src", "@drawable/ic_back")
                    button.setAttributeNS(ns, "android:visibility", "gone")
                    button.setAttributeNS(ns, "android:contentDescription", "Exit fullscreen")
                    top.appendChild(button)
                    root.appendChild(top)
                } else {
                    check(tops.size == 1 && backs.size == 1 && tops.single().parentNode == root &&
                        backs.single().parentNode == tops.single() && backs.single().tagName == "ImageView") { "Unexpected existing player controls." }
                    top = tops.single()
                }
                // The activity still finds this exact ID after inflation and retains its listener.
                // Putting it inside GSY's top container makes it follow the control visibility timer.
                val moved = player.importNode(original.single(), true) as Element
                moved.removeAttributeNS(ns, "layout_marginLeft")
                moved.removeAttributeNS(ns, "layout_marginTop")
                moved.setAttributeNS(ns, "android:layout_width", "48.0dip")
                moved.setAttributeNS(ns, "android:layout_height", "48.0dip")
                moved.setAttributeNS(ns, "android:layout_gravity", "center")
                moved.setAttributeNS(ns, "android:padding", "12.0dip")
                moved.setAttributeNS(ns, "android:contentDescription", "Back to match")
                top.appendChild(moved)
                original.single().parentNode.removeChild(original.single())
            }
        }
    }
}
