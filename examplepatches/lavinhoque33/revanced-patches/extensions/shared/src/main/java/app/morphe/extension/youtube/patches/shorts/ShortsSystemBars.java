/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

import androidx.annotation.Nullable;

/**
 * How tall the status bar and the navigation bar of the system are in a window, as the system reports it.
 * <p>
 * Only reads the insets. A bar that is hidden, as the Hide status bar setting or the immersive Shorts status bar
 * hide it, is zero tall, so the glow does not reach into it and does not bring it back. The keyboard is not part of
 * either bar.
 */
@SuppressWarnings("deprecation")
final class ShortsSystemBars {
    private ShortsSystemBars() {
    }

    static int statusBarHeight(@Nullable View root) {
        WindowInsets insets = root == null ? null : root.getRootWindowInsets();
        return insets == null ? 0 : statusBarHeight(insets);
    }

    static int navigationBarHeight(@Nullable View root) {
        WindowInsets insets = root == null ? null : root.getRootWindowInsets();
        return insets == null ? 0 : navigationBarHeight(insets);
    }

    static int statusBarHeight(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsets(WindowInsets.Type.statusBars()).top;
        }
        return Math.max(0, insets.getSystemWindowInsetTop());
    }

    static int navigationBarHeight(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
        }
        // The bottom inset of the system windows includes the keyboard, the stable one does not.
        return Math.max(0, Math.min(insets.getSystemWindowInsetBottom(), insets.getStableInsetBottom()));
    }
}
