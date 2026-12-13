package me.toidicakhia.extension.patchesmenu;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

/**
 * Colours, dimensions and small drawable helpers for a patch settings menu.
 *
 * <p>This is a deliberately small reimplementation of the layout used by
 * hxreborn's patches menu (GPL-3.0), not a copy of its shared library.
 */
public final class SettingsStyle {

    public static final int SCREEN_INSET_DP = 16;
    public static final int CARD_RADIUS_DP = 16;
    public static final int ICON_DP = 24;
    public static final int APP_BAR_HEIGHT_DP = 64;
    public static final int BACK_TOUCH_TARGET_DP = 48;

    private final Context context;
    private final float density;
    private final java.util.Map<Long, Drawable> iconCache = new java.util.HashMap<>();
    public final int screenBackground;
    public final int cardSurface;
    public final int divider;
    public final int primaryText;
    public final int secondaryText;
    public final int accent;
    private final Typeface regularTypeface;
    public final Typeface mediumTypeface;

    private final int rippleColor;

    public SettingsStyle(Context context,
                         boolean dark,
                         int screenBackground,
                         int cardSurface,
                         int divider,
                         int primaryText,
                         int secondaryText,
                         int accent,
                         Typeface regularTypeface,
                         Typeface mediumTypeface) {
        this.context = context;
        this.density = context.getResources().getDisplayMetrics().density;
        this.screenBackground = screenBackground;
        this.cardSurface = cardSurface;
        this.divider = divider;
        this.primaryText = primaryText;
        this.secondaryText = secondaryText;
        this.accent = accent;
        this.regularTypeface = regularTypeface;
        this.mediumTypeface = mediumTypeface;
        this.rippleColor = dark ? 0x33FFFFFF : 0x1F000000;
    }

    public int dp(float value) {
        // Same conversion as TypedValue.applyDimension(DIP, ...) but without
        // re-reading DisplayMetrics on every call: building one menu issues
        // thousands of dp() calls on the UI thread.
        return Math.round(value * density);
    }

    public TextView text(String value, float sizeSp, int color, Typeface typeface) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setTypeface(typeface != null ? typeface : regularTypeface);
        return view;
    }

    public GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    public Drawable ripple(int radiusDp) {
        return new RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                null,
                rounded(0xFFFFFFFF, radiusDp)
        );
    }

    public Drawable icon(int resourceId, int tint) {
        if (resourceId == 0) {
            return null;
        }
        // Menus reuse a handful of icons across dozens of rows (every camera
        // row shares one). Cache the tinted drawable instead of decoding and
        // mutating it per row. Sharing one instance is safe here: every use
        // is an ImageView, which resets the drawable bounds to its own size
        // before drawing.
        long key = (((long) resourceId) << 32) | (tint & 0xFFFFFFFFL);
        Drawable cached = iconCache.get(key);
        if (cached != null) {
            return cached;
        }
        Drawable drawable = context.getDrawable(resourceId);
        if (drawable == null) {
            return null;
        }
        drawable = drawable.mutate();
        if (tint != 0) {
            drawable.setTint(tint);
        }
        iconCache.put(key, drawable);
        return drawable;
    }

    public static void markHeading(View view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setAccessibilityHeading(true);
        }
    }

    public static int withAlpha(int color, float alpha) {
        int value = Math.round(alpha * 255f);
        return (color & 0x00FFFFFF) | (value << 24);
    }
}
