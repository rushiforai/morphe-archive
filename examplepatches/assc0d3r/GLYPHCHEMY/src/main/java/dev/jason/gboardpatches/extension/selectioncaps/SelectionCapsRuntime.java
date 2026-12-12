package dev.jason.gboardpatches.extension.selectioncaps;

import android.text.TextUtils;
import android.view.KeyEvent;

import java.util.Locale;

/**
 * Runtime for Selection Caps Cycling patch.
 * Handles cycling through case options for selected text:
 * lowercase, UPPERCASE, Title Case, Sentence case.
 */
public final class SelectionCapsRuntime {
    private static final String TAG = "SelectionCapsRuntime";

    // Case cycle states
    private static final int CASE_LOWER = 0;
    private static final int CASE_UPPER = 1;
    private static final int CASE_TITLE = 2;
    private static final int CASE_SENTENCE = 3;
    private static final int CASE_COUNT = 4;

    // Per-selection case state
    private static int lastSelectionCase = CASE_LOWER;
    private static CharSequence lastSelectedText = null;
    private static int lastSelectionStart = -1;
    private static int lastSelectionEnd = -1;

    private SelectionCapsRuntime() {
    }

    /**
     * Hook: SelectionManager.nextSelectionCaseForKeyEvent
     * Called when user triggers case cycling (e.g., Shift+Space or custom shortcut).
     * Returns true if the case was cycled and text was transformed.
     */
    public static boolean onNextSelectionCase(
            com.google.android.libraries.inputmethod.selection.SelectionManager manager,
            KeyEvent event) {
        if (manager == null || event == null) return false;

        // Only handle specific key combinations (e.g., Shift+Space or custom)
        if (!isCaseCycleTrigger(event)) {
            return false;
        }

        // Get current selection
        CharSequence selectedText = getSelectedText(manager);
        int selStart = getSelectionStart(manager);
        int selEnd = getSelectionEnd(manager);

        if (TextUtils.isEmpty(selectedText) || selStart < 0 || selEnd <= selStart) {
            return false;
        }

        // Check if selection changed - reset cycle
        if (!selectedText.equals(lastSelectedText) || selStart != lastSelectionStart || selEnd != lastSelectionEnd) {
            lastSelectionCase = CASE_LOWER;
            lastSelectedText = selectedText.toString();
            lastSelectionStart = selStart;
            lastSelectionEnd = selEnd;
        }

        // Cycle to next case
        lastSelectionCase = (lastSelectionCase + 1) % CASE_COUNT;

        // Apply transformation
        CharSequence transformed = applyCaseTransform(selectedText, lastSelectionCase);
        if (transformed != null && !transformed.equals(selectedText)) {
            replaceSelection(manager, transformed);
            return true;
        }

        return false;
    }

    /**
     * Hook: TextProcessor.onSelectionCaseChanged
     * Called when the selection case changes externally (e.g., via UI).
     * Updates internal state to stay in sync.
     */
    public static void onSelectionCaseChanged(
            com.google.android.libraries.inputmethod.compat.TextProcessor processor,
            int newCase) {
        if (processor == null) return;

        // Map external case constants to our internal states
        // This keeps our cycle in sync with any external changes
        switch (newCase) {
            case 0: // Lowercase
                lastSelectionCase = CASE_LOWER;
                break;
            case 1: // Uppercase
                lastSelectionCase = CASE_UPPER;
                break;
            case 2: // Title case
                lastSelectionCase = CASE_TITLE;
                break;
            case 3: // Sentence case
                lastSelectionCase = CASE_SENTENCE;
                break;
            default:
                // Unknown case, reset
                lastSelectionCase = CASE_LOWER;
        }

        // Update cached selection
        CharSequence selectedText = getSelectedTextFromProcessor(processor);
        if (!TextUtils.isEmpty(selectedText)) {
            lastSelectedText = selectedText.toString();
            lastSelectionStart = getSelectionStartFromProcessor(processor);
            lastSelectionEnd = getSelectionEndFromProcessor(processor);
        }
    }

    /**
     * Checks if the key event should trigger case cycling.
     * Default: Shift + Space (common shortcut for case cycling).
     */
    private static boolean isCaseCycleTrigger(KeyEvent event) {
        // Shift + Space (KeyEvent.KEYCODE_SPACE = 62)
        return event.getKeyCode() == KeyEvent.KEYCODE_SPACE
                && (event.getMetaState() & KeyEvent.META_SHIFT_ON) != 0
                && event.getAction() == KeyEvent.ACTION_DOWN;
    }

    /**
     * Gets the currently selected text from SelectionManager.
     */
    private static CharSequence getSelectedText(
            com.google.android.libraries.inputmethod.selection.SelectionManager manager) {
        try {
            // Use reflection to access internal selection
            java.lang.reflect.Method getSelectedText = manager.getClass()
                    .getDeclaredMethod("getSelectedText");
            getSelectedText.setAccessible(true);
            return (CharSequence) getSelectedText.invoke(manager);
        } catch (Throwable ignored) {
        }
        return "";
    }

    /**
     * Gets the selection start from SelectionManager.
     */
    private static int getSelectionStart(
            com.google.android.libraries.inputmethod.selection.SelectionManager manager) {
        try {
            java.lang.reflect.Method getSelectionStart = manager.getClass()
                    .getDeclaredMethod("getSelectionStart");
            getSelectionStart.setAccessible(true);
            return (Integer) getSelectionStart.invoke(manager);
        } catch (Throwable ignored) {
        }
        return -1;
    }

    /**
     * Gets the selection end from SelectionManager.
     */
    private static int getSelectionEnd(
            com.google.android.libraries.inputmethod.selection.SelectionManager manager) {
        try {
            java.lang.reflect.Method getSelectionEnd = manager.getClass()
                    .getDeclaredMethod("getSelectionEnd");
            getSelectionEnd.setAccessible(true);
            return (Integer) getSelectionEnd.invoke(manager);
        } catch (Throwable ignored) {
        }
        return -1;
    }

    /**
     * Replaces the current selection with new text.
     */
    private static void replaceSelection(
            com.google.android.libraries.inputmethod.selection.SelectionManager manager,
            CharSequence newText) {
        try {
            java.lang.reflect.Method replaceSelection = manager.getClass()
                    .getDeclaredMethod("replaceSelection", CharSequence.class);
            replaceSelection.setAccessible(true);
            replaceSelection.invoke(manager, newText);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Gets selected text from TextProcessor.
     */
    private static CharSequence getSelectedTextFromProcessor(
            com.google.android.libraries.inputmethod.compat.TextProcessor processor) {
        try {
            java.lang.reflect.Method getText = processor.getClass()
                    .getDeclaredMethod("getText");
            getText.setAccessible(true);
            CharSequence text = (CharSequence) getText.invoke(processor);
            if (text != null) {
                int start = getSelectionStartFromProcessor(processor);
                int end = getSelectionEndFromProcessor(processor);
                if (start >= 0 && end > start && end <= text.length()) {
                    return text.subSequence(start, end);
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /**
     * Gets selection start from TextProcessor.
     */
    private static int getSelectionStartFromProcessor(
            com.google.android.libraries.inputmethod.compat.TextProcessor processor) {
        try {
            java.lang.reflect.Method getSelectionStart = processor.getClass()
                    .getDeclaredMethod("getSelectionStart");
            getSelectionStart.setAccessible(true);
            return (Integer) getSelectionStart.invoke(processor);
        } catch (Throwable ignored) {
        }
        return -1;
    }

    /**
     * Gets selection end from TextProcessor.
     */
    private static int getSelectionEndFromProcessor(
            com.google.android.libraries.inputmethod.compat.TextProcessor processor) {
        try {
            java.lang.reflect.Method getSelectionEnd = processor.getClass()
                    .getDeclaredMethod("getSelectionEnd");
            getSelectionEnd.setAccessible(true);
            return (Integer) getSelectionEnd.invoke(processor);
        } catch (Throwable ignored) {
        }
        return -1;
    }

    /**
     * Applies case transformation to text based on case state.
     */
    private static CharSequence applyCaseTransform(CharSequence text, int caseState) {
        if (TextUtils.isEmpty(text)) return text;

        String input = text.toString();

        switch (caseState) {
            case CASE_LOWER:
                return input.toLowerCase(Locale.getDefault());
            case CASE_UPPER:
                return input.toUpperCase(Locale.getDefault());
            case CASE_TITLE:
                return toTitleCase(input);
            case CASE_SENTENCE:
                return toSentenceCase(input);
            default:
                return input;
        }
    }

    /**
     * Converts text to Title Case (first letter of each word capitalized).
     */
    private static String toTitleCase(String input) {
        if (TextUtils.isEmpty(input)) return input;

        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : input.toCharArray()) {
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                result.append(c);
                capitalizeNext = true;
            } else if (capitalizeNext) {
                result.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                result.append(Character.toLowerCase(c));
            }
        }

        return result.toString();
    }

    /**
     * Converts text to Sentence Case (first letter of first word capitalized, rest lowercase).
     */
    private static String toSentenceCase(String input) {
        if (TextUtils.isEmpty(input)) return input;

        String lower = input.toLowerCase(Locale.getDefault());
        if (lower.length() == 0) return lower;

        // Capitalize first non-whitespace character
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) {
                return lower.substring(0, i) + Character.toUpperCase(c) + lower.substring(i + 1);
            }
        }

        return lower;
    }

    /**
     * Clears internal state (call when selection is cleared).
     */
    public static void clearState() {
        lastSelectionCase = CASE_LOWER;
        lastSelectedText = null;
        lastSelectionStart = -1;
        lastSelectionEnd = -1;
    }
}