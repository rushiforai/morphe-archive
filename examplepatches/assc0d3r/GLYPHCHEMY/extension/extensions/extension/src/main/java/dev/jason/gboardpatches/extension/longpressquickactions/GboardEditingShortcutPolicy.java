package dev.jason.gboardpatches.extension.longpressquickactions;

import android.view.KeyEvent;

/**
 * Version-independent editing semantics shared by shortcut gesture carriers.
 *
 * <p>Letter-to-action table follows the deduplicated GboardTweaks 18.8.3 release specification.
 * Every Latin letter maps to exactly one KeyShortcut action; digits 0-9 are dynamic snippet
 * slots handled separately.
 */
public final class GboardEditingShortcutPolicy {
    private GboardEditingShortcutPolicy() {
    }

    public static Shortcut resolveLatinChord(String pressText, int selectedCode,
            int typingPulseCode) {
        Shortcut shortcut = resolveLatinKey(pressText);
        if (shortcut == null) {
            return null;
        }
        char key = shortcut.latinKey;
        return selectedCode == key
                || selectedCode == Character.toUpperCase(key)
                || selectedCode == shortcut.androidKeyCode
                || selectedCode == typingPulseCode
                ? shortcut : null;
    }

    public static Shortcut resolveLatinKey(String pressText) {
        if (pressText == null || pressText.length() != 1) {
            return null;
        }
        return switch (Character.toLowerCase(pressText.charAt(0))) {
            case 'a' -> Shortcut.SELECT_ALL;
            case 'b' -> Shortcut.DOC_START;
            case 'c' -> Shortcut.COPY;
            case 'd' -> Shortcut.CLEAR_ALL;
            case 'e' -> Shortcut.DOC_END;
            case 'f' -> Shortcut.PASTE_FORMATTED;
            case 'g' -> Shortcut.GEMINI_ACTION_1;
            case 'h' -> Shortcut.LINE_START;
            case 'i' -> Shortcut.TOGGLE_COMMENT;
            case 'j' -> Shortcut.LINE_END;
            case 'k' -> Shortcut.SELECT_LINE;
            case 'l' -> Shortcut.LOWERCASE;
            case 'm' -> Shortcut.CASUAL_MSG;
            case 'n' -> Shortcut.FIND_NEXT;
            case 'o' -> Shortcut.REPLACE_ALL;
            case 'p' -> Shortcut.FIND_PREV;
            case 'q' -> Shortcut.GEMINI_ACTION_2;
            case 'r' -> Shortcut.UNINDENT;
            case 's' -> Shortcut.CAPITALIZE;
            case 't' -> Shortcut.INDENT;
            case 'u' -> Shortcut.UPPERCASE;
            case 'v' -> Shortcut.PASTE_PLAIN;
            case 'w' -> Shortcut.SELECT_WORD;
            case 'x' -> Shortcut.CUT;
            case 'y' -> Shortcut.REDO;
            case 'z' -> Shortcut.UNDO;
            default -> null;
        };
    }

    /** Returns the Shortcut for a snippet slot digit 0-9, or null. */
    public static Shortcut snippetForDigit(char digit) {
        if (digit >= '0' && digit <= '9') {
            return switch (digit) {
                case '0' -> Shortcut.SNIPPET_0;
                case '1' -> Shortcut.SNIPPET_1;
                case '2' -> Shortcut.SNIPPET_2;
                case '3' -> Shortcut.SNIPPET_3;
                case '4' -> Shortcut.SNIPPET_4;
                case '5' -> Shortcut.SNIPPET_5;
                case '6' -> Shortcut.SNIPPET_6;
                case '7' -> Shortcut.SNIPPET_7;
                case '8' -> Shortcut.SNIPPET_8;
                case '9' -> Shortcut.SNIPPET_9;
                default -> null;
            };
        }
        return null;
    }

    /**
     * KeyShortcut action table. The enum declaration order is the letter order a-z (0-25), which
     * is also the helper ordinal carried by the routing bitmask.
     */
    public enum Shortcut {
        SELECT_ALL('a', KeyEvent.KEYCODE_A, android.R.id.selectAll, "ic_menu_selectall",
                null, -0x2766, "Select all", 0),
        DOC_START('b', KeyEvent.KEYCODE_META_LEFT, 0, null,
                "\u23f2", -0x27b1, "Document Start", 1),
        COPY('c', KeyEvent.KEYCODE_C, android.R.id.copy, "ic_copy",
                null, -0x2767, "Copy", 2),
        CLEAR_ALL('d', 0, 0, null,
                "\u2715", -0x27b4, "Clear All", 3),
        DOC_END('e', KeyEvent.KEYCODE_META_RIGHT, 0, null,
                "\u23f3", -0x27b2, "Document End", 4),
        PASTE_FORMATTED('f', 0, 0, null,
                "Paste fmt", -0x27b5, "Paste Formatted", 5),
        GEMINI_ACTION_1('g', 0, 0, null,
                "\u2726", -0x27bf, "Gemini Action 1", 6),
        LINE_START('h', KeyEvent.KEYCODE_HOME, 0, null,
                "\u21e4", -0x27b0, "Line Start", 7),
        TOGGLE_COMMENT('i', 0, 0, null,
                "//", -0x27be, "Toggle Comment", 8),
        LINE_END('j', 0, 0, null,
                "\u21e5", -0x27b7, "Line End", 9),
        SELECT_LINE('k', KeyEvent.KEYCODE_META_LEFT, 0, null,
                "[\u2194]", -0x27bb, "Select Line", 10),
        LOWERCASE('l', 0, 0, null,
                "aaa", -0x27b9, "lowercase", 11),
        CASUAL_MSG('m', 0, 0, null,
                "msg", -0x27c0, "Casual Message", 12),
        FIND_NEXT('n', KeyEvent.KEYCODE_F3, 0, null,
                "Nxt", -0x27c1, "Find Next", 13),
        REPLACE_ALL('o', 0, 0, null,
                "Rep", -0x27c3, "Replace All", 14),
        FIND_PREV('p', KeyEvent.KEYCODE_F3, 0, null,
                "Prv", -0x27c2, "Find Previous", 15),
        GEMINI_ACTION_2('q', 0, 0, null,
                "\u2726\u2082", -0x27b6, "Gemini Action 2", 16),
        UNINDENT('r', KeyEvent.KEYCODE_TAB, 0, null,
                "|\u2190", -0x27bc, "Unindent", 17),
        CAPITALIZE('s', 0, 0, null,
                "Aaa", -0x27ba, "Capitalize", 18),
        INDENT('t', KeyEvent.KEYCODE_TAB, 0, null,
                "\u2192|", -0x27b3, "Indent", 19),
        UPPERCASE('u', 0, 0, null,
                "AAA", -0x27b8, "UPPERCASE", 20),
        PASTE_PLAIN('v', 0, 0, "ic_paste",
                null, -0x2768, "Paste Plain", 21),
        SELECT_WORD('w', KeyEvent.KEYCODE_META_LEFT, 0, null,
                "[w]", -0x27bd, "Select Word", 22),
        CUT('x', KeyEvent.KEYCODE_X, android.R.id.cut, "ic_cut",
                null, -0x2769, "Cut", 23),
        REDO('y', KeyEvent.KEYCODE_Y, android.R.id.redo, "ic_redo",
                null, -0x27a3, "Redo", 24),
        UNDO('z', KeyEvent.KEYCODE_Z, android.R.id.undo, "ic_undo",
                null, -0x273d, "Undo", 25),

        /** Legacy stock paste action used by globe-drag slots; not a letter shortcut. */
        PASTE('v', KeyEvent.KEYCODE_V, android.R.id.paste, "ic_paste",
                null, -0x2768, "Paste", 26),

        SNIPPET_0('0', 0, 0, null, "\u2605\u2080", -0x27f0, "Snippet 0", 100),
        SNIPPET_1('1', 0, 0, null, "\u2605\u2081", -0x27f1, "Snippet 1", 101),
        SNIPPET_2('2', 0, 0, null, "\u2605\u2082", -0x27f2, "Snippet 2", 102),
        SNIPPET_3('3', 0, 0, null, "\u2605\u2083", -0x27f3, "Snippet 3", 103),
        SNIPPET_4('4', 0, 0, null, "\u2605\u2084", -0x27f4, "Snippet 4", 104),
        SNIPPET_5('5', 0, 0, null, "\u2605\u2085", -0x27f5, "Snippet 5", 105),
        SNIPPET_6('6', 0, 0, null, "\u2605\u2086", -0x27f6, "Snippet 6", 106),
        SNIPPET_7('7', 0, 0, null, "\u2605\u2087", -0x27f7, "Snippet 7", 107),
        SNIPPET_8('8', 0, 0, null, "\u2605\u2088", -0x27f8, "Snippet 8", 108),
        SNIPPET_9('9', 0, 0, null, "\u2605\u2089", -0x27f9, "Snippet 9", 109);

        public final char latinKey;
        public final int androidKeyCode;
        public final int contextMenuActionId;
        public final String iconResName;
        public final String popupLabel;
        public final int actionCode;
        public final String debugName;
        public final int ordinal;

        Shortcut(char latinKey, int androidKeyCode, int contextMenuActionId,
                String iconResName, String popupLabel, int actionCode,
                String debugName, int ordinal) {
            this.latinKey = latinKey;
            this.androidKeyCode = androidKeyCode;
            this.contextMenuActionId = contextMenuActionId;
            this.iconResName = iconResName;
            this.popupLabel = popupLabel;
            this.actionCode = actionCode;
            this.debugName = debugName;
            this.ordinal = ordinal;
        }

        /** Returns the letter shortcut for helper ordinal 0-25, or null. */
        public static Shortcut forHelperOrdinal(int helperOrdinal) {
            if (helperOrdinal < 0 || helperOrdinal > 25) {
                return null;
            }
            return values()[helperOrdinal];
        }
    }
}
