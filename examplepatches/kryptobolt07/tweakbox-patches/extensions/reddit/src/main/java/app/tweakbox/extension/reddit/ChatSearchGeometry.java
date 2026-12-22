package app.tweakbox.extension.reddit;

import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;

final class ChatSearchGeometry {
    final int top;
    final int height;
    final int iconX;

    ChatSearchGeometry(ViewGroup content, View anchor, boolean fullWidthAnchor) {
        int[] origin = new int[2];
        int[] location = new int[2];
        content.getLocationInWindow(origin);
        anchor.getLocationInWindow(location);
        iconX = location[0] - origin[0] + anchor.getWidth() / 2;
        int iconY = location[1] - origin[1] + anchor.getHeight() / 2;
        int statusBar = 0;
        WindowInsets insets = content.getRootWindowInsets();
        if (insets != null) {
            statusBar = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.statusBars()).top
                    : insets.getSystemWindowInsetTop();
            statusBar = Math.max(0, statusBar - origin[1]);
        }
        float density = content.getResources().getDisplayMetrics().density;
        if (fullWidthAnchor) {
            top = statusBar;
            height = Math.round(56 * density);
            return;
        }
        int composeTop = 0;
        for (ViewParent parent = anchor.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent.getClass().getName().endsWith("AndroidComposeView")) {
                ((View) parent).getLocationInWindow(location);
                composeTop = location[1] - origin[1];
                break;
            }
        }
        int headerTop = Math.max(Math.max(0, composeTop), statusBar);
        int headerHeight = 2 * (iconY - headerTop);
        if (headerHeight < 48 * density || headerHeight > 96 * density) {
            headerHeight = Math.round(56 * density);
            headerTop = Math.max(statusBar, iconY - headerHeight / 2);
        }
        top = headerTop;
        height = headerHeight;
    }
}
