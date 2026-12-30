package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.expressive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.Styles
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.STYLE_XML
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.styleHooksPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.stylePagePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val LOOK = "Lapp/morphe/extension/syncforreddit/ui/expressive/ExpressiveLook;"
private const val SCREEN = "Lapp/morphe/extension/syncforreddit/ui/expressive/ExpressiveScreen;"
private const val EDITOR = "Lapp/morphe/extension/syncforreddit/ui/expressive/ActionsEditor;"
private const val SHEETS = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/"
private const val POPUP = "Lm/e;"
private const val SHEETS_STYLE = "Lapp/morphe/extension/syncforreddit/ui/expressive/ExpressiveSheets;"

private const val KEY = "sync_up_expressive"
private const val DROPDOWNS = "sync_up_menus_dropdowns"
private const val SCREEN_ID = "8603"
private const val SCREEN_REFERENCE = "SYNC_UP_EXPRESSIVE"
private const val SCREEN_XML = "cat_sync_up_expressive"
private const val TITLE = "Expressive"
private const val ICON = "outline_color_lens_24"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"
private const val HEADER = "com.laurencedawson.reddit_sync.ui.preferences.HeaderPreference"

private sealed class Row(val key: String, val title: String)
private class Switch(key: String, title: String, val summary: String, val default: Boolean) :
    Row(key, title)
private class Choice(key: String, title: String, val choices: List<Pair<String, String>>,
    val default: String) : Row(key, title)

/** Every choice, matching what `ExpressiveConfig` reads. */
private val PAGE = listOf(
    "The style's choices" to listOf(
        Switch("${KEY}_locks", "Use the style's choices",
            "Google Sans, Material Symbols icons, a floating bar round at both ends, and " +
                "menus as dropdowns, whatever their own settings say. " +
                "Turn off to use your own", true),
    ),
    "What is Expressive" to listOf(
        Switch("${KEY}_colors", "Material colors",
            "Material's tonal surfaces for every color left on Auto in Theme management. Turned " +
                "off, those colors are Sync's own", true),
        Switch("${KEY}_app_bars", "Status bar and navigation bar",
            "The strip under the status bar, and the navigation bar, in the page's surface " +
                "colors rather than Sync's gray", true),
        Switch("${KEY}_bar", "Bottom bar and side bar",
            "A shorter bottom bar, the side bar at Material's sizes, and the floating bar as a " +
                "floating toolbar", true),
        Switch("${KEY}_fab", "Floating button",
            "Material's sizes, corners, and colors for the floating button", true),
        Switch("${KEY}_fab_menu", "Floating button menu",
            "More actions on the floating button as labeled buttons stacked above it", true),
        Switch("${KEY}_fab_menu_on_tap", "Menu opens on tap",
            "The floating button shows a plus and opens its menu when tapped, with what the " +
                "button did as the item nearest it. Turned off, the menu is always open and the " +
                "button keeps its own action. Needs Floating button menu", true),
        Switch("${KEY}_press", "Buttons change shape when pressed",
            "Buttons in the header, under posts, and in the viewer squeeze as they are pressed",
            true),
        Switch("${KEY}_votes", "Votes as a button group",
            "The up and down arrows joined, rounding where a vote is cast", true),
        Switch("${KEY}_sheets", "Menus and sheets",
            "Sheets rounded at the top, their rows as groups with the chosen one a pill, and " +
            "the search panel's results as groups", true),
        Switch("${KEY}_actions_editor", "Editing actions",
            "The three dots on More actions open every action with a switch, and a handle to " +
                "drag the shown ones into order", true),
        Switch("${KEY}_dialogs", "Dialogs", "Rounded dialogs on Material's container color", true),
        Switch("${KEY}_comments", "Comments", "Each thread as a group of rows, as the settings " +
            "are, and a comment's actions as a connected group of buttons", true),
        Switch("${KEY}_stepped_replies", "Stepped replies",
            "Each reply's row starts further in than the comment it answers, in place of Sync's " +
                "lines down the side. Needs Comments", true),
        Switch("${KEY}_joined_replies", "Join replies",
            "A thread's comments as one block with a fine line between each, rather than " +
                "apart. Needs Comments", false),
        Switch("${KEY}_inbox", "Inbox", "Each message as a rounded card", true),
        Switch("${KEY}_writing", "Writing a post", "The title and text, the subreddit, and the " +
            "switches as groups, and the formatting buttons as a floating toolbar", true),
        Switch("${KEY}_settings", "Settings as groups",
            "Each category of a settings page as a group of rows, as in Android 16, under a " +
                "toolbar in the container color", true),
        Switch("${KEY}_loading", "Loading indicator",
            "A shape that morphs as it turns, in place of the spinner", true),
        Switch("${KEY}_type", "Emphasized type",
            "Settings and sheet headings, and a feed's large title, a weight heavier", true),
        Switch("${KEY}_panes", "Pane handle",
            "The handle between two panes as a bar that grows as it is held", true),
    ),
    "Views" to listOf(
        Switch("${KEY}_view_list", "List", "Each post a rounded row on the container, its " +
            "thumbnail cut to the row's corners", true),
        Switch("${KEY}_view_compact", "Compact", "Each post a rounded row on the container, " +
            "its thumbnail rounded", true),
        Switch("${KEY}_view_smaller_cards", "Smaller cards", "Each post a rounded card with " +
            "its thumbnail rounded inside it", true),
        Switch("${KEY}_view_small_cards", "Small cards", "Rounded cards, the thumbnail rounded " +
            "inside, and Material's controls under each post", true),
        Switch("${KEY}_view_cards", "Cards", "Rounded cards, the picture inset, and under it " +
            "the votes as a group, the comments, and save with a menu", true),
        Switch("${KEY}_view_slides", "Slides", "Material's controls under each post: the " +
            "votes as a group, the comments as a pill, and save with a menu", true),
        Switch("${KEY}_round_slides", "Rounded slides", "Each slide a rounded card set in " +
            "from the edges. Needs Slides", true),
        Switch("${KEY}_thread_post", "The post in a thread", "The post at the top of a " +
            "thread with the same controls as the feed's", true),
    ),
    "Colors and sizes" to listOf(
        Choice("${KEY}_toolbar", "Floating bar colors", listOf(
            "standard" to "Standard: the surface", "vibrant" to "Vibrant: the accent"), "standard"),
        Choice("${KEY}_fab_color", "Floating button color", listOf(
            "primary" to "Primary", "secondary" to "Secondary", "tertiary" to "Tertiary"),
            "primary"),
        Choice("${KEY}_fab_size", "Floating button size, when not beside the floating bar", listOf(
            "standard" to "Standard", "medium" to "Medium"), "standard"),
        Choice("${KEY}_matching", "Controls alike in every view", listOf(
            "all" to "Icons, colors, and type", "icons" to "Icons only",
            "off" to "Off: each view as Sync draws it"), "all"),
    ),
    "More" to listOf(
        Switch("${KEY}_wide_items", "Labels beside icons on wide screens",
            "On a screen 600dp wide or more, each bottom bar label sits beside its icon. Needs " +
                "Bottom bar and side bar", true),
        Switch("${KEY}_split_sort", "Sort as a split button",
            "The sort chip split into the sort and a menu button", true),
        Switch("${KEY}_wavy", "Wavy progress",
            "A download's progress, and a page's loading bar, as a wavy line. Needs Loading " +
                "indicator",
            true),
        Switch("${KEY}_viewer", "Viewer controls",
            "The video's position as Material's slider, and its buttons as icon buttons", true),
        Switch("${KEY}_wavy_seek", "Wavy video position",
            "The part of the video played as a wave that moves as it plays. Needs Viewer " +
                "controls", false),
        Switch("${KEY}_round_banner", "Rounded banner",
            "A subreddit's banner set in from the edges with rounded ends", true),
        Switch("${KEY}_shapes", "Shaped icons",
            "Subreddit icons and avatars in Material's cookie shape. Android 13 and later", true),
    ),
)

/** The style's value on the Style page, its row there, and its own page. */
private val expressiveLookSettingsPatch = resourcePatch(
    description = "Adds the Expressive style to the Style page, and its page of choices.",
) {
    dependsOn(stylePagePatch)

    execute {
        Styles.add(Styles.Style(
            "expressive", TITLE,
            "Which parts take Material 3 Expressive's shapes, sizes, and colors",
            SCREEN_REFERENCE, listOf("res/xml/$SCREEN_XML.xml"), 2,
        ))
        GatheredSettings.searchOn(SCREEN_XML, TITLE, ICON, reference = SCREEN_REFERENCE)

        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", SCREEN_REFERENCE)
            id.appendChild(document.createTextNode(SCREEN_ID))
            resources.appendChild(id)
        }

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            PAGE.flatMap { it.second }.filterIsInstance<Choice>().forEach { row ->
                listOf("_entries" to row.choices.map { it.second },
                    "_values" to row.choices.map { it.first }).forEach { (end, items) ->
                    val array = document.createElement("string-array")
                    array.setAttribute("name", row.key + end)
                    items.forEach {
                        val item = document.createElement("item")
                        item.appendChild(document.createTextNode(it))
                        array.appendChild(item)
                    }
                    resources.appendChild(array)
                }
            }
        }

        // Menus as dropdowns, on the Style page rather than this one: it is read in every
        // style, and Expressive holds it on through its locks (issue #84). Its own category,
        // after the style's.
        document("res/xml/$STYLE_XML.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as Element
            val categories = document.getElementsByTagName("PreferenceCategory")
            if (categories.length == 0) {
                throw PatchException("The Style page has no category to add the menus after")
            }
            val first = categories.item(0) as Element
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Menus")
                category.appendChild(header)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", DROPDOWNS)
                row.setAttribute("android:title", "Menus as dropdowns")
                row.setAttribute(
                    "android:summary",
                    "Every menu drops down from the button pressed rather than rising as a " +
                        "sheet: the sorts, Change view, a post's or a comment's menu, the inbox " +
                        "filter, the flair list, and the rest",
                )
                row.setAttribute("android:defaultValue", "false")
                category.appendChild(row)
            }
            screen.insertBefore(category, first.nextSibling)
        }

        // Built line by line: an indented template is trimmed after what goes into it.
        get("res/xml/$SCREEN_XML.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                "    <$HEADER app:title=\"$TITLE\" />\n" +
                "</PreferenceScreen>\n",
        )
        document("res/xml/$SCREEN_XML.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as Element
            PAGE.forEach { (heading, rows) ->
                val category = document.createElement("PreferenceCategory")
                document.createElement(CATEGORY_HEADER).let { header ->
                    header.setAttribute("app:categoryTitle", heading)
                    category.appendChild(header)
                }
                rows.forEach { row ->
                    val element = when (row) {
                        is Switch -> document.createElement(CHECK_BOX).apply {
                            setAttribute("android:summary", row.summary)
                            setAttribute("android:defaultValue", row.default.toString())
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
                    category.appendChild(element)
                }
                screen.appendChild(category)
            }
        }
    }
}

@Suppress("unused")
val expressiveLookPatch = bytecodePatch(
    name = "Expressive look",
    description = "Adds an Expressive style under Settings > Style: Sync's own look with " +
            "Material 3 Expressive's shapes, sizes, colors, and motion, each part of which can " +
            "be turned off. Off until chosen.",
    default = true,
) {
    category("6. Styles")

    // The Style page, and the hooks every style dresses Sync's sheets, dialogs, floating button,
    // and votes through.
    dependsOn(sharedExtensionPatch, expressiveLookSettingsPatch, styleHooksPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$LOOK->watch(Landroid/app/Application;)V",
            "$SCREEN->screenFor(I)Lpa/d;",
            "$SCREEN->titleFor(I)Ljava/lang/String;",
        )
        classDefByOrNull(SCREEN)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
            ?: throw PatchException("$SCREEN is not public, so it cannot be built")
        answerTheScreenLookupWith(SCREEN)

        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $LOOK->watch(Landroid/app/Application;)V",
        )

        // More actions' three-dot menu, on the feed's sheet and a thread's: the pop-up's show()
        // is handed to the editor, which shows its own sheet or, where the style is off, the
        // pop-up as before. Sync's menu and its listener are built exactly as they were.
        requireExtensionMethods("$EDITOR->feed($POPUP)V", "$EDITOR->thread($POPUP)V")
        classDefByOrNull(EDITOR)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
            ?: throw PatchException("$EDITOR is not public, so it cannot be called")
        listOf("ActionsBottomSheetFragment" to "feed",
            "CommentActionsBottomSheetFragment" to "thread").forEach { (sheet, entry) ->
            val method = Fingerprint(
                definingClass = "$SHEETS$sheet;",
                name = "showMore",
                parameters = listOf("Landroid/view/View;"),
                returnType = "V",
            ).method
            val shows = method.implementation!!.instructions.withIndex().filter { (_, it) ->
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() == "$POPUP->e()V"
            }
            if (shows.size != 1) {
                throw PatchException("$sheet.showMore shows its menu ${shows.size} times, not once")
            }
            val (at, show) = shows.single()
            val popup = (show as FiveRegisterInstruction).registerC
            method.replaceInstruction(at, "invoke-static { v$popup }, $EDITOR->$entry($POPUP)V")
        }

        // A sheet dropping from the top is given a window animation sliding it down from above,
        // in the sheet base's onActivityCreated. Where a dropdown stands in for the sheet, the
        // style answers it with none, or the window carries the dropdown down as it opens.
        requireExtensionMethods("$SHEETS_STYLE->windowAnimation(Ljava/lang/Object;I)I")
        val slides = Fingerprint(
            definingClass = "Ls9/f;",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
            custom = { method, _ ->
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.IPUT && (it as ReferenceInstruction).reference.toString()
                        .endsWith("->windowAnimations:I")
                } == true
            },
        ).method
        val put = slides.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.IPUT && (it as ReferenceInstruction).reference.toString()
                .endsWith("->windowAnimations:I")
        }
        val value = (slides.implementation!!.instructions[put] as TwoRegisterInstruction).registerA
        slides.addInstructions(
            put,
            """
                invoke-static { p0, v$value }, $SHEETS_STYLE->windowAnimation(Ljava/lang/Object;I)I
                move-result v$value
            """,
        )
    }
}
