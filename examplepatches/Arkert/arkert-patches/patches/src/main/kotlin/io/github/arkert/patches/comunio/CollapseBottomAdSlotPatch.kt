package io.github.arkert.patches.comunio

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * The footer in app_bar_main_sticky_bottom_banner.xml exists to hold
 * AppBottomBar advertisements. With banner loading suppressed it can be
 * collapsed so the content is not positioned above an unused footer.
 */
@Suppress("unused")
val collapseBottomAdSlotPatch = patch(
    name = "Collapse Bottom Ad Slot",
    description = "Collapses Comunio's bottom ad-only layout container to reclaim space.",
    default = false // Opt in until this layout change has been device-tested.
) {
    compatibleWith(comunioCompatibility)

    execute {
        resourceXml("res/layout/app_bar_main_sticky_bottom_banner.xml").use { layout ->
            val footer = layout.root.children.singleOrNull { child ->
                child.tag == "LinearLayout" &&
                    child.attribute("android:id")?.substringAfterLast('/') == "AppBottomBar"
            } ?: throw PatchException("Comunio AppBottomBar footer not found in expected layout")

            footer.setAttribute("android:visibility", "gone")
        }
    }
}
