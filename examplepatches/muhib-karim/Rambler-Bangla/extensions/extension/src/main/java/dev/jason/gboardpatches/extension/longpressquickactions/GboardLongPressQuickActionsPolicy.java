package dev.jason.gboardpatches.extension.longpressquickactions;

public final class GboardLongPressQuickActionsPolicy {
    public static final int ACTION_CODE_UNDO = -0x273d, ACTION_CODE_REDO = -0x27a3;
    private static final QuickAction SELECT_ALL = new QuickAction(-0x2766, 0x7f0804c1, GboardEditingShortcutPolicy.Shortcut.SELECT_ALL, true);
    private static final QuickAction UNDO = new QuickAction(ACTION_CODE_UNDO, 0x7f0804fd, GboardEditingShortcutPolicy.Shortcut.UNDO, false);
    private static final QuickAction COPY = new QuickAction(-0x2767, 0x7f08042b, GboardEditingShortcutPolicy.Shortcut.COPY, true);
    private static final QuickAction CUT = new QuickAction(-0x2769, 0x7f08042c, GboardEditingShortcutPolicy.Shortcut.CUT, true);
    private static final QuickAction PASTE = new QuickAction(-0x2768, 0x7f08042e, GboardEditingShortcutPolicy.Shortcut.PASTE, true);
    private static final QuickAction REDO = new QuickAction(ACTION_CODE_REDO, 0x7f0804bd, GboardEditingShortcutPolicy.Shortcut.REDO, false);

    private GboardLongPressQuickActionsPolicy() {}

    public static QuickAction plan(int keyId, String pressText, int[] existingCodes) {
        QuickAction a = resolve(keyId, pressText);
        return a == null || contains(existingCodes, a.actionCode) ? null : a;
    }

    public static Integer contextMenuActionFor(int keyId, String pressText, String actionTypeName, int selectedCode) {
        if (!isQuickActionEvent(keyId, pressText, actionTypeName, selectedCode)) return null;
        QuickAction a = resolve(keyId, pressText);
        return a == null || a.contextMenuActionId == 0 ? null : a.contextMenuActionId;
    }

    public static boolean isQuickActionEvent(int keyId, String pressText, String actionTypeName, int selectedCode) {
        if (!"LONG_PRESS".equals(actionTypeName)) return false;
        QuickAction a = resolve(keyId, pressText);
        return a != null && a.actionCode == selectedCode;
    }

    public static boolean containsAssignedAction(int keyId, String pressText, int[] existingCodes) {
        QuickAction a = resolve(keyId, pressText);
        return a != null && contains(existingCodes, a.actionCode);
    }

    public static GboardEditingShortcutPolicy.Shortcut shortcutForLongPress(int keyId, String pressText, int selectedCode) {
        QuickAction a = resolve(keyId, pressText);
        return a != null && a.actionCode == selectedCode ? a.shortcut : null;
    }

    public static GboardEditingShortcutPolicy.Shortcut nativeUndoRedoShortcut(int code) {
        return code == ACTION_CODE_UNDO ? GboardEditingShortcutPolicy.Shortcut.UNDO
                : (code == ACTION_CODE_REDO ? GboardEditingShortcutPolicy.Shortcut.REDO : null);
    }

    public static int nativeUndoRedoActionCode(GboardEditingShortcutPolicy.Shortcut sc) {
        return sc == GboardEditingShortcutPolicy.Shortcut.UNDO ? ACTION_CODE_UNDO
                : (sc == GboardEditingShortcutPolicy.Shortcut.REDO ? ACTION_CODE_REDO : 0);
    }

    public static GboardEditingShortcutPolicy.Shortcut shortcutForChord(int keyId, String pressText, int selectedCode, int typingPulseCode, int plainTextCode) {
        QuickAction a = resolve(keyId, pressText);
        if (a == null) return null;
        GboardEditingShortcutPolicy.Shortcut latin = GboardEditingShortcutPolicy.resolveLatinChord(pressText, selectedCode, typingPulseCode);
        return selectedCode == a.actionCode || selectedCode == plainTextCode || latin == a.shortcut ? a.shortcut : null;
    }

    public static GboardEditingShortcutPolicy.Shortcut shortcutForPointerTarget(int keyId, String pressText, int pressCarrierCode, int typingPulseCode) {
        QuickAction a = resolve(keyId, pressText);
        return a != null && GboardEditingShortcutPolicy.resolveLatinChord(pressText, pressCarrierCode, typingPulseCode) == a.shortcut ? a.shortcut : null;
    }

    public static boolean isZhuyinKeyId(int keyId) { return keyId >= 0x7f0b28b9 && keyId <= 0x7f0b28e5; }

    private static QuickAction resolve(int keyId, String text) {
        if (text == null) return null;
        return switch (keyId) {
            case 0x7f0b18d4, 0x7f0b28d1 -> "a".equals(text) ? SELECT_ALL : null;
            case 0x7f0b17f7 -> "A".equals(text) ? SELECT_ALL : null;
            case 0x7f0b1a0d, 0x7f0b28c8 -> "z".equals(text) ? UNDO : null;
            case 0x7f0b18ad -> "Z".equals(text) ? UNDO : null;
            case 0x7f0b18e9, 0x7f0b28cb -> "c".equals(text) ? COPY : null;
            case 0x7f0b1808 -> "C".equals(text) ? COPY : null;
            case 0x7f0b1a03, 0x7f0b28d0 -> "x".equals(text) ? CUT : null;
            case 0x7f0b18a8 -> "X".equals(text) ? CUT : null;
            case 0x7f0b19fb, 0x7f0b28e2 -> "v".equals(text) ? PASTE : null;
            case 0x7f0b18a3 -> "V".equals(text) ? PASTE : null;
            case 0x7f0b1a06, 0x7f0b28e4 -> "y".equals(text) ? REDO : null;
            case 0x7f0b18a9 -> "Y".equals(text) ? REDO : null;
            default -> null;
        };
    }

    private static boolean contains(int[] values, int expected) {
        if (values != null) for (int v : values) if (v == expected) return true;
        return false;
    }

    public static final class QuickAction {
        public final int actionCode, iconResId, contextMenuActionId;
        public final String debugName;
        public final GboardEditingShortcutPolicy.Shortcut shortcut;

        private QuickAction(int actionCode, int iconResId, GboardEditingShortcutPolicy.Shortcut shortcut, boolean dispatchThroughIc) {
            this.actionCode = actionCode; this.iconResId = iconResId; this.shortcut = shortcut;
            this.debugName = shortcut.debugName; this.contextMenuActionId = dispatchThroughIc ? shortcut.contextMenuActionId : 0;
        }
    }
}
