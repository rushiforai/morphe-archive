package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val HEADER = "$PREFERENCES.HeaderPreference"
private const val ROOT_ROW = "$PREFERENCES.custom.RootPreference"

private const val SCREEN_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/settings/SyncUpScreen;"

/** The screen's own number, which has to match the one the extension answers to. */
private const val SCREEN_ID = "SYNC_UP_ALL"

private const val SCREEN_NUMBER = 8000

private const val THE_XML = "sync_up_all"

/** How many grouped screens the extension carries, which it must not be asked to exceed. */
private const val MOST_GROUPS = 12

/** What marks a row as one of this bundle's, which is the whole of how this screen is built. */
private const val OURS = "sync_up_"

/** What marks a row that leads to a screen of this bundle's own. */
private const val OUR_SCREEN = "@integer/SYNC_UP_"

private const val KEY = "android:key"

private const val LEADS_TO = "app:preference_ref"

private const val OUT_OF_SIGHT = "app:isPreferenceVisible"

/**
 * What this bundle's own generated screens are called, so they are never read as settings to
 * gather: they are the gathered screens.
 */
private const val GENERATED = "sync_up_all"

/**
 * Gathers every setting this bundle adds onto one screen of its own.
 *
 * <p><b>Gathered, not moved.</b> Each row stays where a reader would look for it; this is a
 * second way in for somebody who wants to see what the patches changed, which issue #65 asked
 * for because the rows are otherwise indistinguishable from Sync's own.
 *
 * <p><b>Built from what was actually injected, in a finalize block.</b> Every other patch has
 * run by then, so the screen is a reading of the settings as they ended up rather than a list
 * written down beside them — a row added, renamed or dropped elsewhere turns up here, or stops
 * turning up here, with nobody remembering to say so. A hand-kept list would have been wrong
 * within a release.
 *
 * <p>The same key in two places is one setting, since a preference is backed by its key rather
 * than by the row drawn for it. It costs nothing in a backup either: Sync's Backup walks
 * `SharedPreferences.getAll()` rather than the preference tree.
 */
internal val syncUpSettingsPatch = resourcePatch(
    description = "Writes the screen this bundle's settings are gathered on.",
) {
    compatibleWith(*SyncForRedditCompatible)

    execute {
        // An id of its own, which is how Sync tells its screens apart.
        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", SCREEN_ID)
            id.appendChild(document.createTextNode(SCREEN_NUMBER.toString()))
            resources.appendChild(id)
        }
    }

    finalize {
        // What the patches themselves asked for, which is only ever read here: a finalize block
        // runs once every patch's execute has, so a patch that was applied has had its say and
        // one that was not has asked for nothing.
        val groups = GatheredSettings.asked()
        val wanted = GatheredSettings.theirRows()

        // Every row this bundle is responsible for, read off the settings as they ended up
        // rather than from a list written beside them.
        val rows = linkedMapOf<String, MutableList<Element>>()
        val loose = mutableListOf<Element>()

        // **Sync's own, kept apart from ours.** A reader opening this screen is asking what the
        // patches changed, and a row Sync wrote and a row this bundle wrote are different
        // answers to that: one is a setting that was always there and is now reachable, the
        // other is a setting that did not exist. Mixing them in among ours would claim the
        // first as ours.
        val unlocked = mutableListOf<Element>()
        val isUnlocked = groups.flatMap { it.unlocks }.toSet()

        // **Except where a row of ours is meaningless without one of Sync's.** A group may name
        // one of its own `unlocks` or `theirs` as leading it, and that row is then drawn at the
        // head of the group rather than away among the rest of Sync's. *Website preview size*
        // is the case: it is greyed out until *Show website previews* is on, so the two in
        // different categories read as a setting that does nothing.
        val leads = linkedMapOf<String, MutableList<Element>>()
        val whatLeads = groups.flatMap { group -> group.leads.map { it to group.title } }.toMap()
        groups.forEach { group ->
            val stray = group.leads - (group.unlocks + group.theirs).toSet()
            if (stray.isNotEmpty()) {
                throw PatchException(
                    "${group.title} asks to be led by settings it did not ask for: " +
                        stray.joinToString(),
                )
            }
        }

        // Rows a page is the home of, wherever they are written: the gathered screen leads to
        // the page instead of listing them away from everything they govern.
        val onAPage = GatheredSettings.ourPages().flatMap { it.ours }
        val beforeThePage = linkedMapOf<String, MutableList<Element>>()
        val found = mutableSetOf<String>()

        // **Every settings resource there is, rather than a list of them.** A hand-written
        // list is the same drift this screen exists to avoid, one level up: it had `cat_links`
        // missing, which is where both mirrors keep their switch, and `cat_root`, which is
        // where the alerts are — so those rows were simply absent and nothing said so.
        val ours = GatheredSettings.ourPages()
        val theirOwn = ours.flatMap { it.files }.toSet()
        val toRead = sequenceOf("res/xml", "res/xml-v26", "res/xml-v31")
            .map { get(it) }
            .filter { it.isDirectory }
            .flatMap { it.listFiles().orEmpty().asSequence() }
            .filter { it.isFile && it.name.endsWith(".xml") }
            .map { "res/xml/${it.name}" }
            .filterNot { it.substringAfterLast('/').startsWith(GENERATED) }
            .filterNot { it in theirOwn }
            .sorted()
            .toList()

        toRead.forEach { file ->
            document(file).use { document ->
                val all = document.getElementsByTagName("*")
                (0 until all.length)
                    .map { all.item(it) as Element }
                    .filter { row ->
                        val key = row.getAttribute(KEY)
                        // **Only rows.** A category carries a key too — the alerts are wrapped
                        // in one — and copying a category into another category is not a thing
                        // a screen can draw.
                        if (row.tagName.endsWith("PreferenceCategory") ||
                            row.tagName.endsWith("PreferenceScreen")
                        ) {
                            return@filter false
                        }
                        if (GatheredSettings.isNeverGathered(key)) {
                            return@filter false
                        }
                        // **Once only.** A row can be copied onto a second screen of Sync's --
                        // the setup's Settings page offers three of ours -- and a page holding
                        // two rows with one key is a page Android warns about and draws the
                        // row twice on (issue #97). Screens are read in order of their names,
                        // so the copy kept is the row's own home, not the setup's.
                        if (key in found) {
                            return@filter false
                        }
                        // A row the page is the home of is drawn just above the row that
                        // leads to it, rather than in a group of its own at the other end of
                        // the screen — see below.
                        val home = GatheredSettings.ourPages().firstOrNull { page ->
                            page.ours.any { key.startsWith(it) }
                        }
                        if (home != null) {
                            beforeThePage.getOrPut(home.title) { mutableListOf() } += row
                            return@filter false
                        }
                        // **Whether it is hidden is not asked.** This bundle writes several of
                        // its own rows hidden and reveals them in code once it knows they are
                        // worth offering — the report switch and both mirror switches are
                        // written that way — so skipping a hidden row skipped exactly those.
                        key.startsWith(OURS) || key in wanted
                    }
                    .distinctBy { it.getAttribute(KEY) }
                    .forEach { row ->
                        val key = row.getAttribute(KEY)
                        found += key
                        val leading = whatLeads[key]
                        if (leading != null) {
                            leads.getOrPut(leading) { mutableListOf() } += row
                            return@forEach
                        }
                        if (key in isUnlocked) {
                            unlocked += row
                            return@forEach
                        }
                        val group = groups.firstOrNull { group ->
                            key in group.theirs || group.ours.any { key.startsWith(it) }
                        }
                        if (group == null) {
                            loose += row
                        } else {
                            rows.getOrPut(group.title) { mutableListOf() } += row
                        }
                    }
            }
        }

        // A row a patch asked for and Sync no longer has is a patch failure naming it, rather
        // than a screen quietly missing the row that made its neighbours make sense.
        val missing = wanted - found
        if (missing.isNotEmpty()) {
            throw PatchException(
                "Sync no longer has the settings asked to be gathered: ${missing.joinToString()}",
            )
        }

        if (rows.isEmpty() && loose.isEmpty() && unlocked.isEmpty() && ours.isEmpty()) {
            throw PatchException("Found no settings of this bundle's to gather")
        }

        // **Each group is a screen of its own or a category, and the patch decides.** Left to
        // this, a group becomes a screen once it holds more rows than a category reads well
        // with — translation alone is ten rows, and a flat screen led with them.
        // Which heading each page's row sits under. Most share one; a patch may ask for its
        // own, which is how the mirrors come out as a section rather than as two rows in the
        // middle of everything else.
        val pagesBySection = linkedMapOf<String, StringBuilder>()
        fun section(named: String) = pagesBySection.getOrPut(named) { StringBuilder() }

        // **By name, not by the order the patches happen to run in.** That order is an
        // accident of dependencies and reads as one: a reader looking for a section should not
        // have to learn it. The pages keep their declared order, since the two mirrors have to
        // stay next to their own switches.
        val inlineByName = sortedMapOf<String, String>()
        val titles = mutableListOf<String>()
        groups.forEach { group ->
            // What leads the group goes in front of its own rows, so the switch is read before
            // the rows it governs rather than after them.
            val its = (leads[group.title].orEmpty() + rows[group.title].orEmpty())
                .ifEmpty { return@forEach }
            val asScreen = group.asScreen ?: (its.size > GatheredSettings.ENOUGH_FOR_A_SCREEN)
            if (!asScreen) {
                inlineByName[group.title] =
                    categoryOf(group.title, its.joinToString("\n") { asWritten(it) })
                return@forEach
            }

            // Numbered rather than named, so the extension can work the screen's resource out
            // from its id alone and nothing has to be kept in step by hand.
            val which = titles.size + 1
            titles += group.title
            // Rows under no heading first, then each heading in the order the patches declared
            // it, so a page several patches share reads as one page with a section per patch.
            val bySection = its.groupBy { group.sectionOf(it.getAttribute(KEY)) }
            val headings = group.sections.values.distinct()
            val page = buildList {
                bySection[null]?.let { add(it.joinToString("\n") { row -> asWritten(row) }) }
                headings.forEach { heading ->
                    bySection[heading]?.let { rows ->
                        add(categoryOf(heading, rows.joinToString("\n") { asWritten(it) }))
                    }
                }
            }
            screenOf("${THE_XML}_group_$which", group.title, page.joinToString("\n"))
            // Asked for by name and resolved here, so a name the shrinker left as a stub
            // costs the row its icon rather than taking the settings screen down when it is
            // opened — which is what an `<x/>` inflates to.
            val icon = if (group.icon.isEmpty()) null else drawableNamed(group.icon)
            section(GatheredSettings.PAGES).append(
                "<$ROOT_ROW\n    android:title=\"${escaped(group.title)}\"" +
                    (if (group.summary.isEmpty()) "" else
                        "\n    android:summary=\"${escaped(group.summary)}\"") +
                    (if (icon == null) "" else "\n    app:custom_icon=\"$icon\"") +
                    "\n    $LEADS_TO=\"@integer/${SCREEN_ID}_GROUP_$which\" />\n",
            )
        }

        // There are only so many screens to be a group, and the patch is held to it rather
        // than writing one the extension cannot open.
        if (titles.size > MOST_GROUPS) {
            throw PatchException(
                "More settings groups (${titles.size}) than there are screens to hold them",
            )
        }

        // The screens of this bundle's own go in the same list: both are pages to open, and a
        // reader does not care which of them was gathered and which was always a screen.
        ours.forEach { page ->
            val pages = section(page.section)
            // **Its switch immediately above it.** The switch belongs among Sync's own for
            // which links it opens, and it stays there; a copy of the page itself cannot carry
            // it, because the rows on a mirror's screen are filled and answered by that
            // screen's own fragment and a copy would be dead. So the two are put next to each
            // other instead, which is what they are: turn it on, then set it up.
            beforeThePage[page.title]?.forEach { pages.append(asWritten(it)).append('\n') }
            val icon = if (page.icon.isEmpty()) null else drawableNamed(page.icon)
            pages.append(
                "<$ROOT_ROW\n    android:title=\"${escaped(page.title)}\"" +
                    (if (page.summary.isEmpty()) "" else
                        "\n    android:summary=\"${escaped(page.summary)}\"") +
                    (if (icon == null) "" else "\n    app:custom_icon=\"$icon\"") +
                    "\n    $LEADS_TO=\"@integer/${page.reference}\" />\n",
            )
        }

        // **Every page first, then the loose rows.** Declared in patch order they came out
        // interleaved -- two pages, a category, three more rows, another page -- which reads as
        // a screen nobody laid out.
        val body = StringBuilder()
        // The ordinary heading first, then any a patch asked for by name: a pair that is its
        // own feature reads better under its own heading than in the middle of the rest.
        pagesBySection.keys.sortedBy { if (it == GatheredSettings.PAGES) "" else it }
            .forEach { named ->
                val its = pagesBySection.getValue(named).toString().trimEnd()
                if (its.isNotEmpty()) {
                    body.append(categoryOf(named, its))
                }
            }
        inlineByName.values.forEach { body.append(it) }
        if (unlocked.isNotEmpty()) {
            body.append(
                categoryOf("Unlocked in Sync", unlocked.joinToString("\n") { asWritten(it) }),
            )
        }
        if (loose.isNotEmpty()) {
            body.append(categoryOf("Other", loose.joinToString("\n") { asWritten(it) }))
        }

        // **What every row here does, explained**, last, after everything it explains: one row
        // opening the documentation site, which `Credits` makes open it.
        val book = listOf("outline_menu_book_24", "outline_info_24")
            .firstNotNullOfOrNull { drawableNamed(it) }
        body.append(
            categoryOf(
                "Documentation",
                "<com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference\n" +
                    "    android:key=\"$DOCUMENTATION_ROW\"\n" +
                    "    android:title=\"What these patches do\"\n" +
                    "    android:summary=\"Each patch and every setting it adds, with pictures, " +
                    "on the documentation site\"" +
                    (if (book == null) "" else "\n    android:icon=\"$book\"") + " />",
            ),
        )
        screenOf(THE_XML, "Sync Up", body.toString().trimEnd())

        // An id for each sub-screen, and their names where the extension can read them back.
        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            titles.indices.forEach { at ->
                val id = document.createElement("integer")
                id.setAttribute("name", "${SCREEN_ID}_GROUP_${at + 1}")
                id.appendChild(document.createTextNode((SCREEN_NUMBER + 1 + at).toString()))
                resources.appendChild(id)
            }
        }
        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val array = document.createElement("string-array")
            array.setAttribute("name", "sync_up_group_titles")
            titles.forEach {
                val item = document.createElement("item")
                item.appendChild(document.createTextNode(it))
                array.appendChild(item)
            }
            resources.appendChild(array)
        }

        // **A category of its own at the very top**, rather than a row inside one of Sync's:
        // `PreferencesGeneralFragment.C3` hides whole categories of Sync's in tablet mode, and
        // a row of ours inside one would go with it.
        document("res/xml/cat_root.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as? Element
                ?: throw PatchException("The main settings screen is not a screen")

            val category = document.createElement("PreferenceCategory")
            val header = document.createElement(CATEGORY)
            header.setAttribute("app:categoryTitle", "Sync Up")
            category.appendChild(header)

            val row = document.createElement(ROOT_ROW)
            row.setAttribute("android:title", "Sync Up")
            row.setAttribute(
                "android:summary",
                "Everything these patches add, gathered in one place",
            )
            drawableNamed("outline_settings_24")?.let { row.setAttribute("app:custom_icon", it) }
            row.setAttribute(LEADS_TO, "@integer/$SCREEN_ID")
            category.appendChild(row)

            // **Before the first of Sync's categories, not before everything.** The screen
            // opens with a `HeaderPreference` carrying the word *Settings*, and a category put
            // in front of that is drawn above the screen's own title — measured on a device,
            // where it reads as a row that escaped the page.
            // And after the alerts, which sit under Sync's own callout at the top.
            val sections = screen.getElementsByTagName("PreferenceCategory")
            val first = (0 until sections.length)
                .map { sections.item(it) as org.w3c.dom.Element }
                .firstOrNull { it.getAttribute("android:key") != "sync_up_alerts" }
                ?: throw PatchException("The main settings screen has no categories")
            screen.insertBefore(category, first)
        }
    }
}

/** @return The rows wrapped in a category of the gathered screen. */
/** The row at the top of the Sync Up screen that opens the documentation site. */
internal const val DOCUMENTATION_ROW = "sync_up_documentation_page"

private fun categoryOf(title: String, rows: String): String =
    "<PreferenceCategory>\n" +
        "    <$CATEGORY app:categoryTitle=\"${escaped(title)}\" />\n" +
        rows.prependIndent("    ") + "\n" +
        "</PreferenceCategory>\n"

/**
 * Writes a screen out whole.
 *
 * <p>Line by line rather than one indented block: trimming the indent off a template happens
 * after what is interpolated has been put in, so the rows would decide how far the declaration
 * is indented — and four spaces in front of it is not an XML document.
 */
private fun app.morphe.patcher.patch.ResourcePatchContext.screenOf(
    name: String,
    title: String,
    body: String,
) {
    get("res/xml/$name.xml").writeText(
        "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
            "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
            "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
            "    <$HEADER app:title=\"${escaped(title)}\" />\n" +
            body.prependIndent("    ") + "\n" +
            "</PreferenceScreen>\n",
    )
}

/**
 * @return The row written out as it stands, so that a copy is the same row.
 *
 *         <p>Every attribute is carried across rather than a chosen few: a list row's entries,
 *         a switch's default and whatever else Sync reads are all attributes, and a copy missing
 *         one is a row that behaves differently from the original it is meant to be.
 */
private fun asWritten(row: Element): String {
    val attributes = (0 until row.attributes.length)
        .map { row.attributes.item(it) }
        .joinToString("\n    ") { "${it.nodeName}=\"${escaped(it.nodeValue)}\"" }
    // Sync writes some of its lists' summaries from the screen's own code, which a copy here
    // does not run, so a list with none says what it is set to instead of nothing.
    val says = if (row.tagName.endsWith("ListPreference") && !row.hasAttribute("android:summary"))
        "\n    android:summary=\"%s\"" else ""
    return "<${row.tagName}\n    $attributes$says />"
}

/** @return The value with the five characters an XML attribute cannot hold written as entities. */
private fun escaped(value: String): String = value
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
    .replace("'", "&apos;")

/**
 * Has Sync ask this bundle's own screen about an id before it looks the id up itself.
 *
 * <p><b>This half carries the name, and the resource half is its dependency.</b> The two kinds
 * of patch cannot be one, and a named resource patch with an unnamed bytecode patch beside it
 * would leave the second with nothing to pull it in: the screen was written, the row was added,
 * and tapping it reached a lookup that had never been taught about it — measured on a device as
 * a row that does nothing at all.
 */
@Suppress("unused")
val syncUpScreenPatch = bytecodePatch(
    name = "Gather this bundle's settings in one place",
    description = "Adds a Sync Up screen at the top of the settings holding a copy of every " +
        "row these patches add, so they can be found and changed without hunting for them. " +
        "Each row also stays where it already was.",
    default = true,
) {
    category("5. Interface")

    compatibleWith(*SyncForRedditCompatible)

    dependsOn(sharedExtensionPatch, syncUpSettingsPatch)

    execute {
        answerTheScreenLookupWith(SCREEN_CLASS_DESCRIPTOR)
    }
}
