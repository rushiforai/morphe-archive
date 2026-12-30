package app.template.patches.digisport.tabs

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_DIGISPORT
import org.w3c.dom.Element

private const val PATCH = "Hide main tabs"
internal const val DIGISPORT_BAR = "bottom_nav_menu.xml"

/** A bottom tab "Hide main tabs" can remove. The first tab (Acasa) always stays. */
private class HideableTab(val id: String, key: String, title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("resultsFragment", "hideResults", "Rezultate"),
    HideableTab("epgFragment", "hideTvGuide", "ProgramTV", default = true),
    HideableTab("liveFragment", "hideLiveTv", "LiveTv"),
)

// 2026-12-23, 1.1.16: the items stay in the menu, only invisible, so links to their pages work as before.
@Suppress("unused")
val hideMainTabsPatch = resourcePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DIGISPORT)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.id }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        document("res/menu/$DIGISPORT_BAR").use { xml ->
            val items = xml.getElementsByTagName("item").let { list -> (0 until list.length).map { list.item(it) as Element } }
            val expected = listOf("homeFragment") + HIDEABLE_TABS.map { it.id }
            val found = items.map { it.getAttribute("android:id").substringAfter('/') }
            if (found != expected) throw PatchException("$PATCH: $DIGISPORT_BAR holds $found, expected $expected")
            items.filter { it.getAttribute("android:id").substringAfter('/') in hidden }.forEach { it.setAttribute("android:visible", "false") }
        }
    }
}
