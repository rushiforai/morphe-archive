package app.template.patches.shared.hevalcontrols

/**
 * One feature shown on the Patch settings screen, registered by the patch that implements it.
 *
 * @param id Stable key, `^[a-z][a-z0-9_.]{0,63}$`, conventionally `<app>.<feature>` (for example
 *        `linkedin.hide_promoted`). It names the saved choice, so never rename a shipped id.
 * @param name Row title.
 * @param description Row summary: what changes when the feature is on.
 * @param category Section the row is listed under, in first-registration order.
 * @param default Whether the feature is on before the user chooses (and before the settings
 *        engine has started). Keep it equal to today's always-on behaviour for converted patches.
 * @param restartRequired The app reads the gate once per process (for example in
 *        `Application.onCreate`), so a change applies after a restart. The screen shows a badge
 *        and a "Restart now" bar.
 * @param buildTimeOnly Applied at patch time (manifest, resources, removed code). Listed
 *        read-only as "Applied at patch time"; it has no runtime gate.
 * @param dependencies Ids of features that must be on for this one to take effect. A dependency
 *        missing from the APK makes this feature "Unsupported" (stock) at runtime.
 * @param kind [HevalFeatureKind.SWITCH] (on/off) or [HevalFeatureKind.LIST] (pick items to hide);
 *        declare lists with [HevalListFeature].
 * @param group Home-screen category the row's [category] section is listed under ([HevalGroup], 2026-12-19).
 *        Empty takes the group of the section title from [HevalGroup.BY_CATEGORY]; the patch refuses a section missing
 *        there, so add a new section to that table (or set this) when you introduce it.
 * @param keywords Extra search words (synonyms users may type), space-separated, at most 120 chars.
 */
data class HevalFeature(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val default: Boolean = true,
    val restartRequired: Boolean = false,
    val buildTimeOnly: Boolean = false,
    val dependencies: List<String> = emptyList(),
    val kind: HevalFeatureKind = HevalFeatureKind.SWITCH,
    /**
     * Key of the row's icon on the Patch settings screen (`ads`, `shield`, `eye_off`, `bell`, ...,
     * see `ui/Icons.java`). Empty uses the icon of the category. Purely visual.
     * `app:<drawable name>` is one of the app's own icons ([appIcon]), shown in the lists of a [choice] or [checklist].
     */
    val icon: String = "",
    /**
     * Title of a single-choice group (for example "Animation speed"). Switches of one category that
     * share a title are shown as one row with an option each plus "Normal" (all off); the switches,
     * their ids and their hooks stay unchanged. Empty is a plain switch.
     */
    val choice: String = "",
    /**
     * Part of the "Calm mode" preset (a one-tap row of the Profiles section that turns on spoiler
     * protection and hides betting and promotions). Only for runtime switches.
     */
    val calm: Boolean = false,
    /**
     * For a [HevalFeatureKind.PAGE] row only: the fully qualified Java class (in the app's
     * extension) whose `public static View create(Activity, Runnable close, Runnable restart)` builds
     * the page. Declare pages with [HevalPageFeature].
     */
    val page: String = "",
    val group: String = "",
    val keywords: String = "",
    /**
     * Title of a checklist (2026-12-23, for example "Hide team page tabs"). Switches of one category that share a
     * title are shown as one row that opens a list of their [label]s to tick, any number of them; the switches, their
     * ids and their hooks stay unchanged. Empty is a plain switch. Use it for three or more switches of one kind.
     */
    val checklist: String = "",
    /** The option's short name in its [checklist] ("Media"). [name] and [description] are still used by the search. */
    val label: String = "",
) {
    init {
        require(ID_REGEX.matches(id)) { "Invalid Patch settings feature id: $id" }
        require(name.isNotBlank()) { "Feature $id has no name" }
        require(category.isNotBlank()) { "Feature $id has no category" }
        if (kind.isList) {
            // An empty list is stock, so a list cannot start "on" or be fixed at patch time.
            require(!default) { "List feature $id cannot be on by default (an empty list is the default)" }
            require(!buildTimeOnly) { "List feature $id cannot be build-time-only" }
        }
        dependencies.forEach { dependency ->
            require(ID_REGEX.matches(dependency)) { "Feature $id has an invalid dependency id: $dependency" }
            require(dependency != id) { "Feature $id depends on itself" }
        }
        require(dependencies.toSet().size == dependencies.size) { "Feature $id lists a dependency twice" }
        require(icon.isEmpty() || ICON_REGEX.matches(icon)) { "Feature $id has an invalid icon key: $icon" }
        if (calm) {
            require(kind == HevalFeatureKind.SWITCH) { "List feature $id cannot be part of Calm mode" }
            require(!buildTimeOnly) { "Build-time-only feature $id cannot be part of Calm mode" }
        }
        if (kind == HevalFeatureKind.PAGE) {
            require(PAGE_CLASS_REGEX.matches(page)) { "Page feature $id has an invalid page class: $page" }
            require(!default) { "Page feature $id cannot be on by default" }
            require(!buildTimeOnly) { "Page feature $id cannot be build-time-only" }
            require(!restartRequired) { "Page feature $id has no switch to restart for; the page says so itself" }
            require(choice.isEmpty()) { "Page feature $id cannot be a choice option" }
            require(!calm) { "Page feature $id cannot be part of Calm mode" }
        } else {
            require(page.isEmpty()) { "Feature $id names a page class but is not a page" }
        }
        require(group.isEmpty() || group in HevalGroup.ALL) { "Feature $id has an unknown group key: $group" }
        require(keywords.length <= 120 && keywords.none { it == '\t' || it == '\n' || it == '\r' }) {
            "Feature $id has invalid search keywords"
        }
        require(checklist.isEmpty() == label.isEmpty()) { "Feature $id needs both a checklist title and a label, or neither" }
        if (checklist.isNotEmpty()) {
            require(kind == HevalFeatureKind.SWITCH && !buildTimeOnly && choice.isEmpty()) { "Feature $id cannot be a checklist option" }
            // The row says "Nothing hidden" and names what is hidden.
            require(checklist.startsWith("Hide ") && checklist.length <= 40) { "Feature $id has an invalid checklist title" }
            require(label.isNotBlank() && label.length <= 60) { "Feature $id has an invalid checklist label" }
        }
        if (choice.isNotEmpty()) {
            require(kind == HevalFeatureKind.SWITCH) { "List feature $id cannot be a choice option" }
            require(!buildTimeOnly) { "Build-time-only feature $id cannot be a choice option" }
            require(choice.isNotBlank() && choice.length <= 40) { "Feature $id has an invalid choice title" }
        }
    }

    companion object {
        val ID_REGEX = Regex("^[a-z][a-z0-9_.]{0,63}$")
        val ICON_REGEX = Regex("^(app:)?[a-z][a-z0-9_]{0,59}$")

        /** Matches `Feature.isValidPageClass` in the extension (dotted ASCII Java identifiers, with a package). */
        val PAGE_CLASS_REGEX = Regex("^(?=.{1,200}$)[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)+$")
    }
}

/** What a Patch settings row is: an on/off switch or a "pick items to hide" list. */
enum class HevalFeatureKind(val isList: Boolean = false) {
    /** On/off; hooks call `HevalSettings.isEnabled(id)`. */
    SWITCH,

    /**
     * A multi-select list of items to hide; app extensions call `HevalSettings.getHidden(id)` /
     * `isHidden(id, key)` and feed the picker with `registerOptions` / `reportOptionsSeen`. An empty
     * list (the default) is stock.
     */
    LIST(isList = true),

    /** A list that holds two times (2026-12-24); hooks call `QuietHours.active(id)`. */
    HOURS(isList = true),

    /** A list of words the user types (2026-12-24); extensions call `NameRules.matches(id, name)`. */
    WORDS(isList = true),

    /**
     * A row that opens a settings page built by the app's own extension ([HevalFeature.page]). Not a
     * switch: never on, never saved or exported; the page keeps its own values.
     */
    PAGE,
}

/**
 * A row that opens an app page (for example the floating bar's "Navigation bar" page). Registered
 * like any feature; [dependencies] that are missing from the APK make the row Unsupported.
 *
 * @param page Fully qualified Java class name in the app's extension, for example
 *        `app.template.extension.truecaller.glass.NavigationBarPage`.
 */
@Suppress("FunctionName")
fun HevalPageFeature(
    id: String,
    name: String,
    description: String,
    category: String,
    page: String,
    dependencies: List<String> = emptyList(),
    icon: String = "",
    group: String = "",
    keywords: String = "",
) = HevalFeature(
    id = id,
    name = name,
    description = description,
    category = category,
    default = false,
    dependencies = dependencies,
    kind = HevalFeatureKind.PAGE,
    icon = icon,
    page = page,
    group = group,
    keywords = keywords,
)

/**
 * A "pick items to hide" list setting (for example hidden countries). Registered like any feature,
 * with [HevalControlsHost.featurePatch] or [HevalControlsHost.register]. The id names the user's
 * saved picks, so never rename a shipped id.
 *
 * @param restartRequired The app reads the list once per process, so a change applies after a
 *        restart.
 * @param dependencies Ids of switches that must be on for this list to take effect.
 * @param kind [HevalFeatureKind.LIST], or [HevalFeatureKind.HOURS] / [HevalFeatureKind.WORDS] for a row that asks for two
 *        times or for words instead of opening a picker.
 */
@Suppress("FunctionName")
fun HevalListFeature(
    id: String,
    name: String,
    description: String,
    category: String,
    restartRequired: Boolean = false,
    dependencies: List<String> = emptyList(),
    icon: String = "",
    group: String = "",
    keywords: String = "",
    kind: HevalFeatureKind = HevalFeatureKind.LIST,
) = HevalFeature(
    id = id,
    name = name,
    description = description,
    category = category,
    default = false,
    restartRequired = restartRequired,
    dependencies = dependencies,
    kind = kind.also { require(it.isList) { "Feature $id is not a list" } },
    icon = icon,
    group = group,
    keywords = keywords,
)

/**
 * Writes the registry string that the patch puts into `Registry.encoded()` in the extension.
 * The Java decoder is `RegistryCodec` in `extensions/hevalcontrols/core`; both sides are pinned by
 * `extensions/hevalcontrols/core/src/test/resources/registry-v1.txt`.
 *
 * Version 1: a header line `hevalcontrols-registry:1`, then one line per feature with eight
 * tab-separated fields: id, name, description, category, default, restartRequired,
 * buildTimeOnly (`0`/`1`) and comma-separated dependencies. Text fields escape `\`, tab, LF and
 * CR as `\\`, `\t`, `\n` and `\r`. Bump [VERSION] only for an incompatible change: the decoder
 * ignores extra trailing fields, so adding a field at the end keeps version 1 readable.
 *
 * An icon (2026-11-09) adds a tenth field, the icon key (the ninth is then empty for a switch).
 * Features without an icon encode exactly as before. A list feature ([HevalFeatureKind.LIST], 2026-11-03) adds a ninth field, `list`. Switches never
 * get one, so a registry without lists encodes exactly as before (pinned by `registry-v1.txt`);
 * `registry-v1-lists.txt` pins a registry with a list.
 *
 * A page row ([HevalFeatureKind.PAGE], 2026-12-17) has the ninth field `page`, fields ten to twelve
 * as usual, and the page class as a thirteenth field. Registries without pages encode as before.
 *
 * 2026-12-19: field fourteen is the home group ([HevalFeature.group]) and fifteen the search keywords.
 * 2026-12-23: fields sixteen and seventeen are the checklist title and label ([HevalFeature.checklist]).
 * Trailing empty fields are never written, so older records encode byte-for-byte as before.
 */
object HevalRegistryCodec {
    const val HEADER_PREFIX = "hevalcontrols-registry:"
    const val VERSION = 1

    /** The ninth field of a list record. */
    const val KIND_LIST = "list"

    /** The ninth field of an hours and of a words record (2026-12-24). */
    const val KIND_HOURS = "hours"
    const val KIND_WORDS = "words"

    /** The ninth field of a page record. */
    const val KIND_PAGE = "page"

    fun encode(features: List<HevalFeature>): String {
        val duplicates = features.groupBy { it.id }.filterValues { it.size > 1 }.keys
        require(duplicates.isEmpty()) { "Duplicate Patch settings feature ids: $duplicates" }

        return buildString {
            append(HEADER_PREFIX).append(VERSION).append('\n')
            features.forEach { feature ->
                listOf(
                    feature.id,
                    escape(feature.name),
                    escape(feature.description),
                    escape(feature.category),
                    flag(feature.default),
                    flag(feature.restartRequired),
                    flag(feature.buildTimeOnly),
                    feature.dependencies.joinToString(","),
                ).let { fields ->
                    val kind = when (feature.kind) {
                        HevalFeatureKind.LIST -> KIND_LIST
                        HevalFeatureKind.HOURS -> KIND_HOURS
                        HevalFeatureKind.WORDS -> KIND_WORDS
                        HevalFeatureKind.PAGE -> KIND_PAGE
                        HevalFeatureKind.SWITCH -> ""
                    }
                    // Fields 9-17: kind, icon, choice title, calm flag, page class, group, keywords, checklist, label. Trailing
                    // empty fields are dropped, so a record that sets none of the later ones encodes exactly
                    // as before each was added (pinned by registry-v1*.txt).
                    val optional = listOf(
                        kind,
                        escape(feature.icon),
                        escape(feature.choice),
                        if (feature.calm) "1" else "",
                        escape(feature.page),
                        feature.group,
                        escape(feature.keywords),
                        escape(feature.checklist),
                        escape(feature.label),
                    )
                    fields + optional.dropLastWhile { it.isEmpty() }
                }.joinTo(this, "\t")
                append('\n')
            }
        }
    }

    private fun flag(value: Boolean) = if (value) "1" else "0"

    private fun escape(text: String) = buildString(text.length) {
        text.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '\t' -> append("\\t")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(char)
            }
        }
    }
}

/**
 * Home-screen categories of Patch settings (2026-12-19). A feature's [HevalFeature.category] is the
 * section inside its group's page. The extension's `Groups` holds the titles, icons and order; a group
 * with no feature in this app is not shown, and an app with only a few features gets one flat page.
 */
object HevalGroup {
    const val SPOILERS = "spoilers"
    const val CONTENT = "content"
    const val NAVIGATION = "navigation"
    const val APPEARANCE = "appearance"
    const val CALLS = "calls"
    const val MESSAGES = "messages"
    const val TYPING = "typing"
    const val NOTIFICATIONS = "notifications"
    const val PROMOTIONS = "promotions"
    const val PRIVACY = "privacy"
    const val PERFORMANCE = "performance"

    /**
     * The section with what a sports app leaves out of its match lists, the same in each of them. "Show hidden matches for
     * now" turns everything in it off, so a switch here that hides nothing itself goes into the extension's
     * `HevalSettings.HIDE_MENUS`.
     */
    const val MATCH_FILTERS = "Match filters"

    /** Keys the extension's `Groups` knows; keep both lists equal. */
    val ALL = setOf(
        SPOILERS, CONTENT, NAVIGATION, APPEARANCE, CALLS, MESSAGES, TYPING, NOTIFICATIONS, PROMOTIONS, PRIVACY, PERFORMANCE,
    )

    /**
     * The home group of every section title the bundle uses (2026-12-19). The Patch settings patch writes it into the
     * registry for each feature that names no [HevalFeature.group], and refuses a feature whose section is missing here,
     * so a new section is filed on purpose instead of by the extension's word guess. Titles are matched exactly. The
     * sections of a page come in this order (2026-12-26), whichever patches are in.
     */
    val BY_CATEGORY: Map<String, String> = mapOf(
        "Scores and spoilers" to SPOILERS,
        "Spoiler-free" to SPOILERS,

        MATCH_FILTERS to CONTENT,
        "Match page" to CONTENT,
        "Match facts" to CONTENT,
        "Competition, team and player pages" to CONTENT,
        "Never Miss" to CONTENT,
        "Competition and team pages" to CONTENT,
        "Competition pages" to CONTENT,
        "League, team and player pages" to CONTENT,
        "Sports" to CONTENT,
        "News" to CONTENT,
        "Lists" to CONTENT,

        "Call screen" to CALLS,
        "Call log & search" to CALLS,
        "Contacts & business" to CALLS,

        "Messages" to MESSAGES,

        "Typing & gestures" to TYPING,
        "Clipboard" to TYPING,
        "Toolbar" to TYPING,
        "GIFs" to TYPING,

        "Bottom bar" to NAVIGATION,
        "Bottom tabs" to NAVIGATION,
        "Tabs & buttons" to NAVIGATION,
        "Profile menu" to NAVIGATION,
        "Start screen" to NAVIGATION,
        "Behaviour" to NAVIGATION,
        "Sign-in" to NAVIGATION,

        "Display" to APPEARANCE,
        "Look and feel" to APPEARANCE,
        "Appearance" to APPEARANCE,

        "Notifications" to NOTIFICATIONS,

        "Pop-ups and banners" to PROMOTIONS,
        "Pop-ups & promotions" to PROMOTIONS,
        "Betting and promotions" to PROMOTIONS,
        "Betting" to PROMOTIONS,
        "Promotions & nags" to PROMOTIONS,

        "Privacy" to PRIVACY,

        "Performance" to PERFORMANCE,
    )

    /** The feature's home group: its own [HevalFeature.group], else its section's from [BY_CATEGORY], else empty. */
    fun of(feature: HevalFeature): String = feature.group.ifEmpty { BY_CATEGORY[feature.category].orEmpty() }

    /** [features] with every resolvable home group written into [HevalFeature.group]; what the registry stores. */
    fun filed(features: List<HevalFeature>): List<HevalFeature> =
        inOrder(listsFirst(features)).map { feature -> of(feature).let { if (it == feature.group) feature else feature.copy(group = it) } }

    /**
     * The order of the sections and of the filter rows. Patches register as they run, by name and after what they need, so
     * without this a page looked different with every selection of patches. Everything else keeps its place.
     */
    private fun inOrder(features: List<HevalFeature>): List<HevalFeature> {
        val sections = BY_CATEGORY.keys.withIndex().associate { (i, title) -> title to i }
        // What the rows of a list belong to, they follow.
        fun row(feature: HevalFeature): Int = if (feature.category != MATCH_FILTERS) 0
            else FILTER_ROWS.indexOfFirst { names -> names.any { feature.id.substringAfter('.').startsWith(it) } }.let { if (it < 0) FILTER_ROWS.size else it }
        return features.sortedWith(compareBy({ sections[it.category] ?: sections.size }, ::row))
    }

    /** Which competitions, which countries, which matches; the rows of one kind in the order they are registered. */
    private val FILTER_ROWS = listOf(
        listOf("hide_competitions"), listOf("hidden_competitions"),
        listOf("hide_women", "hide_youth", "hide_reserves", "hide_friendlies", "hide_lower"), listOf("hide_names"),
        listOf("hidden_countries"), listOf("hide_finished"), listOf("kickoff_hours", "start_times"), listOf("quick_hide"),
    )

    /** The rows that change a list ("<id>_only", "<id>_sport") right after that list, which a patch registers last. */
    private fun listsFirst(features: List<HevalFeature>): List<HevalFeature> {
        val ids = features.map { it.id }.toSet()
        fun parent(feature: HevalFeature) = LIST_ROWS.firstOrNull { feature.id.endsWith(it) }
            ?.let { feature.id.removeSuffix(it) }?.takeIf { it in ids }
        val rows = features.filter { parent(it) != null }.groupBy { parent(it) }
        fun withRows(feature: HevalFeature): List<HevalFeature> = listOf(feature) + rows[feature.id].orEmpty().flatMap(::withRows)
        return features.filter { parent(it) == null }.flatMap(::withRows)
    }

    private val LIST_ROWS = listOf("_only", "_sport")
}
