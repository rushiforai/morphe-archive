package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

/**
 * What each patch wants gathered onto the Sync Up screen, and under what name.
 *
 * <p><b>Declared by the patch that adds the rows, not by the screen that gathers them.</b> The
 * patch is the only thing that knows which rows belong together and what to call them — and the
 * only thing that knows which of Sync's own rows they are meaningless without. The floating
 * button is the worked example: Sync decides whether there is a button at all, whether it hides
 * itself and what pressing it does, and this bundle adds what else it can hold. A gathered
 * screen offering the extras with no way to say the button exists is a page a reader cannot act
 * on.
 *
 * <p>A list kept on the gathering screen instead would be a second place to remember, and would
 * go on naming a group after a patch that had been turned off. Declaring from the patch means a
 * patch that is not applied asks for nothing.
 *
 * <p><b>Which rows are in a group is still read off the app rather than written down.</b> A
 * group names a prefix, not a list of keys, so a row added or renamed under that prefix is
 * gathered without anybody saying so. The keys of Sync's own have to be named, since nothing
 * about them says which group they belong to.
 *
 * <p><b>Read in a finalize block</b>, which runs once every patch's execute has, so the order
 * these are declared in does not matter and no patch has to depend on the gathering one.
 */
internal object GatheredSettings {
    /**
     * @param title    What the group is called, which is the sub-screen's name or the category's.
     * @param summary  What the row leading to it says underneath, where it becomes a sub-screen.
     * @param ours     The key prefixes this group owns, so a row added later is gathered too.
     * @param unlocks  Settings of Sync's own that this patch is the reason a reader has: ones
     *                  it reveals, or ones whose feature it unlocks. They are a reader's gain
     *                  from the patch exactly as this bundle's own rows are, so they are
     *                  gathered on the same footing — `Log out on exit` was shipped inside a
     *                  category nothing ever made visible, and `Show website previews` sat on a
     *                  screen that is hidden outright.
     * @param theirs   Rows of Sync's own that are merely neighbours: ours read as half a
     *                  feature without them, but the patch did not put them within reach.
     * @param leads    Which of the above are drawn at the head of this group rather than
     *                  apart from it. The default is apart, because a reader opening the
     *                  gathered screen is asking what the patches changed and a row of Sync's
     *                  listed among ours claims to be one of ours. Where a row of ours is
     *                  meaningless on its own, though, that answer is worse than the question
     *                  it avoids: *Website preview size* is greyed out until *Show website
     *                  previews* is on, and the two sat in different categories with nothing
     *                  saying so. Naming one here puts it immediately above the rows it
     *                  governs. It must be one of this group's own `unlocks` or `theirs`.
     * @param icon     The drawable to draw beside the row leading to it, by name. Resolved
     *                 where the screen is written, so a name the shrinker replaced with a stub
     *                 leaves the row without an icon rather than taking the settings down —
     *                 see `drawableNamed`.
     * @param asScreen Forces a sub-screen or forces staying inline. Left out, a group becomes a
     *                 sub-screen once it holds more rows than a category should carry.
     * @param sections Which heading each of `ours` is drawn under, where the group is a
     *                 sub-screen. Several patches can then share one page and each keep a
     *                 heading of its own on it — every backup patch declares into *Backups*,
     *                 so a reader finds the automatic backup and the bucket it sends to on one
     *                 page instead of on two.
     */
    data class Group(
        val title: String,
        val summary: String,
        val ours: List<String>,
        val unlocks: List<String>,
        val theirs: List<String>,
        val leads: List<String>,
        val asScreen: Boolean?,
        val icon: String,
        val sections: Map<String, String> = emptyMap(),
    ) {
        /** @return The heading this row is drawn under on the group's page, or null for none. */
        fun sectionOf(key: String): String? =
            sections.entries.filter { key.startsWith(it.key) }.maxByOrNull { it.key.length }?.value
    }

    /** What a page's row sits under unless its patch says otherwise. */
    const val PAGES = "Pages"

    /** More rows than this and a group reads better as a screen of its own. */
    const val ENOUGH_FOR_A_SCREEN = 4

    /**
     * A screen of this bundle's own, which is led to rather than copied.
     *
     * <p>Declared by the patch that writes the screen, for the same reason the groups are: it
     * is the only thing that knows which files it wrote. Nothing else can tell one of our
     * screens from one of Sync's — the gathered screen would otherwise copy its rows as loose
     * settings <i>and</i> leave it unreachable, which is what happened to both mirrors.
     *
     * @param files Every resource this screen is made of, its sub-screens included, so that
     *              none of them is also read as a pile of loose rows.
     * @param section Which section of the gathered screen the row leading here goes under.
     *                Most belong together under one heading; a pair that is really one feature
     *                of its own -- the mirrors -- says so, and gets a heading of its own rather
     *                than sitting in the middle of everything else.
     * @param ours  Key prefixes this screen is the home of, wherever the rows themselves sit.
     *              A mirror's switch is the case: it belongs among Sync's own for which links
     *              it opens, and it is also drawn at the top of the mirror's own page — so the
     *              gathered screen leads to that page rather than listing the switch apart
     *              from everything it governs, which is how it came out split.
     */
    data class Page(
        val title: String,
        val summary: String,
        val icon: String,
        val reference: String,
        val files: List<String>,
        val ours: List<String>,
        val section: String,
    )

    private val groups = linkedMapOf<String, Group>()

    private val pages = linkedMapOf<String, Page>()

    private val never = linkedSetOf<String>()

    /** Declares a group. Called from the execute block of the patch that adds its rows. */
    fun gather(
        title: String,
        summary: String = "",
        ours: List<String> = emptyList(),
        unlocks: List<String> = emptyList(),
        theirs: List<String> = emptyList(),
        leads: List<String> = emptyList(),
        asScreen: Boolean? = null,
        icon: String = "",
        section: String = "",
    ) {
        val headed = if (section.isEmpty()) emptyMap() else ours.associateWith { section }
        val already = groups[title]
        groups[title] = if (already == null) {
            Group(title, summary, ours, unlocks, theirs, leads, asScreen, icon, headed)
        } else {
            // Two patches may add to one group — the navigation bar's rows are on two of Sync's
            // screens, and each is added by the patch that owns that screen.
            Group(
                title,
                already.summary.ifEmpty { summary },
                already.ours + ours,
                already.unlocks + unlocks,
                already.theirs + theirs,
                already.leads + leads,
                already.asScreen ?: asScreen,
                already.icon.ifEmpty { icon },
                already.sections + headed,
            )
        }
    }

    /** Declares a screen of this bundle's own, to be led to rather than copied. */
    fun page(
        title: String,
        summary: String = "",
        icon: String = "",
        reference: String,
        files: List<String>,
        ours: List<String> = emptyList(),
        section: String = PAGES,
    ) {
        pages[title] = Page(title, summary, icon, reference, files, ours, section)
    }

    /** Takes back a screen another patch declared, for a patch whose own screen now leads to it. */
    fun withoutPage(title: String) {
        pages.remove(title)
    }

    /** @return Every group asked for, in the order the patches asked. */
    fun asked(): Collection<Group> = groups.values

    /**
     * Says these rows are never to be gathered, by key prefix.
     *
     * <p>Not everything a patch adds to the settings is a setting. The alerts are the clearest
     * case: they are blank rows the app fills at runtime by looking each up by key, so a copy
     * of one is a blank row for ever — and worse, a second row under the same key, which is
     * what the lookup would find while this screen is open. Credits and the row that opens the
     * report sheet are the same kind of thing: something to read or press where it stands, not
     * a setting to find again somewhere else.
     */
    fun notGathered(vararg prefixes: String) {
        never += prefixes
    }

    /** @return Whether this row was declared as one never to gather. */
    fun isNeverGathered(key: String): Boolean = never.any { key.startsWith(it) }

    /** @return Every setting of Sync's own a patch asked for, unlocked or merely neighbouring. */
    fun theirRows(): Set<String> =
        groups.values.flatMapTo(linkedSetOf()) { it.unlocks + it.theirs }

    /**
     * A settings screen that Sync's own search cannot reach, and what a result for it needs.
     *
     * <p><b>Sync searches twenty-five screens and no others.</b> The list is written into the
     * fragment that holds the search, one call per screen, so every screen this bundle adds is
     * missing from it -- and so are two of Sync's own that this bundle puts rows on. A reader
     * searching for one of those rows is told there is no such setting, which reads exactly
     * like a setting that was never added.
     *
     * <p>Declared by the patch that writes the screen, for the same reason everything else here
     * is: it is the only thing that knows the file it wrote and the number a row leading there
     * carries. Nothing is resolved at patch time -- a resource this bundle adds has no id until
     * the table is rebuilt -- so these are names, looked up on the device.
     *
     * @param xml       The screen's file, without `res/xml/` and without `.xml`.
     * @param title     What a result says underneath itself, which is where tapping it goes.
     * @param icon      The drawable drawn beside a result, by name. Read at patch time, so a
     *                  name the shrinker replaced with a stub is refused rather than taking the
     *                  search down the first time something is typed.
     * @param reference The integer resource naming the screen, which is the one a row leading
     *                  to it carries. It is what a tapped result is opened with.
     */
    data class Searchable(
        val xml: String,
        val title: String,
        val icon: String,
        val reference: String,
    )

    private val searchable = linkedMapOf<String, Searchable>()

    /**
     * Asks for this screen to be searched as well as Sync's own twenty-five.
     *
     * <p>Say it only for a screen Sync does not already search. Naming one of its own would
     * index that screen twice, and every row on it would be found twice over.
     */
    fun searchOn(xml: String, title: String, icon: String = "", reference: String) {
        searchable[xml] = Searchable(xml, title, icon, reference)
    }

    /** @return Every screen a patch asked to have searched, in the order they asked. */
    fun searchableScreens(): Collection<Searchable> = searchable.values

    /** @return Every screen of ours declared, in the order the patches declared them. */
    fun ourPages(): Collection<Page> = pages.values
}
