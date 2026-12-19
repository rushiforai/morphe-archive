package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Applies a pure #000000 OLED black background to the activity window,
 * system bars, and dark surface views when OLED Black mode is enabled.
 */
@SuppressWarnings("unused")
public final class LocketOledTheme {
    private static final java.util.Set<View> LISTENERS =
            java.util.Collections.synchronizedSet(
                    java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));

    private LocketOledTheme() {
    }

    /**
     * Runtime colour hook called from Locket's Compose color literals. Turns opaque
     * near-black surface colours into pure black while OLED Black is active.
     */
    public static long darken(long color) {
        try {
            if (!isDarkSurfaceColor(color)) {
                return color;
            }
            return LocketSettings.isOledBlackActive() ? 0xFF000000L : color;
        } catch (Throwable ignored) {
            return color;
        }
    }

    private static boolean isDarkSurfaceColor(long color) {
        if ((color >>> 32) != 0L) {
            return false;
        }
        if (((color >>> 24) & 0xFFL) != 0xFFL) {
            return false;
        }
        int r = (int) ((color >>> 16) & 0xFFL);
        int g = (int) ((color >>> 8) & 0xFFL);
        int b = (int) (color & 0xFFL);
        int hi = Math.max(r, Math.max(g, b));
        int lo = Math.min(r, Math.min(g, b));
        return hi > 0 && hi <= 0x40 && hi - lo <= 0x10;
    }

    public static void apply(Activity activity) {
        if (activity == null || !LocketSettings.isOledBlackActive()) {
            return;
        }
        Window window = activity.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            window.setStatusBarColor(Color.BLACK);
            window.setNavigationBarColor(Color.BLACK);
            View decor = window.getDecorView();
            if (decor != null) {
                decor.setBackgroundColor(Color.BLACK);
                decor.post(() -> applyDarkSurfaces(decor));
                if (LISTENERS.add(decor)) {
                    decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                        if (LocketSettings.isOledBlackActive()) {
                            applyDarkSurfaces(decor);
                        }
                    });
                }
            }
        }
    }

    private static void applyDarkSurfaces(View view) {
        if (view == null) {
            return;
        }
        Drawable bg = view.getBackground();
        if (bg instanceof ColorDrawable) {
            int color = ((ColorDrawable) bg).getColor();
            if (isNearBlackSurface(color)) {
                view.setBackgroundColor(Color.BLACK);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyDarkSurfaces(group.getChildAt(i));
            }
        }
    }

    private static boolean isNearBlackSurface(int color) {
        int alpha = Color.alpha(color);
        if (alpha < 200) {
            return false;
        }
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return r <= 40 && g <= 40 && b <= 40 && (r > 0 || g > 0 || b > 0);
    }
}
