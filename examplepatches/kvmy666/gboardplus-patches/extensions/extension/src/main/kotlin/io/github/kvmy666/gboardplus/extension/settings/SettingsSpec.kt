package io.github.kvmy666.gboardplus.extension.settings

/** The control that owns a preference row. */
enum class SettingsControl { SWITCH, STEPPER, NUMBER_FIELD, TEXT, CHOICE }

/**
 * One row of the Gboard+ settings screen.
 *
 * [default] is the exact first-run value from
 * `extensions/extension/src/main/kotlin/io/github/kvmy666/gboardplus/extension/GbpPrefs.kt:22-50`
 * (same value and same type). A STEPPER row carries its integer index geometry in
 * [min]/[max]/[step] and its written precision in [decimals]; a CHOICE row carries [options].
 * [description] is null for rows the module shows without one.
 */
data class SettingsRow(
    val key: String,
    val default: Any,
    val control: SettingsControl,
    val section: String,
    val title: String,
    val description: String? = null,
    val min: Double? = null,
    val max: Double? = null,
    val step: Double? = null,
    val decimals: Int = 0,
    val options: List<String>? = null,
    val suffix: String = "",
)

/**
 * The single source of truth for the Gboard+ settings screen: exactly the module's 27 exposed
 * preferences, in the module's screen order and section order, with the module's reviewed
 * titles and descriptions. One override moves `undo_button_enabled` from Undo
 * to Buttons; the undo feature and shake rows stay in Undo.
 *
 * The strings are copied verbatim from
 * `Gboard+ module app/src/main/res/values/strings.xml:3-107` (app_name,
 * settings_subtitle, section_* and the per-row title/desc strings); the default values are
 * copied from the module's `GbpPrefs.ensureDefaults`
 * (`Gboard+ module app/src/main/java/io/github/kvmy666/gboardplus/GbpPrefs.kt:52-84`).
 *
 * Every row is rendered unconditionally. The module hides dependent rows (for example the
 * shortcut text fields disappear while the shortcut button is off, and the image limits vanish
 * while image capture is off). That hiding is intentionally not ported: a preference that only
 * exists behind another toggle can become unreachable when the parent is off (C10), so the port
 * always shows all 27 rows and the screen test pins the full set. The screen contains no
 * activation, LSPosed, Auto Expand, root, restart or footer content.
 */
object SettingsSpec {
    const val TITLE = "Gboard+"
    const val SUBTITLE = "Clipboard history, shortcuts and cursor tools for Gboard."

    /** Section headers in the module's order. */
    val sections: List<String> = listOf(
        "Toolbar",
        "Buttons",
        "Clipboard history",
        "Images",
        "Vibration",
        "Undo",
    )

    private const val TOOLBAR = "Toolbar"
    private const val BUTTONS = "Buttons"
    private const val CLIPBOARD = "Clipboard history"
    private const val IMAGES = "Images"
    private const val VIBRATION = "Vibration"
    private const val UNDO = "Undo"

    /** The 27 rows in the module's screen order. */
    val rows: List<SettingsRow> = listOf(
        SettingsRow(
            key = "keyboard_enhancer_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = TOOLBAR,
            title = "Keyboard toolbar",
            description = "Show a row of buttons under the keyboard",
        ),
        SettingsRow(
            key = "toolbar_use_icons",
            default = false,
            control = SettingsControl.SWITCH,
            section = TOOLBAR,
            title = "Icons or emojis",
            description = "Use icons instead of emoji. Restart Gboard to see it.",
        ),
        SettingsRow(
            key = "toolbar_height_multiplier",
            default = "1.0",
            control = SettingsControl.STEPPER,
            section = TOOLBAR,
            title = "Toolbar height",
            min = 0.35,
            max = 3.0,
            step = 0.05,
            decimals = 2,
            suffix = "×",
        ),
        SettingsRow(
            key = "toolbar_button_multiplier",
            default = "1.0",
            control = SettingsControl.STEPPER,
            section = TOOLBAR,
            title = "Button size",
            min = 0.35,
            max = 3.0,
            step = 0.05,
            decimals = 2,
            suffix = "×",
        ),
        SettingsRow(
            key = "btn_clipboard_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Clipboard",
            description = "Open your clipboard history",
        ),
        SettingsRow(
            key = "btn_paste_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Paste",
            description = "Paste the last item you copied",
        ),
        SettingsRow(
            key = "btn_selectall_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Select all",
            description = "Tap selects a word. Hold selects all.",
        ),
        SettingsRow(
            key = "btn_cursor_enabled",
            default = false,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Cursor navigation",
            description = "Jump the cursor to the start or end",
        ),
        SettingsRow(
            key = "btn_trackpad_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Trackpad",
            description = "Drag to move the cursor",
        ),
        SettingsRow(
            key = "trackpad_haptics_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Stick vibration",
            description = "Vibrate when you grab and move the stick",
        ),
        SettingsRow(
            key = "trackpad_sensitivity",
            default = "1.0",
            control = SettingsControl.STEPPER,
            section = BUTTONS,
            title = "Trackpad sensitivity",
            min = 0.35,
            max = 3.0,
            step = 0.05,
            decimals = 2,
            suffix = "×",
        ),
        SettingsRow(
            key = "btn_selectmode_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Select mode",
            description = "The stick selects text instead of moving the cursor",
        ),
        // Row override: the toolbar undo button is a toolbar button, so it belongs with the
        // other button toggles. It is still part of the Undo *feature* (undo_enabled) below, but
        // its toggle lives here, after select mode and before the shortcut toggle.
        SettingsRow(
            key = "undo_button_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Undo button",
            description = "Add an undo button to the toolbar",
        ),
        SettingsRow(
            key = "btn_shortcut_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = BUTTONS,
            title = "Text shortcut",
            description = "Tap or hold to insert your saved text",
        ),
        SettingsRow(
            key = "shortcut_text_1",
            default = "",
            control = SettingsControl.TEXT,
            section = BUTTONS,
            title = "Shortcut 1: tap",
        ),
        SettingsRow(
            key = "shortcut_text_2",
            default = "",
            control = SettingsControl.TEXT,
            section = BUTTONS,
            title = "Shortcut 2: hold",
        ),
        SettingsRow(
            key = "clipboard_max_entries",
            default = "500",
            control = SettingsControl.NUMBER_FIELD,
            section = CLIPBOARD,
            title = "Max saved items",
        ),
        SettingsRow(
            key = "clip_full_text_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = CLIPBOARD,
            title = "Show full text",
            description = "When off, show only the first line",
        ),
        SettingsRow(
            key = "clip_images_enabled",
            default = false,
            control = SettingsControl.SWITCH,
            section = IMAGES,
            title = "Save copied images",
            description = "Keep copied images in clipboard history",
        ),
        SettingsRow(
            key = "clip_img_max_entries",
            default = "50",
            control = SettingsControl.CHOICE,
            section = IMAGES,
            title = "Max images to keep",
            options = listOf("20", "50", "100"),
        ),
        SettingsRow(
            key = "clip_img_max_mb",
            default = "100",
            control = SettingsControl.CHOICE,
            section = IMAGES,
            title = "Image storage limit (MB)",
            options = listOf("25", "50", "100", "200"),
        ),
        SettingsRow(
            key = "shot_capture_enabled",
            default = false,
            control = SettingsControl.SWITCH,
            section = IMAGES,
            title = "Auto-save screenshots",
            description = "Add screenshots to clipboard history",
        ),
        SettingsRow(
            key = "shot_to_clipboard_enabled",
            default = false,
            control = SettingsControl.SWITCH,
            section = IMAGES,
            title = "Also copy screenshot",
            description = "Replace what you copied with the screenshot",
        ),
        SettingsRow(
            key = "vibration_strength",
            default = "100",
            control = SettingsControl.STEPPER,
            section = VIBRATION,
            title = "Vibration strength",
            min = 0.0,
            max = 100.0,
            step = 10.0,
            decimals = 0,
        ),
        SettingsRow(
            key = "undo_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = UNDO,
            title = "Undo",
            description = "Restore deleted text",
        ),
        SettingsRow(
            key = "shake_undo_enabled",
            default = true,
            control = SettingsControl.SWITCH,
            section = UNDO,
            title = "Shake to undo",
            description = "Shake the phone to restore text",
        ),
        SettingsRow(
            key = "shake_sensitivity",
            default = "1.0",
            control = SettingsControl.STEPPER,
            section = UNDO,
            title = "Shake sensitivity",
            min = 0.1,
            max = 2.0,
            step = 0.1,
            decimals = 1,
            suffix = "×",
        ),
    )

    /** The 27 keys, in screen order, as a set for equality with `GbpPrefs.defaults().keys`. */
    val keys: Set<String> = rows.mapTo(LinkedHashSet(rows.size)) { it.key }

    /** The rows of [section], in screen order. */
    fun rowsFor(section: String): List<SettingsRow> = rows.filter { it.section == section }
}
