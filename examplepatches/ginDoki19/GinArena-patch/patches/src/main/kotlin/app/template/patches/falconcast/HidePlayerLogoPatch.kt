package app.template.patches.falconcast

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FALCONCAST
import org.w3c.dom.Element

/** Hide only FalconCast's small notification-icon watermark in the player layout. */
@Suppress("unused")
val falconCastHidePlayerLogoPatch = resourcePatch(
    name = "Hide FalconCast logo in player",
    description = "Hides the FalconCast icon watermark in the player without changing the app icon or other layouts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FALCONCAST)

    execute {
        check(
            packageMetadata.packageName == "com.falconnew.live" &&
                packageMetadata.versionName == "4.3.4" &&
                packageMetadata.versionCode == "14",
        ) { "This player-logo patch is pinned to FalconCast 4.3.4 (14)." }

        val ns = "http://schemas.android.com/apk/res/android"
        document("res/layout/activity_player.xml").use { doc ->
            check(doc.documentElement.tagName == "LinearLayout") {
                "Unexpected FalconCast activity_player layout root."
            }
            val all = doc.getElementsByTagName("ImageView")
            val targets = (0 until all.length).mapNotNull { all.item(it) as? Element }.filter { view ->
                view.getAttributeNS(ns, "src") == "@drawable/ic_noti" &&
                    view.getAttributeNS(ns, "id").isEmpty() &&
                    view.getAttributeNS(ns, "layout_alignParentBottom") == "true" &&
                    view.getAttributeNS(ns, "layout_alignParentEnd") == "true"
            }
            check(targets.size == 1) {
                "Expected exactly one bottom-end FalconCast player logo, found ${targets.size}."
            }
            val logo = targets.single()
            val visibility = logo.getAttributeNS(ns, "visibility")
            if (visibility == "gone") return@use
            check(visibility.isEmpty() || visibility == "visible") {
                "Unexpected FalconCast player-logo visibility '$visibility'."
            }
            check(
                logo.getAttributeNS(ns, "alpha").let { it == "0.5" || it == "0.5f" } &&
                    logo.getAttributeNS(ns, "layout_width").isNotEmpty() &&
                    logo.getAttributeNS(ns, "layout_height").isNotEmpty(),
            ) { "Unexpected FalconCast player-logo layout; refusing to hide it." }
            logo.setAttributeNS(ns, "android:visibility", "gone")
        }
    }
}
