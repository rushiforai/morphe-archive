package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.res.Resources;

import dev.jason.gboardpatches.extension.customsettings.CustomSettingsHelper;

/**
 * Policy for long-press quick actions (editing shortcuts, KeyShortcut A–Z suite, snippet slots).
 *
 * <p>Action routing uses the following bitmasks on {@link QuickAction#routeCode}:
 * <ul>
 *   <li>{@code 0x40000000 | keyCode} → raw {@link KeyEvent} dispatch via {@code sendKeyEvent}</li>
 *   <li>{@code 0x20000000 | ordinal} → special KeyShortcutHelper action (ordinal 1–0x17)</li>
 *   <li>{@code 0x20000000 | 0x100 | digit} → dynamic snippet slot 0–9</li>
 *   <li>otherwise → {@code contextMenuActionId} dispatched via {@code performContextMenuAction}</li>
 * </ul>
 */
public final class GboardLongPressQuickActionsPolicy {
    public static final int ACTION_CODE_UNDO = -0x273d;
    public static final int ACTION_CODE_REDO = -0x27a3;
    /** Bit indicating raw {@link KeyEvent} dispatch (set bit 30). */
    public static final int ROUTE_RAW_KEYEVENT = 0x40000000;
    /** Bit indicating a KeyShortcutHelper special action (set bit 29). */
    public static final int ROUTE_SHORTCUT_HELPER = 0x20000000;
    /** Base for dynamic snippet slots 0–9 (ORed with the digit 0–9). */
    public static final int ROUTE_SNIPPET_BASE = 0x20000100;

    // Drawable resource names resolved at runtime via Resources.getIdentifier().
    // Hardcoded Gboard drawable IDs (0x7f08*) shift between releases and break patching.
    private static final QuickAction SELECT_ALL = new QuickAction(
            -0x2766, "ic_menu_selectall", GboardEditingShortcutPolicy.Shortcut.SELECT_ALL, true);
    private static final QuickAction UNDO = new QuickAction(
            -0x273d, "ic_undo", GboardEditingShortcutPolicy.Shortcut.UNDO, false);
    private static final QuickAction COPY = new QuickAction(
            -0x2767, "ic_copy", GboardEditingShortcutPolicy.Shortcut.COPY, true);
    private static final QuickAction CUT = new QuickAction(
            -0x2769, "ic_cut", GboardEditingShortcutPolicy.Shortcut.CUT, true);
    private static final QuickAction PASTE = new QuickAction(
            -0x2768, "ic_paste", GboardEditingShortcutPolicy.Shortcut.PASTE, true);
    private static final QuickAction REDO = new QuickAction(
            -0x27a3, "ic_redo", GboardEditingShortcutPolicy.Shortcut.REDO, false);

    /**
     * Resolves a Gboard drawable resource ID by name at release time.
     * Returns 0 if the name is not found (caller should handle gracefully).
     */
    public static int resolveIconResId(Resources res, String packageName, String name) {
        if (res == null || name == null) {
            return 0;
        }
        return res.getIdentifier(name, "drawable", packageName);
    }

    /** True when routeCode indicates raw KeyEvent dispatch. */
    public static boolean isRawKeyEventDispatch(int routeCode) {
        return (routeCode & ROUTE_RAW_KEYEVENT) != 0;
    }

    /** True when routeCode indicates a KeyShortcutHelper special action. */
    public static boolean isShortcutHelperAction(int routeCode) {
        return (routeCode & ROUTE_SHORTCUT_HELPER) != 0
                && (routeCode & ROUTE_RAW_KEYEVENT) == 0;
    }

    /** True when routeCode indicates a dynamic snippet slot. */
    public static boolean isSnippetSlot(int routeCode) {
        return (routeCode & 0x20000000) != 0
                && (routeCode & 0x0000FF00) == 0x00000100;
    }

    public static GboardEditingShortcutPolicy.Shortcut nativeUndoRedoShortcut(int selectedCode) {
        if (selectedCode == ACTION_CODE_UNDO) {
            return GboardEditingShortcutPolicy.Shortcut.UNDO;
        }
        if (selectedCode == ACTION_CODE_REDO) {
            return GboardEditingShortcutPolicy.Shortcut.REDO;
        }
        return null;
    }

    public static int nativeUndoRedoActionCode(GboardEditingShortcutPolicy.Shortcut shortcut) {
        if (shortcut == GboardEditingShortcutPolicy.Shortcut.UNDO) {
            return ACTION_CODE_UNDO;
        }
        if (shortcut == GboardEditingShortcutPolicy.Shortcut.REDO) {
            return ACTION_CODE_REDO;
        }
        return 0;
    }

    /** Extracts the keyCode from a raw KeyEvent routeCode. */
    public static int keyCodeFromRawRoute(int routeCode) {
        return routeCode & 0x0FFFFFFF;
    }

    /** Extracts the GboardEditingShortcutPolicy ordinal (0–25) from a helper routeCode. */
    public static int ordinalFromHelperRoute(int routeCode) {
        return routeCode & 0x0000001F;
    }

    /**
     * Route for a 0–9 digit snippet, or null when the user has not configured that digit. Null
     * leaves Gboard's stock long-press fractions and accents on the digit keys untouched.
     */
    public static Integer snippetRouteForDigit(int digit) {
        if (digit < 0 || digit > 9 || !CustomSettingsHelper.hasDigitSnippet(digit)) {
            return null;
        }
        return Integer.valueOf(ROUTE_SNIPPET_BASE | digit);
    }

    /** Extracts the digit (0–9) from a snippet slot routeCode, or -1. */
    public static int digitFromSnippetRoute(int routeCode) {
        if (!isSnippetSlot(routeCode)) {
            return -1;
        }
        return routeCode & 0x0000000F;
    }

    private GboardLongPressQuickActionsPolicy() {
    }

    public static QuickAction plan(int keyId, String pressText, int[] existingCodes) {
        QuickAction action = resolve(keyId, pressText);
        if (action == null || contains(existingCodes, action.actionCode)) {
            return null;
        }
        return action;
    }

    public static Integer contextMenuActionFor(int keyId, String pressText,
            String actionTypeName, int selectedCode) {
        if (!isQuickActionEvent(keyId, pressText, actionTypeName, selectedCode)) {
            return null;
        }
        QuickAction action = resolve(keyId, pressText);
        if (action == null || action.contextMenuActionId == 0) {
            return null;
        }
        return Integer.valueOf(action.contextMenuActionId);
    }

    /**
     * Returns the routeCode for a recognized quick action event, or null if not a quick action.
     * The routeCode determines how the action is dispatched:
     * <ul>
     *   <li>{@code 0x40000000 | keyCode} → raw {@link KeyEvent} dispatch</li>
     *   <li>{@code 0x20000000 | ordinal} → KeyShortcutHelper special action</li>
     *   <li>{@code 0x20000000 | 0x100 | digit} → dynamic snippet slot</li>
     *   <li>otherwise → {@code contextMenuActionId} via {@code performContextMenuAction}</li>
     * </ul>
     */
    public static Integer routeCodeFor(int keyId, String pressText,
            String actionTypeName, int selectedCode) {
        if (!isQuickActionEvent(keyId, pressText, actionTypeName, selectedCode)) {
            return null;
        }
        QuickAction action = resolve(keyId, pressText);
        if (action == null) {
            return null;
        }
        return Integer.valueOf(action.routeCode);
    }

    public static boolean isQuickActionEvent(int keyId, String pressText,
            String actionTypeName, int selectedCode) {
        if (!"LONG_PRESS".equals(actionTypeName)) {
            return false;
        }
        QuickAction action = resolve(keyId, pressText);
        return action != null && action.actionCode == selectedCode;
    }

    public static boolean containsAssignedAction(int keyId, String pressText,
            int[] existingCodes) {
        QuickAction action = resolve(keyId, pressText);
        return action != null && contains(existingCodes, action.actionCode);
    }

    public static GboardEditingShortcutPolicy.Shortcut shortcutForChord(
            int keyId, String pressText, int selectedCode, int typingPulseCode,
            int plainTextCode) {
        QuickAction action = resolve(keyId, pressText);
        if (action == null) {
            return null;
        }
        GboardEditingShortcutPolicy.Shortcut latinCarrier =
                GboardEditingShortcutPolicy.resolveLatinChord(
                        pressText, selectedCode, typingPulseCode);
        return selectedCode == action.actionCode
                || selectedCode == plainTextCode
                || latinCarrier == action.shortcut
                ? action.shortcut : null;
    }

    public static GboardEditingShortcutPolicy.Shortcut shortcutForPointerTarget(
            int keyId, String pressText, int pressCarrierCode,
            int typingPulseCode) {
        QuickAction action = resolve(keyId, pressText);
        if (action == null) {
            return null;
        }
        return GboardEditingShortcutPolicy.resolveLatinChord(
                pressText, pressCarrierCode, typingPulseCode) == action.shortcut
                ? action.shortcut : null;
    }

    public static boolean isZhuyinKeyId(int keyId) {
        return keyId >= 0x7f0b28b9 && keyId <= 0x7f0b28e5;
    }

    private static QuickAction resolve(int keyId, String pressText) {
        if (pressText == null) {
            return null;
        }
        return switch (keyId) {
            case 0x7f0b18d4 -> "a".equals(pressText) ? SELECT_ALL : null;
            case 0x7f0b17f7 -> "A".equals(pressText) ? SELECT_ALL : null;
            case 0x7f0b1a0d -> "z".equals(pressText) ? UNDO : null;
            case 0x7f0b18ad -> "Z".equals(pressText) ? UNDO : null;
            case 0x7f0b18e9 -> "c".equals(pressText) ? COPY : null;
            case 0x7f0b1808 -> "C".equals(pressText) ? COPY : null;
            case 0x7f0b1a03 -> "x".equals(pressText) ? CUT : null;
            case 0x7f0b18a8 -> "X".equals(pressText) ? CUT : null;
            case 0x7f0b19fb -> "v".equals(pressText) ? PASTE : null;
            case 0x7f0b18a3 -> "V".equals(pressText) ? PASTE : null;
            case 0x7f0b1a06 -> "y".equals(pressText) ? REDO : null;
            case 0x7f0b18a9 -> "Y".equals(pressText) ? REDO : null;
            case 0x7f0b28d1 -> "a".equals(pressText) ? SELECT_ALL : null;
            case 0x7f0b28c8 -> "z".equals(pressText) ? UNDO : null;
            case 0x7f0b28cb -> "c".equals(pressText) ? COPY : null;
            case 0x7f0b28d0 -> "x".equals(pressText) ? CUT : null;
            case 0x7f0b28e2 -> "v".equals(pressText) ? PASTE : null;
            case 0x7f0b28e4 -> "y".equals(pressText) ? REDO : null;
            default -> null;
        };
    }

    private static boolean contains(int[] values, int expected) {
        if (values == null) {
            return false;
        }
        for (int value : values) {
            if (value == expected) {
                return true;
            }
        }
        return false;
    }

    public static final class QuickAction {
        public final int actionCode;
        public final int routeCode;
        public final String iconResName;
        public final String debugName;
        public final int contextMenuActionId;
        public final GboardEditingShortcutPolicy.Shortcut shortcut;

        private QuickAction(int actionCode, String iconResName,
                GboardEditingShortcutPolicy.Shortcut shortcut,
                boolean dispatchThroughInputConnection) {
            this.actionCode = actionCode;
            this.iconResName = iconResName;
            this.shortcut = shortcut;
            this.debugName = shortcut.debugName;
            this.contextMenuActionId = dispatchThroughInputConnection
                    ? shortcut.contextMenuActionId : 0;
            // Native menu ids (select all, undo, copy, cut, paste, redo) keep their context-menu
            // dispatch. The other shortcuts build keys have no menu id, so they route to
            // KeyShortcutHelper; otherwise the dispatch fell through to
            // performContextMenuAction(0) and did nothing.
            this.routeCode = this.contextMenuActionId != 0
                    ? this.contextMenuActionId
                    : nativeUndoRedoActionCode(shortcut) != 0
                            ? 0
                            : (ROUTE_SHORTCUT_HELPER | (shortcut.ordinal & 0x0000001F));
        }
    }
}
