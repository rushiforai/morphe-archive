package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * Fixes broken/unthemed backgrounds on Gboard's collapsed {@code WidgetSoftKeyboardView}
 * Rambler pill (res/Qoz.xml), where both the root widget and inner container default to
 * {@code @android:color/white} in XML and can stay solid white with unreadable light-gray
 * dark-mode icons on custom, AMOLED, gradient, or photo themes that do not define
 * {@code .widget-keyboard.keyboard-background}.
 */
public final class RamblerWidgetThemeHelper {
    private static final String TAG = "RamblerWidgetTheme";
    private static final String WIDGET_SOFT_KEYBOARD_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.companionwidget.widget.WidgetSoftKeyboardView";

    private static final String[] FG_COLOR_TAGS = new String[] {
        ".icon.for-header-icon",
        ".icon",
        ".label",
        ".key-for-al-rambler .icon",
    };

    private static final String[] BG_COLOR_TAGS = new String[] {
        ".keyboard-header-area",
        ".keyboard-body-area",
        ".keyboard-background",
        ".widget-inner-for-al-rambler",
        ".key-for-al-rambler",
        ".keytop",
    };

    private static final int FALLBACK_DARK_SURFACE = 0xFF24262B;
    private static final int FALLBACK_LIGHT_SURFACE = 0xFFF2F4F8;
    private static final int FALLBACK_DARK_FG = 0xFFE3E3E3;
    private static final int FALLBACK_LIGHT_FG = 0xFF1F1F1F;
    private static final int DARK_HAIRLINE_STROKE = 0x2EFFFFFF;
    private static final int LIGHT_HAIRLINE_STROKE = 0x18000000;

    private static final double MIN_EXISTING_CONTRAST = 3.2;
    private static final double MIN_CANDIDATE_CONTRAST = 3.5;

    private static volatile InflaterHandles cachedHandles;

    private RamblerWidgetThemeHelper() {
    }

    static void clearForTesting() {
        cachedHandles = null;
    }

    /**
     * Hooked right after {@code WidgetSoftKeyboardView.onLayout(boolean, int, int, int, int)}.
     * No-ops when Minimize Keyboard Button is disabled or for subclasses such as
     * {@code RamblerAlWidgetSoftKeyboardView}.
     */
    public static void ensureCollapsedWidgetTheme(View widgetView) {
        try {
            if (widgetView == null || !RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled()) {
                return;
            }
            if (!WIDGET_SOFT_KEYBOARD_VIEW_CLASS.equals(widgetView.getClass().getName())) {
                return;
            }
            applyCollapsedWidgetTheme(widgetView);
        } catch (Throwable throwable) {
            try {
                Log.w(TAG, "Failed to verify collapsed Rambler widget theme", throwable);
            } catch (Throwable ignored) {
                // Hooks must never throw into Gboard.
            }
        }
    }

    static void applyCollapsedWidgetTheme(View widgetView) {
        Context context = widgetView.getContext();
        if (context == null) {
            return;
        }
        Object inflater = getLayoutInflaterSafely(context);
        int inflaterHash = System.identityHashCode(inflater);
        int fgColor = resolveForegroundColor(context, inflater, widgetView);
        boolean isThemeDark = relativeLuminance(fgColor) > 0.45;

        clearStrayWhiteInnerContainerBackground(widgetView, fgColor, isThemeDark);

        Drawable currentBg = widgetView.getBackground();
        float density = context.getResources() != null
                ? Math.max(1.0f, context.getResources().getDisplayMetrics().density)
                : 3.0f;
        int heightPx = widgetView.getHeight();
        float radiusPx = heightPx > 0 ? (heightPx * 0.5f) : (32.0f * density);

        if (currentBg instanceof PillBackgroundDrawable) {
            PillBackgroundDrawable existing = (PillBackgroundDrawable) currentBg;
            if (existing.matches(fgColor, radiusPx, inflaterHash)) {
                return;
            }
            int updatedPillColor = resolvePillSurfaceColor(context, inflater, fgColor, isThemeDark);
            int updatedStrokeColor = resolveStrokeColor(updatedPillColor, isThemeDark);
            int strokeWidthPx = updatedStrokeColor != 0 ? Math.max(1, Math.round(density)) : 0;
            if (existing.fillColor == updatedPillColor
                    && existing.strokeColor == updatedStrokeColor
                    && Math.abs(existing.cornerRadiusPx - radiusPx) < 0.5f) {
                existing.fgColor = fgColor;
                existing.inflaterHash = inflaterHash;
                return;
            }
            widgetView.setBackground(new PillBackgroundDrawable(
                    updatedPillColor,
                    updatedStrokeColor,
                    strokeWidthPx,
                    radiusPx,
                    fgColor,
                    inflaterHash));
            return;
        }

        if (!needsBackgroundFix(currentBg, fgColor, isThemeDark)) {
            return;
        }

        int pillColor = resolvePillSurfaceColor(context, inflater, fgColor, isThemeDark);
        int strokeColor = resolveStrokeColor(pillColor, isThemeDark);
        int strokeWidthPx = strokeColor != 0 ? Math.max(1, Math.round(density)) : 0;
        widgetView.setBackground(new PillBackgroundDrawable(
                pillColor, strokeColor, strokeWidthPx, radiusPx, fgColor, inflaterHash));
    }

    private static void clearStrayWhiteInnerContainerBackground(
            View widgetView, int fgColor, boolean isThemeDark) {
        if (!(widgetView instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) widgetView;
        if (group.getChildCount() <= 0) {
            return;
        }
        View child0 = group.getChildAt(0);
        if (!(child0 instanceof ViewGroup)) {
            return;
        }
        // Only clear raw ColorDrawable fallbacks (never touch Gboard's flw waveform drawable).
        Drawable childBg = child0.getBackground();
        if (!(childBg instanceof ColorDrawable)) {
            return;
        }
        int color = ((ColorDrawable) childBg).getColor();
        if (Color.alpha(color) < 200) {
            return;
        }
        if (color == Color.WHITE
                || contrastRatio(opaque(color), fgColor) < MIN_EXISTING_CONTRAST
                || (isThemeDark && relativeLuminance(color) > 0.75)) {
            child0.setBackground(null);
        }
    }

    static boolean needsBackgroundFix(Drawable currentBg, int fgColor, boolean isThemeDark) {
        if (currentBg == null) {
            return true;
        }
        Integer solidColor = extractSolidColor(currentBg);
        if (solidColor == null) {
            // Non-solid drawable (e.g. image/9-patch/custom theme drawable) — keep as-is.
            return false;
        }
        int color = solidColor.intValue();
        if (Color.alpha(color) < 200) {
            return true;
        }
        int opaqueColor = opaque(color);
        if (isThemeDark && opaqueColor == Color.WHITE) {
            return true;
        }
        return contrastRatio(opaqueColor, fgColor) < MIN_EXISTING_CONTRAST;
    }

    private static Integer extractSolidColor(Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        Drawable cur = drawable.getCurrent();
        if (cur != null) {
            drawable = cur;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && drawable instanceof DrawableWrapper) {
            Drawable wrapped = ((DrawableWrapper) drawable).getDrawable();
            if (wrapped != null && wrapped != drawable) {
                return extractSolidColor(wrapped);
            }
        }
        if (drawable instanceof ColorDrawable) {
            return Integer.valueOf(((ColorDrawable) drawable).getColor());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && drawable instanceof GradientDrawable) {
            ColorStateList csl = ((GradientDrawable) drawable).getColor();
            if (csl != null) {
                return Integer.valueOf(csl.getDefaultColor());
            }
            return null;
        }
        if (drawable instanceof ShapeDrawable) {
            return Integer.valueOf(((ShapeDrawable) drawable).getPaint().getColor());
        }
        return null;
    }

    private static int resolveForegroundColor(
            Context context, Object inflater, View widgetView) {
        if (inflater != null) {
            for (String tag : FG_COLOR_TAGS) {
                Integer c = queryInflaterColor(inflater, tag, false);
                if (c != null && Color.alpha(c.intValue()) >= 128) {
                    return opaque(c.intValue());
                }
            }
        }
        Integer inspected = inspectRenderedForegroundColor(widgetView, 0);
        if (inspected != null) {
            return opaque(inspected.intValue());
        }
        return isDarkUiMode(context) ? FALLBACK_DARK_FG : FALLBACK_LIGHT_FG;
    }

    static int resolveControlColor(View anchor) {
        Integer rendered = inspectRenderedForegroundColor(anchor, 0);
        Context context = anchor.getContext();
        return rendered != null ? rendered
                : resolveForegroundColor(context, getLayoutInflaterSafely(context), anchor);
    }

    private static Integer inspectRenderedForegroundColor(View view, int depth) {
        if (view == null || depth > 4) {
            return null;
        }
        if (view instanceof ImageView) {
            ColorStateList tint = ((ImageView) view).getImageTintList();
            if (tint != null) {
                int color = tint.getDefaultColor();
                if (Color.alpha(color) >= 128) {
                    return Integer.valueOf(color);
                }
            }
        } else if (view instanceof TextView) {
            int color = ((TextView) view).getCurrentTextColor();
            if (Color.alpha(color) >= 128) {
                return Integer.valueOf(color);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                Integer found = inspectRenderedForegroundColor(group.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int resolvePillSurfaceColor(
            Context context, Object inflater, int fgColor, boolean isThemeDark) {
        if (inflater != null) {
            for (String tag : BG_COLOR_TAGS) {
                Integer c = queryInflaterColor(inflater, tag, true);
                if (c == null || Color.alpha(c.intValue()) < 200) {
                    continue;
                }
                int candidate = opaque(c.intValue());
                if (isThemeDark && candidate == Color.WHITE) {
                    continue;
                }
                if (contrastRatio(candidate, fgColor) >= MIN_CANDIDATE_CONTRAST) {
                    return candidate;
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                int resId = isThemeDark
                        ? android.R.color.system_neutral1_800
                        : android.R.color.system_neutral1_50;
                int sysColor = opaque(context.getColor(resId));
                if (contrastRatio(sysColor, fgColor) >= MIN_CANDIDATE_CONTRAST) {
                    return sysColor;
                }
            } catch (Throwable ignored) {
                // Fall back to static Material 3 surface color.
            }
        }
        return isThemeDark ? FALLBACK_DARK_SURFACE : FALLBACK_LIGHT_SURFACE;
    }

    private static int resolveStrokeColor(int pillColor, boolean isThemeDark) {
        double lum = relativeLuminance(pillColor);
        if (isThemeDark && lum < 0.06) {
            return DARK_HAIRLINE_STROKE;
        }
        if (!isThemeDark && lum > 0.90) {
            return LIGHT_HAIRLINE_STROKE;
        }
        return 0;
    }

    private static Object getLayoutInflaterSafely(Context context) {
        try {
            return context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer queryInflaterColor(Object inflater, String tag, boolean isBackground) {
        if (inflater == null || tag == null) {
            return null;
        }
        InflaterHandles handles = resolveHandles(inflater.getClass());
        Method method = isBackground ? handles.bgMethod : handles.fgMethod;
        if (method == null) {
            return null;
        }
        try {
            Object result = method.invoke(inflater, tag);
            if (result instanceof ColorStateList) {
                return Integer.valueOf(((ColorStateList) result).getDefaultColor());
            }
        } catch (Throwable ignored) {
            // Fall through to next selector / fallback.
        }
        return null;
    }

    private static InflaterHandles resolveHandles(Class<?> cls) {
        InflaterHandles existing = cachedHandles;
        if (existing != null && existing.inflaterClass == cls) {
            return existing;
        }
        Method bg = findColorLookupMethod(cls, RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD);
        Method fg = findColorLookupMethod(cls, RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD);
        InflaterHandles created = new InflaterHandles(cls, bg, fg);
        cachedHandles = created;
        return created;
    }

    private static Method findColorLookupMethod(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        try {
            Method m = cls.getMethod(name, String.class);
            if (ColorStateList.class.isAssignableFrom(m.getReturnType())) {
                m.setAccessible(true);
                return m;
            }
        } catch (Throwable ignored) {
            // Method absent on non-styled LayoutInflater (e.g. PhoneLayoutInflater / Robolectric).
        }
        return null;
    }

    private static boolean isDarkUiMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        Configuration cfg = context.getResources().getConfiguration();
        return cfg != null
                && (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int opaque(int color) {
        return 0xFF000000 | (color & 0x00FFFFFF);
    }

    static double relativeLuminance(int color) {
        double r = linearize(Color.red(color) / 255.0);
        double g = linearize(Color.green(color) / 255.0);
        double b = linearize(Color.blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        return channel <= 0.03928
                ? channel / 12.92
                : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    static double contrastRatio(int colorA, int colorB) {
        double l1 = relativeLuminance(colorA);
        double l2 = relativeLuminance(colorB);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static final class InflaterHandles {
        final Class<?> inflaterClass;
        final Method bgMethod;
        final Method fgMethod;

        InflaterHandles(Class<?> inflaterClass, Method bgMethod, Method fgMethod) {
            this.inflaterClass = inflaterClass;
            this.bgMethod = bgMethod;
            this.fgMethod = fgMethod;
        }
    }

    static final class PillBackgroundDrawable extends GradientDrawable {
        final int fillColor;
        final int strokeColor;
        final float cornerRadiusPx;
        int fgColor;
        int inflaterHash;

        PillBackgroundDrawable(
                int fillColor,
                int strokeColor,
                int strokeWidthPx,
                float cornerRadiusPx,
                int fgColor,
                int inflaterHash) {
            this.fillColor = fillColor;
            this.strokeColor = strokeColor;
            this.cornerRadiusPx = cornerRadiusPx;
            this.fgColor = fgColor;
            this.inflaterHash = inflaterHash;
            setShape(GradientDrawable.RECTANGLE);
            setColor(fillColor);
            setCornerRadius(cornerRadiusPx);
            if (strokeWidthPx > 0 && strokeColor != 0) {
                setStroke(strokeWidthPx, strokeColor);
            }
        }

        boolean matches(int currentFgColor, float currentRadiusPx, int currentInflaterHash) {
            return this.fgColor == currentFgColor
                    && this.inflaterHash == currentInflaterHash
                    && Math.abs(this.cornerRadiusPx - currentRadiusPx) < 0.5f;
        }
    }
}
