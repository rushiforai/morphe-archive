package app.template.patches.bookly.tabs

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BOOKLY
import org.w3c.dom.Element

private const val PATCH = "Hide main tabs"

/** The bottom bar menu of each library view (shelf, carousel, grid); the app loads the one that fits the view. */
internal val BOOKLY_BARS = listOf("bookshelf", "carousel", "grid").associateWith { "bottom_nav_${it}_progress_items.xml" }

/** A bottom tab "Hide main tabs" can remove: its menu item id and its option. My books always stays. */
private class HideableTab(val id: String, key: String, title: String, default: Boolean) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("goals_menu_item", "hideGoals", "Goals", default = false),
    HideableTab("progress_menu_item", "hideStats", "Stats", default = false),
    HideableTab("assistant_menu_item", "hideAssistant", "Assistant", default = false),
    HideableTab("store_menu_item", "hideStore", "Store", default = true),
)

// 2026-12-23, 2.4.7: the items stay in the menu, only invisible. The app uses an item's position as its page number
// in both directions, so a removed item would open the wrong page.
@Suppress("unused")
val hideMainTabsPatch = resourcePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BOOKLY)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.id }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        for ((view, file) in BOOKLY_BARS) document("res/menu/$file").use { xml ->
            val items = xml.getElementsByTagName("item").let { list -> (0 until list.length).map { list.item(it) as Element } }
            val expected = listOf("${view}_menu_item") + HIDEABLE_TABS.map { it.id }
            val found = items.map { it.getAttribute("android:id").substringAfter('/') }
            if (found != expected) throw PatchException("$PATCH: $file holds $found, expected $expected")
            items.filter { it.getAttribute("android:id").substringAfter('/') in hidden }.forEach { it.setAttribute("android:visible", "false") }
        }
    }
}
