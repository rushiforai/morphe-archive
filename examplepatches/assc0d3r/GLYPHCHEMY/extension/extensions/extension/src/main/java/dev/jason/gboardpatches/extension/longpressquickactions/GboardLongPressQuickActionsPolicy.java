package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.res.Resources;

import dev.jason.gboardpatches.extension.customsettings.CustomSettingsHelper;

/**
 * Policy for long-press quick actions (KeyShortcut A-Z suite and 0-9 snippet slots).
 *
 * <p>Resolution is label-based: the key's press text selects the action, so the policy does not
 * depend on per-release key resource IDs. Action codes and labels follow the deduplicated
 * GboardTweaks 18.8.3 release specification.
 *
 * <p>Action routing uses the following bitmasks on {@link QuickAction#routeCode}:
 * <ul>
 *   <li>{@code 0x40000000 | keyCode} → raw {@link KeyEvent} dispatch via {@code sendKeyEvent}</li>
 *   <li>{@code 0x20000000 | ordinal} → KeyShortcutHelper action (letter ordinal 0-25)</li>
 *   <li>{@code 0x20000000 | 0x100 | digit} → dynamic snippet slot 0-9</li>
 *   <li>otherwise → {@code contextMenuActionId} dispatched via {@code performContextMenuAction}</li>
 * </ul>
 */
public final class GboardLongPressQuickActionsPolicy {
    public static final int ACTION_CODE_UNDO = -0x273d;
    public static final int ACTION_CODE_REDO = -0x27a3;
    public static final int ACTION_CODE_SNIPPET_BASE = -0x27f0;
    /** Bit indicating raw {@link KeyEvent} dispatch (set bit 30). */
    public static final int ROUTE_RAW_KEYEVENT = 0x40000000;
    /** Bit indicating a KeyShortcutHelper special action (set bit 29). */
    public static final int ROUTE_SHORTCUT_HELPER = 0x20000000;
    /** Base for dynamic snippet slots 0-9 (ORed with the digit 0-9). */
    public static final int ROUTE_SNIPPET_BASE = 0x20000100;

    private static final String[] SNIPPET_LABELS = {
            "\u2605\u2080", "\u2605\u2081", "\u2605\u2082", "\u2605\u2083", "\u2605\u2084",
            "\u2605\u2085", "\u2605\u2086", "\u2605\u2087", "\u2605\u2088", "\u2605\u2089"
    };

    private static final QuickAction SELECT_ALL = action(GboardEditingShortcutPolicy.Shortcut.SELECT_ALL);
    private static final QuickAction DOC_START = action(GboardEditingShortcutPolicy.Shortcut.DOC_START);
    private static final QuickAction COPY = action(GboardEditingShortcutPolicy.Shortcut.COPY);
    private static final QuickAction CLEAR_ALL = action(GboardEditingShortcutPolicy.Shortcut.CLEAR_ALL);
    private static final QuickAction DOC_END = action(GboardEditingShortcutPolicy.Shortcut.DOC_END);
    private static final QuickAction PASTE_FORMATTED = action(GboardEditingShortcutPolicy.Shortcut.PASTE_FORMATTED);
    private static final QuickAction GEMINI_1 = action(GboardEditingShortcutPolicy.Shortcut.GEMINI_ACTION_1);
    private static final QuickAction LINE_START = action(GboardEditingShortcutPolicy.Shortcut.LINE_START);
    private static final QuickAction TOGGLE_COMMENT = action(GboardEditingShortcutPolicy.Shortcut.TOGGLE_COMMENT);
    private static final QuickAction LINE_END = action(GboardEditingShortcutPolicy.Shortcut.LINE_END);
    private static final QuickAction SELECT_LINE = action(GboardEditingShortcutPolicy.Shortcut.SELECT_LINE);
    private static final QuickAction LOWERCASE = action(GboardEditingShortcutPolicy.Shortcut.LOWERCASE);
    private static final QuickAction CASUAL_MSG = action(GboardEditingShortcutPolicy.Shortcut.CASUAL_MSG);
    private static final QuickAction FIND_NEXT = action(GboardEditingShortcutPolicy.Shortcut.FIND_NEXT);
    private static final QuickAction REPLACE_ALL = action(GboardEditingShortcutPolicy.Shortcut.REPLACE_ALL);
    private static final QuickAction FIND_PREV = action(GboardEditingShortcutPolicy.Shortcut.FIND_PREV);
    private static final QuickAction GEMINI_2 = action(GboardEditingShortcutPolicy.Shortcut.GEMINI_ACTION_2);
    private static final QuickAction UNINDENT = action(GboardEditingShortcutPolicy.Shortcut.UNINDENT);
    private static final QuickAction CAPITALIZE = action(GboardEditingShortcutPolicy.Shortcut.CAPITALIZE);
    private static final QuickAction INDENT = action(GboardEditingShortcutPolicy.Shortcut.INDENT);
    private static final QuickAction UPPERCASE = action(GboardEditingShortcutPolicy.Shortcut.UPPERCASE);
    private static final QuickAction PASTE_PLAIN = action(GboardEditingShortcutPolicy.Shortcut.PASTE_PLAIN);
    private static final QuickAction SELECT_WORD = action(GboardEditingShortcutPolicy.Shortcut.SELECT_WORD);
    private static final QuickAction CUT = action(GboardEditingShortcutPolicy.Shortcut.CUT);
    private static final QuickAction REDO = action(GboardEditingShortcutPolicy.Shortcut.REDO);
    private static final QuickAction UNDO = action(GboardEditingShortcutPolicy.Shortcut.UNDO);

    private static QuickAction action(GboardEditingShortcutPolicy.Shortcut shortcut) {
        boolean menuDispatch = shortcut.contextMenuActionId != 0
                && shortcut != GboardEditingShortcutPolicy.Shortcut.UNDO
                && shortcut != GboardEditingShortcutPolicy.Shortcut.REDO;
        return new QuickAction(shortcut.actionCode, shortcut.iconResName, shortcut.popupLabel,
                shortcut, menuDispatch);
    }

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

    /** Extracts the helper ordinal (0-25) from a helper routeCode. */
    public static int ordinalFromHelperRoute(int routeCode) {
        return routeCode & 0x0000001F;
    }

    /**
     * Route for a 0-9 digit snippet, or null when the user has not configured that digit. Null
     * leaves Gboard's stock long-press fractions and accents on the digit keys untouched.
     */
    public static Integer snippetRouteForDigit(int digit) {
        if (digit < 0 || digit > 9 || !CustomSettingsHelper.hasDigitSnippet(digit)) {
            return null;
        }
        return ROUTE_SNIPPET_BASE | digit;
    }

    /** Extracts the digit (0-9) from a snippet slot routeCode, or -1. */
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
        return action.contextMenuActionId;
    }

    public static Integer routeCodeFor(int keyId, String pressText,
            String actionTypeName, int selectedCode) {
        if (!isQuickActionEvent(keyId, pressText, actionTypeName, selectedCode)) {
            return null;
        }
        QuickAction action = resolve(keyId, pressText);
        if (action == null) {
            return null;
        }
        return action.routeCode;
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

    /**
     * Label-based resolution: a single Latin letter maps to its KeyShortcut action. A single
     * digit maps to a snippet slot only when that snippet is configured.
     */
    private static QuickAction resolve(int keyId, String pressText) {
        if (pressText == null || pressText.length() != 1) {
            return null;
        }
        char ch = pressText.charAt(0);
        if (ch >= '0' && ch <= '9') {
            int digit = ch - '0';
            if (!CustomSettingsHelper.hasDigitSnippet(digit)) {
                return null;
            }
            return new QuickAction(ACTION_CODE_SNIPPET_BASE - digit, null,
                    SNIPPET_LABELS[digit],
                    GboardEditingShortcutPolicy.snippetForDigit(ch), false);
        }
        GboardEditingShortcutPolicy.Shortcut shortcut =
                GboardEditingShortcutPolicy.resolveLatinKey(pressText);
        return shortcut == null ? null : action(shortcut);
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
        public final String label;
        public final String debugName;
        public final int contextMenuActionId;
        public final GboardEditingShortcutPolicy.Shortcut shortcut;

        private QuickAction(int actionCode, String iconResName, String label,
                GboardEditingShortcutPolicy.Shortcut shortcut,
                boolean dispatchThroughInputConnection) {
            this.actionCode = actionCode;
            this.iconResName = iconResName;
            this.label = label;
            this.shortcut = shortcut;
            this.debugName = shortcut.debugName;
            this.contextMenuActionId = dispatchThroughInputConnection
                    ? shortcut.contextMenuActionId : 0;
            if (shortcut.ordinal >= 100) {
                this.routeCode = ROUTE_SNIPPET_BASE | (shortcut.ordinal - 100);
            } else if (this.contextMenuActionId != 0) {
                this.routeCode = this.contextMenuActionId;
            } else {
                this.routeCode = ROUTE_SHORTCUT_HELPER | (shortcut.ordinal & 0x1F);
            }
        }
    }
}
