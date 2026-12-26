package dev.jason.gboardpatches.extension.longpressquickactions;

import android.service.quicksettings.TileService;
import android.view.KeyEvent;
import android.view.inputmethod.InputConnection;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import dev.jason.gboardpatches.extension.editing.EditGuardRuntime;

/**
 * Helper for KeyShortcut special actions (ordinal 1–0x17).
 * These are dispatched via {@link GboardLongPressQuickActionsPolicy#ROUTE_SHORTCUT_HELPER}.
 */
public final class KeyShortcutHelper {
    private KeyShortcutHelper() {
    }

    /** Base for dynamic snippet slots 0–9 (ORed with the digit 0–9). */
    public static final int SPECIAL_DIGIT_SNIPPET_BASE = 0x20000100;

    /**
     * Checks if the given ordinal corresponds to a special KeyShortcutHelper action.
     * Valid ordinals: 1–0x17 (1–23).
     */
    public static boolean isSpecialAction(int ordinal) {
        return ordinal >= 1 && ordinal <= 0x17;
    }

    /**
     * Returns the special action code for the given ordinal.
     * This is used to construct route codes for KeyShortcutHelper actions.
     */
    public static int specialForOrdinal(int ordinal) {
        if (!isSpecialAction(ordinal)) {
            return 0;
        }
        return ordinal;
    }

    /**
     * Performs a KeyShortcutHelper special action.
     *
     * @param inputConnection The input connection to dispatch the action through.
     * @param keyEvent The key event to simulate.
     * @return true if the action was performed, false otherwise.
     */
    public static boolean perform(@NonNull InputConnection inputConnection, @NonNull KeyEvent keyEvent) {
        try {
            return inputConnection.sendKeyEvent(keyEvent);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Performs a KeyShortcutHelper special action by ordinal.
     *
     * @param service The accessibility service or input method service.
     * @param connection The input connection.
     * @param specialActionCode The special action code (ordinal 1–0x17).
     * @param isKeyUp Whether this is a key up event.
     * @return true if the action was performed, false otherwise.
     */
    public static boolean perform(
            @Nullable Object service,
            @Nullable InputConnection connection,
            int specialActionCode,
            boolean isKeyUp) {
        if (connection == null) {
            return false;
        }
        if (specialActionCode == 10
                && EditGuardRuntime.tryRestoreWholeCut(connection, null)) {
            return true;
        }
        if (specialActionCode != 10) {
            EditGuardRuntime.onNonUndoKey();
        }
        try {
            int keyCode = mapSpecialActionToKeyCode(specialActionCode);
            if (keyCode == 0) {
                return false;
            }
            KeyEvent keyEvent = new KeyEvent(
                    isKeyUp ? KeyEvent.ACTION_UP : KeyEvent.ACTION_DOWN,
                    keyCode);
            return connection.sendKeyEvent(keyEvent);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Maps a KeyShortcutHelper special action code to an Android KeyEvent key code.
     * This is a simplified mapping for common editing shortcuts.
     */
    private static int mapSpecialActionToKeyCode(int specialActionCode) {
        // Map common editing shortcut ordinals to KeyEvent key codes
        // These are the Gboard editing shortcut ordinals (1-23)
        return switch (specialActionCode) {
            case 1 -> KeyEvent.KEYCODE_DPAD_LEFT;   // Move cursor left
            case 2 -> KeyEvent.KEYCODE_DPAD_RIGHT;  // Move cursor right
            case 3 -> KeyEvent.KEYCODE_DPAD_UP;     // Move cursor up
            case 4 -> KeyEvent.KEYCODE_DPAD_DOWN;   // Move cursor down
            case 5 -> KeyEvent.KEYCODE_DEL;         // Delete
            case 6 -> KeyEvent.KEYCODE_FORWARD_DEL; // Forward delete
            case 7 -> KeyEvent.KEYCODE_COPY;        // Copy (API 11+)
            case 8 -> KeyEvent.KEYCODE_CUT;         // Cut (API 11+)
            case 9 -> KeyEvent.KEYCODE_PASTE;       // Paste (API 11+)
            case 10 -> KeyEvent.KEYCODE_Z;          // Undo (Ctrl+Z)
            case 11 -> KeyEvent.KEYCODE_Y;          // Redo (Ctrl+Y)
            case 12 -> KeyEvent.KEYCODE_A;          // Select all (Ctrl+A)
            default -> 0;
        };
    }
}