package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/navigation/NavigationPill;"

private const val WATCH_METHOD = "watch(Landroid/app/Application;)V"
private const val COMMENTS_METHOD = "commentsShown(Ljava/lang/Object;Landroid/view/View;)V"

private const val COMMENTS_FRAGMENT =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"
private const val VIEW_PAGER = "Landroidx/viewpager/widget/ViewPager;"
private const val PAGER_ADAPTER = "Landroidx/viewpager/widget/a;"
private const val POST_HOLDER = "Ltb/a;"
private const val FEED_CALLBACK = "Lya/a;"

/**
 * The prefix of every setting of the pill's. Not `sync_up_nav_`, which the bottom bar's group
 * claims, and which put the pill's rows on the bar's page.
 */
private const val KEY = "sync_up_pill"

private const val PREVIEW_CLASS = "app.morphe.extension.syncforreddit.ui.navigation.PillPreview"
private const val PREVIEW_LAYOUT = "sync_up_pill_preview"

private const val CATEGORY_TITLE = "Navigation pill"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

private val STYLES = listOf(
    "always" to "Always open",
    "button" to "One button that opens it",
)

private val DIRECTIONS = listOf(
    "vertical" to "Vertical",
    "horizontal" to "Horizontal",
)

/** The prefix of each button's own switch. */
private const val SHOW = "${KEY}_show_"

/**
 * Each button's switch, in the order the pill carries them. Where a button only appears in some
 * places, its summary says where, so a switch that is on and a button that is not there are not
 * read as a fault.
 */
private val BUTTONS = listOf(
    Triple("refresh", "Refresh" to
        "On feeds only. Goes to the top and loads the feed again", "false"),
    Triple("top", "Top" to "Goes to the first post, comment, or picture", "false"),
    Triple("previous", "Previous" to
        "Up a post or a comment, or back a picture. Hold it to go to the top", "true"),
    Triple("position", "Picture count" to
        "In an album only. Which picture is showing, such as 2 / 5", "true"),
    Triple("open", "Open" to
        "On feeds and in a post. Opens the post, or the post's picture, gallery, or video",
        "true"),
    Triple("next", "Next" to
        "Down a post or a comment, or on a picture. Hold it to go to the end of a post or an " +
            "album", "true"),
    Triple("end", "End" to
        "In a post or an album only. Goes to the last comment or picture", "false"),
    Triple("comments", "Comments" to
        "In the picture and video viewer only. Opens the post's comments", "true"),
    Triple("back", "Back" to "Everywhere but the main feed. Goes back, as the back gesture does",
        "true"),
)

private val OPACITIES = listOf(100, 90, 80, 70, 60, 50).map { "$it" to "$it%" }

/** Whose colors the pill wears: the style's choice, the floating button's, or Sync's theme. */
private val COLORS = listOf(
    "auto" to "Follow the style",
    "button" to "The floating button's",
    "theme" to "Sync's theme",
)

private val SIZES = listOf(
    "small" to "Small",
    "medium" to "Medium",
    "large" to "Large",
)

/**
 * The pill's rows, in a category of their own straight after Sync's Gestures on the General
 * screen, since Sync hides whole categories of that screen in tablet mode.
 */
private val navigationPillSettingsPatch = resourcePatch(
    description = "Adds the navigation pill's settings to General.",
) {
    execute {
        val switches = listOf(
            Triple(KEY, "Show the navigation pill" to
                "A pill you can drag anywhere that moves a post, a comment, or a picture at a " +
                "time, opens posts, and goes back", "false"),
            Triple("${KEY}_feeds", "On feeds" to "Up and down a post at a time", "true"),
            Triple("${KEY}_posts", "In a post" to
                "Up and down a comment at a time, following the comment navigation mode",
                "true"),
            Triple("${KEY}_albums", "In an album" to "Back and forward a picture at a time",
                "true"),
            Triple("${KEY}_fade", "Fade when not in use" to
                "Fades a few seconds after it was last touched", "true"),
            Triple("${KEY}_close", "Close when not in use" to
                "With the one-button style, closes a few seconds after it was last touched",
                "true"),
            Triple("${KEY}_frost", "Frosted glass" to
                "Blurs what is behind the pill. Android 17 QPR2 and later", "true"),
            Triple("${KEY}_snap", "Settle against the side" to
                "Moves to the nearer side of the screen when let go", "true"),
        )
        // A page of its own on the Sync Up screen, preview and all.
        GatheredSettings.gather(
            CATEGORY_TITLE,
            "A floating pill for getting around Sync",
            ours = listOf(KEY),
            asScreen = true,
            icon = "outline_expand_more_24",
        )
        // The buttons under a heading of their own on that page.
        GatheredSettings.gather(CATEGORY_TITLE, ours = listOf(SHOW), section = "Buttons")

        // The preview's row is a frame the preview fills in as it is drawn.
        get("res/layout/$PREVIEW_LAYOUT.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<FrameLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:layout_width=\"match_parent\"\n" +
                "    android:layout_height=\"wrap_content\" />\n",
        )

        document("res/xml/cat_general.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val gestures = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Gestures" }
                ?.parentNode as? Element
                ?: throw PatchException("No Gestures category to put the pill's settings after")

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", CATEGORY_TITLE)
                category.appendChild(header)
            }
            fun switch(
                key: String,
                title: String,
                summary: String,
                default: String,
                into: Element = category,
            ) {
                val row = document.createElement(CHECK_BOX)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", summary)
                row.setAttribute("android:defaultValue", default)
                into.appendChild(row)
            }
            fun list(key: String, title: String, default: String) {
                val row = document.createElement(LIST)
                row.setAttribute("android:key", key)
                row.setAttribute("android:title", title)
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${key}_entries")
                row.setAttribute("android:entryValues", "@array/${key}_values")
                row.setAttribute("android:defaultValue", default)
                category.appendChild(row)
            }
            // The pill as it is set up, above everything that sets it up.
            document.createElement(PREVIEW_CLASS).let { row ->
                row.setAttribute("android:key", "${KEY}_preview")
                row.setAttribute("android:layout", "@layout/$PREVIEW_LAYOUT")
                category.appendChild(row)
            }
            switches.first().let { (key, words, default) ->
                switch(key, words.first, words.second, default)
            }
            list("${KEY}_style", "Style", "always")
            list("${KEY}_size", "Size", "medium")
            list("${KEY}_direction", "Direction", "vertical")
            list("${KEY}_opacity", "Opacity", "100")
            list("${KEY}_colors", "Colors", "auto")
            switches.drop(1).forEach { (key, words, default) ->
                switch(key, words.first, words.second, default)
            }
            gestures.parentNode.insertBefore(category, gestures.nextSibling)

            // The buttons, in a category of their own beside it rather than inside it: Sync's
            // settings search reads one level of categories and no further.
            val buttons = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "$CATEGORY_TITLE buttons")
                buttons.appendChild(header)
            }
            BUTTONS.forEach { (name, words, default) ->
                switch("$SHOW$name", words.first, words.second, default, buttons)
            }
            category.parentNode.insertBefore(buttons, category.nextSibling)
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
            array("${KEY}_style_entries", STYLES.map { it.second })
            array("${KEY}_style_values", STYLES.map { it.first })
            array("${KEY}_direction_entries", DIRECTIONS.map { it.second })
            array("${KEY}_direction_values", DIRECTIONS.map { it.first })
            array("${KEY}_size_entries", SIZES.map { it.second })
            array("${KEY}_size_values", SIZES.map { it.first })
            array("${KEY}_opacity_entries", OPACITIES.map { it.second })
            array("${KEY}_opacity_values", OPACITIES.map { it.first })
            array("${KEY}_colors_entries", COLORS.map { it.second })
            array("${KEY}_colors_values", COLORS.map { it.first })
        }
    }
}

@Suppress("unused")
val navigationPillPatch = bytecodePatch(
    name = "Navigation pill",
    description = "Adds a setting under Settings > General for a floating pill that moves " +
            "through posts, comments, and pictures, opens posts, and goes back, so Sync can be " +
            "used from the pill alone. Off until turned on.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, navigationPillSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$COMMENTS_METHOD",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // The extension calls these through compile-only stubs, so a build where any has moved
        // fails here rather than with a NoSuchMethodError on a device.
        fun requirePublic(type: String, name: String, parameters: String, returns: String) {
            val found = classDefByOrNull(type)?.methods?.any {
                it.name == name && it.returnType == returns &&
                    it.parameterTypes.joinToString("") == parameters &&
                    it.accessFlags and AccessFlags.PUBLIC.value != 0
            } ?: false
            if (!found) throw PatchException("$type->$name($parameters)$returns is not there")
        }
        requirePublic(COMMENTS_FRAGMENT, "onNextClicked", "", "V")
        requirePublic(COMMENTS_FRAGMENT, "onPreviousClicked", "", "V")
        requirePublic(COMMENTS_FRAGMENT, "nextLongPressed", "", "Z")
        requirePublic(COMMENTS_FRAGMENT, "previousLongPressed", "", "Z")
        requirePublic(VIEW_PAGER, "t", "", "I")
        requirePublic(VIEW_PAGER, "q", "", PAGER_ADAPTER)
        requirePublic(VIEW_PAGER, "S", "IZ", "V")
        requirePublic(PAGER_ADAPTER, "c", "", "I")
        // Opening a row's post: the post it holds, and the feed's two callbacks for a tap.
        requirePublic(POST_HOLDER, "j", "", "Lxa/d;")
        requirePublic("Lxa/d;", "Y0", "", "I")
        requirePublic(FEED_CALLBACK, "k", "[Lr0/d;Lxa/d;", "V")
        requirePublic(FEED_CALLBACK, "v", "Lxa/d;", "V")
        // Opening the media of the post at the head of a thread.
        requirePublic(COMMENTS_FRAGMENT, "A3", "", "Lya/c;")
        requirePublic("Lya/c;", "e0", "", "Lxa/d;")
        requirePublic("Ly7/b;", "d", "Landroid/content/Context;[Lr0/d;Lxa/d;", "Z")
        // Read by reflection by its type, so it only has to be there.
        if (classDefByOrNull(POST_HOLDER)?.methods?.any {
                it.parameterTypes.isEmpty() && it.returnType == FEED_CALLBACK
            } != true
        ) {
            throw PatchException("$POST_HOLDER has no way to its feed's callback")
        }

        // Before any window exists, so the first screen opened is watched too.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
        )

        // A post's comments, as they are given their view: onViewCreated, at index 0, which
        // nothing branches over, with the fragment and the view it was handed.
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
