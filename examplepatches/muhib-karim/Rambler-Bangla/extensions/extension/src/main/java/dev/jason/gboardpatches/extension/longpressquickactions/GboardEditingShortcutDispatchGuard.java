package dev.jason.gboardpatches.extension.longpressquickactions;

import android.view.inputmethod.InputConnection;

/** Stable editor admission rules shared by long-press and globe-drag shortcuts. */
final class GboardEditingShortcutDispatchGuard {
    private GboardEditingShortcutDispatchGuard() {}

    static boolean shouldDispatchContextMenuAction(InputConnection ic, int actionId) {
        if (ic == null || actionId == 0) return false;
        if (!requiresNonEmptySelection(actionId)) return true;
        try {
            CharSequence sel = ic.getSelectedText(0);
            return sel != null && sel.length() > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean requiresNonEmptySelection(int actionId) { return actionId == android.R.id.copy || actionId == android.R.id.cut; }
}
