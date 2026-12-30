package app.template.extension.samsungkeyboard.controls;

import android.content.Context;

/** The text editing buttons, in their default order. The ids name them in the saved order, so never rename one. */
enum EditButton {
    CLOSE("close", EditGlyph.CLOSE, "accessibility_description_close", "Close"),
    START("start", EditGlyph.START, "accessibility_description_text_edit_panel_move_cursor_to_start", "Move cursor to start"),
    LEFT("left", EditGlyph.LEFT, "accessibility_description_text_edit_panel_cursor_left", "Cursor left"),
    RIGHT("right", EditGlyph.RIGHT, "accessibility_description_text_edit_panel_cursor_right", "Cursor right"),
    END("end", EditGlyph.END, "accessibility_description_text_edit_panel_move_cursor_to_end", "Move cursor to end"),
    SELECT("select", EditGlyph.SELECT, "control_popup_select", "Select"),
    SELECT_ALL("select_all", EditGlyph.SELECT_ALL, "control_popup_selectall", "Select all"),
    COPY("copy", EditGlyph.COPY, "control_popup_copy", "Copy"),
    PASTE("paste", EditGlyph.PASTE, "control_popup_paste", "Paste"),
    // The keyboard has no text for these two; Android itself does.
    UNDO("undo", EditGlyph.UNDO, "android:string/undo", "Undo"),
    REDO("redo", EditGlyph.REDO, "android:string/redo", "Redo"),
    // No text for this one anywhere.
    CHANGE_CASE("change_case", EditGlyph.CHANGE_CASE, null, "Change case");

    final String id;
    final String glyph;
    /** The app's own text with the button's name (or Android's), null when there is none, and the English one instead. */
    private final String text;
    private final String english;

    EditButton(String id, String glyph, String text, String english) {
        this.id = id;
        this.glyph = glyph;
        this.text = text;
        this.english = english;
    }

    static EditButton of(String id) {
        for (EditButton button : values()) if (button.id.equals(id)) return button;
        return null;
    }

    /** Holding an arrow moves the cursor on and on; holding any other button does nothing, so there it shows the name. */
    boolean repeats() {
        return this == LEFT || this == RIGHT;
    }

    /** Without this button the row could not be closed, so it can be moved but not hidden. */
    boolean canHide() {
        return this != CLOSE;
    }

    /**
     * Added on 2026-12-26 and 27: hidden until the user ticks it, so a row that is already in use does not change by itself. A
     * saved order that names the button decides instead.
     */
    boolean startsHidden() {
        return this == UNDO || this == REDO || this == CHANGE_CASE;
    }

    /** Whether the icon shows text, which runs the other way in a right-to-left language. The arrows move on screen. */
    boolean mirrors() {
        return this == SELECT || this == PASTE;
    }

    /** The button's name in the phone's language. */
    String label(Context context) {
        if (text == null) return english;
        int resource = context.getResources().getIdentifier(text, "string", context.getPackageName());
        return resource == 0 ? english : context.getString(resource);
    }
}
