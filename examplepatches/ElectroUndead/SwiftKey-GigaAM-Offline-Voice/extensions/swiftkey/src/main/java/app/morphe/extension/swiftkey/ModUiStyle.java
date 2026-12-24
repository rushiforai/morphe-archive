package app.morphe.extension.swiftkey;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.widget.Button;

/**
 * Shared dark/light-aware button and surface helpers so mod screens
 * (Layout Studio, Theme Studio, Mod Settings, GigaAM Settings) share
 * one consistent rounded pill style instead of legacy system Buttons.
 */
public final class ModUiStyle {
    private ModUiStyle() {}

    public static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int accentColor(Context context) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorAccent, tv, true)) {
            int color = tv.resourceId != 0
                    ? context.getResources().getColor(tv.resourceId, context.getTheme())
                    : tv.data;
            if (color != 0) return color;
        }
        return Color.parseColor("#4F7DF3");
    }

    public static int primaryTextColor(Context context) {
        return isDark(context) ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
    }

    public static int secondaryBgColor(Context context) {
        return isDark(context) ? Color.parseColor("#2B2D36") : Color.parseColor("#E9ECEF");
    }

    public static int strokeColor(Context context) {
        return isDark(context) ? Color.parseColor("#3E4352") : Color.parseColor("#CBD5E1");
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable roundedRect(int fill, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) d.setStroke(strokeWidthPx, strokeColor);
        return d;
    }

    public static void stylePillButton(
            Button button,
            int fill,
            int stroke,
            int textColor,
            float radiusPx,
            int strokeWidthPx
    ) {
        button.setAllCaps(false);
        button.setTextColor(textColor);
        button.setBackground(roundedRect(fill, radiusPx, strokeWidthPx, stroke));
        button.setStateListAnimator(null);
    }

    public static void styleSecondaryButton(Button button, Context context, int radiusDp) {
        stylePillButton(
                button,
                secondaryBgColor(context),
                strokeColor(context),
                primaryTextColor(context),
                dp(context, radiusDp),
                dp(context, 1)
        );
    }

    public static int onColor(int bgColor) {
        double r = Color.red(bgColor) / 255.0;
        double g = Color.green(bgColor) / 255.0;
        double b = Color.blue(bgColor) / 255.0;
        double luma = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return luma > 0.62 ? Color.parseColor("#0F172A") : Color.WHITE;
    }

    public static void stylePrimaryButton(Button button, Context context, int radiusDp) {
        int accent = accentColor(context);
        stylePillButton(
                button,
                accent,
                accent,
                onColor(accent),
                dp(context, radiusDp),
                0
        );
    }

    public static void styleDangerButton(Button button, Context context, int radiusDp) {
        boolean dark = isDark(context);
        stylePillButton(
                button,
                dark ? Color.parseColor("#3B1D26") : Color.parseColor("#FEE2E2"),
                dark ? Color.parseColor("#991B1B") : Color.parseColor("#FCA5A5"),
                dark ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"),
                dp(context, radiusDp),
                dp(context, 1)
        );
    }
}
