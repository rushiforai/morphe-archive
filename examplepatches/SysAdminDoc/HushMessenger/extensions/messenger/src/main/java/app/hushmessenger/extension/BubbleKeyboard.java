package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

/**
 * Allow chat bubbles, Android bubbles (#249). Messenger's keyboard check adds the top of the window's visible frame to
 * the screen's usable height and takes away the frame's bottom. A chat in a bubble sits in a window that starts lower
 * and ends higher than the screen, so the check saw a keyboard that wasn't there, and the gallery button opened the
 * keyboard instead of the photo tray. In a bubble the check gets the frame's own height plus the keyboard Android
 * reports over the window, so its sum comes out as that keyboard.
 */
public final class BubbleKeyboard {
    private BubbleKeyboard() {}

    /** The screen height Messenger's keyboard check adds up with frame, the visible frame it just read for view. */
    public static int screenHeight(int stock, View view, Rect frame) {
        if (Build.VERSION.SDK_INT < 30 || view == null || frame == null) return stock;
        try {
            if (!inBubble(MenuBlur.activity(view.getContext())) || !Settings.enableBubbles()) return stock;
            return frame.height() + keyboard(view.getRootWindowInsets());
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately("bubbles", "Bubble keyboard", error);
            return stock;
        }
    }

    @TargetApi(30)
    static boolean inBubble(Activity activity) {
        if (activity == null) return false;
        // Android 11 can't say whether a bubble launched the activity. Its bubbles run as multi-window tasks.
        return Build.VERSION.SDK_INT >= 31 ? activity.isLaunchedFromBubble() : activity.isInMultiWindowMode();
    }

    /** How far the open keyboard reaches past the navigation bar over the window, or 0 while it's closed. */
    @TargetApi(30)
    static int keyboard(WindowInsets insets) {
        if (insets == null || !insets.isVisible(WindowInsets.Type.ime())) return 0;
        return Math.max(0, insets.getInsets(WindowInsets.Type.ime()).bottom - insets.getInsets(WindowInsets.Type.navigationBars()).bottom);
    }
}
