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
