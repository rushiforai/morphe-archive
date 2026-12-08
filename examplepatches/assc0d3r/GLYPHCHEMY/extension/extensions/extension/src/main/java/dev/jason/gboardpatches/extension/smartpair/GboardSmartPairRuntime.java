package dev.jason.gboardpatches.extension.smartpair;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import dev.jason.gboardpatches.extension.ime.ImeService;

/**
 * Smart Pair Auto-Close &amp; Wrap Selection.
 *
 * <p>The hooks sit on Gboard's own InputConnection wrappers rather than on key events, so they keep
 * working when Gboard reshuffles its soft-key definitions. The runner passes the live
 * {@link InputConnection} into every entry point; nothing here reaches back through the service to
 * find it.</p>
 *
 * <p>Commit is handled by doing the edit here and telling the caller to skip the stock commit.
 * Delete is handled the same way: the cursor is between an empty, enabled pair, so both characters
 * go in one batch edit. Every path is wrapped in catch blocks and returns {@code false} on any
 * surprise, which leaves the stock keyboard behaviour untouched.</p>
 */
public final class GboardSmartPairRuntime {

    private static final char[] OPENERS = {'(', '[', '{', '"', '`'};
    private static final char[] CLOSERS = {')', ']', '}', '"', '`'};

    private GboardSmartPairRuntime() {
    }

    /**
     * Called before Gboard's commit funnel runs.
     *
     * @return true when the commit was handled here and the stock commit must be skipped.
     */
    public static boolean beforeCommit(InputConnection connection, CharSequence text,
            int newCursorPosition) {
        try {
            if (connection == null || text == null || text.length() != 1) {
                return false;
            }
            Context context = context();
            if (context == null || !GboardSmartPairSettings.readEnabled(context)) {
                return false;
            }
            if (!isEditorAllowed()) {
                return false;
            }

            char typed = text.charAt(0);
            char closer = matchingCloser(typed);
            if (closer != 0) {
                return handleOpening(connection, context, typed, closer);
            }
            if (matchingOpener(typed) != 0) {
                return skipAutoInsertedCloser(connection, context, typed);
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Called before Gboard's delete funnel runs.
     *
     * @return true when both characters of an empty pair were deleted and the stock delete must be
     *         skipped.
     */
    public static boolean beforeDelete(InputConnection connection, int beforeLength,
            int afterLength) {
        try {
            if (connection == null || beforeLength != 1 || afterLength != 0) {
                return false;
            }
            Context context = context();
            if (context == null || !GboardSmartPairSettings.readEnabled(context)
                    || !GboardSmartPairSettings.readSymmetricBackspace(context)) {
                return false;
            }
            if (!isEditorAllowed()) {
                return false;
            }
            if (hasSelection(connection)) {
                return false;
            }

            CharSequence before = connection.getTextBeforeCursor(1, 0);
            CharSequence after = connection.getTextAfterCursor(1, 0);
            if (before == null || after == null || before.length() != 1 || after.length() != 1) {
                return false;
            }
            char open = before.charAt(0);
            char close = after.charAt(0);
            if (matchingCloser(open) == 0 || matchingCloser(open) != close) {
                return false;
            }

            connection.beginBatchEdit();
            try {
                connection.deleteSurroundingText(1, 1);
            } finally {
                connection.endBatchEdit();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean handleOpening(InputConnection connection, Context context, char open,
            char close) {
        boolean autoClose = GboardSmartPairSettings.readAutoClose(context);
        boolean wrapSelection = GboardSmartPairSettings.readWrapSelection(context);
        if (!autoClose && !wrapSelection) {
            return false;
        }

        CharSequence selected = selectedText(connection);
        if (selected != null && selected.length() > 0) {
            if (!wrapSelection) {
                return false;
            }
            String wrapped = open + selected.toString() + close;
            connection.beginBatchEdit();
            try {
                connection.commitText(wrapped, 1);
            } finally {
                connection.endBatchEdit();
            }
            return true;
        }

        if (!autoClose) {
            return false;
        }
        connection.beginBatchEdit();
        try {
            connection.commitText(String.valueOf(open) + close, 1);
            sendArrow(connection, KeyEvent.KEYCODE_DPAD_LEFT);
        } finally {
            connection.endBatchEdit();
        }
        return true;
    }

    /**
     * Typing the closing character of a pair that is already at the cursor moves over it instead of
     * inserting a second copy.
     */
    private static boolean skipAutoInsertedCloser(InputConnection connection, Context context,
            char typed) {
        if (!GboardSmartPairSettings.readAutoClose(context)) {
            return false;
        }
        if (hasSelection(connection)) {
            return false;
        }
        CharSequence after = connection.getTextAfterCursor(1, 0);
        if (after == null || after.length() != 1 || after.charAt(0) != typed) {
            return false;
        }
        sendArrow(connection, KeyEvent.KEYCODE_DPAD_RIGHT);
        return true;
    }

    private static CharSequence selectedText(InputConnection connection) {
        try {
            return connection.getSelectedText(0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean hasSelection(InputConnection connection) {
        CharSequence selected = selectedText(connection);
        return selected != null && selected.length() > 0;
    }

    private static void sendArrow(InputConnection connection, int keyCode) {
        long now = SystemClock.uptimeMillis();
        connection.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
        connection.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
    }

    private static char matchingCloser(char opener) {
        for (int index = 0; index < OPENERS.length; index++) {
            if (OPENERS[index] == opener) {
                return CLOSERS[index];
            }
        }
        return 0;
    }

    private static char matchingOpener(char closer) {
        for (int index = 0; index < CLOSERS.length; index++) {
            if (CLOSERS[index] == closer) {
                return OPENERS[index];
            }
        }
        return 0;
    }

    /**
     * Password and other credential fields are left exactly as stock Gboard handles them: a stray
     * auto-close in a PIN or password box is worse than a missing convenience.
     */
    private static boolean isEditorAllowed() {
        InputMethodService service = ImeService.get();
        if (service == null) {
            return true;
        }
        EditorInfo info = service.getCurrentInputEditorInfo();
        if (info == null) {
            return true;
        }
        int inputType = info.inputType;
        int inputClass = inputType & EditorInfo.TYPE_MASK_CLASS;
        if (inputClass != EditorInfo.TYPE_CLASS_TEXT) {
            return true;
        }
        int variation = inputType & EditorInfo.TYPE_MASK_VARIATION;
        return variation != EditorInfo.TYPE_TEXT_VARIATION_PASSWORD
                && variation != EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                && variation != EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD;
    }

    private static Context context() {
        InputMethodService service = ImeService.get();
        return service == null ? null : service.getApplicationContext();
    }
}
