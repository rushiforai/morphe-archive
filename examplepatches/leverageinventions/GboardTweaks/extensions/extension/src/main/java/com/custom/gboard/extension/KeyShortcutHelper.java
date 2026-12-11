package com.custom.gboard.extension;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.SystemClock;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime editor actions invoked by KeyShortcutPatch.
 */
public final class KeyShortcutHelper {

    /*************************************************************************
     * CONFIGURATION & ACTION CONSTANTS
     *************************************************************************/

    // Text used by Indent (T) and Unindent (R). Change to "\t" for a literal tab character.
    private static final String TAB_TEXT = "    ";

    private static final int SPECIAL_ACTION_FLAG = 0x20000000;
    public static final int SPECIAL_INDENT = SPECIAL_ACTION_FLAG | 0x1;
    public static final int SPECIAL_DOC_START = SPECIAL_ACTION_FLAG | 0x2;
    public static final int SPECIAL_DOC_END = SPECIAL_ACTION_FLAG | 0x3;
    public static final int SPECIAL_LINE_START = SPECIAL_ACTION_FLAG | 0x4;
    public static final int SPECIAL_LINE_END = SPECIAL_ACTION_FLAG | 0x5;
    public static final int SPECIAL_SELECT_LINE = SPECIAL_ACTION_FLAG | 0x6;
    public static final int SPECIAL_CASE_UPPER = SPECIAL_ACTION_FLAG | 0x7;
    public static final int SPECIAL_CASE_LOWER = SPECIAL_ACTION_FLAG | 0x8;
    public static final int SPECIAL_CASE_CAPITALIZE = SPECIAL_ACTION_FLAG | 0x9;
    public static final int SPECIAL_UNINDENT = SPECIAL_ACTION_FLAG | 0xA;
    public static final int SPECIAL_SELECT_WORD = SPECIAL_ACTION_FLAG | 0xB;
    public static final int SPECIAL_TOGGLE_COMMENT = SPECIAL_ACTION_FLAG | 0xC;
    public static final int SPECIAL_CLEAR_ALL = SPECIAL_ACTION_FLAG | 0xD;
    public static final int SPECIAL_UNDO = SPECIAL_ACTION_FLAG | 0xE;
    public static final int SPECIAL_REDO = SPECIAL_ACTION_FLAG | 0xF;
    public static final int SPECIAL_CASUAL_MSG = SPECIAL_ACTION_FLAG | 0x10;
    public static final int SPECIAL_FIND_NEXT = SPECIAL_ACTION_FLAG | 0x11;
    public static final int SPECIAL_FIND_PREV = SPECIAL_ACTION_FLAG | 0x12;
    public static final int SPECIAL_REPLACE_ALL = SPECIAL_ACTION_FLAG | 0x13;
    public static final int SPECIAL_SELECT_ALL = SPECIAL_ACTION_FLAG | 0x14;
    public static final int SPECIAL_COPY = SPECIAL_ACTION_FLAG | 0x15;
    public static final int SPECIAL_CUT = SPECIAL_ACTION_FLAG | 0x16;
    public static final int SPECIAL_PASTE_PLAIN = SPECIAL_ACTION_FLAG | 0x17;
    public static final int SPECIAL_PASTE_FORMATTED = SPECIAL_ACTION_FLAG | 0x18;
    public static final int SPECIAL_FORWARD_DEL = SPECIAL_ACTION_FLAG | 0x19;
    public static final int SPECIAL_ESCAPE = SPECIAL_ACTION_FLAG | 0x1A;
    public static final int SPECIAL_DIGIT_SNIPPET_BASE = SPECIAL_ACTION_FLAG | 0x100;

    private static final int CONTEXT_MENU_SELECT_ALL = 0x0102001F; // android.R.id.selectAll
    private static final int CONTEXT_MENU_PASTE = 0x01020022; // android.R.id.paste

    private static final String LINE_COMMENT_PREFIX = "// ";
    private static final String BLOCK_COMMENT_OPEN = "/* ";
    private static final String BLOCK_COMMENT_CLOSE = " */";

    // Matches block comments with flexible whitespace (spaces, tabs, newlines) and optional trailing spaces.
    private static final Pattern BLOCK_COMMENT_PATTERN =
            Pattern.compile("^/\\*\\s([\\s\\S]*)\\s\\*/\\s*$");

    // Precompiled patterns for Casual Message (M).
    private static final Pattern CASUAL_CONSECUTIVE_QUESTIONS =
            Pattern.compile("\\?\\s*¿?\\s*([A-ZÁÉÍÓÚÜÑa-záéíóúüñ])(?=[^.!?…\\n]*\\?)");
    private static final Pattern CASUAL_OPEN_MARKS =
            Pattern.compile("[¿¡]");
    private static final Pattern CASUAL_ELLIPSIS =
            Pattern.compile("(\\.{2,}|…)\\s*([A-ZÁÉÍÓÚÜÑ])");
    private static final Pattern CASUAL_PERIOD_MID =
            Pattern.compile("(?<!\\.)\\.(?!\\.)\\s+([A-ZÁÉÍÓÚÜÑ])");
    private static final Pattern CASUAL_TRAILING_PERIOD =
            Pattern.compile("(?<!\\.)\\.(?!\\.)$");

    // In-memory last search query shared by Find Next (N), Find Previous (P), and Replace All (O).
    private static volatile String lastSearchQuery = "";

    private KeyShortcutHelper() {
    }

    /*************************************************************************
     * MAIN DISPATCHER & SHARED HELPERS
     *************************************************************************/

    public static boolean hasDigitSnippet(int digit) {
        return !CustomSettingsHelper.getSnippet(digit).isEmpty();
    }

    public static boolean perform(
            Context context,
            InputConnection connection,
            int actionId,
            boolean selectAllWhenUnselected) {
        if (connection == null) {
            return false;
        }
        if (actionId >= SPECIAL_DIGIT_SNIPPET_BASE && actionId <= SPECIAL_DIGIT_SNIPPET_BASE + 9) {
            return performDigitSnippet(context, connection, actionId - SPECIAL_DIGIT_SNIPPET_BASE);
        }
        switch (actionId) {
            case SPECIAL_INDENT:
                return performIndent(connection);
            case SPECIAL_UNINDENT:
                return performUnindent(connection);
            case SPECIAL_DOC_START:
                return connection.setSelection(0, 0);
            case SPECIAL_DOC_END:
                return performDocEnd(connection);
            case SPECIAL_LINE_START:
            case SPECIAL_LINE_END:
            case SPECIAL_SELECT_LINE:
                return performLineAction(connection, actionId);
            case SPECIAL_CASE_UPPER:
            case SPECIAL_CASE_LOWER:
            case SPECIAL_CASE_CAPITALIZE:
                return performCaseAction(connection, actionId);
            case SPECIAL_SELECT_WORD:
                return performSmartWordSelect(connection);
            case SPECIAL_TOGGLE_COMMENT:
                return performToggleComment(connection);
            case SPECIAL_CLEAR_ALL:
                return performClearAll(connection);
            case SPECIAL_SELECT_ALL:
                return sendCtrlKey(connection, KeyEvent.KEYCODE_A, false);
            case SPECIAL_COPY:
                return performCopyOrCut(connection, false, selectAllWhenUnselected);
            case SPECIAL_CUT:
                return performCopyOrCut(connection, true, selectAllWhenUnselected);
            case SPECIAL_PASTE_PLAIN:
                return performPastePlain(context, connection);
            case SPECIAL_PASTE_FORMATTED:
                return performPasteFormatted(connection);
            case SPECIAL_FORWARD_DEL:
                return sendKey(connection, KeyEvent.KEYCODE_FORWARD_DEL);
            case SPECIAL_ESCAPE:
                return sendKey(connection, KeyEvent.KEYCODE_ESCAPE);
            case SPECIAL_UNDO:
                return sendCtrlKey(connection, KeyEvent.KEYCODE_Z, false);
            case SPECIAL_REDO:
                return sendCtrlKey(connection, KeyEvent.KEYCODE_Z, true);
            case SPECIAL_CASUAL_MSG:
                return performCasualMessage(connection);
            case SPECIAL_FIND_NEXT:
                return performFind(connection, true);
            case SPECIAL_FIND_PREV:
                return performFind(connection, false);
            case SPECIAL_REPLACE_ALL:
                return performReplaceAll(context, connection);
            default:
                return false;
        }
    }

    private static boolean performDigitSnippet(
            Context context,
            InputConnection connection,
            int digit) {
        if (context != null) {
            CustomSettingsHelper.ensureInitialized(context);
        }
        String snippet = CustomSettingsHelper.getSnippet(digit);
        if (snippet.isEmpty()) {
            return false;
        }
        connection.beginBatchEdit();
        connection.commitText(snippet, 1);
        connection.endBatchEdit();
        return true;
    }

    private static ExtractedText getExtracted(InputConnection connection) {
        ExtractedText extracted = connection.getExtractedText(new ExtractedTextRequest(), 0);
        return (extracted != null && extracted.text != null) ? extracted : null;
    }

    private static int clamp(int value, int max) {
        if (value < 0) return 0;
        return Math.min(value, max);
    }

    /*************************************************************************
     * HARDWARE SHORTCUTS (A, C, X, F, D, Q, Z, Y), PLAIN PASTE (V) & CLEAR ALL (G)
     *************************************************************************/

    private static boolean sendKeyEvent(InputConnection connection, int keyCode, int metaState) {
        long now = SystemClock.uptimeMillis();
        int flags = KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE;
        KeyEvent down = new KeyEvent(
                now, now, KeyEvent.ACTION_DOWN, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags);
        KeyEvent up = new KeyEvent(
                now, now, KeyEvent.ACTION_UP, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags);
        connection.sendKeyEvent(down);
        connection.sendKeyEvent(up);
        return true;
    }

    private static boolean sendKey(InputConnection connection, int keyCode) {
        return sendKeyEvent(connection, keyCode, 0);
    }

    private static boolean sendCtrlKey(InputConnection connection, int keyCode, boolean shift) {
        int metaState = KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
        if (shift) {
            metaState |= KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON;
        }
        return sendKeyEvent(connection, keyCode, metaState);
    }

    private static boolean performPasteFormatted(InputConnection connection) {
        if (connection.performContextMenuAction(CONTEXT_MENU_PASTE)) {
            return true;
        }
        return sendCtrlKey(connection, KeyEvent.KEYCODE_V, false);
    }

    private static boolean performCopyOrCut(
            InputConnection connection,
            boolean isCut,
            boolean selectAllWhenUnselected) {
        int keyCode = isCut ? KeyEvent.KEYCODE_X : KeyEvent.KEYCODE_C;
        if (!selectAllWhenUnselected) {
            return sendCtrlKey(connection, keyCode, false);
        }

        CharSequence selected = connection.getSelectedText(0);
        boolean hasSelection = selected != null && selected.length() > 0;
        if (!hasSelection) {
            ExtractedText extracted = getExtracted(connection);
            if (extracted != null) {
                if (extracted.text.length() == 0) {
                    return false;
                }
                hasSelection = extracted.selectionStart != extracted.selectionEnd;
            }
        }
        if (!hasSelection) {
            sendCtrlKey(connection, KeyEvent.KEYCODE_A, false);
        }
        return sendCtrlKey(connection, keyCode, false);
    }

    private static boolean performPastePlain(Context context, InputConnection connection) {
        String clipText = getClipboardText(context);
        if (clipText == null || clipText.isEmpty()) {
            return false;
        }
        connection.beginBatchEdit();
        connection.commitText(clipText, 1);
        connection.endBatchEdit();
        return true;
    }

    private static String getClipboardText(Context context) {
        if (context == null) {
            return null;
        }
        ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager == null || !manager.hasPrimaryClip()) {
            return null;
        }
        ClipData clip = manager.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) {
            return null;
        }
        // Use getText() rather than coerceToText() so non-text clips (e.g. images) are ignored safely.
        CharSequence text = clip.getItemAt(0).getText();
        return text != null ? text.toString() : null;
    }

    private static boolean performClearAll(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted != null) {
            int len = extracted.text.length();
            if (len == 0) {
                return false;
            }
            int start = extracted.startOffset;
            connection.beginBatchEdit();
            connection.setSelection(start, start + len);
            connection.commitText("", 1);
            connection.endBatchEdit();
            return true;
        }
        connection.beginBatchEdit();
        connection.performContextMenuAction(CONTEXT_MENU_SELECT_ALL);
        connection.commitText("", 1);
        connection.endBatchEdit();
        return true;
    }

    /*************************************************************************
     * DOCUMENT & LINE NAVIGATION / TWO-STEP LINE SELECTION (B, E, H, J, K)
     *************************************************************************/

    private static boolean performDocEnd(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        int endPos = extracted.startOffset + extracted.text.length();
        return connection.setSelection(endPos, endPos);
    }

    private static boolean performLineAction(InputConnection connection, int actionId) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        int startOffset = extracted.startOffset;
        int cursor = clamp(extracted.selectionEnd, len);

        if (actionId == SPECIAL_LINE_START) {
            int prevNewline = text.lastIndexOf('\n', cursor - 1);
            int pos = startOffset + prevNewline + 1;
            return connection.setSelection(pos, pos);
        }
        if (actionId == SPECIAL_LINE_END) {
            int nextNewline = text.indexOf('\n', cursor);
            int pos = startOffset + (nextNewline >= 0 ? nextNewline : len);
            return connection.setSelection(pos, pos);
        }

        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);

        int newStart;
        int newEnd;

        if (selStart == selEnd) {
            int prevNewline = text.lastIndexOf('\n', selStart - 1);
            int nextNewline = text.indexOf('\n', selStart);
            int lineStart = prevNewline + 1;
            int lineEnd = nextNewline >= 0 ? nextNewline : len;

            if (lineStart == lineEnd && prevNewline >= 0) {
                newStart = prevNewline;
                newEnd = lineEnd;
            } else {
                newStart = lineStart;
                newEnd = lineEnd;
            }
        } else {
            if (text.charAt(selStart) == '\n') {
                newStart = selStart;
            } else {
                int prevNewline = text.lastIndexOf('\n', selStart - 1);
                newStart = prevNewline >= 0 ? prevNewline : 0;
            }

            int effectiveEnd = (selEnd > selStart && text.charAt(selEnd - 1) == '\n')
                    ? selEnd - 1
                    : selEnd;
            int nextNewline = text.indexOf('\n', effectiveEnd);
            newEnd = nextNewline >= 0 ? nextNewline : len;
        }

        if (newStart == selStart && newEnd == selEnd) {
            return false;
        }
        return connection.setSelection(startOffset + newStart, startOffset + newEnd);
    }

    /*************************************************************************
     * INDENT & UNINDENT (T, R)
     *************************************************************************/

    private static boolean performIndent(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return connection.commitText(TAB_TEXT, 1);
        }
        String text = extracted.text.toString();
        int len = text.length();
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);

        if (selStart == selEnd) {
            return connection.commitText(TAB_TEXT, 1);
        }

        int blockStart = text.lastIndexOf('\n', selStart - 1) + 1;
        int effectiveEnd = (text.charAt(selEnd - 1) == '\n') ? selEnd - 1 : selEnd;
        int nextNewline = text.indexOf('\n', effectiveEnd);
        int blockEnd = nextNewline >= 0 ? nextNewline : len;

        String[] lines = text.substring(blockStart, blockEnd).split("\n", -1);
        int addedPerLine = TAB_TEXT.length();
        StringBuilder indented = new StringBuilder(blockEnd - blockStart + lines.length * addedPerLine);
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) indented.append('\n');
            indented.append(TAB_TEXT).append(lines[i]);
        }

        int newLen = len + lines.length * addedPerLine;
        int newSelStart = clamp(selStart + addedPerLine, newLen);
        int newSelEnd = clamp(selEnd + lines.length * addedPerLine, newLen);

        connection.beginBatchEdit();
        connection.setSelection(startOffset + blockStart, startOffset + blockEnd);
        connection.commitText(indented.toString(), 1);
        connection.setSelection(startOffset + newSelStart, startOffset + newSelEnd);
        connection.endBatchEdit();
        return true;
    }

    private static boolean performUnindent(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);
        boolean hadSelection = selStart < selEnd;

        if (!hadSelection) {
            int removed = countIndentBeforeCursor(text, selStart);
            if (removed == 0) {
                return false;
            }
            int newPos = startOffset + selStart - removed;
            connection.beginBatchEdit();
            connection.setSelection(newPos, startOffset + selStart);
            connection.commitText("", 1);
            connection.endBatchEdit();
            return true;
        }

        int blockStart = text.lastIndexOf('\n', selStart - 1) + 1;
        int effectiveEnd = (text.charAt(selEnd - 1) == '\n') ? selEnd - 1 : selEnd;
        int nextNewline = text.indexOf('\n', effectiveEnd);
        int blockEnd = nextNewline >= 0 ? nextNewline : len;

        String[] lines = text.substring(blockStart, blockEnd).split("\n", -1);
        StringBuilder unindented = new StringBuilder(blockEnd - blockStart);
        int removedFirstLine = 0;
        int totalRemoved = 0;

        for (int i = 0; i < lines.length; i++) {
            if (i > 0) unindented.append('\n');
            String line = lines[i];
            int removed = countLeadingIndent(line);
            if (i == 0) removedFirstLine = removed;
            totalRemoved += removed;
            unindented.append(line.substring(removed));
        }

        if (totalRemoved == 0) {
            return false;
        }

        int newLen = len - totalRemoved;
        int newSelStart = clamp(Math.max(blockStart, selStart - removedFirstLine), newLen);
        int newSelEnd = clamp(Math.max(newSelStart, selEnd - totalRemoved), newLen);

        connection.beginBatchEdit();
        connection.setSelection(startOffset + blockStart, startOffset + blockEnd);
        connection.commitText(unindented.toString(), 1);
        connection.setSelection(startOffset + newSelStart, startOffset + newSelEnd);
        connection.endBatchEdit();
        return true;
    }

    private static int countIndentBeforeCursor(String text, int cursor) {
        if (cursor <= 0) {
            return 0;
        }
        int tabLen = TAB_TEXT.length();
        if (tabLen > 0 && cursor >= tabLen
                && text.regionMatches(cursor - tabLen, TAB_TEXT, 0, tabLen)) {
            return tabLen;
        }
        if (text.charAt(cursor - 1) == '\t') {
            return 1;
        }
        int maxSpaces = Math.max(tabLen, 4);
        int count = 0;
        while (count < maxSpaces && cursor - 1 - count >= 0
                && text.charAt(cursor - 1 - count) == ' ') {
            count++;
        }
        return count >= 2 ? count : 0;
    }

    private static int countLeadingIndent(String line) {
        if (line.isEmpty()) {
            return 0;
        }
        if (!TAB_TEXT.isEmpty() && line.startsWith(TAB_TEXT)) {
            return TAB_TEXT.length();
        }
        if (line.charAt(0) == '\t') {
            return 1;
        }
        int maxSpaces = Math.max(TAB_TEXT.length(), 4);
        int count = 0;
        while (count < line.length() && count < maxSpaces && line.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

    /*************************************************************************
     * CASE TRANSFORMATIONS: UPPER, LOWER, SENTENCE / TITLE CASE (U, L, S)
     *************************************************************************/

    private static boolean performCaseAction(InputConnection connection, int actionId) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);
        int origCursor = selEnd;
        boolean hadSelection = selStart < selEnd;

        int targetStart = selStart;
        int targetEnd = selEnd;
        if (!hadSelection) {
            while (targetStart > 0 && Character.isLetter(text.charAt(targetStart - 1))) {
                targetStart--;
            }
            while (targetEnd < len && Character.isLetter(text.charAt(targetEnd))) {
                targetEnd++;
            }
            if (targetStart == targetEnd) {
                return false;
            }
        }

        String original = text.substring(targetStart, targetEnd);
        Locale locale = Locale.getDefault();
        String transformed;
        if (actionId == SPECIAL_CASE_UPPER) {
            transformed = original.toUpperCase(locale);
        } else if (actionId == SPECIAL_CASE_LOWER) {
            transformed = original.toLowerCase(locale);
        } else {
            String sentence = toSentenceCase(original, locale);
            transformed = (hadSelection && sentence.equals(original))
                    ? toTitleCase(original, locale)
                    : sentence;
        }

        if (transformed.equals(original)) {
            return false;
        }

        connection.beginBatchEdit();
        connection.setSelection(startOffset + targetStart, startOffset + targetEnd);
        connection.commitText(transformed, 1);
        if (hadSelection) {
            connection.setSelection(
                    startOffset + targetStart,
                    startOffset + targetStart + transformed.length());
        } else {
            connection.setSelection(startOffset + origCursor, startOffset + origCursor);
        }
        connection.endBatchEdit();
        return true;
    }

    private static String toSentenceCase(String input, Locale locale) {
        String lower = input.toLowerCase(locale);
        StringBuilder result = new StringBuilder(lower.length());
        boolean capitalizeNext = true;
        boolean sawSentenceEnd = false;

        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            if (Character.isLetter(ch)) {
                if (capitalizeNext) {
                    result.append(String.valueOf(ch).toUpperCase(locale));
                    capitalizeNext = false;
                    sawSentenceEnd = false;
                } else {
                    result.append(ch);
                }
            } else if (ch == '\n') {
                result.append(ch);
                capitalizeNext = true;
                sawSentenceEnd = false;
            } else if (ch == '.' || ch == '!' || ch == '?') {
                result.append(ch);
                sawSentenceEnd = true;
            } else if (Character.isWhitespace(ch)) {
                result.append(ch);
                if (sawSentenceEnd) {
                    capitalizeNext = true;
                    sawSentenceEnd = false;
                }
            } else if (isOpeningPunctuation(ch)) {
                result.append(ch);
            } else {
                result.append(ch);
                sawSentenceEnd = false;
            }
        }
        return result.toString();
    }

    private static String toTitleCase(String input, Locale locale) {
        String lower = input.toLowerCase(locale);
        StringBuilder result = new StringBuilder(lower.length());
        boolean capitalizeNext = true;

        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            if (Character.isLetter(ch)) {
                if (capitalizeNext) {
                    result.append(String.valueOf(ch).toUpperCase(locale));
                    capitalizeNext = false;
                } else {
                    result.append(ch);
                }
            } else {
                result.append(ch);
                capitalizeNext = true;
            }
        }
        return result.toString();
    }

    private static boolean isOpeningPunctuation(char ch) {
        return ch == '¡' || ch == '¿' || ch == '"' || ch == '\''
                || ch == '(' || ch == '[' || ch == '«' || ch == '—';
    }

    /*************************************************************************
     * SMART TWO-STEP WORD SELECTION (W)
     *************************************************************************/

    private static boolean performSmartWordSelect(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);

        int newStart = selStart;
        int newEnd = selEnd;

        if (selStart == selEnd) {
            while (newStart > 0 && Character.isLetter(text.charAt(newStart - 1))) {
                newStart--;
            }
            while (newEnd < len && Character.isLetter(text.charAt(newEnd))) {
                newEnd++;
            }
            if (newStart == newEnd) {
                while (newStart > 0 && Character.isLetterOrDigit(text.charAt(newStart - 1))) {
                    newStart--;
                }
                while (newEnd < len && Character.isLetterOrDigit(text.charAt(newEnd))) {
                    newEnd++;
                }
            }
        } else {
            while (newStart > 0) {
                char prev = text.charAt(newStart - 1);
                if (Character.isLetterOrDigit(prev)) {
                    newStart--;
                } else if (isCompoundSeparator(prev) && newStart >= 2
                        && Character.isLetterOrDigit(text.charAt(newStart - 2))) {
                    newStart--;
                } else {
                    break;
                }
            }
            while (newEnd < len) {
                char next = text.charAt(newEnd);
                if (Character.isLetterOrDigit(next)) {
                    newEnd++;
                } else if (isCompoundSeparator(next) && newEnd + 1 < len
                        && Character.isLetterOrDigit(text.charAt(newEnd + 1))) {
                    newEnd++;
                } else {
                    break;
                }
            }
        }

        if (newStart == selStart && newEnd == selEnd) {
            return false;
        }
        return connection.setSelection(startOffset + newStart, startOffset + newEnd);
    }

    private static boolean isCompoundSeparator(char ch) {
        return ch == '-' || ch == '.' || ch == '_';
    }

    /*************************************************************************
     * SMART COMMENT TOGGLE: LINE & DEPTH-SAFE BLOCK COMMENTS (I)
     *************************************************************************/

    private static boolean performToggleComment(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return connection.commitText(LINE_COMMENT_PREFIX, 1);
        }
        String text = extracted.text.toString();
        int len = text.length();
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);
        int prefixLen = LINE_COMMENT_PREFIX.length();

        if (selStart == selEnd) {
            boolean inWord = selStart > 0 && selStart < len
                    && isWordIdentifierChar(text.charAt(selStart - 1))
                    && isWordIdentifierChar(text.charAt(selStart));
            if (inWord) {
                int lineStart = text.lastIndexOf('\n', selStart - 1) + 1;
                int nextNl = text.indexOf('\n', selStart);
                int lineEnd = nextNl >= 0 ? nextNl : len;
                int textStart = lineStart;
                while (textStart < lineEnd && Character.isWhitespace(text.charAt(textStart))) {
                    textStart++;
                }
                boolean hasLineComment = textStart + prefixLen <= lineEnd
                        && text.regionMatches(textStart, LINE_COMMENT_PREFIX, 0, prefixLen);
                connection.beginBatchEdit();
                if (hasLineComment) {
                    int newCursor = startOffset + Math.max(textStart, selStart - prefixLen);
                    connection.setSelection(startOffset + textStart, startOffset + textStart + prefixLen);
                    connection.commitText("", 1);
                    connection.setSelection(newCursor, newCursor);
                } else {
                    int newCursor = startOffset + selStart + prefixLen;
                    connection.setSelection(startOffset + textStart, startOffset + textStart);
                    connection.commitText(LINE_COMMENT_PREFIX, 1);
                    connection.setSelection(newCursor, newCursor);
                }
                connection.endBatchEdit();
                return true;
            }

            if (selStart >= prefixLen
                    && text.regionMatches(selStart - prefixLen, LINE_COMMENT_PREFIX, 0, prefixLen)) {
                connection.beginBatchEdit();
                connection.setSelection(startOffset + selStart - prefixLen, startOffset + selStart);
                connection.commitText("", 1);
                connection.endBatchEdit();
                return true;
            }
            return connection.commitText(LINE_COMMENT_PREFIX, 1);
        }

        String selected = text.substring(selStart, selEnd);

        if (selected.trim().isEmpty()) {
            return connection.commitText(LINE_COMMENT_PREFIX, 1);
        }

        int openLen = BLOCK_COMMENT_OPEN.length();
        int closeLen = BLOCK_COMMENT_CLOSE.length();

        if (selStart >= openLen && selEnd + closeLen <= len
                && text.regionMatches(selStart - openLen, BLOCK_COMMENT_OPEN, 0, openLen)
                && text.regionMatches(selEnd, BLOCK_COMMENT_CLOSE, 0, closeLen)) {
            String restored = unescapeNestedBlockEnd(selected);
            int newStart = startOffset + selStart - openLen;
            connection.beginBatchEdit();
            connection.setSelection(newStart, startOffset + selEnd + closeLen);
            connection.commitText(restored, 1);
            connection.setSelection(newStart, newStart + restored.length());
            connection.endBatchEdit();
            return true;
        }

        Matcher blockMatcher = BLOCK_COMMENT_PATTERN.matcher(selected);
        if (blockMatcher.matches()) {
            String inner = unescapeNestedBlockEnd(blockMatcher.group(1));
            int newStart = startOffset + selStart;
            connection.beginBatchEdit();
            connection.setSelection(newStart, startOffset + selEnd);
            connection.commitText(inner, 1);
            connection.setSelection(newStart, newStart + inner.length());
            connection.endBatchEdit();
            return true;
        }

        String escaped = escapeNestedBlockEnd(selected);
        String wrapped = BLOCK_COMMENT_OPEN + escaped + BLOCK_COMMENT_CLOSE;
        int innerStart = startOffset + selStart + openLen;
        connection.beginBatchEdit();
        connection.setSelection(startOffset + selStart, startOffset + selEnd);
        connection.commitText(wrapped, 1);
        connection.setSelection(innerStart, innerStart + escaped.length());
        connection.endBatchEdit();
        return true;
    }

    private static boolean isWordIdentifierChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '_';
    }

    private static String escapeNestedBlockEnd(String input) {
        return input.replace("*/", "* /");
    }

    private static String unescapeNestedBlockEnd(String input) {
        int len = input.length();
        StringBuilder result = new StringBuilder(len);
        int depth = 0;
        int i = 0;
        while (i < len) {
            if (i + 1 < len && input.charAt(i) == '/' && input.charAt(i + 1) == '*') {
                depth++;
                result.append("/*");
                i += 2;
            } else if (i + 2 < len
                    && input.charAt(i) == '*'
                    && Character.isWhitespace(input.charAt(i + 1))
                    && input.charAt(i + 2) == '/') {
                if (depth <= 1) {
                    result.append("*/");
                    depth = 0;
                } else {
                    result.append(input, i, i + 3);
                    depth--;
                }
                i += 3;
            } else {
                result.append(input.charAt(i));
                i++;
            }
        }
        return result.toString();
    }

    /*************************************************************************
     * CASUAL MESSAGE FORMATTER (M)
     *************************************************************************/

    private static boolean performCasualMessage(InputConnection connection) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        if (len == 0) {
            return false;
        }
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);
        boolean hadSelection = selStart < selEnd;

        int targetStart = hadSelection ? selStart : 0;
        int targetEnd = hadSelection ? selEnd : len;

        String original = text.substring(targetStart, targetEnd);
        String transformed = formatCasualMessage(original);
        if (transformed.equals(original)) {
            return false;
        }

        connection.beginBatchEdit();
        connection.setSelection(startOffset + targetStart, startOffset + targetEnd);
        connection.commitText(transformed, 1);
        if (hadSelection) {
            connection.setSelection(
                    startOffset + targetStart,
                    startOffset + targetStart + transformed.length());
        } else {
            int endPos = startOffset + transformed.length();
            connection.setSelection(endPos, endPos);
        }
        connection.endBatchEdit();
        return true;
    }

    private static String formatCasualMessage(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        Locale locale = Locale.getDefault();

        String res = replaceWithTransform(CASUAL_CONSECUTIVE_QUESTIONS, input,
                m -> ", " + m.group(1).toLowerCase(locale));
        res = CASUAL_OPEN_MARKS.matcher(res).replaceAll("");
        res = replaceWithTransform(CASUAL_ELLIPSIS, res,
                m -> m.group(1) + " " + m.group(2).toLowerCase(locale));
        res = replaceWithTransform(CASUAL_PERIOD_MID, res,
                m -> ", " + m.group(1).toLowerCase(locale));
        res = CASUAL_TRAILING_PERIOD.matcher(res).replaceAll("").trim();
        return res;
    }

    private interface MatchReplacer {
        String replace(Matcher matcher);
    }

    private static String replaceWithTransform(Pattern pattern, String input, MatchReplacer replacer) {
        Matcher matcher = pattern.matcher(input);
        StringBuffer buffer = new StringBuffer(input.length());
        while (matcher.find()) {
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacer.replace(matcher)));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    /*************************************************************************
     * FIND NEXT, FIND PREVIOUS & REPLACE ALL (N, P, O)
     *************************************************************************/

    private static boolean performFind(InputConnection connection, boolean forward) {
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        if (len == 0) {
            return false;
        }
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);
        boolean hadSelection = selStart < selEnd;

        String query;
        if (hadSelection) {
            query = text.substring(selStart, selEnd);
            lastSearchQuery = query;
        } else if (lastSearchQuery != null && !lastSearchQuery.isEmpty()) {
            query = lastSearchQuery;
        } else {
            int wordStart = selStart;
            int wordEnd = selStart;
            while (wordStart > 0 && Character.isLetter(text.charAt(wordStart - 1))) {
                wordStart--;
            }
            while (wordEnd < len && Character.isLetter(text.charAt(wordEnd))) {
                wordEnd++;
            }
            if (wordStart == wordEnd) {
                return false;
            }
            query = text.substring(wordStart, wordEnd);
            lastSearchQuery = query;
            selStart = wordStart;
            selEnd = wordEnd;
            hadSelection = true;
        }

        Pattern pattern = Pattern.compile(query, Pattern.LITERAL | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = pattern.matcher(text);

        int matchStart = -1;
        int matchEnd = -1;

        if (forward) {
            int searchFrom = hadSelection ? selEnd : selStart;
            if (searchFrom <= len && matcher.find(searchFrom)) {
                matchStart = matcher.start();
                matchEnd = matcher.end();
            } else if (matcher.find(0)) {
                matchStart = matcher.start();
                matchEnd = matcher.end();
            }
        } else {
            int lastBeforeStart = -1;
            int lastBeforeEnd = -1;
            int wrapStart = -1;
            int wrapEnd = -1;

            while (matcher.find()) {
                int s = matcher.start();
                int e = matcher.end();
                boolean isBefore = hadSelection ? (e <= selStart) : (s < selStart);
                if (isBefore) {
                    lastBeforeStart = s;
                    lastBeforeEnd = e;
                }
                wrapStart = s;
                wrapEnd = e;
            }

            if (lastBeforeStart >= 0) {
                matchStart = lastBeforeStart;
                matchEnd = lastBeforeEnd;
            } else if (wrapStart >= 0) {
                matchStart = wrapStart;
                matchEnd = wrapEnd;
            }
        }

        if (matchStart < 0) {
            return false;
        }
        return connection.setSelection(startOffset + matchStart, startOffset + matchEnd);
    }

    private static boolean performReplaceAll(Context context, InputConnection connection) {
        String replacement = getClipboardText(context);
        if (replacement == null) {
            return false;
        }
        ExtractedText extracted = getExtracted(connection);
        if (extracted == null) {
            return false;
        }
        String text = extracted.text.toString();
        int len = text.length();
        if (len == 0) {
            return false;
        }
        int startOffset = extracted.startOffset;
        int selStart = clamp(Math.min(extracted.selectionStart, extracted.selectionEnd), len);
        int selEnd = clamp(Math.max(extracted.selectionStart, extracted.selectionEnd), len);
        int origCursor = selEnd;

        String query;
        if (selStart < selEnd) {
            query = text.substring(selStart, selEnd);
            lastSearchQuery = query;
        } else if (lastSearchQuery != null && !lastSearchQuery.isEmpty()) {
            query = lastSearchQuery;
        } else {
            return false;
        }

        Pattern pattern = Pattern.compile(query, Pattern.LITERAL | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        String replaced = pattern.matcher(text).replaceAll(Matcher.quoteReplacement(replacement));
        if (replaced.equals(text)) {
            return false;
        }

        int newCursor = startOffset + Math.min(origCursor, replaced.length());
        connection.beginBatchEdit();
        connection.setSelection(startOffset, startOffset + len);
        connection.commitText(replaced, 1);
        connection.setSelection(newCursor, newCursor);
        connection.endBatchEdit();
        return true;
    }
}
