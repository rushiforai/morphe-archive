package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.nav

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

/** What the rows sit under. Their own, for the reason given where it is built. */
private const val CATEGORY_TITLE = "Navigation buttons"

private const val ROW = "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"

/** Sync's own switch for the actions button, which the second row takes the place of. */
private const val ITS_OWN_ACTIONS = "navigation_bottom_actions"

/** Adds the rows to the Bottom navigation category Sync already has. */
internal val bottomNavigationItemsSettingsPatch = resourcePatch(
    description = "Adds the rows choosing the bottom bar's and the side bar's buttons after " +
            "the Bottom navigation category.",
) {
    execute {
        GatheredSettings.gather(
            "Navigation bar",
            "What the bar along the bottom shows",
            ours = listOf("sync_up_nav_"),
            icon = "outline_menu_24",
        )

        // Sync's own switch for the actions button, now that the second row decides it. Two
        // switches for one button is worse than either: the reader turns one over and the other
        // quietly disagrees.
        //
        // Hidden where it stands rather than taken out. Nothing in the app looks this row up by
        // name, so removing it would not have thrown — but a row that is still there is a row
        // that anything expecting it still finds, and taking rows out of a settings screen is
        // what brought the Backup screen down once already. The setting itself is untouched and
        // goes on being written and read; it is only the reader who no longer sees two ways to
        // say the same thing.
        document("res/xml/cat_experimental.xml").use { experimental ->
            val rows = experimental.getElementsByTagName("*")
            val its = (0 until rows.length)
                .map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == ITS_OWN_ACTIONS }
                ?: throw PatchException("Sync no longer has its own switch for the actions button")
            its.setAttribute("app:isPreferenceVisible", "false")
        }

        document("res/xml/cat_general.xml").use { document ->
            // A category of our own, put straight after Sync's Bottom navigation one so that it
            // reads as a continuation of it.
            //
            // Not inside it, which is where these rows began: in tablet mode
            // PreferencesGeneralFragment hides the whole of that category — and the drawer one
            // beside it — in a single call, and rows of ours inside it went with it. Tablet mode
            // is exactly when they are wanted, since it is the rail that is drawn then and these
            // rows are what configure it. The rows stayed in the settings search, which reads the
            // file rather than the screen, so searching one and tapping it scrolled to where it
            // would have been and landed on the category below.
            //
            // Added rather than replacing or moving anything: Sync's Backup walks the settings it
            // knows and writes them out, so a row that is no longer where the app expects breaks
            // a screen that has nothing to do with this.
            val above = document.getElementsByTagName("PreferenceCategory").let { categories ->
                (0 until categories.length)
                    .map { categories.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:key") == "bottom" }
            } ?: throw PatchException("No Bottom navigation category to put the rows after")

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", CATEGORY_TITLE)
                category.appendChild(header)
            }
            above.parentNode.insertBefore(category, above.nextSibling)

            // Two rows, each opening an editor, where each button used to have a row of its
            // own. The settings those rows kept are still written, worked out from the lists,
            // so a backup restored into an older build still draws the same buttons.
            fun row(key: String, title: String, summary: String) {
                val row = document.createElement(ROW)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", summary)
                category.appendChild(row)
            }
            row("sync_up_nav_buttons", "Bottom bar buttons",
                "Which buttons the bar shows, and their order")
            row("sync_up_nav_rail", "Side bar buttons",
                "The bottom bar's, the bottom bar's and more, or a list of its own")
        }
    }
}
