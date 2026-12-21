package app.template.extension.mydialog;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Makes React Native surfaces follow MyDialog's selected Dark / AMOLED preset.
 *
 * <p>The Hermes rewrite covers the JS colour tokens, but many RN screens use
 * literal {@code 'white'} backgrounds (header, tab bar, bottom sheets, loading
 * view) and React Native paints those into native background drawables. Rather
 * than corrupting every white text token by swapping the shared JS string, this
 * runtime pass walks the live view tree and remaps only near-white background
 * drawables (preserving alpha and rounded corners through RN's own
 * CSSBackgroundDrawable) plus neutral dark text, and sets dark system bars.
 * Text colours, brand purple and images are left untouched.</p>
 *
 * <p>Fail-open: any exception leaves the view untouched; Light is a no-op.</p>
 */
public final class MyDialogDarkSurfaces {
    private static final long TICK_MS = 300;
    private static final int LIGHT_TEXT = 0xFFEDEDF2;
    private static final int LIGHT_TEXT_AMOLED = 0xFFF2F2F5;
    private static final int PAGE_DARK = 0xFF16161A;
    private static final int PAGE_AMOLED = 0xFF000000;
    private static final int SURFACE_DARK = 0xFF202027;
    private static final int SURFACE_AMOLED = 0xFF08080B;

    private static WeakReference<Activity> watched;
    private static Runnable ticker;
    private static Method cssGetColor;
    private static Method cssSetColor;
    private static boolean reflectionChecked;

    private MyDialogDarkSurfaces() {
    }

    /** Attach to the React Native host activity (called from onResume). */
    public static void attach(final Activity activity) {
        try {
            Activity current = watched == null ? null : watched.get();
            if (ticker != null && current == activity) {
                apply(activity);
                return;
            }
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            watched = ref;
            ticker = new Runnable() {
                @Override
                public void run() {
                    Activity a = ref.get();
                    if (a == null || a.isDestroyed() || a.isFinishing()) {
                        ticker = null;
                        watched = null;
                        return;
                    }
                    try {
                        apply(a);
                    } catch (Throwable ignored) {
                    }
                    try {
                        a.getWindow().getDecorView().postDelayed(this, TICK_MS);
                    } catch (Throwable ignored) {
                    }
                }
            };
            activity.getWindow().getDecorView().post(ticker);
        } catch (Throwable ignored) {
        }
    }

    static boolean isDarkPreset() {
        try {
            String preset = MyDialogThemeRuntime.currentPreset();
            return "Dark".equals(preset) || "AMOLED".equals(preset);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isAmoledPreset() {
        try {
            return "AMOLED".equals(MyDialogThemeRuntime.currentPreset());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void apply(Activity activity) {
        if (!isDarkPreset()) return;
        final boolean amoled = isAmoledPreset();
        try {
            applySystemBars(activity.getWindow(), amoled);
        } catch (Throwable ignored) {
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup) recolorTree((ViewGroup) decor, amoled);
        } catch (Throwable ignored) {
        }
    }

    private static void applySystemBars(Window window, boolean amoled) {
        if (window == null) return;
        int bar = amoled ? PAGE_AMOLED : PAGE_DARK;
        window.setStatusBarColor(bar);
        window.setNavigationBarColor(bar);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            decor.setSystemUiVisibility(flags);
        }
    }

    private static void recolorTree(ViewGroup root, boolean amoled) {
        if (root == null) return;
        final int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            try {
                recolorBackground(child, amoled);
            } catch (Throwable ignored) {
            }
            if (child instanceof TextView) {
                try {
                    recolorText((TextView) child, amoled);
                } catch (Throwable ignored) {
                }
            }
            if (child instanceof ViewGroup) recolorTree((ViewGroup) child, amoled);
        }
    }

    private static void recolorBackground(View view, boolean amoled) {
        Drawable bg = view.getBackground();
        if (bg == null) return;
        if (recolorDrawable(bg, amoled, 0)) {
            try {
                bg.invalidateSelf();
            } catch (Throwable ignored) {
            }
            view.invalidate();
        }
    }

    /** Returns true when a white surface layer was rewritten. */
    private static boolean recolorDrawable(Drawable drawable, boolean amoled, int depth) {
        if (drawable == null || depth > 4) return false;
        if (drawable instanceof ColorDrawable) {
            ColorDrawable cd = (ColorDrawable) drawable;
            Integer replacement = darkSurfaceColor(cd.getColor(), amoled);
            if (replacement != null) {
                cd.setColor(replacement);
                return true;
            }
            return false;
        }
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layer = (LayerDrawable) drawable;
            boolean changed = false;
            for (int i = 0; i < layer.getNumberOfLayers(); i++) {
                try {
                    if (recolorDrawable(layer.getDrawable(i), amoled, depth + 1)) changed = true;
                } catch (Throwable ignored) {
                }
            }
            return changed;
        }
        // React Native's CSSBackgroundDrawable keeps the colour in mColor with
        // public getColor()/setColor(int); reflection avoids a compile-time RN dep.
        try {
            String name = drawable.getClass().getName();
            if (name.endsWith("CSSBackgroundDrawable") || name.endsWith("BackgroundDrawable")) {
                ensureReflection(drawable);
                if (cssGetColor != null && cssSetColor != null) {
                    Object raw = cssGetColor.invoke(drawable);
                    if (raw instanceof Integer) {
                        Integer replacement = darkSurfaceColor((Integer) raw, amoled);
                        if (replacement != null) {
                            cssSetColor.invoke(drawable, replacement);
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void ensureReflection(Drawable drawable) {
        if (reflectionChecked) return;
        reflectionChecked = true;
        try {
            Method get = drawable.getClass().getMethod("getColor");
            Method set = drawable.getClass().getMethod("setColor", int.class);
            if (get.getReturnType() == int.class) {
                cssGetColor = get;
                cssSetColor = set;
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Maps a near-white/near-light surface colour to a dark replacement, keeping
     * the original alpha so translucent white overlays become subtle dark tiles.
     * Returns null for colours that are already dark, coloured, or transparent.
     */
    static Integer darkSurfaceColor(int color, boolean amoled) {
        final int alpha = (color >>> 24) & 0xFF;
        if (alpha < 24) return null;
        final int r = (color >>> 16) & 0xFF;
        final int g = (color >>> 8) & 0xFF;
        final int b = color & 0xFF;
        // Only low-saturation light surfaces; leave brand accent/pastels alone.
        final int max = Math.max(r, Math.max(g, b));
        final int min = Math.min(r, Math.min(g, b));
        if (max - min > 48) return null;
        final float lum = (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f;
        if (lum < 0.68f) return null;
        final int base;
        if (alpha < 250) {
            // Translucent white overlay (e.g. 50% tile sheen): a lighter ash so it
            // stays visible above the dark page rather than vanishing.
            base = amoled ? 0x2A2A33 : 0x34343D;
        } else if (lum > 0.985f) {
            base = amoled ? SURFACE_AMOLED : SURFACE_DARK;
        } else {
            base = amoled ? 0x0A0A0E : 0x24242C;
        }
        return (alpha << 24) | (base & 0x00FFFFFF);
    }

    static boolean isNeutralDarkText(int color) {
        if (((color >>> 24) & 0xFF) < 128) return false;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        if (max - min > 36) return false;
        float lum = (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f;
        return lum < 0.65f;
    }

    private static void recolorText(TextView view, boolean amoled) {
        int current = view.getCurrentTextColor();
        if (!isNeutralDarkText(current)) return;
        int alpha = (current >>> 24) & 0xFF;
        int light = amoled ? LIGHT_TEXT_AMOLED : LIGHT_TEXT;
        view.setTextColor((alpha << 24) | (light & 0x00FFFFFF));
    }
}
