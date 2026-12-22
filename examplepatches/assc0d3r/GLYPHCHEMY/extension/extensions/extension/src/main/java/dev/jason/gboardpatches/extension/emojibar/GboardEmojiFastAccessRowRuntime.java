package dev.jason.gboardpatches.extension.emojibar;

import android.view.View;

/**
 * Keeps Gboard's emoji fast-access row mounted while the keyboard itself stays on screen.
 *
 * <p>Stock Gboard tears the row down on every keyboard-context change (globe key or spacebar
 * language swipe) and animates it back in right afterwards, which reads as a flicker. While the
 * keyboard view is still attached and shown the row controller is left untouched, so the switch
 * only repopulates the emoji list.
 */
public final class GboardEmojiFastAccessRowRuntime {
    private GboardEmojiFastAccessRowRuntime() {
    }

    /**
     * Closes the row controller only when the keyboard it belongs to is no longer on screen.
     *
     * @param rowController stock row controller (an {@link AutoCloseable} that runs the collapse)
     * @param keyboardView stock keyboard view hosting the row
     */
    public static void closeUnlessKeyboardVisible(Object rowController, View keyboardView) {
        if (rowController == null) {
            return;
        }
        if (isKeyboardShown(keyboardView)) {
            return;
        }
        if (!(rowController instanceof AutoCloseable)) {
            return;
        }
        try {
            ((AutoCloseable) rowController).close();
        } catch (Exception ignored) {
            // A failing stock collapse must never break keyboard teardown.
        }
    }

    public static boolean isKeyboardShown(View keyboardView) {
        if (keyboardView == null) {
            return false;
        }
        if (!keyboardView.isAttachedToWindow()) {
            return false;
        }
        if (keyboardView.getWindowVisibility() != View.VISIBLE) {
            return false;
        }
        return keyboardView.isShown();
    }
}
