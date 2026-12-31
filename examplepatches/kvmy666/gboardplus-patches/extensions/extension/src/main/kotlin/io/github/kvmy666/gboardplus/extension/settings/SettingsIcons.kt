package io.github.kvmy666.gboardplus.extension.settings

/**
 * The 22 settings rows that carry a leading icon, mapped to the module's Lucide drawable name.
 *
 * The names are unprefixed and match `GlyphTable.otherSites` (`settings.*`): `GlyphResolver`
 * adds the `gbp_` resource prefix. `ic_vibration` serves two rows (stick vibration and vibration
 * strength), so 22 rows use 21 unique drawables. The five rows without an icon are the two
 * shortcut text fields and the three numeric/choice limits.
 */
object SettingsIcons {

    /** key -> unprefixed drawable name, in the screen's row order. */
    @JvmField
    val byKey: Map<String, String> = linkedMapOf(
        "keyboard_enhancer_enabled" to "ic_toolbar",
        "toolbar_use_icons" to "ic_icons",
        "toolbar_height_multiplier" to "ic_height",
        "toolbar_button_multiplier" to "ic_button_size",
        "btn_clipboard_enabled" to "ic_clipboard",
        "btn_paste_enabled" to "ic_paste",
        "btn_selectall_enabled" to "ic_select_all",
        "btn_cursor_enabled" to "ic_cursor",
        "btn_trackpad_enabled" to "ic_trackpad",
        "trackpad_haptics_enabled" to "ic_vibration",
        "trackpad_sensitivity" to "ic_sensitivity",
        "btn_selectmode_enabled" to "ic_select_mode",
        "undo_button_enabled" to "ic_undo_button",
        "btn_shortcut_enabled" to "ic_shortcut",
        "clip_full_text_enabled" to "ic_full_text",
        "clip_images_enabled" to "ic_images",
        "shot_capture_enabled" to "ic_screenshots",
        "shot_to_clipboard_enabled" to "ic_copy",
        "vibration_strength" to "ic_vibration",
        "undo_enabled" to "ic_undo",
        "shake_undo_enabled" to "ic_shake",
        "shake_sensitivity" to "ic_speed",
    )

    /** The drawable name for [key], or null for a row that has no icon. */
    @JvmStatic
    fun nameFor(key: String): String? = byKey[key]
}
