package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/navigation/CommentBar;"

private const val DRESS_METHOD = "dress(Landroid/widget/LinearLayout;)V"
private const val COMMENTS_METHOD = "commentsShown(Ljava/lang/Object;Landroid/view/View;)V"
private const val ANIMATE_IN_METHOD = "animateIn(Landroid/widget/LinearLayout;)Z"

private const val BAR = "Lcom/laurencedawson/reddit_sync/ui/views/comments/CommentsNavigationView;"
private const val COMMENTS_FRAGMENT =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"

/** The prefix of every setting of the bar's. */
private const val KEY = "sync_up_comment_bar"

private const val CATEGORY_TITLE = "Navigation bar style"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val ROW =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

private val SHAPES = listOf(
    "pieces" to "Separate pieces, as Sync draws it",
    "pill" to "One pill",
)

private val DIRECTIONS = listOf(
    "horizontal" to "Horizontal",
    "vertical" to "Vertical",
)

private val SIZES = listOf(
    "smaller" to "Smaller",
    "regular" to "Regular",
    "larger" to "Larger, as thick as the floating button",
)

private val ENTRANCES = listOf(
    "rise" to "Fade and rise",
    "button" to "Grow from the floating button",
)

private val COLORS = listOf(
    "auto" to "Follow the style",
    "button" to "The floating button's",
    "theme" to "Sync's theme",
)

/** Each button's switch: its name, its words, and whether it starts on. */
private val BUTTONS = listOf(
    Triple("top", "Top" to "Goes to the top of the thread", "false"),
    Triple("collapse", "Collapse" to "Collapses the comment at the top of the screen", "true"),
    Triple("previous", "Previous" to "The previous comment in the navigation mode", "true"),
    Triple("mode", "Navigation mode" to "Chooses which comments the arrows move between", "true"),
    Triple("next", "Next" to "The next comment in the navigation mode", "true"),
    Triple("sort", "Sort" to "Chooses how the comments are sorted", "false"),
    Triple("refresh", "Refresh" to "Loads the thread again", "false"),
    Triple("reply", "Reply" to "Replies to the post", "true"),
)

/**
 * The bar's rows, in two categories of their own straight after Sync's Navigation on the
 * Comments screen: Sync's settings search reads one level of categories and no further.
 */
private val commentBarSettingsPatch = resourcePatch(
    description = "Adds the comment navigation bar's settings to Comments.",
) {
    execute {
        GatheredSettings.gather(
            "Comment navigation bar",
            "Which buttons the bar along the foot of a thread shows, and how it looks",
            ours = listOf(KEY),
            theirs = listOf("md2_comment_nav_bar", "md2_comment_nav_bar_hide",
                "comment_navigation_position"),
            asScreen = true,
            icon = "outline_forum_24",
        )

        document("res/xml/cat_comments.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val navigation = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Navigation" }
                ?.parentNode as? Element
                ?: throw PatchException("No Navigation category on the Comments screen")

            fun category(title: String): Element {
                val category = document.createElement("PreferenceCategory")
                document.createElement(CATEGORY_HEADER).let { header ->
                    header.setAttribute("app:categoryTitle", title)
                    category.appendChild(header)
                }
                return category
            }
            fun list(into: Element, key: String, title: String, default: String) {
                val row = document.createElement(LIST)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${key}_entries")
                row.setAttribute("android:entryValues", "@array/${key}_values")
                row.setAttribute("android:defaultValue", default)
                into.appendChild(row)
            }

            val style = category(CATEGORY_TITLE)
            list(style, "${KEY}_shape", "Shape", "pieces")
            list(style, "${KEY}_direction", "Direction", "horizontal")
            list(style, "${KEY}_size", "Size", "regular")
            list(style, "${KEY}_colors", "Colors", "auto")
            list(style, "${KEY}_entrance", "Coming in", "rise")
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", "${KEY}_separators")
                row.setAttribute("android:title", "Separate the buttons")
                row.setAttribute("android:summary", "Draws a line between them in one pill")
                row.setAttribute("android:defaultValue", "false")
                style.appendChild(row)
            }
            navigation.parentNode.insertBefore(style, navigation.nextSibling)

            val buttons = category("Navigation bar buttons")
            document.createElement(ROW).let { row ->
                row.setAttribute("android:key", "${KEY}_order")
                row.setAttribute("android:title", "Button order")
                row.setAttribute("android:summary",
                    "Drag the buttons into the order they stand in, left to right or top to " +
                        "bottom as the bar runs")
                buttons.appendChild(row)
            }
            BUTTONS.forEach { (name, words, default) ->
                val row = document.createElement(CHECK_BOX)
                row.setAttribute("android:key", "${KEY}_show_$name")
                row.setAttribute("android:title", words.first)
                row.setAttribute("android:summary", words.second)
                row.setAttribute("android:defaultValue", default)
                buttons.appendChild(row)
            }
            style.parentNode.insertBefore(buttons, style.nextSibling)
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
            for ((name, choices) in listOf("shape" to SHAPES, "direction" to DIRECTIONS,
                    "size" to SIZES, "colors" to COLORS, "entrance" to ENTRANCES)) {
                array("${KEY}_${name}_entries", choices.map { it.second })
                array("${KEY}_${name}_values", choices.map { it.first })
            }
        }
    }
}

@Suppress("unused")
val commentBarPatch = bytecodePatch(
    name = "Customize the comment navigation bar",
    description = "Adds settings under Settings > Comments for Sync's navigation bar along the " +
            "foot of a thread: which buttons it shows, Top, Sort, and Refresh among them, one " +
            "pill or separate pieces, their order, lines between the buttons, horizontal or " +
            "vertical, its size, and its colors. The bar comes in whole as a thread opens.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, commentBarSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$DRESS_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$COMMENTS_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$ANIMATE_IN_METHOD",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // The extension calls these through compile-only stubs.
        fun requirePublic(type: String, name: String, parameters: String, returns: String) {
            val found = classDefByOrNull(type)?.methods?.any {
                it.name == name && it.returnType == returns &&
                    it.parameterTypes.joinToString("") == parameters &&
                    it.accessFlags and AccessFlags.PUBLIC.value != 0
            } ?: false
            if (!found) throw PatchException("$type->$name($parameters)$returns is not there")
        }
        requirePublic(BAR, "e", "", "V")
        requirePublic(COMMENTS_FRAGMENT, "previousLongPressed", "", "Z")

        // Where Sync colors the bar, as it is built and when its theme changes: at its one
        // return, once everything it sets is set.
        val color = mutableClassDefBy(BAR).methods.singleOrNull {
            it.name == "e" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("The comment navigation bar has no e()")
        val returns = color.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returns.size != 1) throw PatchException("The bar's e() has ${returns.size} returns")
        color.addInstructions(
            returns.single(),
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$DRESS_METHOD",
        )

        // Sync's entrance, which grows each piece from nothing and slides the arrows in: in one
        // pill only Reply could be seen popping. The whole bar comes in together instead. Found
        // by the words Sync logs as it starts; at index 0, where nothing branches over it.
        val animateIn = mutableClassDefBy(BAR).methods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.instructions.any {
                    it.opcode == Opcode.CONST_STRING &&
                        it.getReference<StringReference>()?.string == "ANIMATE IN"
                }
        } ?: throw PatchException("The comment navigation bar has no entrance")
        animateIn.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$ANIMATE_IN_METHOD
                move-result v0
                if-eqz v0, :sync_up_sync_entrance
                return-void
                :sync_up_sync_entrance
                nop
            """,
        )

        // The order's row, wired as any settings screen finishes loading its rows.
        Fingerprint(
            definingClass = "Lpa/d;",
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->settle(Lpa/d;)V",
            )
        }

        // A thread as it is given its view, for Top and Refresh to find their thread by.
        mutableClassDefBy(COMMENTS_FRAGMENT).methods.singleOrNull {
            it.name == "o2" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } ==
                listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        }?.addInstructions(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$COMMENTS_METHOD",
        ) ?: throw PatchException("The comments have no onViewCreated")
    }
}
