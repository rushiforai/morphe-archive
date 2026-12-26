package dev.mozkey.bridge;

import android.annotation.TargetApi;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

/** The settings' screens drawn from edge to edge, on Android 10 (no WindowInsetsController) too. */
final class Edge {
    private static final boolean NEW = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;

    private Edge() {}

    /** [w] draws behind the system's bars; their icons are dark unless [dark]. */
    static void toEdge(Window w, boolean dark) {
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (NEW) New.toEdge(w, dark);
        else Old.toEdge(w, dark);
    }

    /** The room the bars and the cutout take, and with [ime] the keyboard. */
    static Rect room(WindowInsets insets, boolean ime) {
        return NEW ? New.room(insets, ime) : Old.room(insets, ime);
    }

    static boolean keyboardUp(WindowInsets insets) {
        return NEW ? New.keyboardUp(insets)
            : insets.getSystemWindowInsetBottom() > insets.getStableInsetBottom();
    }

    static WindowInsets consumed(WindowInsets insets) {
        return NEW ? New.consumed() : insets.consumeSystemWindowInsets();
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class New {
        static void toEdge(Window w, boolean dark) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController ic = w.getDecorView().getWindowInsetsController();
            if (ic == null) return;
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            ic.setSystemBarsAppearance(dark ? 0 : light, light);
        }

        static Rect room(WindowInsets insets, boolean ime) {
            android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                | WindowInsets.Type.displayCutout() | (ime ? WindowInsets.Type.ime() : 0));
            return new Rect(i.left, i.top, i.right, i.bottom);
        }

        static boolean keyboardUp(WindowInsets insets) {
            return insets.isVisible(WindowInsets.Type.ime());
        }

        static WindowInsets consumed() {
            return WindowInsets.CONSUMED;
        }
    }

    @SuppressWarnings("deprecation")
    private static final class Old {
        static void toEdge(Window w, boolean dark) {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | (dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        }

        static Rect room(WindowInsets i, boolean ime) {
            Rect r = ime
                ? new Rect(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom())
                : new Rect(i.getStableInsetLeft(), i.getStableInsetTop(),
                    i.getStableInsetRight(), i.getStableInsetBottom());
            DisplayCutout c = i.getDisplayCutout();
            if (c != null) {
                r.left = Math.max(r.left, c.getSafeInsetLeft());
                r.top = Math.max(r.top, c.getSafeInsetTop());
                r.right = Math.max(r.right, c.getSafeInsetRight());
                r.bottom = Math.max(r.bottom, c.getSafeInsetBottom());
            }
            return r;
        }
    }
}
