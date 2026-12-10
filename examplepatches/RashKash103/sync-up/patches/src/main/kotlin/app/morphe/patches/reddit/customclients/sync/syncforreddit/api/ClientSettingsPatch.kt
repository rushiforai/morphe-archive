package app.morphe.patches.reddit.customclients.sync.syncforreddit.api

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.settingsSearchPatch
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"
private const val ROOT_ROW = "$PREFERENCES.custom.RootPreference"

/** What draws a screen's own title, and so has to stay at the top of it. */
private const val HEADER = "$PREFERENCES.HeaderPreference"

/** The way in to the screen these rows are added to, as the main settings screen names it. */
private const val THE_WAY_IN = "Everything else"

/** The section of that screen naming who had a hand in the app. */
private const val CREDITS = "Credits"

/**
 * Adds the rows that let what the app identifies itself with be typed in.
 *
 * <p>They go on the Other screen, beside what the app says about itself, rather than on a
 * screen of their own: there are four of them and they are set once, if ever.
 */
internal val clientSettingsPatch = resourcePatch(
    description = "Adds the rows for the client id, redirect URI, and user agent to the settings.",
) {
    dependsOn(settingsSearchPatch)

    execute {
        // *Everything else* is not one of the screens Sync searches, and this is where the
        // client credentials go -- so searching for the one row a reader is most likely to have
        // been told to go and set found nothing at all. Measured on a device.
        GatheredSettings.searchOn(
            "cat_other",
            "Everything else",
            "outline_info_24",
            reference = "OTHER",
        )

        // The credits are something to read where they stand rather than a setting.
        GatheredSettings.notGathered("sync_up_credit", "sync_up_repository")
        GatheredSettings.gather(
            "Reddit client",
            "What Sync signs in to Reddit and Imgur as",
            ours = listOf(
                "sync_up_client_id",
                "sync_up_redirect_uri",
                "sync_up_user_agent",
                "sync_up_imgur_client_id",
            ),
            icon = "outline_account_circle_24",
        )

        document("res/xml/cat_other.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as? Element
                ?: throw PatchException("The Other settings screen is not a screen")

            val category = document.createElement("PreferenceCategory")

            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Sync Up client")
            category.appendChild(header)

            fun row(key: String, title: String, summary: String, icon: String) {
                val preference = document.createElement(ROW)
                preference.setAttribute("android:key", key)
                preference.setAttribute("android:title", title)
                preference.setAttribute("android:summary", summary)
                // Every row of Sync's own carries one, so one without looks like a mistake.
                drawableNamed(icon)?.let { preference.setAttribute("android:icon", it) }
                category.appendChild(preference)
            }

            // The summaries are replaced as the screen loads with what is actually set; these
            // are what shows if that never runs.
            row(
                "sync_up_client_id",
                "OAuth client ID",
                "Sync signs in to Reddit with this.",
                "outline_code_24",
            )
            row(
                "sync_up_redirect_uri",
                "Redirect URI",
                "Where Reddit sends you back to after signing in.",
                "outline_link_24",
            )
            row(
                "sync_up_user_agent",
                "User agent",
                "How Sync introduces itself to Reddit.",
                "outline_web_24",
            )
            row(
                "sync_up_imgur_client_id",
                "Imgur client ID",
                "Used when you upload a picture to Imgur.",
                "outline_image_24",
            )

            // First among the screen's own sections, since signing in is what the rest of the
            // app waits on — but **after** the HeaderPreference, which is what draws the
            // screen's title. Put in front of that instead, the section sat above the title,
            // and scrolling took the title off the screen and left a gap where it had been.
            val title = document.getElementsByTagName(HEADER).item(0)
            if (title == null) {
                screen.insertBefore(category, screen.firstChild)
            } else {
                screen.insertBefore(category, title.nextSibling)
            }

            // Beside the people Sync credits. This is the one place in the app that says the
            // app has been patched at all; everywhere else reads as Sync's own.
            //
            // Left out rather than insisted on where that section is not where this expects:
            // a credit is a courtesy, and failing the patch over one would take the client id
            // rows down with it and leave the app unable to sign in at all. The Pro and Dev
            // packages are offered here and have never been read, so this cannot assume their
            // settings are laid out like the free one's.
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val credits = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == CREDITS }
                ?.parentNode as? Element

            fun credit(key: String, title: String, summary: String, icon: String) {
                val preference = document.createElement(ROW)
                preference.setAttribute("android:key", key)
                preference.setAttribute("android:title", title)
                preference.setAttribute("android:summary", summary)
                drawableNamed(icon)?.let { preference.setAttribute("android:icon", it) }
                credits?.appendChild(preference)
            }

            if (credits != null) {
                credit(
                    "sync_up_credit",
                    "Sync Up patches",
                    "RashKash103",
                    "outline_person_24",
                )
                credit(
                    "sync_up_repository",
                    "Sync Up on GitHub",
                    "github.com/RashKash103/sync-up",
                    "outline_link_24",
                )
            }
        }

        // What the way in to that screen says it holds, which no longer mentions everything on
        // it. Someone looking for where to put a client id has nothing else to go on.
        //
        // Also left out rather than insisted on: a line of help is not worth the app not
        // working where a package is laid out differently.
        document("res/xml/cat_root.xml").use { document ->
            val rows = document.getElementsByTagName(ROOT_ROW)
            (0 until rows.length)
                .map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:title") == THE_WAY_IN }
                ?.setAttribute(
                    "android:summary",
                    "App credentials, app info, licenses & credits",
                )
        }
    }
}
