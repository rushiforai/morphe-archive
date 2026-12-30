package app.template.extension.volumekeys;

import android.media.AudioManager;
import android.view.KeyEvent;

/** The decisions behind {@link VolumeKeyScroll}, free of Android objects. */
final class PageKeys {
    // Volume down, volume up: whether the press being held was turned into a page key.
    private final boolean[] scrolling = new boolean[2];

    /** The page key a volume key stands for, or 0 for any other key. */
    static int pageKey(int keyCode) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) return KeyEvent.KEYCODE_PAGE_DOWN;
        return keyCode == KeyEvent.KEYCODE_VOLUME_UP ? KeyEvent.KEYCODE_PAGE_UP : 0;
    }

    static boolean startsPress(int action, int repeatCount) {
        return action == KeyEvent.ACTION_DOWN && repeatCount == 0;
    }

    /** False when the keys are needed for the volume, a text is being typed or no view would get the page key. */
    static boolean mayScroll(boolean hasFocus, boolean typing, boolean musicActive, int audioMode) {
        return hasFocus && !typing && !musicActive && audioMode == AudioManager.MODE_NORMAL;
    }

    /**
     * The page key to send instead, or 0 to leave the event alone. [mayScroll] counts only for the event that starts
     * a press: its repeats and its release follow that decision, so the page never gets half a key press.
     */
    int translate(int action, int keyCode, int repeatCount, boolean mayScroll) {
        int page = pageKey(keyCode);
        if (page == 0 || (action != KeyEvent.ACTION_DOWN && action != KeyEvent.ACTION_UP)) return 0;
        int key = keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ? 0 : 1;
        if (startsPress(action, repeatCount)) scrolling[key] = mayScroll;
        boolean scroll = scrolling[key];
        if (action == KeyEvent.ACTION_UP) scrolling[key] = false;
        return scroll ? page : 0;
    }
}
