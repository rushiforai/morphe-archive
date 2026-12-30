package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.glass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.theme.themeColoursPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.Styles
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.callBeforeEachReturn
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.stylePagePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.styleHooksPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/glass/GlassLook;"

private const val WATCH_METHOD = "watch(Landroid/app/Application;)V"
private const val CHIP_METHOD = "chip(Landroid/view/View;)V"
private const val CHOSEN_CHIP_METHOD = "chosenChip(Landroid/view/View;)V"
private const val STATUS_METHOD = "statusBand(Landroid/view/View;)V"

private const val SHEETS = "Lapp/morphe/extension/syncforreddit/ui/glass/GlassSheets;"

private const val DIALOGS = "Lapp/morphe/extension/syncforreddit/ui/glass/GlassDialogs;"

private const val VOTES = "Lapp/morphe/extension/syncforreddit/ui/glass/GlassVotes;"

private const val MATERIAL_CHIP = "Lcom/google/android/material/chip/Chip;"
private const val CONTENT_CHIP = "Lcom/laurencedawson/reddit_sync/ui/views/responsive/chips/ContentChip;"
private const val COORDINATOR =
    "Lcom/laurencedawson/reddit_sync/ui/views/transparent_status/CustomCoordinatorLayout;"

/** Where Sync colors one of its chips: `ContentChip.l0(Z)V`, which hands Material its colors. */
private val chipIsColoredFingerprint = Fingerprint(
    definingClass = CONTENT_CHIP,
    name = "l0",
    parameters = listOf("Z"),
    returnType = "V",
)

/**
 * Where Sync draws a comment's background and the bands of its indent: the method of the
 * comment row's indentation helper that is handed the canvas.
 */
private val commentIsDrawnFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/comments/a;",
    parameters = listOf("Landroid/graphics/Canvas;"),
    returnType = "V",
)

/** Where a post's flair is given its color: `PostFlairTextView.M(String)`, named in its layouts. */
private val flairIsColoredFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/image_components/flair/PostFlairTextView;",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("user_flair"),
)

/**
 * Where a flair is given its box afresh, Sync's grey with its corners, which its base view asks
 * for on its own and so may come after the color.
 */
private val flairIsBoxedFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/image_components/flair/PostFlairTextView;",
    name = "I",
    parameters = listOf(),
    returnType = "V",
)

/** Where Sync colors a chip as the one chosen, in its callout colors. */
private val chosenChipIsColoredFingerprint = Fingerprint(
    definingClass = CONTENT_CHIP,
    name = "n0",
    parameters = listOf("Z"),
    returnType = "V",
)

/** Where Sync's coordinator colors the band it draws under the status bar. */
private val statusBandIsColoredFingerprint = Fingerprint(
    definingClass = COORDINATOR,
    name = "n0",
    parameters = emptyList(),
    returnType = "V",
)

/** Where it fades that band in or out as the header scrolls. */
private val statusBandIsFadedFingerprint = Fingerprint(
    definingClass = COORDINATOR,
    name = "l0",
    parameters = listOf("F"),
    returnType = "V",
)

private const val KEY = "sync_up_look"
private const val MAIN_KEY = "${KEY}_glass"

/** The wash's color, under a key that begins as the theme's do, which is what Sync's row asks. */
private const val WASH_KEY = "sync_up_theme_glass_wash"

private const val COLOUR_ROW =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.monet.MonetDarkColorOverridePreference"


/** The page's id, which no screen of Sync's own uses, and which the extension answers to. */
private const val SCREEN_ID = "8600"


/** Glass's own colors, on a page of their own beneath Sync's preview. */
private const val COLORS_SCREEN_ID = "8602"
private const val COLORS_REFERENCE = "SYNC_UP_GLASS_COLORS"
private const val COLORS_XML = "cat_sync_up_glass_colors"

/**
 * A copy of the floating bar's Bar background row, on the Glass page, since in the Glass style
 * it says whether the bar takes the Glass opacity at all. Its own words, the same as the bar's:
 * the two patches do not depend on each other, and the page hides the copy where the floating
 * bar is not in the build.
 */
private const val BAR_KEY = "sync_up_bar_glass"
private const val BAR_CATEGORY = "sync_up_look_bar_category"
private val BAR_CHOICES = listOf(
    "off" to "Solid",
    "clear" to "See-through",
    "frosted" to "Frosted (Android 17 QPR2 and later)",
)
private const val COLORS_TITLE = "Glass colors"
private const val PREVIEW_ROW = "com.laurencedawson.reddit_sync.ui.preferences.custom.ThemePreviewPreference"
private const val SCREEN_REFERENCE = "SYNC_UP_GLASS"
private const val SCREEN_XML = "cat_sync_up_glass"
private const val SCREEN = "Lapp/morphe/extension/syncforreddit/ui/glass/GlassScreen;"
private const val ICON = "outline_color_lens_24"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"
private const val ROW = "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"
private const val ROOT_ROW = "com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference"
private const val HEADER = "com.laurencedawson.reddit_sync.ui.preferences.HeaderPreference"

/** A row of the page: a switch, or a list of choices with the first of them the default. */
private sealed class Row(val key: String, val title: String)
private class Switch(key: String, title: String, val summary: String, val default: Boolean) :
    Row(key, title)
/** One of Sync's own color rows, copied from Theme management's highlight row. */
private class ColorRow(key: String, title: String) : Row(key, title)
private class Choice(key: String, title: String, val choices: List<Pair<String, String>>,
    val default: String) : Row(key, title)
/** A row opening a choice of its own when tapped, wired up as the page loads. */
private class Tap(key: String, title: String) : Row(key, title)

/**
 * The Glass style's own colors, one row per part of the theme: on Auto each is drawn from the
 * wallpaper, and Stock's colors are left as they are. The names are `ThemeColours.ROLES`'s.
 */
private fun glassColors(dark: Boolean): List<Row> = listOf(
    "highlight" to "Highlight",
    "text" to "Text",
    "secondary_text" to "Secondary text",
    "read" to "Read posts",
    "background" to "Background",
    "cards" to "Posts and comments",
    "chips" to "Chips",
    "chip_icons" to "Chip and button icons",
    "bars" to "Bottom bar and rail",
    "selected" to "Selected",
    "links" to "Links",
).map { (part, title) ->
    ColorRow("sync_up_theme_glass_${if (dark) "dark" else "light"}_$part", title)
}

/**
 * How see-through the glass is, one choice per mode. Kept on the colors page, first in each
 * mode's category, where the preview above redraws as it changes.
 *
 * Both modes are worded on one scale, so a step reads the same in either: a reader could not
 * tell how *Milky* in light mode related to *Dim* in dark. Dark mode has one step more than light.
 */
private val OPACITY = mapOf(
    false to Choice("${KEY}_opacity", "Glass opacity", listOf(
        "light" to "Very clear", "medium" to "Balanced", "strong" to "Nearly solid"), "medium"),
    true to Choice("${KEY}_dark_opacity", "Glass opacity", listOf(
        "dimmest" to "Very clear", "dim" to "Clear", "balanced" to "Balanced",
        "bright" to "Nearly solid"), "dim"),
)

/** Every choice, matching what `GlassConfig` reads. */
private val PAGE = listOf(
    "What is glass" to listOf(
        Switch("${KEY}_feed", "Posts", "Each post in a feed as a pane of its own", true),
        Switch("${KEY}_comments", "Comments", "Comments on panes of glass", true),
        Choice("${KEY}_comment_panes", "Comment panes", listOf(
            "thread" to "One per thread, with etched lines", "comment" to "One per comment"),
            "thread"),
        Switch("${KEY}_header", "Header buttons and chips",
            "The buttons and chips at the top of a feed, and the chips under a post", true),
        Switch("${KEY}_settings", "Settings", "Each category of a settings page as a card", true),
        Switch("${KEY}_media", "Viewer and album",
            "Glass controls over pictures and videos, and rounded tiles in an album", true),
        Choice("${KEY}_media_panes", "Panes behind the viewer's buttons", listOf(
            "solid" to "Solid", "glass" to "Glass", "clear" to "Nearly clear",
            "none" to "Buttons only"), "none"),
        Switch("${KEY}_sheets", "Menus and sheets", "Sync's sheets as panes of glass", true),
        Choice("${KEY}_sheet_position", "Sheet position", listOf(
            "float" to "Floating a little in from the edges",
            "bottom" to "Along the bottom, edge to edge"), "float"),
        Switch("${KEY}_dialogs", "Dialogs and pop-ups",
            "Sync's dialogs, and the ones these patches add, as panes of glass", true),
        Switch("${KEY}_writing", "Writing",
            "Writing a comment, a reply, or a message on a pane of glass, with the formatting " +
                "buttons floating beneath it", true),
    ),
    "Glass" to listOf(
        Choice("${KEY}_corners", "Glass corners", listOf(
            "square" to "Nearly square", "small" to "Slightly rounded", "medium" to "Rounded",
            "large" to "Very rounded", "extra_large" to "Round"), "medium"),
        Choice("${KEY}_spacing", "Glass spacing", listOf(
            "tight" to "Tight", "normal" to "Normal", "roomy" to "Roomy"), "normal"),
        Switch("${KEY}_edge", "Light edge", "A fine bright line around each pane", true),
        Switch("${KEY}_frosted", "Frosted posts",
            "Blurs what is behind each post. Android 17 QPR2 and later", false),
    ),
    "Motion" to listOf(
        Switch("${KEY}_motion", "Motion", "Turn all of the movement below on or off", true),
        Switch("${KEY}_arrive", "Posts arriving",
            "Posts move into place as they come onto the screen", true),
        Choice("${KEY}_arrival", "How posts arrive", listOf(
            "rise_scale" to "Rise and grow", "rise" to "Rise", "scale" to "Grow",
            "fade" to "Fade"), "rise_scale"),
        Choice("${KEY}_speed", "Motion speed", listOf(
            "slow" to "Slow", "normal" to "Normal", "fast" to "Fast"), "normal"),
        Switch("${KEY}_press", "Press", "Cards, chips, and buttons sink as they are pressed", true),
        Switch("${KEY}_morphs", "Morphing icons",
            "A button whose icon changes, such as play and pause, morphs from one to the other",
            true),
        Switch("${KEY}_waves", "Ripples",
            "Voting or saving sends a ripple across the post, which comes back off its edges", true),
        Switch("${KEY}_tilt", "Tilt",
            "The wash drifts and turns as the phone is tilted, so the glass seems to float above it",
            false),
        Choice("${KEY}_depth", "How far a press sinks", listOf(
            "subtle" to "A little", "normal" to "Some", "deep" to "A lot"), "normal"),
    ),
)

/** The page, the main switch on General, and the row there leading to the page. */
internal val glassLookSettingsPatch = resourcePatch(
    description = "Adds the glass look's switch to General, and its page of choices.",
) {
    dependsOn(stylePagePatch)

    execute {
        // Glass's pages are led to from the Style page, never copied onto the Sync Up screen.
        Styles.add(Styles.Style(
            "glass", "Glass", "Which parts are glass, its colors, corners, the wash, and motion",
            SCREEN_REFERENCE, listOf("res/xml/$SCREEN_XML.xml", "res/xml/$COLORS_XML.xml"), 1,
        ))
        GatheredSettings.notGathered(MAIN_KEY)
        GatheredSettings.searchOn(SCREEN_XML, "Glass", ICON, reference = SCREEN_REFERENCE)
        GatheredSettings.searchOn(COLORS_XML, COLORS_TITLE, ICON, reference = COLORS_REFERENCE)

        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", SCREEN_REFERENCE)
            id.appendChild(document.createTextNode(SCREEN_ID))
            resources.appendChild(id)
            val colors = document.createElement("integer")
            colors.setAttribute("name", COLORS_REFERENCE)
            colors.appendChild(document.createTextNode(COLORS_SCREEN_ID))
            resources.appendChild(colors)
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
            (PAGE.flatMap { it.second }.filterIsInstance<Choice>() + OPACITY.values).forEach {
                array("${it.key}_entries", it.choices.map { choice -> choice.second })
                array("${it.key}_values", it.choices.map { choice -> choice.first })
            }
            array("${KEY}_bar_glass_entries", BAR_CHOICES.map { it.second })
            array("${KEY}_bar_glass_values", BAR_CHOICES.map { it.first })
        }

        // Built line by line: an indented template is trimmed after what goes into it, which
        // would put spaces in front of the declaration.
        get("res/xml/$SCREEN_XML.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                "    <$HEADER app:title=\"Glass\" />\n" +
                "</PreferenceScreen>\n",
        )
        // Sync's own highlight row, whose attributes a color row of ours copies so that it is
        // drawn and behaves exactly as Sync's do.
        val model = document("res/xml/cat_monet_advanced.xml").use { theme ->
            val rows = theme.getElementsByTagName(COLOUR_ROW)
            val found = (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "monet_override_dark_link_color" }
                ?: throw PatchException("Theme management has no highlight color row to copy")
            (0 until found.attributes.length).map { found.attributes.item(it) }
                .associate { it.nodeName to it.nodeValue }
        }

        document("res/xml/$SCREEN_XML.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as Element
            fun Element.add(row: Row) {
                val element = when (row) {
                    is Switch -> document.createElement(CHECK_BOX).apply {
                        setAttribute("android:summary", row.summary)
                        setAttribute("android:defaultValue", row.default.toString())
                    }
                    is ColorRow -> document.createElement(COLOUR_ROW).apply {
                        model.forEach { (name, value) -> setAttribute(name, value) }
                        listOf("app:title", "android:title").filter { hasAttribute(it) }
                            .ifEmpty { listOf("android:title") }
                            .forEach { setAttribute(it, row.title) }
                        // The row leaves room for an icon whether it has one or not.
                        val drawn = "@drawable/$ICON"
                        listOf("app:icon", "android:icon").filter { hasAttribute(it) }
                            .ifEmpty { listOf("app:icon") }
                            .forEach { setAttribute(it, drawn) }
                    }
                    is Tap -> document.createElement(ROW).apply {
                        setAttribute("android:summary", " ")
                    }
                    is Choice -> document.createElement(LIST).apply {
                        setAttribute("android:summary", "%s")
                        setAttribute("android:entries", "@array/${row.key}_entries")
                        setAttribute("android:entryValues", "@array/${row.key}_values")
                        setAttribute("android:defaultValue", row.default)
                    }
                }
                element.setAttribute("android:key", row.key)
                element.setAttribute("android:title", row.title)
                appendChild(element)
            }
            // The row leading to Glass's colors, first on the page.
            val leading = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Colors")
                leading.appendChild(header)
            }
            document.createElement(ROOT_ROW).let { row ->
                row.setAttribute("android:title", COLORS_TITLE)
                row.setAttribute("android:summary",
                    "A preview, how see-through the glass is, the wash, and its colors")
                row.setAttribute("app:custom_icon", "@drawable/$ICON")
                row.setAttribute("app:preference_ref", "@integer/$COLORS_REFERENCE")
                leading.appendChild(row)
            }
            screen.appendChild(leading)
            PAGE.forEach { (heading, rows) ->
                val category = document.createElement("PreferenceCategory")
                document.createElement(CATEGORY_HEADER).let { header ->
                    header.setAttribute("app:categoryTitle", heading)
                    category.appendChild(header)
                }
                rows.forEach { category.add(it) }
                screen.appendChild(category)
            }
            val bar = document.createElement("PreferenceCategory")
            bar.setAttribute("android:key", BAR_CATEGORY)
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Bottom bar")
                bar.appendChild(header)
            }
            document.createElement(LIST).apply {
                setAttribute("android:key", BAR_KEY)
                setAttribute("android:title", "Floating bar background")
                setAttribute("android:summary", "%s")
                setAttribute("android:entries", "@array/${KEY}_bar_glass_entries")
                setAttribute("android:entryValues", "@array/${KEY}_bar_glass_values")
                setAttribute("android:defaultValue", "off")
                bar.appendChild(this)
            }
            screen.appendChild(bar)
        }

        // Glass's colors: Sync's own preview, which the extension draws as glass in Glass's
        // colors, then a color row per part for each mode.
        get("res/xml/$COLORS_XML.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                "    <$HEADER app:title=\"$COLORS_TITLE\" />\n" +
                "    <$PREVIEW_ROW />\n" +
                "</PreferenceScreen>\n",
        )
        document("res/xml/$COLORS_XML.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as Element
            // The wash first, straight under the preview, which redraws as it changes.
            val wash = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Wash")
                wash.appendChild(header)
            }
            document.createElement(ROW).let { row ->
                row.setAttribute("android:key", "${KEY}_wash_amount")
                row.setAttribute("android:title", "Wash strength")
                row.setAttribute("android:summary", " ")
                wash.appendChild(row)
            }
            document.createElement(COLOUR_ROW).apply {
                model.forEach { (name, value) -> setAttribute(name, value) }
                listOf("app:title", "android:title").filter { hasAttribute(it) }
                    .ifEmpty { listOf("android:title") }
                    .forEach { setAttribute(it, "Color") }
                listOf("app:icon", "android:icon").filter { hasAttribute(it) }
                    .ifEmpty { listOf("app:icon") }
                    .forEach { setAttribute(it, "@drawable/$ICON") }
                setAttribute("android:key", WASH_KEY)
                wash.appendChild(this)
            }
            screen.appendChild(wash)
            listOf("Light mode" to false, "Dark mode" to true).forEach { (heading, dark) ->
                val category = document.createElement("PreferenceCategory")
                document.createElement(CATEGORY_HEADER).let { header ->
                    header.setAttribute("app:categoryTitle", heading)
                    category.appendChild(header)
                }
                OPACITY.getValue(dark).let { row ->
                    document.createElement(LIST).apply {
                        setAttribute("android:key", row.key)
                        setAttribute("android:title", row.title)
                        setAttribute("android:summary", "%s")
                        setAttribute("android:entries", "@array/${row.key}_entries")
                        setAttribute("android:entryValues", "@array/${row.key}_values")
                        setAttribute("android:defaultValue", row.default)
                        category.appendChild(this)
                    }
                }
                glassColors(dark).forEach { row ->
                    document.createElement(COLOUR_ROW).apply {
                        model.forEach { (name, value) -> setAttribute(name, value) }
                        listOf("app:title", "android:title").filter { hasAttribute(it) }
                            .ifEmpty { listOf("android:title") }
                            .forEach { setAttribute(it, row.title) }
                        listOf("app:icon", "android:icon").filter { hasAttribute(it) }
                            .ifEmpty { listOf("app:icon") }
                            .forEach { setAttribute(it, "@drawable/$ICON") }
                        setAttribute("android:key", row.key)
                        category.appendChild(this)
                    }
                }
                screen.appendChild(category)
            }
        }


    }
}


@Suppress("unused")
val glassLookPatch = bytecodePatch(
    name = "Glass look",
    description = "Adds a Glass style under Settings > Style that redraws Sync in glass: posts, " +
            "comments, and settings as panes over a soft wash of the theme's color, glass " +
            "buttons and chips, dark glass controls in the viewer and the album, and gentle " +
            "motion, each of which can be shaped or turned off. Off until chosen.",
    default = true,
) {
    category("6. Styles")

    // The wash's color row is one of Sync's own, which only knows a key of ours where the
    // theme's colors have taught it.
    dependsOn(sharedExtensionPatch, glassLookSettingsPatch, themeColoursPatch, styleHooksPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->opening(Landroid/content/Context;)V",
            "$SCREEN->screenFor(I)Lpa/d;",
            "$SCREEN->titleFor(I)Ljava/lang/String;",
            "$EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$CHIP_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$CHOSEN_CHIP_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->flairColor(Landroid/view/View;Ljava/lang/String;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->flair(Landroid/view/View;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->indentLine(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;)V",
            "$EXTENSION_CLASS_DESCRIPTOR->$STATUS_METHOD",
            "$VOTES->tapped(Landroid/view/View;)V",
        )

        // Built by the settings by name, so it has to be public with a public constructor.
        classDefByOrNull(SCREEN)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
            ?: throw PatchException("$SCREEN is not public, so it cannot be built")
        answerTheScreenLookupWith(SCREEN)

        // The extension calls Material's chip through a compile-only stub, so a build where any
        // of the three has moved fails here rather than on a device.
        val chip = classDefByOrNull(MATERIAL_CHIP)
            ?: throw PatchException("Material's chip is not there")
        listOf(
            "N" to "Landroid/content/res/ColorStateList;",
            "S" to "Landroid/content/res/ColorStateList;",
            "T" to "F",
        ).forEach { (name, parameter) ->
            if (chip.methods.none {
                    it.name == name && it.returnType == "V" &&
                        it.parameterTypes.joinToString("") == parameter &&
                        it.accessFlags and AccessFlags.PUBLIC.value != 0
                }
            ) {
                throw PatchException("$MATERIAL_CHIP->$name($parameter)V is not there")
            }
        }

        // A chip ignores a background given from outside, so it is given glass through its own
        // setters, straight after Sync colors it.
        chipIsColoredFingerprint.method.callBeforeEachReturn(
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$CHIP_METHOD",
        )
        chosenChipIsColoredFingerprint.method.callBeforeEachReturn(
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$CHOSEN_CHIP_METHOD",
        )

        // A comment's own fill and indent bands are made clear by the hooks every style shares,
        // so a pane can be drawn behind it.
        commentIsDrawnFingerprint.method.apply {
            // The indent's lines are drawn in a loop that reads whether comments are colorful,
            // and the same color helper is asked there for each line's color. Only the band
            // before that loop is made clear; the lines are etched instead, below.
            val colorful = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.IGET_BOOLEAN &&
                    (it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        .reference.toString().endsWith("->colorfulComments:Z")
            }
            if (colorful < 0) throw PatchException("A comment's indent lines are not where expected")
            val line = (colorful until implementation!!.instructions.size).firstOrNull { at ->
                val it = implementation!!.instructions[at]
                it.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    (it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        .reference.toString() ==
                        "Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V"
            } ?: throw PatchException("A comment's indent line is not drawn as a rectangle")
            val range = implementation!!.instructions[line] as
                com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
            val first = range.startRegister
            replaceInstruction(line, "invoke-static/range { v$first .. v${first + range.registerCount - 1} }, " +
                "$EXTENSION_CLASS_DESCRIPTOR->indentLine(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;)V")
        }

        // A post's flair, as glass in its own color. The color arrives in a register Sync reuses,
        // so it is noted at the top and the flair dressed at each return.
        flairIsColoredFingerprint.method.apply {
            callBeforeEachReturn("invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->flair(Landroid/view/View;)V")
            addInstruction(0, "invoke-static { p0, p1 }, " +
                "$EXTENSION_CLASS_DESCRIPTOR->flairColor(Landroid/view/View;Ljava/lang/String;)V")
        }
        flairIsBoxedFingerprint.method.callBeforeEachReturn(
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->flair(Landroid/view/View;)V",
        )

        // The floating button, in the bottom bar's color, straight after Sync colors it.
        // As Sync opens a post from a feed, past its own check that the tap was not a bounce: a
        // heavy wave goes out across the post's card from the tap. Placed before the method first
        // reads its context, into the register that read is about to fill.
        // CommentsPresenterImpl logs the same words in a method of the same shape, so the feed's
        // own presenter is told apart by the tag it writes with them.
        Fingerprint(
            strings = listOf("PostsPresenterImpl", "Opening comments: "),
            parameters = listOf("Lxa/d;"),
            returnType = "V",
        ).method.apply {
            val read = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.IGET_OBJECT && (it as com.android.tools.smali.dexlib2.iface
                    .instruction.ReferenceInstruction).reference.toString()
                    .endsWith(":Landroid/content/Context;")
            }
            if (read < 0) throw PatchException("Opening a post reads no context")
            val instruction = getInstruction<com.android.tools.smali.dexlib2.iface.instruction
                .TwoRegisterInstruction>(read)
            val field = (instruction as com.android.tools.smali.dexlib2.iface.instruction
                .ReferenceInstruction).reference.toString()
            addInstructions(read, """
                iget-object v${instruction.registerA}, v${instruction.registerB}, $field
                invoke-static { v${instruction.registerA} }, $EXTENSION_CLASS_DESCRIPTOR->opening(Landroid/content/Context;)V
            """)
        }

        // The band Sync's coordinator draws under the status bar, as it is colored and as it is
        // faded in with the header scrolling away. Both set the paints' opacity afresh.
        listOf(statusBandIsColoredFingerprint, statusBandIsFadedFingerprint).forEach {
            it.method.callBeforeEachReturn(
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$STATUS_METHOD",
            )
        }


        // A vote on a card, the moment it is tapped: Sync plays its flash first and votes
        // after, and the vote is shown at once instead.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/util/animation/recycler/helper/AnimationHelper;",
            name = "performAnimatedPostAction",
            parameters = listOf("Landroid/content/Context;", "Lxa/d;", "I", "Landroid/view/View;",
                "Landroid/widget/ImageButton;"),
            returnType = "V",
        ).method.addInstruction(0, "invoke-static { p4 }, $VOTES->tapped(Landroid/view/View;)V")

        // The same from the buttons that open under a row in List, Compact, and Smaller cards.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/viewholders/posts/compact/CompactHolder;",
            name = "onExpandedButtonPressed",
            parameters = listOf("Landroid/view/View;"),
            returnType = "V",
        ).method.addInstruction(0, "invoke-static { p1 }, $VOTES->tapped(Landroid/view/View;)V")



        // Material's spinner is colored through its two setters, named by the minifier: they
        // must be there, or a spinner would throw when it is given glass.
        listOf("s" to listOf("[I"), "u" to listOf("I")).forEach { (name, parameters) ->
            Fingerprint(
                definingClass = "Lcom/google/android/material/progressindicator/BaseProgressIndicator;",
                name = name,
                parameters = parameters,
                returnType = "V",
            ).method
        }

        // Before any window exists, so the first screen is watched too.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
        )
    }
}
