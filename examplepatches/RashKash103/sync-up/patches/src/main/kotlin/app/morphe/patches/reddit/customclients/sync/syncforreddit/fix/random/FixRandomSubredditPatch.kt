package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.random

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/random/RandomSubredditPatch;"

/** Where the setting goes: a category of its own at the end of *Settings > General*. */
private const val GENERAL_SCREEN = "res/xml/cat_general.xml"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

/** The setting, which `RandomSubredditPatch` reads by the same name. */
private const val SOURCE_KEY = "sync_up_random_source"

/** Each source as it is stored and as it reads. RedditRand is first and the default. */
private val SOURCES = listOf(
    "redditrand" to "RedditRand, then Reddit search",
    "reddit" to "Reddit search only",
)

/**
 * Sync's own dice, drawn in the theme's icon color. Sync's copy is filled black, which would
 * vanish beside a row in the dark theme.
 */
private const val DICE_PATH =
    "M14 8C13.45 8 13 7.55 13 7S13.45 6 14 6C14.55 6 15 6.45 15 7C15 7.55 14.55 8 14 8M12 12V19H5V12H12M12.78 10H4.22C3.55 10 3 10.55 3 11.22V19.78C3 20.45 3.55 21 4.22 21H12.78C13.45 21 14 20.45 14 19.78V11.22C14 10.55 13.45 10 12.78 10M19.78 3H11.22C10.55 3 10 3.55 10 4.22V8H12V5H19V12H16V14H19.78C20.45 14 21 13.45 21 12.78V4.22C21 3.55 20.45 3 19.78 3M17 8C16.45 8 16 7.55 16 7S16.45 6 17 6C17.55 6 18 6.45 18 7C18 7.55 17.55 8 17 8M17 11C16.45 11 16 10.55 16 10S16.45 9 17 9C17.55 9 18 9.45 18 10C18 10.55 17.55 11 17 11M7 15C6.45 15 6 14.55 6 14S6.45 13 7 13C7.55 13 8 13.45 8 14C8 14.55 7.55 15 7 15M10 18C9.45 18 9 17.55 9 17S9.45 16 10 16C10.55 16 11 16.45 11 17C11 17.55 10.55 18 10 18"

private const val DICE = "sync_up_random"

/**
 * The row choosing where a random subreddit comes from, in a category of its own, since Sync
 * hides whole categories of the General screen in tablet mode.
 */
internal val fixRandomSubredditSettingsPatch = resourcePatch(
    description = "Adds the setting choosing where a random subreddit comes from.",
) {
    execute {
        get("res/drawable/$DICE.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:width=\"24dp\"\n" +
                "    android:height=\"24dp\"\n" +
                "    android:tint=\"?attr/colorControlNormal\"\n" +
                "    android:viewportWidth=\"24\"\n" +
                "    android:viewportHeight=\"24\">\n" +
                "    <path\n" +
                "        android:fillColor=\"@android:color/white\"\n" +
                "        android:pathData=\"$DICE_PATH\" />\n" +
                "</vector>\n",
        )
        GatheredSettings.gather("Random subreddit", ours = listOf(SOURCE_KEY), icon = DICE)

        document(GENERAL_SCREEN).use { document ->
            val screen = document.documentElement
            val category = document.createElement("PreferenceCategory")
            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Random subreddit")
            category.appendChild(header)

            val row = document.createElement(LIST)
            row.setAttribute("android:key", SOURCE_KEY)
            row.setAttribute("android:title", "Where a random subreddit comes from")
            row.setAttribute("android:entries", "@array/${SOURCE_KEY}_entries")
            row.setAttribute("android:entryValues", "@array/${SOURCE_KEY}_values")
            row.setAttribute("android:defaultValue", SOURCES.first().first)
            row.setAttribute("android:summary", "%s")
            category.appendChild(row)
            screen.appendChild(category)
        }

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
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
            array("${SOURCE_KEY}_entries", SOURCES.map { it.second })
            array("${SOURCE_KEY}_values", SOURCES.map { it.first })
        }
    }
}

@Suppress("unused")
val fixRandomSubredditPatch = bytecodePatch(
    name = "Fix random subreddit",
    description = "Opens a random subreddit again, picked by RedditRand or by Reddit search, " +
            "since Reddit no longer picks one itself.",
    default = true,
) {
    category("1. Essentials")

    dependsOn(sharedExtensionPatch, interceptHttpRequests, fixRandomSubredditSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)
    }
}
