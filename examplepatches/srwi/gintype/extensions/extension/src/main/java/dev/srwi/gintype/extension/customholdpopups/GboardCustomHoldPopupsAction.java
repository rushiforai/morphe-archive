package dev.srwi.gintype.extension.customholdpopups;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Built-in functional actions that can be assigned to custom hold popup slots
 * (e.g. Copy, Paste, Undo, Cursor navigation, Newline, Tab).
 *
 * <p>Stored in {@link GboardCustomHoldPopupsSettings} as {@code action:<id>} tokens so they
 * remain fully backward-compatible with existing text/symbol bindings.
 */
public enum GboardCustomHoldPopupsAction {
    // Clipboard & Selection
    COPY(
            "copy",
            Category.CLIPBOARD,
            "Copy",
            "Copy",
            "gboard_custom_hold_popups_action_copy"),
    PASTE(
            "paste",
            Category.CLIPBOARD,
            "Paste",
            "Paste",
            "gboard_custom_hold_popups_action_paste"),
    PASTE_PLAIN(
            "paste_plain",
            Category.CLIPBOARD,
            "Paste plain",
            "Plain",
            "gboard_custom_hold_popups_action_paste_plain"),
    CUT(
            "cut",
            Category.CLIPBOARD,
            "Cut",
            "Cut",
            "gboard_custom_hold_popups_action_cut"),
    SELECT_ALL(
            "select_all",
            Category.CLIPBOARD,
            "Select all",
            "All",
            "gboard_custom_hold_popups_action_select_all"),
    COPY_ALL(
            "copy_all",
            Category.CLIPBOARD,
            "Copy all",
            "CpAll",
            "gboard_custom_hold_popups_action_copy_all"),

    // Editing
    UNDO(
            "undo",
            Category.EDITING,
            "Undo",
            "Undo",
            "gboard_custom_hold_popups_action_undo"),
    REDO(
            "redo",
            Category.EDITING,
            "Redo",
            "Redo",
            "gboard_custom_hold_popups_action_redo"),
    DELETE_WORD(
            "delete_word",
            Category.EDITING,
            "Delete word",
            "DelW",
            "gboard_custom_hold_popups_action_delete_word"),
    CLEAR_ALL(
            "clear_all",
            Category.EDITING,
            "Clear field",
            "Clr",
            "gboard_custom_hold_popups_action_clear_all"),

    // Navigation & Control
    CURSOR_START(
            "cursor_start",
            Category.NAVIGATION,
            "Cursor start",
            "Home",
            "gboard_custom_hold_popups_action_cursor_start"),
    CURSOR_END(
            "cursor_end",
            Category.NAVIGATION,
            "Cursor end",
            "End",
            "gboard_custom_hold_popups_action_cursor_end"),
    WORD_LEFT(
            "word_left",
            Category.NAVIGATION,
            "Word left",
            "\u2190W",
            "gboard_custom_hold_popups_action_word_left"),
    WORD_RIGHT(
            "word_right",
            Category.NAVIGATION,
            "Word right",
            "W\u2192",
            "gboard_custom_hold_popups_action_word_right"),
    NEWLINE(
            "newline",
            Category.NAVIGATION,
            "Newline",
            "\u21B5",
            "gboard_custom_hold_popups_action_newline"),
    TAB(
            "tab",
            Category.NAVIGATION,
            "Tab",
            "\u21E5",
            "gboard_custom_hold_popups_action_tab");

    public enum Category {
        CLIPBOARD("Clipboard & Selection"),
        EDITING("Editing"),
        NAVIGATION("Navigation & Control");

        public final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }
    }

    public static final String ACTION_PREFIX = "action:";

    private static final Map<String, GboardCustomHoldPopupsAction> BY_ID;

    static {
        Map<String, GboardCustomHoldPopupsAction> map =
                new LinkedHashMap<String, GboardCustomHoldPopupsAction>();
        for (GboardCustomHoldPopupsAction action : values()) {
            map.put(action.id, action);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    public final String id;
    public final Category category;
    public final String displayName;
    public final String fallbackLabel;
    public final String drawableName;

    GboardCustomHoldPopupsAction(
            String id,
            Category category,
            String displayName,
            String fallbackLabel,
            String drawableName) {
        this.id = id;
        this.category = category;
        this.displayName = displayName;
        this.fallbackLabel = fallbackLabel;
        this.drawableName = drawableName;
    }

    public String toToken() {
        return ACTION_PREFIX + id;
    }

    public static GboardCustomHoldPopupsAction fromToken(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.length() <= ACTION_PREFIX.length()) {
            return null;
        }
        if (!trimmed.regionMatches(true, 0, ACTION_PREFIX, 0, ACTION_PREFIX.length())) {
            return null;
        }
        String key = trimmed.substring(ACTION_PREFIX.length()).toLowerCase(Locale.ROOT);
        return BY_ID.get(key);
    }

    public static boolean isActionToken(String raw) {
        return fromToken(raw) != null;
    }

    public static List<GboardCustomHoldPopupsAction> actionsInCategory(Category category) {
        if (category == null) {
            return Collections.emptyList();
        }
        List<GboardCustomHoldPopupsAction> result =
                new ArrayList<GboardCustomHoldPopupsAction>();
        for (GboardCustomHoldPopupsAction action : values()) {
            if (action.category == category) {
                result.add(action);
            }
        }
        return result;
    }

    /**
     * Formats a stored symbol or action token for display in settings rows and confirmation
     * dialogs (e.g. {@code "Action: Copy"} for {@code "action:copy"}, or the symbol verbatim).
     */
    public static String formatForDisplay(String storedValue) {
        GboardCustomHoldPopupsAction action = fromToken(storedValue);
        if (action != null) {
            return "Action: " + action.displayName;
        }
        return storedValue == null ? "" : storedValue;
    }

    /**
     * Computes the number of characters to delete before the cursor to remove one word
     * (including any trailing spaces immediately before the cursor).
     */
    public static int computeDeleteWordLength(CharSequence textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) {
            return 0;
        }
        int end = textBeforeCursor.length();
        int idx = end;
        // Skip trailing horizontal whitespace (spaces/tabs) first, stopping at newlines.
        while (idx > 0) {
            char ch = textBeforeCursor.charAt(idx - 1);
            if (ch == ' ' || ch == '\t') {
                idx--;
            } else {
                break;
            }
        }
        if (idx == 0) {
            return end;
        }
        // If immediately preceded by a newline and we didn't consume any spaces yet, delete the newline.
        char last = textBeforeCursor.charAt(idx - 1);
        if (last == '\n' || last == '\r') {
            return idx < end ? (end - idx) : 1;
        }
        if (Character.isLetterOrDigit(last) || last == '_') {
            while (idx > 0) {
                char ch = textBeforeCursor.charAt(idx - 1);
                if (Character.isLetterOrDigit(ch) || ch == '_') {
                    idx--;
                } else {
                    break;
                }
            }
        } else {
            // Punctuation/symbol run
            while (idx > 0) {
                char ch = textBeforeCursor.charAt(idx - 1);
                if (!Character.isWhitespace(ch) && !Character.isLetterOrDigit(ch) && ch != '_') {
                    idx--;
                } else {
                    break;
                }
            }
        }
        return Math.max(1, end - idx);
    }
}
