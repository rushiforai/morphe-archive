package fr.josselinonduty.snapchat.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import fr.josselinonduty.snapchat.Prefs;

/** Framework-only visual helpers for the SnapTweaks glass UI. */
public final class Ui {
    private Ui() {}

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static float dpf(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    public static int sp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, c.getResources().getDisplayMetrics()));
    }

    public static int alpha(int color, float a) {
        int al = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (color & 0x00FFFFFF) | (al << 24);
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return Color.rgb(
                Math.round(ar + (br - ar) * t),
                Math.round(ag + (bg - ag) * t),
                Math.round(ab + (bb - ab) * t));
    }

    public static float luminance(int color) {
        return (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)) / 255f;
    }

    public static int themeMode() {
        return BC.themeMode();
    }

    public static boolean isLight() {
        return BC.light();
    }

    public static int resolveSystemColor(Context c, String name, int fallback) {
        if (Build.VERSION.SDK_INT < 31) return fallback;
        try {
            int id = c.getResources().getIdentifier(name, "color", "android");
            if (id != 0) {
                int color = c.getColor(id);
                if (Color.alpha(color) > 0) return color;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    public static int accent(Context c) {
        return BC.accent(c);
    }

    public static int onAccent(int accent) {
        return luminance(accent) > 0.62f ? 0xFF0B0D12 : 0xFFFFFFFF;
    }

    public static int surfaceBase(Context c) {
        return BC.bg();
    }

    public static int textPrimary(Context c) {
        return BC.text();
    }

    public static int textSecondary(Context c) {
        return BC.dim();
    }

    public static float fillAlpha() {
        int transparency = Prefs.getInt(Prefs.TRANSPARENCY, 22);
        return Math.max(0.25f, Math.min(1f, 1f - transparency / 100f));
    }

    public static float cornerPx(Context c) {
        return dpf(c, Math.max(6, Math.min(44, Prefs.getInt(Prefs.CORNER, 28))));
    }

    public static int cardFill(Context c) {
        return BC.card();
    }

    public static int stroke(Context c) {
        return BC.stroke();
    }

    public static int dividerColor(Context c) {
        return BC.divider();
    }

    public static GradientDrawable rounded(int fill, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        return d;
    }

    public static GradientDrawable rounded(int fill, float radiusPx, int strokeColor, float strokePx) {
        GradientDrawable d = rounded(fill, radiusPx);
        if (strokePx > 0f) d.setStroke(Math.max(1, Math.round(strokePx)), strokeColor);
        return d;
    }

    public static GradientDrawable panelBackground(Context c) {
        // Material You 3 surface container.
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(BC.bg());
        d.setCornerRadius(dpf(c, 28f));
        d.setStroke(dp(c, 1f), BC.stroke());
        return d;
    }

    public static GradientDrawable cardBackground(Context c, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(BC.card());
        d.setCornerRadius(dpf(c, Math.max(20f, radiusDp)));
        d.setStroke(dp(c, 1f), BC.stroke());
        return d;
    }

    public static Drawable accentDrawable(Context c, float radiusDp) {
        int accent = accent(c);
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setColor(accent);
        content.setCornerRadius(dpf(c, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(alpha(onAccent(accent), 0.22f)), content, null);
    }

    public static Drawable softButtonDrawable(Context c, float radiusDp) {
        // M3 filled tonal button: secondary container derived from accent + surface.
        int tonal = mix(BC.card(), accent(c), 0.20f);
        GradientDrawable content = rounded(tonal, dpf(c, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(alpha(accent(c), 0.25f)), content, null);
    }

    public static Drawable pressable(Drawable content, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    public static TextView text(Context c, CharSequence text, float sizeSp, int color, int weight) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setIncludeFontPadding(false);
        String family = weight == 2 ? "sans-serif" : weight == 1 ? "sans-serif-medium" : "sans-serif";
        int style = weight == 2 ? Typeface.BOLD : Typeface.NORMAL;
        tv.setTypeface(Typeface.create(family, style));
        tv.setLineSpacing(0f, 1.08f);
        return tv;
    }

    public static TextView title(Context c, CharSequence text, float sizeSp, int color) {
        return text(c, text, sizeSp, color, 1);
    }

    public static TextView button(Context c, CharSequence text, boolean primary) {
        int accent = accent(c);
        TextView tv = text(c, text, 13.5f, primary ? onAccent(accent) : textPrimary(c), 1);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(dp(c, 16f), dp(c, 10f), dp(c, 16f), dp(c, 10f));
        tv.setBackground(primary ? accentDrawable(c, 14f) : softButtonDrawable(c, 14f));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(dividerColor(c));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1f)));
        v.setLayoutParams(lp);
        return v;
    }

    public static LinearLayout vertical(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout horizontal(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    public static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) {
        p.setMargins(l, t, r, b);
        return p;
    }

    public static int statusBarHeight(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id == 0 ? dp(c, 24f) : c.getResources().getDimensionPixelSize(id);
    }

    public static int navBarHeight(Context c) {
        try {
            int navId = c.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (navId != 0) return c.getResources().getDimensionPixelSize(navId);
        } catch (Throwable ignored) {
        }
        return dp(c, 16f);
    }

    public static int screenWidth(Context c) {
        return c.getResources().getDisplayMetrics().widthPixels;
    }

    public static int screenHeight(Context c) {
        return c.getResources().getDisplayMetrics().heightPixels;
    }

    public static void setVisible(View v, boolean visible) {
        if (v != null) v.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public static ColorStateList trackTintList(Context c, boolean checked) {
        return trackTint(c, checked);
    }

    public static ColorStateList trackTint(Context c, boolean checked) {
        int accent = accent(c);
        int off = themeMode() == 0 ? 0x33000000 : 0x33FFFFFF;
        return new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{accent, off});
    }

    public static ColorStateList thumbTint(Context c) {
        return new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{0xFFFFFFFF, 0xFFE6E8EE});
    }
}
