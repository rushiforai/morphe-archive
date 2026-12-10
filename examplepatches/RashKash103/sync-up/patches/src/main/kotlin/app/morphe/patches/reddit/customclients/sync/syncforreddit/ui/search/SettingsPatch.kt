package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.search

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import org.w3c.dom.Element

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

/** The switch, read by `SearchLinks`. */
internal const val SEARCH_LINKS_KEY = "sync_up_search_links"

private const val CATEGORY_TITLE = "Links in search"

/**
 * Adds the switch to History, straight after Sync's own Search category, which is the one place
 * Sync keeps a setting about its search panel. In a category of its own rather than inside
 * Sync's, as every row of ours is.
 */
internal val openLinksFromSearchSettingsPatch = resourcePatch(
    description = "Adds the setting for opening links from search to the History settings.",
) {
    execute {
        GatheredSettings.gather(CATEGORY_TITLE, ours = listOf(SEARCH_LINKS_KEY))

        document("res/xml/cat_history.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val search = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Search" }
                ?.parentNode as? Element
                ?: throw PatchException("No Search category in the History settings")

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", CATEGORY_TITLE)
                category.appendChild(header)
            }
            document.createElement(CHECK_BOX).let { row ->
                mapOf(
                    "android:key" to SEARCH_LINKS_KEY,
                    "android:title" to "Open links typed into search",
                    "android:summary" to "A link, or the end of a Reddit address such as " +
                        "r/pics/comments/abc123, opens as if it had been tapped",
                    "android:defaultValue" to "true",
                ).forEach { (name, value) -> row.setAttribute(name, value) }
                category.appendChild(row)
            }
            search.parentNode.insertBefore(category, search.nextSibling)
        }
    }
}
