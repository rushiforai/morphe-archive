package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import fr.josselinonduty.snapchat.Prefs;

/** Snapchat-native UI tokens (Settings #121212, Snapchat yellow #FFFC00, white text) and helpers. */
public final class BC {
    private BC() {}

    public static final int ACCENT_DEFAULT = 0xFFFFFC00;
    public static final int GREEN = 0xFFFFFC00;
    public static final int YELLOW = 0xFFFFFC00;
    public static final int RED = 0xFFFF453A;

    // Custom JSON theme overrides (optional): {"bg":"#0A0C11","card":"#11141C","accent":"#5B6CFF",...}
    private static volatile String themeJsonCache;
    private static volatile org.json.JSONObject themeJsonParsed;

    private static org.json.JSONObject customTheme() {
        if (!Prefs.getBool(Prefs.CUSTOM_THEME_ON, false)) return null;
        try {
            String raw = Prefs.getString(Prefs.CUSTOM_THEME_JSON, "");
            if (raw == null || raw.trim().isEmpty()) return null;
            if (raw.equals(themeJsonCache) && themeJsonParsed != null) return themeJsonParsed;
            org.json.JSONObject obj = new org.json.JSONObject(raw);
            themeJsonCache = raw;
            themeJsonParsed = obj;
            return obj;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int override(String key) {
        org.json.JSONObject obj = customTheme();
        if (obj == null) return 0;
        try {
            String v = obj.optString(key, "");
            if (v == null || v.isEmpty()) return 0;
            if (!v.startsWith("#")) v = "#" + v;
            return android.graphics.Color.parseColor(v);
        } catch (Throwable t) {
            return 0;
        }
    }

    /** 0 = light, 1 = dark, 2 = amoled. Default light so custom UI matches Snapchat's bright look. */
    public static int themeMode() {
        return Prefs.getInt(Prefs.THEME_MODE, 0);
    }

    public static boolean light() {
        return themeMode() == 0;
    }

    /** Material You 3 dynamic role from Android's system_neutral palette (API 31+). */
    private static int m3(String darkName, String lightName) {
        if (!Prefs.getBool(Prefs.MATERIAL_YOU, false) || android.os.Build.VERSION.SDK_INT < 31) return 0;
        try {
            String name = light() ? lightName : darkName;
            android.content.res.Resources sys = android.content.res.Resources.getSystem();
            int id = sys.getIdentifier(name, "color", "android");
            if (id == 0) return 0;
            int col = sys.getColor(id);
            return android.graphics.Color.alpha(col) > 0 ? col : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static int bg() {
        int o = override("bg"); if (o != 0) return o;
        int m3 = m3("system_neutral1_900", "system_neutral1_50"); if (m3 != 0) return m3;
        int m = themeMode();
        // Snapchat's native Settings surface is #121212; AMOLED option is pure black.
        return m == 0 ? 0xFFFFFFFF : m == 2 ? 0xFF000000 : 0xFF121212;
    }

    /** True when the gradient panel wallpaper is active and performance mode is not forcing solid cards. */
    public static boolean wallpaperVisible() {
        return !Prefs.getBool(Prefs.PERFORMANCE_MODE, false) && Prefs.getInt(Prefs.BC_WALLPAPER, 0) != 0;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    public static int card() {
        int o = override("card"); if (o != 0) return o;
        int m3 = m3("system_neutral1_800", "system_neutral1_100"); if (m3 != 0) return m3;
        int m = themeMode();
        int color = m == 0 ? 0xFFF5F5F5 : m == 2 ? 0xFF0A0A0A : 0xFF1A1A1A;
        return wallpaperVisible() ? withAlpha(color, 0xE8) : color;
    }

    public static int cardAlt() {
        int o = override("cardAlt"); if (o != 0) return o;
        int m3 = m3("system_neutral1_700", "system_neutral1_200"); if (m3 != 0) return m3;
        int m = themeMode();
        int color = m == 0 ? 0xFFEEEEEE : m == 2 ? 0xFF161616 : 0xFF242424;
        return wallpaperVisible() ? withAlpha(color, 0xE2) : color;
    }

    public static int stroke() {
        int o = override("stroke"); if (o != 0) return o;
        // Snapchat settings rows have no visible outline; keep hairline only in light mode.
        return light() ? 0x14000000 : 0x00000000;
    }

    public static int divider() {
        int o = override("divider"); if (o != 0) return o;
        return light() ? 0x14000000 : 0x1FFFFFFF;
    }

    public static int text() {
        int o = override("text"); if (o != 0) return o;
        int m3 = m3("system_neutral1_50", "system_neutral1_900"); if (m3 != 0) return m3;
        return light() ? 0xFF111111 : 0xFFFFFFFF;
    }

    public static int dim() {
        int o = override("dim"); if (o != 0) return o;
        int m3 = m3("system_neutral2_200", "system_neutral2_700"); if (m3 != 0) return m3;
        return light() ? 0xFF6B6B6B : 0xFFA8A8A8;
    }

    public static int faint() {
        int o = override("faint"); if (o != 0) return o;
        int m3 = m3("system_neutral2_400", "system_neutral2_500"); if (m3 != 0) return m3;
        return light() ? 0xFF9A9A9A : 0xFF6F6F6F;
    }

    public static int chip() {
        int o = override("chip"); if (o != 0) return o;
        int m3 = m3("system_neutral1_700", "system_neutral1_200"); if (m3 != 0) return m3;
        return light() ? 0xFFE8E8E8 : 0xFF242424;
    }

    /** 0 sans, 1 serif, 2 monospace, 3 condensed, 4 cursive. */
    public static String fontFamily() {
        switch (Prefs.getInt(Prefs.FONT_CHOICE, 0)) {
            case 1: return "serif";
            case 2: return "monospace";
            case 3: return "sans-serif-condensed";
            case 4: return "cursive";
            default: return "sans-serif";
        }
    }

    // Snapchat's own bundled Avenir Next font resources (14.33.1.0 font ids):
    // 0x7f090002 = AvenirNext-DemiBold, 0x7f090003 = AvenirNext-Medium.
    private static volatile Typeface snapMedium;
    private static volatile Typeface snapDemi;
    private static volatile boolean snapFontTried;

    private static void loadSnapFonts(Context c) {
        if (snapFontTried || c == null) return;
        snapFontTried = true;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                snapMedium = c.getResources().getFont(0x7f090003);
                snapDemi = c.getResources().getFont(0x7f090002);
            }
        } catch (Throwable ignored) {
            snapMedium = null;
            snapDemi = null;
        }
    }

    /** Avenir Next (Snapchat's font) unless the user chose a custom UI font. */
    public static Typeface typeface(Context c, boolean bold) {
        if (Prefs.getInt(Prefs.FONT_CHOICE, 0) != 0) {
            return Typeface.create(fontFamily(), bold ? Typeface.BOLD : Typeface.NORMAL);
        }
        loadSnapFonts(c);
        Typeface tf = bold ? snapDemi : snapMedium;
        return tf != null ? tf : Typeface.create(fontFamily(), bold ? Typeface.BOLD : Typeface.NORMAL);
    }

    public static int accent(Context c) {
        int o = override("accent"); if (o != 0) return o;
        if (Prefs.getBool(Prefs.MATERIAL_YOU, false) && android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                int id = c.getResources().getIdentifier("system_accent1_400", "color", "android");
                if (id == 0) id = android.content.res.Resources.getSystem().getIdentifier("system_accent1_400", "color", "android");
                if (id == 0) id = c.getResources().getIdentifier("system_accent1_300", "color", "android");
                if (id != 0) {
                    int col = c.getColor(id);
                    if (Color.alpha(col) > 0) return col;
                }
            } catch (Throwable ignored) {
            }
            try {
                android.content.res.Resources sys = android.content.res.Resources.getSystem();
                int id = sys.getIdentifier("system_accent1_400", "color", "android");
                if (id != 0) {
                    int col = sys.getColor(id);
                    if (Color.alpha(col) > 0) return col;
                }
            } catch (Throwable ignored) {
            }
        }
        int a = Prefs.getInt(Prefs.ACCENT, ACCENT_DEFAULT);
        // Migrate the old Bettercord indigo default to Snapchat yellow unless the user picked
        // another accent via the accent setting or a Material You/custom theme.
        if (a == 0xFF5B6CFF || a == 0xFF5B8CFF) return ACCENT_DEFAULT;
        if ((a & 0xFF000000) == 0) a |= 0xFF000000;
        return a;
    }

    public static int onAccent(Context c) {
        int a = accent(c);
        float lum = (0.299f * Color.red(a) + 0.587f * Color.green(a) + 0.114f * Color.blue(a)) / 255f;
        return lum > 0.62f ? 0xFF0B0D12 : 0xFFFFFFFF;
    }

    public static int alpha(int color, float a) {
        int al = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (color & 0x00FFFFFF) | (al << 24);
    }

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static float dpf(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    public static GradientDrawable round(int fill, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        return d;
    }

    public static GradientDrawable round(int fill, float radiusPx, int strokeColor, float strokePx) {
        GradientDrawable d = round(fill, radiusPx);
        if (strokePx > 0f && strokeColor != 0) d.setStroke(Math.max(1, Math.round(strokePx)), strokeColor);
        return d;
    }

    public static Drawable pressable(Drawable content, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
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

    public static TextView text(Context c, CharSequence s, float sp, int color) {
        return text(c, s, sp, color, false);
    }

    public static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView tv = new TextView(c);
        tv.setText(Loc.t(s));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setIncludeFontPadding(false);
        tv.setTypeface(typeface(c, bold));
        return tv;
    }

    public static TextView badge(Context c, CharSequence s, int fg, int bg) {
        TextView tv = text(c, s, 11f, fg, true);
        tv.setPadding(dp(c, 9f), dp(c, 4f), dp(c, 9f), dp(c, 4f));
        tv.setBackground(round(bg, dpf(c, 10f)));
        tv.setSingleLine(true);
        return tv;
    }

    /** Snapchat-style icon: plain line glyph (no coloured tile), yellow when active. */
    public static View icon(Context c, String iconKey, int sizeDp, boolean active) {
        int accent = accent(c);
        android.widget.FrameLayout box = new android.widget.FrameLayout(c);
        int inner = Math.max(14, Math.round(sizeDp * 0.66f));
        IconView iv = new IconView(c, iconKey, inner, active ? accent : text());
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(dp(c, inner), dp(c, inner));
        lp.gravity = Gravity.CENTER;
        box.addView(iv, lp);
        box.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return box;
    }

    public static View hDivider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(divider());
        return v;
    }

    public static View vDivider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(divider());
        v.setLayoutParams(new LinearLayout.LayoutParams(Math.max(1, dp(c, 1f)), ViewGroup.LayoutParams.MATCH_PARENT));
        return v;
    }

    public static int screenW(Context c) {
        return c.getResources().getDisplayMetrics().widthPixels;
    }

    public static int statusBar(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id == 0 ? dp(c, 24f) : c.getResources().getDimensionPixelSize(id);
    }

    public static int navBar(Context c) {
        int id = c.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        return id == 0 ? dp(c, 16f) : c.getResources().getDimensionPixelSize(id);
    }
}
