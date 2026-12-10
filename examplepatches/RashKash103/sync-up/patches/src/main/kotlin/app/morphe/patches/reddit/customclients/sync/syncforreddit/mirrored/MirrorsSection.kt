package app.morphe.patches.reddit.customclients.sync.syncforreddit.mirrored

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"

/** What the section is called on the Link handling screen. */
private const val MIRRORS = "Mirrors"

/**
 * The section of Sync's own the mirrors sit after: its switches for which links it opens.
 *
 * <p>Read off the app rather than written from memory. `Opened in app` is what it reads like and
 * is not what it says, which failed as `No Opened in app section to put the mirrors after` from
 * whichever mirror happened to be patched first.
 */
private const val OPENED_IN_APP = "Links opened in app"

/**
 * The one section on Link handling that every mirror puts its rows in.
 *
 * <p><b>One section the mirrors share, rather than a category each.</b> Each mirror used to put
 * its switch among Sync's own switches for which links it opens and its way in to its own screen
 * in a category named after the service — so a reader with both installed met four rows in three
 * places, none of which said they were the same feature twice over. What they are is one
 * feature with a switch and a setting-up screen per service, and that is one section.
 *
 * <p><b>Found or made, so neither mirror owns it.</b> Whichever patch runs first makes it and the
 * other finds it; a build carrying one mirror has a section with that mirror's rows and nothing
 * else. Nothing has to be ordered and neither patch has to know about the other.
 *
 * <p>Hidden as it is written and revealed from code, the same as the rows in it: the section is
 * shown by whichever mirror reveals a row, which it reaches as that row's own parent — so this
 * never has to be found again by name.
 */
internal fun mirrorsSectionIn(document: Document): Element {
    val headers = document.getElementsByTagName(CATEGORY_HEADER)
    val already = (0 until headers.length)
        .map { headers.item(it) as Element }
        .firstOrNull { it.getAttribute("app:categoryTitle") == MIRRORS }
        ?.parentNode as? Element
    if (already != null) {
        return already
    }

    val screen = document.getElementsByTagName("PreferenceScreen").item(0) as? Element
        ?: throw PatchException("The Link handling screen is not a screen")

    val category = document.createElement("PreferenceCategory")
    category.setAttribute("app:isPreferenceVisible", "false")

    val header = document.createElement(CATEGORY_HEADER)
    header.setAttribute("app:categoryTitle", MIRRORS)
    category.appendChild(header)

    // Straight after the switches for which links Sync opens itself, which is what a mirror's
    // switch is a kind of — so the reader meets it where they were already looking.
    val openedInApp = (0 until headers.length)
        .map { headers.item(it) as Element }
        .firstOrNull { it.getAttribute("app:categoryTitle") == OPENED_IN_APP }
        ?.parentNode as? Element
        ?: throw PatchException("No $OPENED_IN_APP section to put the mirrors after")

    screen.insertBefore(category, openedInApp.nextSibling)
    return category
}
