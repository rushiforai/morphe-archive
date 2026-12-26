package dev.jason.gboardpatches.extension.typing;

import android.view.inputmethod.InputConnection;

/** Detaches a long composing run before repeated Backspace can re-commit it (wmkeyboard 79e00e094). */
public final class BackspaceComposingGuard {
    public static final int RUN_LENGTH = 64;

    private BackspaceComposingGuard() {}

    public static boolean shouldDetachComposing(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() != RUN_LENGTH) {
            return false;
        }
        for (int i = 0; i < RUN_LENGTH; i++) {
            if (Character.isWhitespace(beforeCursor.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static void beforeBackspace(InputConnection connection) {
        if (connection == null) {
            return;
        }
        try {
            CharSequence before = connection.getTextBeforeCursor(RUN_LENGTH, 0);
            if (shouldDetachComposing(before)) {
                connection.finishComposingText();
            }
        } catch (Throwable ignored) {
        }
    }
}
