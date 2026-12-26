package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.fab

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.SYNC_ACTIONS
import org.w3c.dom.Element

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

private const val ROW = "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

/**
 * Where our actions begin in Sync's own setting for what its button is for. The three it
 * already meant keep the numbers they had, and ours follow straight on from them.
 *
 * <p>They have to follow straight on: Sync puts the chosen number into its own list of names to
 * work out what to show, so a number past the end of that list is not a value it does not know,
 * it is a crash.
 */
private const val OURS_START_AT = 3

/** What Sync's own button can be, which its setting has always chosen between. */
private val ITS_OWN = listOf("Submit", "Hide read", "More actions")


/**
 * Adds the settings to the Floating Action Button category Sync already has, which is where the
 * button's own options are.
 */
internal val extraFabActionsSettingsPatch = resourcePatch(
    description = "Adds the extra floating button actions to the Floating Action Button category.",
) {
    execute {
        GatheredSettings.gather(
            "Floating button",
            "What the button holds, and how it is laid out",
            ours = listOf("sync_up_fab_"),
            theirs = listOf("main_fab_display", "main_fab_hide", "main_fab_action"),
            icon = "outline_add_24",
        )

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element

            /** Replaces the items of an array Sync already has, keeping the array itself. */
            fun widen(name: String, items: List<String>) {
                val existing = (0 until resources.childNodes.length)
                    .map { resources.childNodes.item(it) }
                    .filterIsInstance<Element>()
                    .firstOrNull {
                        it.tagName == "string-array" && it.getAttribute("name") == name
                    }
                    ?: throw PatchException("Sync no longer has a $name to widen")

                while (existing.hasChildNodes()) {
                    existing.removeChild(existing.firstChild)
                }
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    existing.appendChild(item)
                }
            }

            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
                resources.appendChild(array)
            }

            // Sync's own lists for what its button is for, added to in place rather than
            // replaced. Sync looks the chosen number up in these by position, from code that
            // names them directly, so a list of our own beside them would not be the one read.
            widen("fab_labels", ITS_OWN + SYNC_ACTIONS.map { it.second })
            // Read by position where Sync looks the chosen one up, so these have to run
            // straight through; what each position means is settled in the extension.
            widen(
                "fab_actions",
                (ITS_OWN.size + SYNC_ACTIONS.size).let { total -> (0 until total).map { it.toString() } },
            )
            array("sync_up_fab_orientation_entries", listOf("Vertical", "Horizontal"))
            array("sync_up_fab_orientation_values", listOf("0", "1"))
        }

        document("res/xml/cat_general.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val category = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Floating Action Button" }
                ?.parentNode as? Element
                ?: throw PatchException("No Floating Action Button category to add the settings to")

            fun add(tag: String, attributes: Map<String, String>) {
                val preference = document.createElement(tag)
                attributes.forEach { (name, value) -> preference.setAttribute(name, value) }
                category.appendChild(preference)
            }

            // Sync's own setting is kept and opened up rather than replaced. Taking it away
            // is what crashed this screen: Sync looks it up by name and speaks to whatever
            // comes back, which was nothing.
            val its = (0 until category.childNodes.length)
                .map { category.childNodes.item(it) }
                .filterIsInstance<Element>()
                .firstOrNull { it.getAttribute("android:key") == "main_fab_action" }
                ?: throw PatchException("Sync no longer chooses what its floating button is for")

            its.setAttribute("android:title", "Main action")
            its.setAttribute("android:summary", "%s")
            // The one row in the group Sync gave an icon, so its words started further in than
            // every row around it, the extra actions included.
            its.removeAttribute("android:icon")
            // Chosen as the first of the button's actions now, and whether there is a button
            // at all as whether any is turned on. Both rows are hidden where they stand rather
            // than taken out: Sync looks them up by name.
            its.setAttribute("app:isPreferenceVisible", "false")
            (0 until category.childNodes.length)
                .map { category.childNodes.item(it) }
                .filterIsInstance<Element>()
                .firstOrNull { it.getAttribute("android:key") == "main_fab_display" }
                ?.setAttribute("app:isPreferenceVisible", "false")
                ?: throw PatchException("Sync no longer has a switch for its floating button")

            // One row, opening the editor, where the button's own action and each place beside
            // it used to have a row of their own. Those settings are still where the actions
            // are kept, so backups from either side of the change read the same. Put first in
            // the category, where Show FAB was.
            document.createElement(ROW).let { row ->
                row.setAttribute("android:key", "sync_up_fab_buttons")
                row.setAttribute("android:title", "Floating button actions")
                row.setAttribute("android:summary",
                    "What the button does, what stands beside it, and their order")
                val display = (0 until category.childNodes.length)
                    .map { category.childNodes.item(it) }
                    .filterIsInstance<Element>()
                    .first { it.getAttribute("android:key") == "main_fab_display" }
                category.insertBefore(row, display)
            }
            add(
                LIST,
                mapOf(
                    "android:key" to "sync_up_fab_orientation",
                    "android:title" to "Orientation",
                    "android:entries" to "@array/sync_up_fab_orientation_entries",
                    "android:entryValues" to "@array/sync_up_fab_orientation_values",
                    "android:defaultValue" to "0",
                    "android:summary" to "%s",
                ),
            )
            add(
                CHECK_BOX,
                mapOf(
                    "android:key" to "sync_up_fab_separators",
                    "android:title" to "Separate the extra actions",
                    "android:summary" to "Draw a line between them",
                    "android:defaultValue" to "true",
                ),
            )
        }
    }
}
