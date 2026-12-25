package app.template.patches.tflix

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TFLIX
import org.w3c.dom.Element

/** TFLIX 4.0's fullscreen toggle changes orientation/window flags, not controller visibility. */
@Suppress("unused")
val tflixHidePlaybackControlsPatch = resourcePatch(
    name = "Hide playback controls at stream open",
    description = "Starts streams with playback controls hidden; tap the video to show them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TFLIX)
    execute {
        check(packageMetadata.packageName == "com.tflix.rebuilt" && packageMetadata.versionName == "4.0" && packageMetadata.versionCode == "12")
        // This version has exactly one PlayerView layout; enforce its tag rather than guessing.
        document("res/89.xml").use { doc ->
            val nodes = doc.getElementsByTagName("androidx.media3.ui.PlayerView")
            check(nodes.length == 1) { "Unexpected TFLIX PlayerView layout" }
            (nodes.item(0) as Element).setAttributeNS("http://schemas.android.com/apk/res-auto", "app:auto_show", "false")
        }
    }
}
