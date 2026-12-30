package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.nav

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.onboarding.OnboardingOptions
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.callBeforeEachReturn
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.fabIsColoredFingerprint
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/nav/FloatingBar;"

private const val DRESS_METHOD = "dress(Landroid/view/View;)V"

private const val RAIL_METHOD = "dressRail(Landroid/view/View;)V"

/**
 * The prefix of every setting of this patch's. Not `sync_up_nav_`, which the bar's items claim
 * and listen to, so that turning glass on does not lay the buttons out again.
 */
private const val KEY = "sync_up_bar"

private const val CATEGORY_TITLE = "Bar style"

/** The category the bar's own buttons are given, which this one goes after where it is there. */
private const val BUTTONS_TITLE = "Navigation buttons"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

/** Matches the extension. */
private val GLASSES = listOf(
    "off" to "Solid",
    "clear" to "See-through",
    "frosted" to "Frosted (Android 17 QPR2 and later)",
)

/**
 * The rows, in a category of their own after Sync's Bottom navigation one and after the bar's
 * buttons where those are there, since Sync hides whole categories of that screen in tablet mode.
 */
private val floatingBarSettingsPatch = resourcePatch(
    description = "Adds the floating bar's settings to General.",
) {
    execute {
        GatheredSettings.gather(
            "Navigation bar",
            "What the bar along the bottom shows",
            ours = listOf(KEY),
            icon = "outline_menu_24",
            section = CATEGORY_TITLE,
        )

        document("res/xml/cat_general.xml").use { document ->
            val categories = document.getElementsByTagName("PreferenceCategory")
            var above = (0 until categories.length)
                .map { categories.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "bottom" }
                ?: throw PatchException("No Bottom navigation category to put the rows after")
            // Past the bar's own buttons, whichever of the two patches ran first.
            while (true) {
                var next = above.nextSibling
                while (next != null && next !is Element) next = next.nextSibling
                val titled = (next as? Element)?.getElementsByTagName(CATEGORY_HEADER)?.item(0)
                    as? Element
                if (titled?.getAttribute("app:categoryTitle") != BUTTONS_TITLE) break
                above = next
            }

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", CATEGORY_TITLE)
                category.appendChild(header)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", "${KEY}_floating")
                row.setAttribute("android:title", "Floating bar")
                row.setAttribute(
                    "android:summary",
                    "Draws the bottom bar as a rounded bar floating over the feed",
                )
                row.setAttribute("android:defaultValue", "false")
                category.appendChild(row)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", "${KEY}_glass")
                row.setAttribute("android:title", "Floating bar background")
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${KEY}_glass_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_glass_values")
                row.setAttribute("android:defaultValue", "off")
                category.appendChild(row)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", "${KEY}_shape")
                row.setAttribute("android:title", "Floating bar shape")
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${KEY}_shape_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_shape_values")
                row.setAttribute("android:defaultValue", "pill")
                row.setAttribute("android:dependency", "${KEY}_floating")
                category.appendChild(row)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", "${KEY}_size")
                row.setAttribute("android:title", "Floating bar size")
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${KEY}_size_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_size_values")
                row.setAttribute("android:defaultValue", "regular")
                row.setAttribute("android:dependency", "${KEY}_floating")
                category.appendChild(row)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", "${KEY}_beside")
                row.setAttribute("android:title", "Floating button with the bar")
                row.setAttribute(
                    "android:summary",
                    "Draws Sync's floating button as part of the floating bar, in its color " +
                        "and glass, where chosen below",
                )
                row.setAttribute("android:defaultValue", "true")
                row.setAttribute("android:dependency", "${KEY}_floating")
                category.appendChild(row)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", "${KEY}_button_size")
                row.setAttribute("android:title", "Size of the button beside the bar")
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${KEY}_button_size_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_button_size_values")
                row.setAttribute("android:defaultValue", "bar")
                row.setAttribute("android:dependency", "${KEY}_beside")
                category.appendChild(row)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", "${KEY}_button")
                row.setAttribute("android:title", "Where the floating button sits")
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${KEY}_button_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_button_values")
                row.setAttribute("android:defaultValue", "beside")
                row.setAttribute("android:dependency", "${KEY}_beside")
                category.appendChild(row)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", "${KEY}_button_rail")
                row.setAttribute("android:title", "Floating button in the side bar")
                row.setAttribute(
                    "android:summary",
                    "In tablet mode, puts the floating button at the top of the side bar",
                )
                row.setAttribute("android:defaultValue", "true")
                row.setAttribute("android:dependency", "${KEY}_beside")
                category.appendChild(row)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", "${KEY}_button_rail_order")
                row.setAttribute("android:title", "Floating button's place in the side bar")
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${KEY}_button_rail_order_entries")
                row.setAttribute("android:entryValues", "@array/${KEY}_button_rail_order_values")
                row.setAttribute("android:defaultValue", "same")
                row.setAttribute("android:dependency", "${KEY}_button_rail")
                category.appendChild(row)
            }
            above.parentNode.insertBefore(category, above.nextSibling)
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
            array("${KEY}_shape_entries", listOf("Pill", "Rounded"))
            array("${KEY}_size_entries", listOf("Regular", "Smaller", "Smallest"))
            array("${KEY}_size_values", listOf("regular", "smaller", "smallest"))
            array("${KEY}_button_size_entries",
                listOf("Same as the bar", "Regular", "Smaller", "Smallest"))
            array("${KEY}_button_size_values", listOf("bar", "regular", "smaller", "smallest"))
            array("${KEY}_button_entries",
                listOf("Beside the bar", "Joined to the bar", "Above the bar"))
            array("${KEY}_button_values", listOf("beside", "joined", "above"))
            array("${KEY}_button_rail_order_entries",
                listOf("Same as the floating button", "Reversed"))
            array("${KEY}_button_rail_order_values", listOf("same", "reversed"))
            array("${KEY}_shape_values", listOf("pill", "rounded"))
            array("${KEY}_glass_entries", GLASSES.map { it.second })
            array("${KEY}_glass_values", GLASSES.map { it.first })
        }
    }
}

@Suppress("unused")
val floatingBarPatch = bytecodePatch(
    name = "Floating bottom bar",
    description = "Adds settings under Settings > General to draw the bottom bar as a rounded " +
            "bar floating over the feed, and to put see-through or frosted glass behind the " +
            "bar and the floating button. Off until turned on.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, floatingBarSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // The onboarding's Navigation type page offers it where it is here.
        OnboardingOptions.floatingBar = true

        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$DRESS_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$RAIL_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->alone(Landroid/view/View;)V",
        )

        // Every floating button as Sync paints it, so one on a screen with no bar, such as the
        // inbox, is round and glass as the one beside the bar is.
        fabIsColoredFingerprint.method.callBeforeEachReturn(
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->alone(Landroid/view/View;)V",
        )

        // At the end of the method that paints the bar, which runs as it is built and again
        // whenever the theme or the settings change. Its single return is reached by every path.
        // The same, on the rail tablet mode draws down the side instead.
        railDressesItselfFingerprint.method.apply {
            addInstruction(
                instructions.lastIndex,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$RAIL_METHOD",
            )
        }

        bottomBarDressesItselfFingerprint.method.apply {
            addInstruction(
                instructions.lastIndex,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$DRESS_METHOD",
            )
        }
    }
}
