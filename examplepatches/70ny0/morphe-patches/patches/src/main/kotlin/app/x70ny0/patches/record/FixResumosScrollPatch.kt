package app.x70ny0.patches.record

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// The resumos screen puts its RecyclerView inside a ScrollView with wrap_content height. That makes
// RecyclerView measure and lay out every row of the whole round at once. An older round has more
// than a thousand video rows, so the layout can exceed the ANR timeout. Replace the ScrollView
// wrapper with a plain FrameLayout so the RecyclerView gets a bounded height and only lays out
// the visible rows, scrolling internally.
private val resumosLayout = resourcePatch {
    execute {
        document("res/layout/fragment_resumos_detail.xml").use { document ->
            val scroll = document.getElementsByTagName("ScrollView").item(0) as? Element
                ?: error("ScrollView not found in fragment_resumos_detail.xml")
            val frame = document.createElement("FrameLayout")
            val attributes = scroll.attributes
            for (i in 0 until attributes.length) {
                val attribute = attributes.item(i)
                frame.setAttribute(attribute.nodeName, attribute.nodeValue)
            }
            while (scroll.hasChildNodes()) {
                frame.appendChild(scroll.firstChild)
            }
            scroll.parentNode.replaceChild(frame, scroll)
        }
    }
}

@Suppress("unused")
val fixResumosScrollPatch = patch(
    name = "Fix resumos scrolling",
    description = "Lets the resumos list scroll on its own instead of laying out every row at once, " +
        "so large rounds no longer freeze the screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECORD)

    dependsOn(resumosLayout)

    execute {}
}
