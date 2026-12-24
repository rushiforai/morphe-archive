package dev.jason.gboardpatches.extension.vietextras;

import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.inputmethod.InputConnection;

import java.util.Map;

/** Replaces a typed shortcut by its full text as soon as a space or punctuation follows it. */
final class TextShortcuts {
    private static final long COOLDOWN_MS = 200;
    private static final int LENGTH = 40;
    private static long quietUntil;

    private TextShortcuts() {
    }

    static void onSelectionUpdated(InputMethodService service, int oldEnd, int newStart, int newEnd) {
        if (newStart != newEnd || newStart != oldEnd + 1) return;
        if (SystemClock.uptimeMillis() < quietUntil) return;
        if (ExtrasSettings.shortcuts(service).isEmpty()) return;
        // Reading the text means waiting for the app, so not after every letter.
        if (!TelexSwipe.mayHaveEndedWord()) return;
        // Let Gboard finish handling the key first.
        KeyboardHost.MAIN.post(() -> KeyboardHost.attempt("shortcut", () -> expand(service)));
    }

    private static void expand(InputMethodService service) {
        if (!KeyboardHost.isPlainText(service.getCurrentInputEditorInfo())) return;
        InputConnection connection = service.getCurrentInputConnection();
        CharSequence before = connection == null ? null : connection.getTextBeforeCursor(LENGTH, 0);
        if (before == null) return;
        String[] change = match(before.toString(), ExtrasSettings.shortcuts(service));
        if (change == null) return;
        quietUntil = SystemClock.uptimeMillis() + COOLDOWN_MS;
        connection.beginBatchEdit();
        try {
            connection.finishComposingText();
            connection.deleteSurroundingText(change[0].length(), 0);
            connection.commitText(change[1], 1);
        } finally {
            connection.endBatchEdit();
        }
    }

    /** {text to delete, text to insert}, or null. */
    static String[] match(String before, Map<String, String> shortcuts) {
        int end = before.length() - 1;
        if (end < 1 || " ,.!?;:\n".indexOf(before.charAt(end)) < 0) return null;
        int start = end;
        while (start > 0 && !Character.isWhitespace(before.charAt(start - 1))) start--;
        // Cut off at the front, so there is no telling where it began.
        if (start == 0 && before.length() >= LENGTH) return null;
        String typed = before.substring(start, end);
        String full = shortcuts.get(ExtrasSettings.normalize(typed));
        while (full == null && start < end && "([{\"'\u201C\u2018".indexOf(before.charAt(start)) >= 0) {
            typed = before.substring(++start, end);
            full = shortcuts.get(ExtrasSettings.normalize(typed));
        }
        if (full == null || typed.isEmpty()) return null;
        if (Character.isUpperCase(typed.charAt(0))) full = TelexSwipe.capitalize(full);
        return new String[]{before.substring(start), full + before.charAt(end)};
    }
}
