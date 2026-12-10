package dev.jason.gboardpatches.extension.longpressquickactions;

import android.view.KeyEvent;

/** Version-independent editing semantics shared by shortcut gesture carriers. */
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
            case 'b' -> Shortcut.UNINDENT;
            case 'c' -> Shortcut.COPY;
            case 'd' -> Shortcut.DOC_START;
            case 'e' -> Shortcut.LINE_END;
            case 'f' -> Shortcut.FIND_NEXT;
            case 'g' -> Shortcut.CLEAR_ALL;
            case 'h' -> Shortcut.LINE_START;
            case 'i' -> Shortcut.INDENT;
            case 'j' -> Shortcut.JOIN_LINES;
            case 'k' -> Shortcut.SELECT_WORD;
            case 'l' -> Shortcut.LOWERCASE;
            case 'm' -> Shortcut.CAPITALIZE;
            case 'n' -> Shortcut.FIND_PREV;
            case 'o' -> Shortcut.DOC_END;
            case 'p' -> Shortcut.PASTE_PLAIN;
            case 'q' -> Shortcut.TOGGLE_COMMENT;
            case 'r' -> Shortcut.REPLACE_ALL;
            case 's' -> Shortcut.SELECT_LINE;
            case 't' -> Shortcut.TOGGLE_CASE;
            case 'u' -> Shortcut.UPPERCASE;
            case 'v' -> Shortcut.PASTE;
            case 'w' -> Shortcut.CASUAL_MSG;
            case 'x' -> Shortcut.CUT;
            case 'y' -> Shortcut.REDO;
            case 'z' -> Shortcut.UNDO;
            default -> null;
        };
    }

    /** Returns the Shortcut for a snippet slot digit 0–9, or null. */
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

    public enum Shortcut {
        SELECT_ALL('a', KeyEvent.KEYCODE_A, android.R.id.selectAll, "Select all", 0),
        UNDO('z', KeyEvent.KEYCODE_Z, android.R.id.undo, "Undo", 1),
        CUT('x', KeyEvent.KEYCODE_X, android.R.id.cut, "Cut", 2),
        COPY('c', KeyEvent.KEYCODE_C, android.R.id.copy, "Copy", 3),
        PASTE('v', KeyEvent.KEYCODE_V, android.R.id.paste, "Paste", 4),
        REDO('y', KeyEvent.KEYCODE_Y, android.R.id.redo, "Redo", 5),
        INDENT('i', KeyEvent.KEYCODE_TAB, 0, "Indent", 6),
        UNINDENT('b', KeyEvent.KEYCODE_TAB, 0, "Unindent", 7),
        DOC_START('d', KeyEvent.KEYCODE_META_LEFT, 0, "Document Start", 8),
        DOC_END('o', KeyEvent.KEYCODE_META_RIGHT, 0, "Document End", 9),
        LINE_START('h', KeyEvent.KEYCODE_HOME, 0, "Line Start", 10),
        LINE_END('e', 0, 0, "Line End", 11),
        SELECT_WORD('k', KeyEvent.KEYCODE_META_LEFT, 0, "Select Word", 12),
        SELECT_LINE('s', KeyEvent.KEYCODE_META_RIGHT, 0, "Select Line", 13),
        UPPERCASE('u', 0, 0, "UPPERCASE", 14),
        LOWERCASE('l', 0, 0, "lowercase", 15),
        CAPITALIZE('m', 0, 0, "Capitalize", 16),
        TOGGLE_COMMENT('q', 0, 0, "Toggle Comment", 17),
        CLEAR_ALL('g', 0, 0, "Clear All", 18),
        FIND_NEXT('f', KeyEvent.KEYCODE_F3, 0, "Find Next", 19),
        FIND_PREV('n', KeyEvent.KEYCODE_F3, 0, "Find Previous", 20),
        REPLACE_ALL('r', 0, 0, "Replace All", 21),
        PASTE_PLAIN('p', 0, 0, "Paste Plain", 22),
        CASUAL_MSG('w', 0, 0, "Casual Message", 23),
        JOIN_LINES('j', 0, 0, "Join Lines", 24),
        TOGGLE_CASE('t', 0, 0, "Toggle Case", 25),

        SNIPPET_0('0', 0, 0, "Snippet 0", 100),
        SNIPPET_1('1', 0, 0, "Snippet 1", 101),
        SNIPPET_2('2', 0, 0, "Snippet 2", 102),
        SNIPPET_3('3', 0, 0, "Snippet 3", 103),
        SNIPPET_4('4', 0, 0, "Snippet 4", 104),
        SNIPPET_5('5', 0, 0, "Snippet 5", 105),
        SNIPPET_6('6', 0, 0, "Snippet 6", 106),
        SNIPPET_7('7', 0, 0, "Snippet 7", 107),
        SNIPPET_8('8', 0, 0, "Snippet 8", 108),
        SNIPPET_9('9', 0, 0, "Snippet 9", 109);

        public final char latinKey;
        public final int androidKeyCode;
        public final int contextMenuActionId;
        public final String debugName;
        public final int ordinal;

        Shortcut(char latinKey, int androidKeyCode, int contextMenuActionId,
                String debugName, int ordinal) {
            this.latinKey = latinKey;
            this.androidKeyCode = androidKeyCode;
            this.contextMenuActionId = contextMenuActionId;
            this.debugName = debugName;
            this.ordinal = ordinal;
        }
    }
}
