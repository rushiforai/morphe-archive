package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.tablet

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/tablet/PaneSplit;"

/** The horizontal layout Sync's tablet screen is, holding the first pane and the second. */
private const val TABLET_LAYOUT =
    "Lcom/laurencedawson/reddit_sync/ui/views/insetted/InsetTabletLinearLayout;"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

private const val KEY = "sync_up_panes_resize"
private const val RAIL_KEY = "sync_up_panes_rail_resize"
private const val SHOWN_KEY = "sync_up_panes_handles_shown"

/**
 * The switches, one per handle and one for whether they are drawn, in a category of their own after Sync's tablet options,
 * since a row inside one of
 * Sync's categories can be hidden with it.
 */
private val resizablePanesSettingsPatch = resourcePatch(
    description = "Adds the resizable panes settings to Settings > Tablet.",
) {
    execute {
        GatheredSettings.gather("Resizable panes", ours = listOf("sync_up_panes_"))

        document("res/xml/cat_tablet.xml").use { document ->
            val options = (0 until document.getElementsByTagName("PreferenceCategory").length)
                .map { document.getElementsByTagName("PreferenceCategory").item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "tablet_options" }
                ?: throw PatchException("No tablet options to add the setting after")

            val category = document.createElement("PreferenceCategory")
            category.setAttribute("android:key", "sync_up_panes")
            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Pane widths")
            category.appendChild(header)
            // The dual pane rows' own icon, which Sync still draws and so is a real drawing,
            // and which lines the rows' words up with theirs.
            val icon = (0 until options.getElementsByTagName(CHECK_BOX).length)
                .map { options.getElementsByTagName(CHECK_BOX).item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "tablet_dual_pane_landscape" }
                ?.getAttribute("android:icon")
                ?.takeIf { it.isNotEmpty() }
            listOf(
                Triple(
                    KEY,
                    "Drag to resize the panes",
                    "Drag the dots between the two panes to make one wider. Double-tap them to " +
                        "even the panes out.",
                ),
                Triple(
                    RAIL_KEY,
                    "Drag to widen the side bar",
                    "Drag the dots beside the side bar to show each button's name. Double-tap " +
                        "them to narrow it again.",
                ),
                Triple(
                    SHOWN_KEY,
                    "Show the handles",
                    "Draws the dots and a gap beside each handle. Turned off, the panes look as " +
                        "Sync draws them, and the dots show only while you drag.",
                ),
            ).forEach { (key, title, summary) ->
                val row = document.createElement(CHECK_BOX)
                mapOf(
                    "android:key" to key,
                    "android:title" to title,
                    "android:summary" to summary,
                    "android:defaultValue" to "true",
                ).forEach { (name, value) -> row.setAttribute(name, value) }
                icon?.let { row.setAttribute("android:icon", it) }
                category.appendChild(row)
            }
            options.parentNode.insertBefore(category, options.nextSibling)
        }
    }
}

@Suppress("unused")
val resizablePanesPatch = bytecodePatch(
    name = "Resizable panes",
    description = "Adds handles in tablet mode that drag to resize the two panes and to widen " +
        "the side bar, which then shows each button's name.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, resizablePanesSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->watch(Landroid/view/View;)V")

        Fingerprint(
            definingClass = TABLET_LAYOUT,
            name = "<init>",
            parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
        ).method.apply {
            // Straight after the superclass's constructor, which every path runs: the return
            // is jumped to from the middle where Advanced insets is off, and a call put in
            // front of it is jumped over with it.
            val after = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT } + 1
            if (after <= 0) throw PatchException("The tablet layout's constructor calls no super")
            addInstructions(
                after,
                "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->watch(Landroid/view/View;)V",
            )
        }
    }
}
