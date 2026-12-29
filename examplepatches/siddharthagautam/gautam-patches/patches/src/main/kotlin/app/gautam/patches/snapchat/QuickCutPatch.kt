package app.gautam.patches.snapchat

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

@Suppress("unused")
val hideQuickCutLensOffer = patch(
    name = "Hide the Quick Cut Lens+ offer",
    description = "Hide the Get Lens+ button on the Quick Cut editor screen.",
) {
    compatibleWith(snapchatBuild)
    execute {
        resourceXml("res/PL2.xml").use { layout ->
            val root = layout.root
            require(root.tag == "androidx.constraintlayout.widget.ConstraintLayout") {
                "Quick Cut has an unexpected root layout."
            }
            val containers = root.children
            val index = containers.indexOfFirst { node ->
                node.tag == "FrameLayout" && node.children.singleOrNull()
                    ?.attribute("android:text") == "@string/quick_cut_get_lens_plus"
            }
            require(index >= 0) { "Quick Cut's dedicated Lens+ offer was not found." }
            val offer = containers[index]
            // Keep the original view and ID for the editor. Runtime visibility changes
            // to the offer cannot make it visible inside a hidden parent.
            val hidden = root.insertChild(index, root.tag) {
                setAttribute("android:layout_width", "wrap_content")
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:visibility", "gone")
            }
            hidden.appendCopy(offer)
            offer.remove()
        }
    }
}
