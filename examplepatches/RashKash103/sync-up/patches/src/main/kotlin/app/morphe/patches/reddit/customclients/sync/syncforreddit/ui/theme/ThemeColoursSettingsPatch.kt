package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Element

/** Sync's own colour row, which its highlight and text colours already are. */
private const val COLOUR_ROW =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.monet.MonetDarkColorOverridePreference"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

/**
 * The rows, in the order they are drawn after Sync's own three, as the part of the theme each
 * sets, its title, and its icon. The part is the name `ThemeColours.ROLES` keeps it under.
 *
 * Every icon is a 24dp vector tinted from the theme, like those on Sync's own colour rows: many
 * of the app's icons are stubs the shrinker left behind, and some carry a literal black fill
 * that disappears in dark mode.
 */
private val ROWS = listOf(
    Triple("links", "Link color", "outline_link_24"),
    Triple("background", "Background color", "outline_photo_size_select_actual_24"),
    Triple("cards", "Card color", "outline_view_agenda_24"),
    Triple("chips", "Chip and text box color", "outline_label_24"),
    Triple("chip_icons", "Chip and button icon color", "format_paint"),
    Triple("bars", "Toolbar and bottom bar color", "outline_tab_24"),
    Triple("selected", "Selected tab color", "outline_check_circle_24"),
    // Two panes only. Each is the bar colour, or Sync's own shadow, until one is chosen.
    Triple("rail", "Navigation rail color", "outline_menu_open_24"),
    Triple("divider", "Pane divider color", "outline_tablet_24"),
    // Sync's callout colors until one is chosen, since that is what the pill draws in.
    Triple("pill", "Navigation pill color", "outline_explore_24"),
    Triple("pill_icons", "Navigation pill icon color", "outline_more_vert_24"),
)

/** Theme management's own file, which the preview and its buttons are in. */
private const val THEME_MANAGEMENT = "res/xml/cat_monet_advanced.xml"

/** The layout of the preview row, where the pane buttons go. */
private const val PREVIEW_ROW = "res/layout/preference_theme_preview.xml"

/** Sync's own button, the one its Automatic and Manual selection pair are. */
private const val PREVIEW_BUTTON =
    "com.laurencedawson.reddit_sync.ui.views.monet.buttons.MonetContentBackgroundButton"

/**
 * Puts the rows on Sync's own Theme management screen, after the colours Sync already offers in
 * *Dark tweaks* and *Light tweaks*, puts a One pane and Two panes pair under its preview, and
 * leads to the whole screen from the Sync Up screen.
 */
internal val themeColoursSettingsPatch = resourcePatch(
    description = "Adds the theme color rows to Theme management.",
) {
    execute {
        // **The whole of Theme management, not a copy of its rows.** A page of copied rows had
        // no preview, no Share theme or Load theme, and no Reset, so the Sync Up screen leads to
        // Sync's own screen instead. Naming its file keeps its rows from being copied as well.
        GatheredSettings.page(
            "Theme management",
            "Background, card, bar, pill, text, and link colors for dark and light mode",
            "outline_color_lens_24",
            reference = "MONET_ADVANCED",
            files = listOf(THEME_MANAGEMENT),
        )

        // A One pane and Two panes pair under the preview, copied from Sync's own Automatic and
        // Manual selection pair so they look and behave alike. `PanePreview` binds them.
        document(PREVIEW_ROW).use { document ->
            val buttons = document.getElementsByTagName(PREVIEW_BUTTON)
            val pair = (0 until buttons.length).map { buttons.item(it) as Element }
            if (pair.size != 2) {
                throw PatchException("Theme management's preview has ${pair.size} buttons, not 2")
            }
            val row = pair.first().parentNode as Element
            val copy = row.cloneNode(true) as Element
            val copied = copy.getElementsByTagName(PREVIEW_BUTTON)
            listOf(
                "sync_up_preview_one_pane" to "One pane",
                "sync_up_preview_two_panes" to "Two panes",
            ).forEachIndexed { at, (id, words) ->
                val button = copied.item(at) as Element
                button.setAttribute("android:id", "@+id/$id")
                button.setAttribute("android:text", words)
            }
            // The same gap Sync leaves between the preview and its own pair.
            val gap = row.previousSibling.let { var each = it
                while (each != null && each !is Element) each = each.previousSibling
                each as? Element
            } ?: throw PatchException("Theme management's preview has no gap above its buttons")
            val next = row.nextSibling
            row.parentNode.insertBefore(gap.cloneNode(true), next)
            row.parentNode.insertBefore(copy, next)
        }

        // The line between the panes is a bare view with a shadow drawn on it, so it is given an
        // id to be found by and coloured.
        document("res/layout/activity_main_tablet.xml").use { document ->
            val views = document.getElementsByTagName("View")
            val line = (0 until views.length).map { views.item(it) as Element }
                .singleOrNull { it.getAttribute("android:background") == "@drawable/shadow_vertical" }
                ?: throw PatchException("The tablet layout has no line between its panes")
            line.setAttribute("android:id", "@+id/sync_up_pane_divider")
        }

        val icons = ROWS.associate { (_, _, icon) -> icon to drawableNamed(icon) }

        document(THEME_MANAGEMENT).use { document ->
            listOf("dark" to "Dark tweaks", "light" to "Light tweaks").forEach { (mode, title) ->
                val headers = document.getElementsByTagName(CATEGORY_HEADER)
                val category = (0 until headers.length)
                    .map { headers.item(it) as Element }
                    .firstOrNull { it.getAttribute("app:categoryTitle") == title }
                    ?.parentNode as? Element
                    ?: throw PatchException("Theme management has no $title category")

                // Sync's highlight row, which every row of ours is copied from so that it is
                // laid out, sized, and drawn exactly as Sync's own colour rows are.
                val rows = category.getElementsByTagName(COLOUR_ROW)
                val model = (0 until rows.length)
                    .map { rows.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:key") == "monet_override_${mode}_link_color" }
                    ?: throw PatchException("$title has no highlight color row to copy")

                ROWS.forEach { (part, name, icon) ->
                    val row = model.cloneNode(true) as Element
                    row.setAttribute("android:key", "sync_up_theme_${mode}_$part")
                    // Sync's colour rows name their title and icon in the app's own namespace,
                    // which is what the row reads, so whichever the copy carries is replaced.
                    listOf("app:title", "android:title").filter { row.hasAttribute(it) }
                        .ifEmpty { listOf("android:title") }
                        .forEach { row.setAttribute(it, name) }
                    val drawn = icons[icon]
                    listOf("app:icon", "android:icon").forEach { attribute ->
                        if (drawn == null) row.removeAttribute(attribute)
                        else if (row.hasAttribute(attribute)) row.setAttribute(attribute, drawn)
                    }
                    if (drawn != null && !row.hasAttribute("app:icon") && !row.hasAttribute("android:icon")) {
                        row.setAttribute("app:icon", drawn)
                    }
                    category.appendChild(row)
                }
            }
        }
    }
}
