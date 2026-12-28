package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.Editable;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;
import dev.jason.gboardpatches.extension.customsettings.CustomSettingsHelper;

/**
 * Runtime for the KeyShortcut A-Z editing suite and the dynamic 0-9 snippet slots.
 *
 * <p>Special action constants mirror the helper ordinals carried by
 * {@link GboardLongPressQuickActionsPolicy#ROUTE_SHORTCUT_HELPER}.
 */
public final class KeyShortcutHelper {
    public static final int SPECIAL_ACTION_FLAG = 0x20000000;
    public static final int SPECIAL_DIGIT_SNIPPET_BASE = 0x20000100;

    public static final int SPECIAL_SELECT_ALL = SPECIAL_ACTION_FLAG | 0;
    public static final int SPECIAL_DOC_START = SPECIAL_ACTION_FLAG | 1;
    public static final int SPECIAL_COPY = SPECIAL_ACTION_FLAG | 2;
    public static final int SPECIAL_CLEAR_ALL = SPECIAL_ACTION_FLAG | 3;
    public static final int SPECIAL_DOC_END = SPECIAL_ACTION_FLAG | 4;
    public static final int SPECIAL_PASTE_FORMATTED = SPECIAL_ACTION_FLAG | 5;
    public static final int SPECIAL_GEMINI_1 = SPECIAL_ACTION_FLAG | 6;
    public static final int SPECIAL_LINE_START = SPECIAL_ACTION_FLAG | 7;
    public static final int SPECIAL_TOGGLE_COMMENT = SPECIAL_ACTION_FLAG | 8;
    public static final int SPECIAL_LINE_END = SPECIAL_ACTION_FLAG | 9;
    public static final int SPECIAL_SELECT_LINE = SPECIAL_ACTION_FLAG | 10;
    public static final int SPECIAL_CASE_LOWER = SPECIAL_ACTION_FLAG | 11;
    public static final int SPECIAL_CASUAL_MSG = SPECIAL_ACTION_FLAG | 12;
    public static final int SPECIAL_FIND_NEXT = SPECIAL_ACTION_FLAG | 13;
    public static final int SPECIAL_REPLACE_ALL = SPECIAL_ACTION_FLAG | 14;
    public static final int SPECIAL_FIND_PREV = SPECIAL_ACTION_FLAG | 15;
    public static final int SPECIAL_GEMINI_2 = SPECIAL_ACTION_FLAG | 16;
    public static final int SPECIAL_UNINDENT = SPECIAL_ACTION_FLAG | 17;
    public static final int SPECIAL_CASE_CAPITALIZE = SPECIAL_ACTION_FLAG | 18;
    public static final int SPECIAL_INDENT = SPECIAL_ACTION_FLAG | 19;
    public static final int SPECIAL_CASE_UPPER = SPECIAL_ACTION_FLAG | 20;
    public static final int SPECIAL_PASTE_PLAIN = SPECIAL_ACTION_FLAG | 21;
    public static final int SPECIAL_SELECT_WORD = SPECIAL_ACTION_FLAG | 22;
    public static final int SPECIAL_CUT = SPECIAL_ACTION_FLAG | 23;
    public static final int SPECIAL_REDO = SPECIAL_ACTION_FLAG | 24;
    public static final int SPECIAL_UNDO = SPECIAL_ACTION_FLAG | 25;

    private static final String TAB_TEXT = "    ";
    private static final String LINE_COMMENT_PREFIX = "// ";
    private static final int CONTEXT_MENU_SELECT_ALL = android.R.id.selectAll;

    private static final Pattern CASUAL_YOU = Pattern.compile(
            "\\b(you|u)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CASUAL_YOUR = Pattern.compile(
            "\\b(your|ur)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CASUAL_ARE = Pattern.compile(
            "\\bare\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CASUAL_PLEASE = Pattern.compile(
            "\\bplease\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CASUAL_THANKS = Pattern.compile(
            "\\b(thanks|thank you)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CASUAL_BECAUSE = Pattern.compile(
            "\\bbecause\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CASUAL_ELLIPSIS = Pattern.compile("\\.{2,}");
    private static final Pattern CASUAL_REPEAT = Pattern.compile("([!?])\\1+");
    private static final Pattern CASUAL_TRAILING_PERIOD = Pattern.compile("\\.[ \\t]*$");

    private static volatile String lastSearchQuery;

    private KeyShortcutHelper() {
    }

    /** Maps a letter shortcut ordinal 0-25 to its helper special action code. */
    public static int specialForOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal > 25) {
            return 0;
        }
        return SPECIAL_ACTION_FLAG | ordinal;
    }

    public static boolean hasDigitSnippet(int digit) {
        return CustomSettingsHelper.hasDigitSnippet(digit);
    }

    /**
     * Performs a helper action. Returns true when the action was dispatched to the editor.
     *
     * @param service the active InputMethodService (also used as Context for clipboard access)
     * @param connection the current input connection
     * @param specialActionCode helper action code (SPECIAL_* or snippet base + digit)
     * @param selectAllWhenUnselected true when copy/cut with no selection selects all first
     */
    public static boolean perform(Object service, InputConnection connection,
            int specialActionCode, boolean selectAllWhenUnselected) {
        if (connection == null || specialActionCode == 0) {
            return false;
        }
        GboardEditorActions.cancelPendingSelectionAction();
        Context context = service instanceof Context ? (Context) service : null;
        try {
            if (specialActionCode >= SPECIAL_DIGIT_SNIPPET_BASE
                    && specialActionCode < SPECIAL_DIGIT_SNIPPET_BASE + 10) {
                return performDigitSnippet(context, connection,
                        specialActionCode - SPECIAL_DIGIT_SNIPPET_BASE);
            }
            if (specialActionCode == SPECIAL_SELECT_ALL) {
                return GboardEditorActions.perform(connection, CONTEXT_MENU_SELECT_ALL,
                        selectAllWhenUnselected, () -> true);
            }
            if (specialActionCode == SPECIAL_COPY) {
                return GboardEditorActions.perform(connection, android.R.id.copy,
                        selectAllWhenUnselected, () -> true);
            }
            if (specialActionCode == SPECIAL_CUT) {
                return GboardEditorActions.perform(connection, android.R.id.cut,
                        selectAllWhenUnselected, () -> true);
            }
            if (specialActionCode == SPECIAL_UNDO) {
                return performMenuOrCtrlKey(connection, android.R.id.undo,
                        KeyEvent.KEYCODE_Z);
            }
            if (specialActionCode == SPECIAL_REDO) {
                return performMenuOrCtrlKey(connection, android.R.id.redo,
                        KeyEvent.KEYCODE_Y);
            }
            if (specialActionCode == SPECIAL_PASTE_PLAIN) {
                return performPastePlain(context, connection);
            }
            if (specialActionCode == SPECIAL_PASTE_FORMATTED) {
                return performPasteFormatted(context, connection);
            }
            if (specialActionCode == SPECIAL_DOC_START) {
                return setSelection(connection, 0, 0);
            }
            if (specialActionCode == SPECIAL_DOC_END) {
                return performDocEnd(connection);
            }
            if (specialActionCode == SPECIAL_LINE_START) {
                return performLineAction(connection, true);
            }
            if (specialActionCode == SPECIAL_LINE_END) {
                return performLineAction(connection, false);
            }
            if (specialActionCode == SPECIAL_SELECT_WORD) {
                return performSelectWord(connection);
            }
            if (specialActionCode == SPECIAL_SELECT_LINE) {
                return performSelectLine(connection);
            }
            if (specialActionCode == SPECIAL_CASE_UPPER) {
                return performCaseAction(connection, 0);
            }
            if (specialActionCode == SPECIAL_CASE_LOWER) {
                return performCaseAction(connection, 1);
            }
            if (specialActionCode == SPECIAL_CASE_CAPITALIZE) {
                return performCaseAction(connection, 2);
            }
            if (specialActionCode == SPECIAL_INDENT) {
                return performIndent(connection, true);
            }
            if (specialActionCode == SPECIAL_UNINDENT) {
                return performIndent(connection, false);
            }
            if (specialActionCode == SPECIAL_CLEAR_ALL) {
                return performClearAll(connection);
            }
            if (specialActionCode == SPECIAL_TOGGLE_COMMENT) {
                return performToggleComment(connection);
            }
            if (specialActionCode == SPECIAL_CASUAL_MSG) {
                return performCasualMessage(connection);
            }
            if (specialActionCode == SPECIAL_FIND_NEXT) {
                return performFind(connection, true);
            }
            if (specialActionCode == SPECIAL_FIND_PREV) {
                return performFind(connection, false);
            }
            if (specialActionCode == SPECIAL_REPLACE_ALL) {
                return performReplaceAll(context, connection);
            }
            if (specialActionCode == SPECIAL_GEMINI_1) {
                return GeminiHelper.performAction(context, connection, 1);
            }
            if (specialActionCode == SPECIAL_GEMINI_2) {
                return GeminiHelper.performAction(context, connection, 2);
            }
        } catch (Throwable ignored) {
            return false;
        }
        return false;
    }

    private static boolean performDigitSnippet(Context context, InputConnection connection,
            int digit) {
        if (digit < 0 || digit > 9) {
            return false;
        }
        String snippet = CustomSettingsHelper.getSnippet(digit);
        if (snippet == null || snippet.isEmpty()) {
            return false;
        }
        try {
            connection.beginBatchEdit();
            connection.finishComposingText();
            boolean ok = connection.commitText(snippet, 1);
            connection.endBatchEdit();
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean performMenuOrCtrlKey(InputConnection connection, int menuId,
            int keyCode) {
        if (connection.performContextMenuAction(menuId)) {
            return true;
        }
        return sendCtrlKey(connection, keyCode);
    }

    private static boolean sendCtrlKey(InputConnection connection, int keyCode) {
        int meta = KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
        long now = SystemClock.uptimeMillis();
        KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_SOFT_KEYBOARD);
        KeyEvent up = new KeyEvent(now, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode,
                0, meta, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_SOFT_KEYBOARD);
        return connection.sendKeyEvent(down) && connection.sendKeyEvent(up);
    }

    private static boolean performPasteFormatted(Context context, InputConnection connection) {
        if (context != null) {
            try {
                ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
                ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0) {
                    String html = clip.getItemAt(0).getHtmlText();
                    if (html != null && !html.isEmpty()) {
                        // Plain editors accept the plain-text companion; rich editors handle the
                        // context-menu paste themselves.
                        if (connection.performContextMenuAction(android.R.id.paste)) {
                            return true;
                        }
                        return performPastePlain(context, connection);
                    }
                }
            } catch (Throwable ignored) {
                // Fall through to plain paste.
            }
        }
        return performPastePlain(context, connection);
    }

    private static boolean performPastePlain(Context context, InputConnection connection) {
        String text = getClipboardText(context);
        if (text == null || text.isEmpty()) {
            return false;
        }
        try {
            connection.beginBatchEdit();
            connection.finishComposingText();
            boolean ok = connection.commitText(text, 1);
            connection.endBatchEdit();
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String getClipboardText(Context context) {
        if (context == null) {
            return null;
        }
        try {
            ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
            ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return null;
            }
            CharSequence value = clip.getItemAt(0).getText();
            return value == null ? null : value.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean performDocEnd(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        int end = extracted.text.length();
        return setSelection(connection, end, end);
    }

    private static boolean performLineAction(InputConnection connection, boolean start) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int cursor = clamp(extracted.selectionStart < 0 ? 0 : extracted.selectionStart,
                text.length());
        if (start) {
            int lineStart = text.lastIndexOf('\n', Math.max(0, cursor - 1)) + 1;
            return setSelection(connection, lineStart, lineStart);
        }
        int newline = text.indexOf('\n', cursor);
        int lineEnd = newline < 0 ? text.length() : newline;
        return setSelection(connection, lineEnd, lineEnd);
    }

    private static boolean performSelectWord(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int start = clamp(extracted.selectionStart, text.length());
        int end = clamp(extracted.selectionEnd, text.length());
        if (start == end) {
            int left = start;
            while (left > 0 && isWordChar(text.charAt(left - 1))) {
                left--;
            }
            int right = end;
            while (right < text.length() && isWordChar(text.charAt(right))) {
                right++;
            }
            start = left;
            end = right;
        }
        if (start == end) {
            return false;
        }
        return setSelection(connection, start, end);
    }

    private static boolean isWordChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '_' || ch == '\'';
    }

    private static boolean performSelectLine(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int cursor = clamp(extracted.selectionStart < 0 ? 0 : extracted.selectionStart,
                text.length());
        int lineStart = text.lastIndexOf('\n', Math.max(0, cursor - 1)) + 1;
        int newline = text.indexOf('\n', cursor);
        int lineEnd = newline < 0 ? text.length() : newline;
        return setSelection(connection, lineStart, lineEnd);
    }

    private static boolean performCaseAction(InputConnection connection, int mode) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int start = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd),
                text.length());
        int end = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd),
                text.length());
        if (start == end) {
            int left = start;
            while (left > 0 && isWordChar(text.charAt(left - 1))) {
                left--;
            }
            int right = end;
            while (right < text.length() && isWordChar(text.charAt(right))) {
                right++;
            }
            if (left == right) {
                return false;
            }
            start = left;
            end = right;
        }
        String source = text.substring(start, end);
        String replacement;
        if (mode == 0) {
            replacement = source.toUpperCase(Locale.getDefault());
        } else if (mode == 1) {
            replacement = source.toLowerCase(Locale.getDefault());
        } else {
            replacement = capitalize(source);
        }
        return replaceRange(connection, start, end, replacement);
    }

    private static String capitalize(String source) {
        StringBuilder result = new StringBuilder(source.length());
        boolean startOfWord = true;
        for (int i = 0; i < source.length(); i++) {
            char ch = source.charAt(i);
            if (Character.isLetter(ch)) {
                result.append(startOfWord
                        ? Character.toUpperCase(ch)
                        : Character.toLowerCase(ch));
                startOfWord = false;
            } else {
                result.append(ch);
                startOfWord = ch == ' ' || ch == '\n' || ch == '\t';
            }
        }
        return result.toString();
    }

    private static boolean performIndent(InputConnection connection, boolean indent) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int cursor = clamp(extracted.selectionStart < 0 ? 0 : extracted.selectionStart,
                text.length());
        int lineStart = text.lastIndexOf('\n', Math.max(0, cursor - 1)) + 1;
        if (indent) {
            connection.setSelection(lineStart, lineStart);
            return connection.commitText(TAB_TEXT, 1);
        }
        int removable = 0;
        while (removable < 4 && lineStart + removable < text.length()) {
            char ch = text.charAt(lineStart + removable);
            if (ch == ' ') {
                removable++;
            } else if (ch == '\t') {
                removable += 4;
                break;
            } else {
                break;
            }
        }
        removable = Math.min(removable, text.length() - lineStart);
        if (removable <= 0) {
            return false;
        }
        return replaceRange(connection, lineStart, lineStart + removable, "");
    }

    private static boolean performClearAll(InputConnection connection) {
        String text = getEditorText(connection);
        if (text == null) {
            return false;
        }
        if (text.isEmpty()) {
            return true;
        }
        if (connection.performContextMenuAction(CONTEXT_MENU_SELECT_ALL)) {
            connection.beginBatchEdit();
            boolean ok = connection.commitText("", 1);
            connection.endBatchEdit();
            if (ok) {
                return true;
            }
        }
        return replaceRange(connection, 0, text.length(), "");
    }

    private static boolean performToggleComment(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int start = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd),
                text.length());
        int end = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd),
                text.length());
        int lineStart = text.lastIndexOf('\n', Math.max(0, start - 1)) + 1;
        int lineEnd = end;
        int newline = text.indexOf('\n', Math.max(end - 1, 0));
        if (newline >= 0) {
            lineEnd = newline;
        } else {
            lineEnd = text.length();
        }
        if (lineEnd < lineStart) {
            lineEnd = lineStart;
        }
        String block = text.substring(lineStart, lineEnd);
        String[] lines = block.split("\n", -1);
        boolean allCommented = true;
        for (String line : lines) {
            if (!line.trim().isEmpty() && !line.trim().startsWith("//")) {
                allCommented = false;
                break;
            }
        }
        StringBuilder replacement = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (i > 0) {
                replacement.append('\n');
            }
            if (allCommented) {
                int idx = line.indexOf("//");
                if (idx >= 0) {
                    int removeEnd = idx + 2;
                    if (removeEnd < line.length() && line.charAt(removeEnd) == ' ') {
                        removeEnd++;
                    }
                    replacement.append(line, 0, idx).append(line, removeEnd, line.length());
                } else {
                    replacement.append(line);
                }
            } else if (line.trim().isEmpty()) {
                replacement.append(line);
            } else {
                replacement.append(LINE_COMMENT_PREFIX).append(line);
            }
        }
        return replaceRange(connection, lineStart, lineEnd, replacement.toString());
    }

    private static boolean performCasualMessage(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        int start = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd),
                text.length());
        int end = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd),
                text.length());
        if (start == end) {
            start = 0;
            end = text.length();
        }
        if (start == end) {
            return false;
        }
        String replacement = formatCasualMessage(text.substring(start, end));
        return replaceRange(connection, start, end, replacement);
    }

    private static String formatCasualMessage(String source) {
        String result = source.trim().toLowerCase(Locale.getDefault());
        result = CASUAL_THANKS.matcher(result).replaceAll("thx");
        result = CASUAL_PLEASE.matcher(result).replaceAll("pls");
        result = CASUAL_BECAUSE.matcher(result).replaceAll("bc");
        result = CASUAL_YOUR.matcher(result).replaceAll("ur");
        result = CASUAL_YOU.matcher(result).replaceAll("u");
        result = CASUAL_ARE.matcher(result).replaceAll("r");
        result = CASUAL_ELLIPSIS.matcher(result).replaceAll("..");
        result = CASUAL_REPEAT.matcher(result).replaceAll("$1");
        result = CASUAL_TRAILING_PERIOD.matcher(result).replaceAll("");
        return result;
    }

    private static boolean performFind(InputConnection connection, boolean forward) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        String query = lastSearchQuery;
        CharSequence selected = connection.getSelectedText(0);
        if (selected != null && selected.length() > 0) {
            query = selected.toString();
            lastSearchQuery = query;
        }
        if (query == null || query.isEmpty()) {
            return false;
        }
        int cursor = clamp(extracted.selectionEnd < 0 ? 0 : extracted.selectionEnd,
                text.length());
        int index;
        if (forward) {
            index = text.indexOf(query, Math.min(cursor, text.length()));
            if (index < 0) {
                index = text.indexOf(query);
            }
        } else {
            int from = Math.max(0, (extracted.selectionStart < 0 ? cursor
                    : extracted.selectionStart) - 1);
            index = text.lastIndexOf(query, from);
            if (index < 0) {
                index = text.lastIndexOf(query);
            }
        }
        if (index < 0) {
            return false;
        }
        return setSelection(connection, index, index + query.length());
    }

    private static boolean performReplaceAll(Context context, InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return false;
        }
        String text = extracted.text.toString();
        String query = lastSearchQuery;
        CharSequence selected = connection.getSelectedText(0);
        if (selected != null && selected.length() > 0) {
            query = selected.toString();
            lastSearchQuery = query;
        }
        if (query == null || query.isEmpty()) {
            return false;
        }
        String replacement = getClipboardText(context);
        if (replacement == null) {
            replacement = "";
        }
        String updated = text.replace(query, replacement);
        if (updated.equals(text)) {
            return false;
        }
        return replaceRange(connection, 0, text.length(), updated);
    }

    private static String getEditorText(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null || extracted.text == null) {
            return null;
        }
        return extracted.text.toString();
    }

    private static ExtractedText getExtracted(InputConnection connection) {
        try {
            return connection.getExtractedText(new ExtractedTextRequest(), 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int clamp(int value, int max) {
        if (value < 0) {
            return 0;
        }
        return Math.min(value, Math.max(0, max));
    }

    private static boolean setSelection(InputConnection connection, int start, int end) {
        try {
            connection.beginBatchEdit();
            boolean ok = connection.setSelection(start, end);
            connection.endBatchEdit();
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean replaceRange(InputConnection connection, int start, int end,
            String replacement) {
        try {
            connection.beginBatchEdit();
            connection.finishComposingText();
            connection.setSelection(Math.min(start, end), Math.max(start, end));
            boolean ok = connection.commitText(replacement, 1);
            connection.endBatchEdit();
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
