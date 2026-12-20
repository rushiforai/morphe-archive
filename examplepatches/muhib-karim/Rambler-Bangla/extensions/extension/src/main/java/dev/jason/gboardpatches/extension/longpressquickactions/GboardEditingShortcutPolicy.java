package dev.jason.gboardpatches.extension.longpressquickactions;

import android.view.KeyEvent;

/** Version-independent editing semantics shared by shortcut gesture carriers. */
public final class GboardEditingShortcutPolicy {
    private GboardEditingShortcutPolicy() {}

    public static Shortcut resolveLatinChord(String pressText, int selectedCode, int typingPulseCode) {
        Shortcut sc = resolveLatinKey(pressText);
        if (sc == null) return null;
        char k = sc.latinKey;
        return selectedCode == k || selectedCode == Character.toUpperCase(k)
                || selectedCode == sc.androidKeyCode || selectedCode == typingPulseCode ? sc : null;
    }

    public static Shortcut resolveLatinKey(String pressText) {
        if (pressText == null || pressText.length() != 1) return null;
        char c = Character.toLowerCase(pressText.charAt(0));
        for (Shortcut sc : Shortcut.values()) if (sc.latinKey == c) return sc;
        return null;
    }

    public enum Shortcut {
        SELECT_ALL('a', KeyEvent.KEYCODE_A, android.R.id.selectAll, "Select all"),
        UNDO('z', KeyEvent.KEYCODE_Z, android.R.id.undo, "Undo"),
        CUT('x', KeyEvent.KEYCODE_X, android.R.id.cut, "Cut"),
        COPY('c', KeyEvent.KEYCODE_C, android.R.id.copy, "Copy"),
        PASTE('v', KeyEvent.KEYCODE_V, android.R.id.paste, "Paste"),
        REDO('y', KeyEvent.KEYCODE_Y, android.R.id.redo, "Redo");

        public final char latinKey;
        public final int androidKeyCode, contextMenuActionId;
        public final String debugName;

        Shortcut(char latinKey, int androidKeyCode, int contextMenuActionId, String debugName) {
            this.latinKey = latinKey; this.androidKeyCode = androidKeyCode;
            this.contextMenuActionId = contextMenuActionId; this.debugName = debugName;
        }
    }
}
