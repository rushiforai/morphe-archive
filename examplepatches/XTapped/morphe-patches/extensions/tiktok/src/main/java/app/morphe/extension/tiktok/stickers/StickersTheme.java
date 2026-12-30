package app.morphe.extension.tiktok.stickers;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowInsetsController;

/** Applies TikTok's native settings theme and resolves theme attributes safely. */
final class StickersTheme {
    private static final String TAG = "MorpheStickers";
    static final int STYLE_SETTINGS_PAGE = 2131886536; // @style/of
    static final int ATTR_PAGE_BACKGROUND = 2131100588; // ?a3k
    private static final int ATTR_OVERLAY_MODE = 2131109156;
    private static final int ATTR_CONTRAST_MODE = 2131109157;
    private static final int STYLE_OVERLAY_ACCENT = 2131887387;
    private static final int STYLE_OVERLAY_ACCENT_ALT = 2131887388;
    private static final int STYLE_OVERLAY_CONTRAST_ON = 2131887389;
    private static final int STYLE_OVERLAY_CONTRAST_OFF = 2131887386;

    private StickersTheme() {}

    static void apply(Activity activity) {
        activity.setTheme(STYLE_SETTINGS_PAGE);
        try {
            Class<?> c05Ad = Class.forName("X.05Ad");
            int mode = ((Number) c05Ad.getMethod("LIZ").invoke(null)).intValue();
            if (mode != 0) {
                Class<?> c056N = Class.forName("X.056N");
                java.lang.reflect.Method resolveAttr = c056N.getMethod(
                        "LIZ", int.class, Context.class);
                Integer overlay = (Integer) resolveAttr.invoke(null, ATTR_OVERLAY_MODE, activity);
                Integer contrast = (Integer) resolveAttr.invoke(null, ATTR_CONTRAST_MODE, activity);
                boolean alt = overlay != null && overlay == -1;
                // Matches AdPersonalizationActivity.setTheme's exact attribute/style mapping.
                boolean useCustomPolarity = contrast == null || contrast == 0;
                activity.getTheme().applyStyle(
                        alt ? STYLE_OVERLAY_ACCENT_ALT : STYLE_OVERLAY_ACCENT, true);
                activity.getTheme().applyStyle(
                        useCustomPolarity ? STYLE_OVERLAY_CONTRAST_ON : STYLE_OVERLAY_CONTRAST_OFF, true);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply TikTok accent overlays", throwable);
        }
        try {
            Class<?> c05AM = Class.forName("X.05AM");
            c05AM.getMethod("LIZ", Context.class).invoke(null, activity);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply TikTok dark mode overlay", throwable);
        }
    }

    static int pageBackground(Context context) {
        try {
            Class<?> c056N = Class.forName("X.056N");
            Integer color = (Integer) c056N.getMethod("LIZJ", int.class, Context.class)
                    .invoke(null, ATTR_PAGE_BACKGROUND, context);
            if (color != null) return color;
        } catch (Throwable ignored) {
            // Fall through to a direct theme attribute lookup.
        }
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(ATTR_PAGE_BACKGROUND, value, true)) {
            if (value.resourceId != 0) {
                return context.getColor(value.resourceId);
            }
            return value.data;
        }
        return 0xffffffff;
    }

    static int cardBackground(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)) {
            if (value.resourceId != 0) return context.getColor(value.resourceId);
            if (value.data != 0) return value.data;
        }
        return pageBackground(context);
    }

    static void applySystemBars(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        boolean light = isLight(pageBackground(activity));
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                int appearance = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(light ? appearance : 0, appearance);
            }
            return;
        }
        View decor = activity.getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26) {
            lightFlags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        if (light) flags |= lightFlags;
        else flags &= ~lightFlags;
        decor.setSystemUiVisibility(flags);
    }

    private static boolean isLight(int background) {
        int r = (background >> 16) & 0xff;
        int g = (background >> 8) & 0xff;
        int b = background & 0xff;
        return ((r * 299 + g * 587 + b * 114) / 1000) > 140;
    }

    static int textColor(Context context) {
        return isLight(pageBackground(context)) ? 0xff161823 : 0xffffffff;
    }

    static int secondaryTextColor(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.textColorSecondary, value, true)) {
            if (value.resourceId != 0) return context.getColor(value.resourceId);
            if (value.data != 0) return value.data;
        }
        int color = textColor(context);
        return (color & 0x00ffffff) | 0xb3000000;
    }
}
