package dev.jason.gboardpatches.extension.typing;

import dev.jason.gboardpatches.extension.ime.ImeService;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.util.Locale;

/** Smart double-space full stop guard and web-editor mid-sentence space guard. */
public final class SmartSpaceRuntime {
    public static final String DOUBLE_SPACE_CLOSERS = ")]}\u201d\u00bb\"\u2019'\u203a\u300d\u300f\uff09\uff3d\uff5d\u3009\u300b\u3011";
    public static final String DOUBLE_SPACE_STOP_MARKS = ".!?\u2026\u203d\u0964\u0965\u0589\u17d4\u17d5\u1362\u0f0d\u1c3f\u1c40\u0c6e\u0c6f\u06d4\u06c1\u3002\uff01\uff1f\u061f\u06d4";
    public static final String DOUBLE_SPACE_CLAUSE_MARKS = ",;:\u060c\u061b\u3001\uff0c\uff1b\uff1a";
    public static final int MAX_SCAN = 16;
    private static final long RAPID_SPACE_MS = 900L;

    private static volatile boolean deferredSpaceAfterMark;
    private static long lastSpaceUptimeMs = -1L;

    private SmartSpaceRuntime() {}

    public static void onFinishInput() {
        deferredSpaceAfterMark = false;
        lastSpaceUptimeMs = -1L;
    }

    public static boolean deferredSpaceAfterMark() {
        return deferredSpaceAfterMark;
    }

    public static boolean shouldConsumeSecondSpace(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) {
            return false;
        }
        int end = beforeCursor.length() - 1;
        char trailing = beforeCursor.charAt(end);
        if (!isSpace(trailing)) {
            return false;
        }
        int index = end - 1;
        if (index < 0 || isSpace(beforeCursor.charAt(index))) {
            return false;
        }
        int scanned = 0;
        while (index >= 0 && scanned < MAX_SCAN) {
            char c = beforeCursor.charAt(index);
            if (DOUBLE_SPACE_CLOSERS.indexOf(c) >= 0) {
                index--;
                scanned++;
                continue;
            }
            return DOUBLE_SPACE_STOP_MARKS.indexOf(c) >= 0
                    || DOUBLE_SPACE_CLAUSE_MARKS.indexOf(c) >= 0;
        }
        return false;
    }

    public static boolean isWebEditor(EditorInfo editorInfo, String packageName) {
        return isWebEditor(editorInfo == null ? 0 : editorInfo.inputType, packageName);
    }

    public static boolean isWebEditor(int inputType, String packageName) {
        int clazz = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (clazz == InputType.TYPE_CLASS_TEXT && (variation == InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)) {
            return true;
        }
        if (packageName == null) {
            return false;
        }
        String lower = packageName.toLowerCase(Locale.ROOT);
        return lower.contains("chrome") || lower.contains("firefox") || lower.contains("mozilla")
                || lower.contains("browser") || lower.contains("brave") || lower.contains("edge")
                || lower.equals("com.android.webview");
    }

    public static boolean isAutoSpacePunctuation(CharSequence text) {
        if (text == null || text.length() != 1) {
            return false;
        }
        char c = text.charAt(0);
        return DOUBLE_SPACE_STOP_MARKS.indexOf(c) >= 0
                || DOUBLE_SPACE_CLAUSE_MARKS.indexOf(c) >= 0
                || DOUBLE_SPACE_CLOSERS.indexOf(c) >= 0;
    }

    /** Commit-path entry point: resolves the EditorInfo from the captured IME service. */
    public static void onPunctuationCommitted(InputConnection connection, CharSequence committedText) {
        android.inputmethodservice.InputMethodService service = ImeService.get();
        EditorInfo info = service == null ? null : service.getCurrentInputEditorInfo();
        onPunctuationCommitted(connection, info, committedText);
    }

    /** Called after Gboard commits an auto-spaced punctuation mark in a web editor. */
    public static boolean onPunctuationCommitted(InputConnection connection, EditorInfo editorInfo,
            CharSequence committedText) {
        if (connection == null || !isAutoSpacePunctuation(committedText)) {
            return false;
        }
        if (!isWebEditor(editorInfo, editorInfo == null ? null : editorInfo.packageName)) {
            return false;
        }
        try {
            CharSequence after = connection.getTextAfterCursor(1, 0);
            if (after != null && after.length() > 0 && after.charAt(0) == ' ') {
                deferredSpaceAfterMark = true;
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean onSpacePressed(InputConnection connection, EditorInfo editorInfo) {
        if (connection == null) {
            return false;
        }
        long now = android.os.SystemClock.uptimeMillis();
        boolean rapid = lastSpaceUptimeMs >= 0L && now - lastSpaceUptimeMs <= RAPID_SPACE_MS;
        lastSpaceUptimeMs = now;
        if (deferredSpaceAfterMark) {
            deferredSpaceAfterMark = false;
            return true;
        }
        if (!rapid) {
            return false;
        }
        try {
            CharSequence before = connection.getTextBeforeCursor(MAX_SCAN + 1, 0);
            return shouldConsumeSecondSpace(before);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean onNonSpaceKey(InputConnection connection) {
        if (!deferredSpaceAfterMark || connection == null) {
            return false;
        }
        deferredSpaceAfterMark = false;
        try {
            CharSequence after = connection.getTextAfterCursor(1, 0);
            if (after == null || after.length() == 0 || after.charAt(0) != ' ') {
                return connection.commitText(" ", 1);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean isSpace(char c) {
        return c == ' ' || c == '\u00a0' || c == '\u202f' || Character.isWhitespace(c);
    }
}
