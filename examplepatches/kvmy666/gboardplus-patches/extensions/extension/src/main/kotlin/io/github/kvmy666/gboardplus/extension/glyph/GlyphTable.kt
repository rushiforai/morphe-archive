package io.github.kvmy666.gboardplus.extension.glyph

/**
 * One emoji site on a Gboard+ surface, and the Lucide vector used for it in icon mode.
 *
 * This is the module table ported to name-based lookup: the names stay unprefixed because
 * [GlyphResolver] adds the `gbp_` resource prefix, and [avdName] derives the animated companion
 * instead of the module's `R.drawable` map. The unit tests read the same table.
 */
object GlyphTable {

    data class Glyph(val site: String, val emoji: String, val drawable: String)

    /** Toolbar buttons, in the order buildToolbar adds them. */
    @JvmField
    val toolbar: List<Glyph> = listOf(
        Glyph("toolbar.clipboard", "📋", "ic_clipboard"),
        Glyph("toolbar.select", "✂️", "ic_select_all"),
        // Distinct arrows: one shared drawable made left and right look identical, and a
        // mirrored copy would point the right arrow the wrong way.
        Glyph("toolbar.cursor_left", "⬅️", "ic_lucide_arrow_left"),
        Glyph("toolbar.cursor_right", "➡️", "ic_lucide_arrow_right"),
        Glyph("toolbar.select_mode", "🖍️", "ic_select_mode"),
        Glyph("toolbar.trackpad", "🕹️", "ic_trackpad"),
        Glyph("toolbar.undo", "↩️", "ic_undo_2"),
        Glyph("toolbar.shortcut", "⭐", "ic_shortcut"),
        Glyph("toolbar.paste", "📥", "ic_paste"),
    )

    /** Floating selection bar, vault, entry options and settings row glyphs. */
    @JvmField
    val otherSites: List<Glyph> = listOf(
        // Floating selection bar
        Glyph("selection.grip", "⋮⋮", "ic_lucide_grip_vertical"),
        Glyph("selection.cut", "✂️", "ic_lucide_scissors"),
        Glyph("selection.copy", "📋", "ic_copy"),
        Glyph("selection.paste", "📥", "ic_paste"),
        Glyph("selection.all", "🔳", "ic_lucide_square_dashed"),
        // Clipboard history (vault) chrome
        Glyph("vault.header", "📋", "ic_clipboard"),
        Glyph("vault.close", "✕", "ic_lucide_x"),
        Glyph("vault.tab_all", "🗂️", "ic_lucide_list"),
        Glyph("vault.tab_favorites", "❣️", "ic_lucide_heart"),
        Glyph("vault.sort", "⇅", "ic_lucide_arrow_up_down"),
        Glyph("vault.search", "🔍", "ic_lucide_search"),
        Glyph("vault.delete", "🗑", "ic_lucide_trash_2"),
        Glyph("vault.undo", "↩", "ic_undo_button"),
        Glyph("vault.load_more", "♾️", "ic_lucide_chevrons_down"),
        Glyph("vault.search_close", "✕", "ic_lucide_x"),
        Glyph("vault.row_pinned", "📌", "ic_lucide_pin"),
        Glyph("vault.row_favorite", "❣️", "ic_lucide_heart"),
        Glyph("vault.row_menu", "⋮", "ic_lucide_ellipsis_vertical"),
        // Entry options
        Glyph("entry.pin", "📌", "ic_lucide_pin"),
        Glyph("entry.unpin", "📌", "ic_lucide_pin_off"),
        Glyph("entry.favorite", "❣️", "ic_lucide_heart"),
        Glyph("entry.unfavorite", "❣️", "ic_lucide_heart_off"),
        Glyph("entry.delete", "🗑", "ic_lucide_trash_2"),
        // Settings Lead() rows (drawable passed by name in the extension screen)
        Glyph("settings.toolbar", "⌨️", "ic_toolbar"),
        Glyph("settings.icons", "🎨", "ic_icons"),
        Glyph("settings.height", "📏", "ic_height"),
        Glyph("settings.button_size", "🔘", "ic_button_size"),
        Glyph("settings.clipboard", "📋", "ic_clipboard"),
        Glyph("settings.paste", "📥", "ic_paste"),
        Glyph("settings.select_all", "⬛", "ic_select_all"),
        Glyph("settings.cursor", "↔️", "ic_cursor"),
        Glyph("settings.trackpad", "🕹️", "ic_trackpad"),
        Glyph("settings.vibration", "📳", "ic_vibration"),
        Glyph("settings.sensitivity", "🎚️", "ic_sensitivity"),
        Glyph("settings.select_mode", "🖍️", "ic_select_mode"),
        Glyph("settings.shortcut", "⭐", "ic_shortcut"),
        Glyph("settings.full_text", "📝", "ic_full_text"),
        Glyph("settings.images", "🖼️", "ic_images"),
        Glyph("settings.screenshots", "📸", "ic_screenshots"),
        Glyph("settings.copy", "📎", "ic_copy"),
        Glyph("settings.undo", "↩️", "ic_undo"),
        Glyph("settings.undo_button", "↩️", "ic_undo_button"),
        Glyph("settings.shake", "📱", "ic_shake"),
        Glyph("settings.speed", "🌀", "ic_speed"),
    )

    @JvmField
    val sites: List<Glyph> = toolbar + otherSites

    /** The one-shot animated companion of a static icon name, e.g. `ic_clipboard` -> `avd_ic_clipboard`. */
    @JvmStatic
    fun avdName(name: String): String = "avd_$name"
}
