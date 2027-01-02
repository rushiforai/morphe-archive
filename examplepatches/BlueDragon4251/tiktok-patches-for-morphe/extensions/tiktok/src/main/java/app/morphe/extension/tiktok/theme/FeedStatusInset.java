package app.morphe.extension.tiktok.theme;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;

/** Adjacent pager cells can paint through the transparent status bar. Cover only
 * the portion of the active feed behind the icons, without moving the player. */
final class FeedStatusInset {
    private final ColorDrawable backing = new ColorDrawable(Color.BLACK);
    private final int[] location = new int[2];
    private WeakReference<View> owner;

    void update(View host) {
        WindowInsets insets = host != null && Build.VERSION.SDK_INT >= 23
                ? host.getRootWindowInsets() : null;
        int top = insets == null ? 0 : Build.VERSION.SDK_INT >= 30
                ? insets.getInsets(WindowInsets.Type.statusBars()).top
                : insets.getSystemWindowInsetTop();
        update(host, top);
    }

    void update(View host, int top) {
        if (host == null || top <= 0 || !host.isShown() || host.getWidth() <= 0) {
            clear();
            return;
        }
        host.getLocationInWindow(location);
        int start = Math.max(0, -location[1]);
        int end = Math.min(host.getHeight(), top - location[1]);
        if (end <= start) {
            clear();
            return;
        }
        if (owner == null || owner.get() != host) {
            clear();
            owner = new WeakReference<>(host);
            backing.setBounds(0, start, host.getWidth(), end);
            host.getOverlay().add(backing);
        } else {
            backing.setBounds(0, start, host.getWidth(), end);
        }
    }

    void clear() {
        View previous = owner == null ? null : owner.get();
        if (previous != null) previous.getOverlay().remove(backing);
        owner = null;
    }
}
