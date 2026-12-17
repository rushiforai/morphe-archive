package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;

/**
 * Material 3 Tonal Palette (Auto Light / Material Dark / AMOLED) & non-destructive view-tree
 * restyler for the MovingLife Body Composition Companion.
 */
@SuppressWarnings("unused")
public class MovingLifeThemeEngine {

    public static final String TAG_FITNESS_LAB = "ml_fitness_lab_root";
    private static final int TAG_STYLED_KEY = 0x5F4D4C01;

    public static String readThemeStyle() {
        return "auto"; // Patched at build time by MovingLifeUiRevampPatch.
    }

    public static String readAccent() {
        return "teal"; // Patched at build time by MovingLifeUiRevampPatch.
    }

    public static String readStartInLab() {
        return "true"; // Patched at build time by MovingLifeUiRevampPatch.
    }

    public static final class LabPalette {
        public final boolean isDark;
        public final int bg;
        public final int surface;
        public final int surfaceElevated;
        public final int border;
        public final int divider;
        public final int trackBg;
        public final int textPrimary;
        public final int textSecondary;
        public final int textMuted;
        public final int accent;
        public final int onAccent;
        public final int accentSoft;
        public final int primaryContainer;
        public final int onPrimaryContainer;
        public final int emerald;
        public final int amber;
        public final int coral;
        public final int violet;

        LabPalette(String resolvedStyle, String accentKey) {
            boolean dark = !"light".equals(resolvedStyle);
            this.isDark = dark;

            if (!dark) {
                // Material 3 Daylight Sage-Tinted Neutral (Google Health / Fitbit light surface)
                bg = 0xFFF4F7F6;
                surface = 0xFFFFFFFF;
                surfaceElevated = 0xFFEAF0EE;
                border = 0x16161D1D;
                divider = 0x14161D1D;
                trackBg = 0x1A161D1D;
                textPrimary = 0xFF161D1D;
                textSecondary = 0xFF424E4D;
                textMuted = 0xFF5A6867;
                emerald = 0xFF198754;
                amber = 0xFFC27200;
                coral = 0xFFC83A52;
                violet = 0xFF6B53C8;

                if ("emerald".equals(accentKey)) {
                    accent = 0xFF157A4C;
                    onAccent = 0xFFFFFFFF;
                    accentSoft = 0x1E157A4C;
                    primaryContainer = 0xFFC7F0DA;
                    onPrimaryContainer = 0xFF002111;
                } else if ("blue".equals(accentKey)) {
                    accent = 0xFF1A65C2;
                    onAccent = 0xFFFFFFFF;
                    accentSoft = 0x1E1A65C2;
                    primaryContainer = 0xFFD4E4FF;
                    onPrimaryContainer = 0xFF001C3B;
                } else if ("coral".equals(accentKey)) {
                    accent = 0xFFC44536;
                    onAccent = 0xFFFFFFFF;
                    accentSoft = 0x1EC44536;
                    primaryContainer = 0xFFFFDAD4;
                    onPrimaryContainer = 0xFF3E0500;
                } else if ("violet".equals(accentKey)) {
                    accent = 0xFF644BC2;
                    onAccent = 0xFFFFFFFF;
                    accentSoft = 0x1E644BC2;
                    primaryContainer = 0xFFE8DDFF;
                    onPrimaryContainer = 0xFF20005E;
                } else {
                    // Default Health Teal
                    accent = 0xFF006A6A;
                    onAccent = 0xFFFFFFFF;
                    accentSoft = 0x1E006A6A;
                    primaryContainer = 0xFFCCE8E7;
                    onPrimaryContainer = 0xFF002020;
                }
            } else {
                boolean amoled = "amoled".equals(resolvedStyle);
                if (amoled) {
                    bg = 0xFF000000;
                    surface = 0xFF0E1216;
                    surfaceElevated = 0xFF181E26;
                    border = 0x22FFFFFF;
                    divider = 0x18FFFFFF;
                    trackBg = 0x20FFFFFF;
                    textPrimary = 0xFFF2F6FA;
                    textSecondary = 0xFFB2BFCF;
                    textMuted = 0xFF8E9BB0;
                } else {
                    bg = 0xFF0F1414;
                    surface = 0xFF171E1E;
                    surfaceElevated = 0xFF212B2B;
                    border = 0x1EFFFFFF;
                    divider = 0x16FFFFFF;
                    trackBg = 0x1FFFFFFF;
                    textPrimary = 0xFFE8F0EF;
                    textSecondary = 0xFFB0BFBE;
                    textMuted = 0xFF879897;
                }
                emerald = 0xFF3CE094;
                amber = 0xFFFFB74D;
                coral = 0xFFFF6B81;
                violet = 0xFFB8A3FF;

                if ("emerald".equals(accentKey)) {
                    accent = 0xFF4EE09A;
                    onAccent = 0xFF00381F;
                    accentSoft = 0x264EE09A;
                    primaryContainer = 0xFF00522F;
                    onPrimaryContainer = 0xFF8BFAC0;
                } else if ("blue".equals(accentKey)) {
                    accent = 0xFF7BB4FF;
                    onAccent = 0xFF003063;
                    accentSoft = 0x267BB4FF;
                    primaryContainer = 0xFF00478A;
                    onPrimaryContainer = 0xFFD4E4FF;
                } else if ("coral".equals(accentKey)) {
                    accent = 0xFFFF8A7A;
                    onAccent = 0xFF4E0E06;
                    accentSoft = 0x26FF8A7A;
                    primaryContainer = 0xFF7D2418;
                    onPrimaryContainer = 0xFFFFDAD4;
                } else if ("violet".equals(accentKey)) {
                    accent = 0xFFC4B0FF;
                    onAccent = 0xFF2D0D7A;
                    accentSoft = 0x26C4B0FF;
                    primaryContainer = 0xFF482C9E;
                    onPrimaryContainer = 0xFFE8DDFF;
                } else {
                    accent = 0xFF4FD8D5;
                    onAccent = 0xFF003737;
                    accentSoft = 0x264FD8D5;
                    primaryContainer = 0xFF004F4F;
                    onPrimaryContainer = 0xFF9CF1EE;
                }
            }
        }
    }

    public static LabPalette palette() {
        return palette(null);
    }

    public static LabPalette palette(Context ctx) {
        String prefStyle = MovingLifePrefs.getThemeStyle(ctx);
        String resolved;
        if ("light".equals(prefStyle) || "dark".equals(prefStyle) || "amoled".equals(prefStyle)) {
            resolved = prefStyle;
        } else {
            boolean sysDark = ctx != null
                    && ((ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES);
            resolved = sysDark ? "dark" : "light";
        }
        return new LabPalette(resolved, MovingLifePrefs.getAccent(ctx));
    }

    public static void applySystemBars(Activity activity, LabPalette p) {
        if (activity == null || p == null) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            w.setBackgroundDrawable(new ColorDrawable(p.bg));
            try {
                w.setStatusBarColor(p.bg);
                w.setNavigationBarColor(p.surface);
            } catch (Throwable ignored) {
            }
            View decor = w.getDecorView();
            if (decor != null) {
                int flags = decor.getSystemUiVisibility();
                if (p.isDark) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= 26) {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= 26) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyGlobalDarkTheme(final Activity activity) {
        if (activity == null) return;
        try {
            MovingLifePrefs.init(activity);
            final LabPalette p = palette(activity);
            applySystemBars(activity, p);
            if (!p.isDark) return;

            final View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            content.post(new Runnable() {
                @Override
                public void run() {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        styleViewTree(content, p, 0);
                    }
                }
            });

            final long[] lastPassMs = new long[]{0L};
            content.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    long now = System.currentTimeMillis();
                    if (now - lastPassMs[0] < 350L) return;
                    lastPassMs[0] = now;
                    styleViewTree(content, p, 0);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void styleViewTree(View v, LabPalette p, int depth) {
        if (v == null || depth > 28) return;
        if (TAG_FITNESS_LAB.equals(v.getTag())) return;

        try {
            Drawable bg = v.getBackground();
            if (bg instanceof ColorDrawable) {
                int c = ((ColorDrawable) bg).getColor();
                if (Color.alpha(c) > 200 && isLightNeutral(c)) {
                    v.setBackgroundColor(depth <= 2 ? p.bg : p.surface);
                }
            } else if (bg instanceof GradientDrawable && v.getTag(TAG_STYLED_KEY) == null) {
                v.setTag(TAG_STYLED_KEY, Boolean.TRUE);
            }

            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                int tc = tv.getCurrentTextColor();
                if (Color.alpha(tc) > 150 && isDarkNeutral(tc)) {
                    tv.setTextColor(tv.getTextSize() >= 40f ? p.textPrimary : p.textSecondary);
                }
                if (v instanceof EditText) {
                    tv.setHintTextColor(p.textMuted);
                }
            }

            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                int count = vg.getChildCount();
                for (int i = 0; i < count; i++) {
                    styleViewTree(vg.getChildAt(i), p, depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isLightNeutral(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        float lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
        return lum > 0.78f && (max - min) < 28;
    }

    private static boolean isDarkNeutral(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        float lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
        return lum < 0.38f && (max - min) < 30;
    }

    public static GradientDrawable roundedCard(int fillColor, int borderColor, float radiusPx, int borderPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(radiusPx);
        gd.setColor(fillColor);
        if (borderPx > 0 && Color.alpha(borderColor) > 0) {
            gd.setStroke(borderPx, borderColor);
        }
        return gd;
    }

    public static boolean maybeSkipOnboarding(Activity activity) {
        if (activity == null) return false;
        try {
            if (!MovingLifeWidgetBridge.hasExistingLocalWeights(activity)) return false;
            Intent i = new Intent();
            i.setClassName(activity.getPackageName(), "com.moving.movinglife.ui.home.HomeActivity");
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(i);
            activity.finish();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
