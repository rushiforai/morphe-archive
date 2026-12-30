package com.crunchyroll.player.presentation.controls;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.Random;

/**
 * Customizable Bottom Navigation Bar glass style engine (12 distinct styles),
 * per-style persistent preferences, real-time 6-tab preview, and instant live apply.
 */
public final class LiquidGlassNavBarStyle {
    private LiquidGlassNavBarStyle() {}

    public static final String PREF_FILE = "liquid_glass_mod_prefs";
    public static final String KEY_STYLE_ID = "nav_glass_style_id";

    // 12 Glass Style IDs (0 = default matching existing Liquid Glass bar)
    public static final int STYLE_LIQUID_GLASS = 0;
    public static final int STYLE_BLUR_GLASS = 1;
    public static final int STYLE_FROSTED_GLASS = 2;
    public static final int STYLE_GLASSMORPHISM = 3;
    public static final int STYLE_DARK_SMOKED = 4;
    public static final int STYLE_CLEAR_WATERDROP = 5;
    public static final int STYLE_IRIDESCENT_PRISM = 6;
    public static final int STYLE_JELLY_3D = 7;
    public static final int STYLE_ACRYLIC_GLASS = 8;
    public static final int STYLE_MICA = 9;
    public static final int STYLE_TINTED_STAINED = 10;
    public static final int STYLE_RIBBED_FLUTED = 11;
    public static final int STYLE_COUNT = 12;

    // Control visibility bitmask flags
    public static final int CTRL_OPACITY    = 1 << 0;
    public static final int CTRL_BLUR       = 1 << 1;
    public static final int CTRL_TINT       = 1 << 2;
    public static final int CTRL_BORDER     = 1 << 3;
    public static final int CTRL_REFLECTION = 1 << 4;
    public static final int CTRL_HIGHLIGHT  = 1 << 5;
    public static final int CTRL_CORNER     = 1 << 6;
    public static final int CTRL_SHADOW     = 1 << 7;
    public static final int CTRL_NOISE      = 1 << 8;
    public static final int CTRL_DEPTH      = 1 << 9;
    public static final int CTRL_ANIMATION  = 1 << 10;

    public static final String[] STYLE_NAMES = new String[] {
            "Liquid Glass",
            "Blur Glass",
            "Frosted Glass",
            "Glassmorphism",
            "Dark / Smoked Glass",
            "Clear / Waterdrop Glass",
            "Iridescent / Prism Glass",
            "Jelly / 3D Glass",
            "Acrylic Glass",
            "Mica",
            "Tinted / Stained Glass",
            "Ribbed / Fluted Glass"
    };

    public static final String[] STYLE_SHORT_NAMES = new String[] {
            "Liquid",
            "Blur",
            "Frosted",
            "Glassmorphism",
            "Dark Smoked",
            "Waterdrop",
            "Iridescent",
            "Jelly 3D",
            "Acrylic",
            "Mica",
            "Tinted",
            "Fluted"
    };

    public static final String[] STYLE_DESCRIPTIONS = new String[] {
            "Optical Liquid Glass that bends light like a real lens with tilt-reactive specular lights, adaptive contrast, touch illumination, and formation reveal.",
            "Smooth background blur with a clean translucent glass surface.",
            "Soft, cloudy, frosted glass with diffused background and subtle matte grain.",
            "Transparent glass with diagonal highlights, crisp borders and layered depth.",
            "Deep dark translucent smoked glass with refined obsidian contrast.",
            "Highly transparent glass with water-like droplet reflections and curved edges.",
            "Subtle rainbow reflections and gently shifting prism-like highlights.",
            "Soft, glossy, dimensional glass with plump rounded jelly-like depth.",
            "Background blur paired with crisp fine acrylic noise texture.",
            "Wallpaper-tinted translucent blur that blends naturally with your device.",
            "Customizable colored translucent glass with adjustable tint intensity.",
            "Vertical fluted glass ridges with subtle light refraction and shimmer."
    };

    public static final int[] STYLE_CONTROLS = new int[] {
            /* 0 Liquid     */ CTRL_OPACITY | CTRL_BLUR | CTRL_TINT | CTRL_BORDER | CTRL_REFLECTION | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_DEPTH | CTRL_ANIMATION,
            /* 1 Blur       */ CTRL_OPACITY | CTRL_BLUR | CTRL_BORDER | CTRL_CORNER | CTRL_SHADOW,
            /* 2 Frosted    */ CTRL_OPACITY | CTRL_BLUR | CTRL_BORDER | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_NOISE,
            /* 3 Glassmorph */ CTRL_OPACITY | CTRL_BLUR | CTRL_TINT | CTRL_BORDER | CTRL_REFLECTION | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_DEPTH,
            /* 4 DarkSmoke  */ CTRL_OPACITY | CTRL_BLUR | CTRL_BORDER | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_DEPTH,
            /* 5 Waterdrop  */ CTRL_OPACITY | CTRL_BLUR | CTRL_REFLECTION | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_DEPTH | CTRL_ANIMATION,
            /* 6 Iridescent */ CTRL_OPACITY | CTRL_BLUR | CTRL_BORDER | CTRL_REFLECTION | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_ANIMATION,
            /* 7 Jelly 3D   */ CTRL_OPACITY | CTRL_BLUR | CTRL_TINT | CTRL_BORDER | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_DEPTH | CTRL_ANIMATION,
            /* 8 Acrylic    */ CTRL_OPACITY | CTRL_BLUR | CTRL_TINT | CTRL_BORDER | CTRL_CORNER | CTRL_SHADOW | CTRL_NOISE,
            /* 9 Mica       */ CTRL_OPACITY | CTRL_BLUR | CTRL_BORDER | CTRL_CORNER | CTRL_SHADOW,
            /* 10 Tinted    */ CTRL_OPACITY | CTRL_BLUR | CTRL_TINT | CTRL_BORDER | CTRL_REFLECTION | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW,
            /* 11 Fluted    */ CTRL_OPACITY | CTRL_BLUR | CTRL_TINT | CTRL_BORDER | CTRL_REFLECTION | CTRL_HIGHLIGHT | CTRL_CORNER | CTRL_SHADOW | CTRL_DEPTH | CTRL_ANIMATION
    };

    private static volatile Config sCachedConfig = null;
    private static Bitmap sNoiseBitmap = null;
    private static BitmapShader sNoiseShader = null;
    private static Integer sCachedMicaColor = null;
    private static long sMicaFetchMs = 0L;

    public static final class Config {
        public int styleId;
        public int opacity;         // 0..100
        public int blur;            // 0..100
        public int tintColor;       // 0xFFRRGGBB
        public boolean borderEnabled;
        public int borderIntensity; // 0..100
        public int reflection;      // 0..100
        public int highlight;       // 0..100
        public int cornerRadius;    // 0..100 (100 = full capsule pill)
        public int shadow;          // 0..100
        public int noise;           // 0..100
        public int depth;           // 0..100
        public int animation;       // 0..100

        public Config copy() {
            Config c = new Config();
            c.styleId = this.styleId;
            c.opacity = this.opacity;
            c.blur = this.blur;
            c.tintColor = this.tintColor;
            c.borderEnabled = this.borderEnabled;
            c.borderIntensity = this.borderIntensity;
            c.reflection = this.reflection;
            c.highlight = this.highlight;
            c.cornerRadius = this.cornerRadius;
            c.shadow = this.shadow;
            c.noise = this.noise;
            c.depth = this.depth;
            c.animation = this.animation;
            return c;
        }

        public float resolveCornerPx(Context ctx, float h) {
            float maxR = h * 0.5f;
            float minR = Math.min(maxR, dp(ctx, 8f));
            return minR + (maxR - minR) * (clamp(cornerRadius) / 100f);
        }

        public float resolveBlurRadiusPx(Context ctx) {
            float maxDp = 30f;
            return dp(ctx, maxDp * (clamp(blur) / 100f));
        }

        public int resolveStackBlurRadius() {
            return Math.max(0, Math.round(14f * (clamp(blur) / 100f)));
        }

        public int visualHash() {
            int h = styleId;
            h = 31 * h + opacity;
            h = 31 * h + blur;
            h = 31 * h + tintColor;
            h = 31 * h + (borderEnabled ? 1 : 0);
            h = 31 * h + borderIntensity;
            h = 31 * h + reflection;
            h = 31 * h + highlight;
            h = 31 * h + cornerRadius;
            h = 31 * h + shadow;
            h = 31 * h + noise;
            h = 31 * h + depth;
            h = 31 * h + animation;
            return h;
        }

        public boolean hasAnimatedEffect() {
            return animation > 0 && (
                    styleId == STYLE_LIQUID_GLASS
                    || styleId == STYLE_CLEAR_WATERDROP
                    || styleId == STYLE_IRIDESCENT_PRISM
                    || styleId == STYLE_JELLY_3D
                    || styleId == STYLE_RIBBED_FLUTED
            );
        }
    }

    public static Config defaultsForStyle(int styleId) {
        int id = clampStyle(styleId);
        Config c = new Config();
        c.styleId = id;
        c.borderEnabled = true;
        c.cornerRadius = 100; // preserve full rounded pill shape by default
        c.tintColor = 0xFF101218;
        c.noise = 0;
        c.depth = 50;
        c.animation = 0;
        switch (id) {
            case STYLE_LIQUID_GLASS:
                // True Apple-style optical Liquid Glass: bend light like a lens instead of smearing/blurring
                c.opacity = 8; c.blur = 0; c.tintColor = 0xFF10131A;
                c.borderIntensity = 78; c.reflection = 86; c.highlight = 84;
                c.shadow = 22; c.noise = 0; c.depth = 84; c.animation = 30;
                break;
            case STYLE_BLUR_GLASS:
                c.opacity = 38; c.blur = 85; c.tintColor = 0xFF14171F;
                c.borderIntensity = 28; c.reflection = 10; c.highlight = 12;
                c.shadow = 42; c.depth = 20; c.animation = 0;
                break;
            case STYLE_FROSTED_GLASS:
                c.opacity = 58; c.blur = 94; c.tintColor = 0xFFE6ECF5;
                c.borderIntensity = 48; c.reflection = 16; c.highlight = 38;
                c.shadow = 48; c.noise = 42; c.depth = 30; c.animation = 0;
                break;
            case STYLE_GLASSMORPHISM:
                c.opacity = 34; c.blur = 64; c.tintColor = 0xFF7D93B8;
                c.borderIntensity = 72; c.reflection = 66; c.highlight = 68;
                c.shadow = 58; c.depth = 56; c.animation = 0;
                break;
            case STYLE_DARK_SMOKED:
                c.opacity = 82; c.blur = 66; c.tintColor = 0xFF0A0B0E;
                c.borderIntensity = 36; c.reflection = 20; c.highlight = 24;
                c.shadow = 72; c.depth = 48; c.animation = 0;
                break;
            case STYLE_CLEAR_WATERDROP:
                c.opacity = 16; c.blur = 28; c.tintColor = 0xFFDFF4FF;
                c.borderEnabled = false; c.borderIntensity = 0;
                c.reflection = 82; c.highlight = 84;
                c.shadow = 38; c.depth = 78; c.animation = 45;
                break;
            case STYLE_IRIDESCENT_PRISM:
                c.opacity = 44; c.blur = 60; c.tintColor = 0xFF1A1728;
                c.borderIntensity = 78; c.reflection = 72; c.highlight = 64;
                c.shadow = 54; c.depth = 54; c.animation = 65;
                break;
            case STYLE_JELLY_3D:
                c.opacity = 64; c.blur = 46; c.tintColor = 0xFF2B2F42;
                c.borderIntensity = 62; c.reflection = 48; c.highlight = 88;
                c.shadow = 78; c.depth = 88; c.animation = 35;
                break;
            case STYLE_ACRYLIC_GLASS:
                c.opacity = 56; c.blur = 82; c.tintColor = 0xFF1E222B;
                c.borderIntensity = 42; c.reflection = 18; c.highlight = 22;
                c.shadow = 52; c.noise = 62; c.depth = 28; c.animation = 0;
                break;
            case STYLE_MICA:
                c.opacity = 72; c.blur = 88; c.tintColor = 0xFF242834;
                c.borderIntensity = 32; c.reflection = 14; c.highlight = 18;
                c.shadow = 46; c.depth = 22; c.animation = 0;
                break;
            case STYLE_TINTED_STAINED:
                c.opacity = 62; c.blur = 58; c.tintColor = 0xFFF47521;
                c.borderIntensity = 68; c.reflection = 46; c.highlight = 48;
                c.shadow = 56; c.depth = 42; c.animation = 0;
                break;
            case STYLE_RIBBED_FLUTED:
                c.opacity = 52; c.blur = 62; c.tintColor = 0xFF1A1F2C;
                c.borderIntensity = 58; c.reflection = 68; c.highlight = 58;
                c.shadow = 56; c.depth = 76; c.animation = 30;
                break;
        }
        return c;
    }

    private static final String KEY_SCHEMA_V2 = "nav_glass_schema_v2";
    private static final String KEY_SCHEMA_V3 = "nav_glass_schema_v3";

    public static Config loadConfig(Context ctx) {
        if (ctx == null) {
            return sCachedConfig != null ? sCachedConfig : defaultsForStyle(STYLE_LIQUID_GLASS);
        }
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            // One-time migration to true zero-smear optical Liquid Glass lensing defaults
            if (!sp.getBoolean(KEY_SCHEMA_V3, false)) {
                sp.edit()
                        .remove("nav_glass_s0_opacity")
                        .remove("nav_glass_s0_blur")
                        .remove("nav_glass_s0_shadow")
                        .remove("nav_glass_s0_border_int")
                        .remove("nav_glass_s0_reflect")
                        .remove("nav_glass_s0_highlight")
                        .remove("nav_glass_s0_depth")
                        .remove("nav_glass_s0_anim")
                        .putBoolean(KEY_SCHEMA_V2, true)
                        .putBoolean(KEY_SCHEMA_V3, true)
                        .apply();
            }
            int styleId = clampStyle(sp.getInt(KEY_STYLE_ID, STYLE_LIQUID_GLASS));
            Config c = loadConfigForStyle(ctx, styleId);
            sCachedConfig = c;
            return c;
        } catch (Throwable ignored) {
            Config d = defaultsForStyle(STYLE_LIQUID_GLASS);
            sCachedConfig = d;
            return d;
        }
    }

    public static Config loadConfigForStyle(Context ctx, int styleId) {
        int id = clampStyle(styleId);
        Config def = defaultsForStyle(id);
        if (ctx == null) return def;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            String p = "nav_glass_s" + id + "_";
            def.opacity = clamp(sp.getInt(p + "opacity", def.opacity));
            def.blur = clamp(sp.getInt(p + "blur", def.blur));
            def.tintColor = 0xFF000000 | (sp.getInt(p + "tint", def.tintColor) & 0x00FFFFFF);
            def.borderEnabled = sp.getBoolean(p + "border_on", def.borderEnabled);
            def.borderIntensity = clamp(sp.getInt(p + "border_int", def.borderIntensity));
            def.reflection = clamp(sp.getInt(p + "reflect", def.reflection));
            def.highlight = clamp(sp.getInt(p + "highlight", def.highlight));
            def.cornerRadius = clamp(sp.getInt(p + "corner", def.cornerRadius));
            def.shadow = clamp(sp.getInt(p + "shadow", def.shadow));
            def.noise = clamp(sp.getInt(p + "noise", def.noise));
            def.depth = clamp(sp.getInt(p + "depth", def.depth));
            def.animation = clamp(sp.getInt(p + "anim", def.animation));
        } catch (Throwable ignored) {}
        return def;
    }

    public static Config getCachedConfig(Context ctx) {
        Config c = sCachedConfig;
        if (c != null) return c;
        return loadConfig(ctx);
    }

    public static void saveConfig(Context ctx, Config c) {
        if (c == null) return;
        c.styleId = clampStyle(c.styleId);
        sCachedConfig = c.copy();
        if (ctx != null) {
            try {
                String p = "nav_glass_s" + c.styleId + "_";
                ctx.getApplicationContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_STYLE_ID, c.styleId)
                        .putInt(p + "opacity", clamp(c.opacity))
                        .putInt(p + "blur", clamp(c.blur))
                        .putInt(p + "tint", 0xFF000000 | (c.tintColor & 0x00FFFFFF))
                        .putBoolean(p + "border_on", c.borderEnabled)
                        .putInt(p + "border_int", clamp(c.borderIntensity))
                        .putInt(p + "reflect", clamp(c.reflection))
                        .putInt(p + "highlight", clamp(c.highlight))
                        .putInt(p + "corner", clamp(c.cornerRadius))
                        .putInt(p + "shadow", clamp(c.shadow))
                        .putInt(p + "noise", clamp(c.noise))
                        .putInt(p + "depth", clamp(c.depth))
                        .putInt(p + "anim", clamp(c.animation))
                        .apply();
            } catch (Throwable ignored) {}
        }
        LiquidGlassNavBarHelper.notifyNavBarStyleChanged();
    }

    public static void resetStyleToDefault(Context ctx, int styleId) {
        int id = clampStyle(styleId);
        if (ctx != null) {
            try {
                String p = "nav_glass_s" + id + "_";
                ctx.getApplicationContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .remove(p + "opacity")
                        .remove(p + "blur")
                        .remove(p + "tint")
                        .remove(p + "border_on")
                        .remove(p + "border_int")
                        .remove(p + "reflect")
                        .remove(p + "highlight")
                        .remove(p + "corner")
                        .remove(p + "shadow")
                        .remove(p + "noise")
                        .remove(p + "depth")
                        .remove(p + "anim")
                        .putInt(KEY_STYLE_ID, STYLE_LIQUID_GLASS)
                        .apply();
            } catch (Throwable ignored) {}
        }
        sCachedConfig = defaultsForStyle(STYLE_LIQUID_GLASS);
        LiquidGlassNavBarHelper.notifyNavBarStyleChanged();
    }

    public static String getCurrentSummary(Context ctx) {
        Config c = loadConfig(ctx);
        return STYLE_NAMES[c.styleId] + "  •  " + c.opacity + "% opacity";
    }

    public static int resolveMicaColor(Context ctx) {
        long now = System.currentTimeMillis();
        if (sCachedMicaColor != null && (now - sMicaFetchMs) < 30000L) {
            return sCachedMicaColor.intValue();
        }
        int fallback = 0xFF232734;
        if (ctx != null && Build.VERSION.SDK_INT >= 27) {
            try {
                WallpaperManager wm = WallpaperManager.getInstance(ctx.getApplicationContext());
                WallpaperColors wc = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
                if (wc != null) {
                    Color primary = wc.getPrimaryColor();
                    if (primary != null) {
                        int argb = primary.toArgb();
                        // Blend subtly with slate neutral so Mica always feels calm & premium
                        fallback = blendRgb(0xFF1A1D26, argb, 0.36f);
                    }
                }
            } catch (Throwable ignored) {}
        }
        sCachedMicaColor = Integer.valueOf(fallback);
        sMicaFetchMs = now;
        return fallback;
    }

    private static BitmapShader getNoiseShader() {
        if (sNoiseShader != null) return sNoiseShader;
        int sz = 96;
        Bitmap bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
        Random rng = new Random(0x5EED1234L);
        int[] px = new int[sz * sz];
        for (int i = 0; i < px.length; i++) {
            int n = rng.nextInt(256);
            // Sparse subtle white/dark grain
            int a = 35 + (rng.nextInt(95));
            px[i] = (a << 24) | (n << 16) | (n << 8) | n;
        }
        bmp.setPixels(px, 0, sz, 0, 0, sz, sz);
        sNoiseBitmap = bmp;
        sNoiseShader = new BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        return sNoiseShader;
    }

    /**
     * Reusable pre-allocated renderer for BOTH the real floating navbar dock AND the live preview.
     */
    public static final class GlassStyleRenderer {
        private final RectF pillRect = new RectF();
        private final RectF innerRect = new RectF();
        private final RectF borderRect = new RectF();
        private final Path clipPath = new Path();

        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint secondaryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint prismPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint flutePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint noisePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint adaptiveGlazePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint touchGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tiltRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tiltSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix animMatrix = new Matrix();

        private int cachedW = -1;
        private int cachedH = -1;
        private int cachedHash = -1;
        private int cachedMica = 0;
        private float lastTouchX = -9999f;
        private float lastTouchY = -9999f;
        private float lastTouchRad = -1f;
        private int lastTouchAlpha = -1;
        private float lastLightX = -99f;
        private float lastLightY = -99f;

        public GlassStyleRenderer() {
            outerRimPaint.setStyle(Paint.Style.STROKE);
            innerRimPaint.setStyle(Paint.Style.STROKE);
            tiltRimPaint.setStyle(Paint.Style.STROKE);
            capsuleBorderPaint.setStyle(Paint.Style.STROKE);
            noisePaint.setFilterBitmap(true);
            shadowPaint.setStyle(Paint.Style.FILL);
            shadowPaint.setColor(0xFF000000);
            capsuleShadowPaint.setStyle(Paint.Style.FILL);
            capsuleShadowPaint.setColor(0xFF000000);
        }

        public void invalidateCache() {
            cachedHash = -1;
        }

        private void ensureShaders(Context ctx, int w, int h, Config c) {
            int micaColor = (c.styleId == STYLE_MICA) ? resolveMicaColor(ctx) : 0;
            int hash = c.visualHash();
            if (w == cachedW && h == cachedH && hash == cachedHash && micaColor == cachedMica) return;
            cachedW = w;
            cachedH = h;
            cachedHash = hash;
            cachedMica = micaColor;

            float d = dp(ctx, 1f);
            float r = c.resolveCornerPx(ctx, h);
            pillRect.set(0f, 0f, w, h);
            clipPath.reset();
            clipPath.addRoundRect(pillRect, r, r, Path.Direction.CW);

            float inset = 1.25f * d;
            innerRect.set(inset, inset, w - inset, h - inset);

            float op = clamp(c.opacity) / 100f;
            float refl = clamp(c.reflection) / 100f;
            float hl = clamp(c.highlight) / 100f;
            float borderF = c.borderEnabled ? (clamp(c.borderIntensity) / 100f) : 0f;
            float depthF = clamp(c.depth) / 100f;
            int baseRgb = c.tintColor & 0x00FFFFFF;

            // Default resets
            secondaryPaint.setShader(null);
            secondaryPaint.setColor(0);
            prismPaint.setShader(null);
            flutePaint.setShader(null);
            noisePaint.setShader(null);
            outerRimPaint.setStrokeWidth(1.3f * d);
            innerRimPaint.setStrokeWidth(0.9f * d);

            switch (c.styleId) {
                case STYLE_LIQUID_GLASS: {
                    // Ultra-clear optical Liquid Glass (posters shine straight through with crisp hairline rim)
                    int topRgb = blendRgb(0xFF000000 | baseRgb, 0xFFFFFFFF, 0.08f) & 0x00FFFFFF;
                    int botRgb = blendRgb(0xFF000000 | baseRgb, 0xFF000000, 0.14f) & 0x00FFFFFF;
                    int aTop = alphaOf(0x90, op);
                    int aMid = alphaOf(0xA8, op);
                    int aBot = alphaOf(0xC0, op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(topRgb, aTop), withA(baseRgb, aMid), withA(botRgb, aBot) },
                            new float[] { 0f, 0.52f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, w * 0.34f, h * 0.65f,
                            new int[] { withA(0xFFFFFF, Math.round(0x36 * refl)), withA(0xFFFFFF, Math.round(0x10 * refl)), 0x00FFFFFF },
                            new float[] { 0f, 0.38f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth((0.85f + 0.55f * borderF) * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, w * 0.42f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0xDC * borderF)), withA(0xFFFFFF, Math.round(0x42 * borderF)), withA(0xFFFFFF, Math.round(0x9E * borderF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setStrokeWidth(0.85f * d);
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x6A * hl)), withA(0xFFFFFF, Math.round(0x10 * hl)), withA(0xFFFFFF, Math.round(0x3E * depthF)) },
                            new float[] { 0f, 0.45f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_BLUR_GLASS: {
                    int a = Math.round(235f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0x1B1F29, Math.round(a * 0.88f)), withA(0x12151C, a) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h * 0.5f,
                            new int[] { 0x16FFFFFF, 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth(0.9f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x90 * borderF)), withA(0xFFFFFF, Math.round(0x2C * borderF)) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(null);
                    innerRimPaint.setColor(0);
                    break;
                }
                case STYLE_FROSTED_GLASS: {
                    int a = Math.round(230f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xDDE4F0, Math.round(a * 0.72f)), withA(0xBAC4D6, Math.round(a * 0.60f)), withA(0x96A2B8, Math.round(a * 0.66f)) },
                            new float[] { 0f, 0.55f, 1f }, Shader.TileMode.CLAMP));
                    // Cloudy white frost veil
                    secondaryPaint.setColor(withA(0xFFFFFF, Math.round(0x38 * op)));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h * 0.6f,
                            new int[] { withA(0xFFFFFF, Math.round(0x52 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    noisePaint.setShader(getNoiseShader());
                    noisePaint.setAlpha(Math.round(72f * (clamp(c.noise) / 100f)));
                    outerRimPaint.setStrokeWidth(1.1f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, w, h,
                            new int[] { withA(0xFFFFFF, Math.round(0xB8 * borderF)), withA(0xFFFFFF, Math.round(0x54 * borderF)) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x4C * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_GLASSMORPHISM: {
                    int a = Math.round(200f * op);
                    int tinted = blendRgb(0xFF1A2233, 0xFF000000 | baseRgb, 0.35f) & 0x00FFFFFF;
                    bodyPaint.setShader(new LinearGradient(0f, 0f, w * 0.7f, h,
                            new int[] { withA(blendRgb(0xFFFFFFFF, 0xFF000000 | tinted, 0.72f) & 0x00FFFFFF, Math.round(a * 0.92f)), withA(tinted, Math.round(a * 0.78f)) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, w * 0.52f, h * 0.85f,
                            new int[] { withA(0xFFFFFF, Math.round(0x70 * refl)), withA(0xFFFFFF, Math.round(0x1E * refl)), 0x00FFFFFF },
                            new float[] { 0f, 0.38f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth((1.0f + 0.9f * borderF) * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, w, h,
                            new int[] { withA(0xFFFFFF, Math.round(0xDC * borderF)), withA(0xFFFFFF, Math.round(0x40 * borderF)), withA(0xFFFFFF, Math.round(0xA8 * borderF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setStrokeWidth(1.0f * d);
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x6C * hl)), withA(0xFFFFFF, Math.round(0x14 * depthF)), withA(0xFFFFFF, Math.round(0x36 * depthF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_DARK_SMOKED: {
                    int a = Math.round(248f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0x14161B, Math.round(a * 0.90f)), withA(0x0A0B0E, Math.round(a * 0.96f)), withA(0x050608, a) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h * 0.45f,
                            new int[] { withA(0xFFFFFF, Math.round(0x28 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth(1.05f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x64 * borderF)), withA(0xFFFFFF, Math.round(0x18 * borderF)), withA(0xFFFFFF, Math.round(0x32 * borderF)) },
                            new float[] { 0f, 0.55f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x20 * depthF)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_CLEAR_WATERDROP: {
                    int a = Math.round(160f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xE8F8FF, Math.round(a * 0.72f)), withA(0xA6D8F2, Math.round(a * 0.28f)), withA(0xDFF6FF, Math.round(a * 0.55f)) },
                            new float[] { 0f, 0.48f, 1f }, Shader.TileMode.CLAMP));
                    // Curved waterdrop meniscus top + bottom caustic
                    secondaryPaint.setShader(new RadialGradient(w * 0.30f, h * 0.10f, Math.max(w * 0.55f, h),
                            new int[] { withA(0xFFFFFF, Math.round(0x6A * refl)), withA(0xCCF2FF, Math.round(0x18 * refl)), 0x00FFFFFF },
                            new float[] { 0f, 0.45f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x88 * hl)), 0x00FFFFFF, 0x00FFFFFF, withA(0xD6F4FF, Math.round(0x46 * depthF)) },
                            new float[] { 0f, 0.28f, 0.76f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth((0.8f + 0.55f * depthF) * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x98 * hl)), withA(0xFFFFFF, Math.round(0x1E * depthF)), withA(0xE2F7FF, Math.round(0x64 * refl)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setStrokeWidth(1.4f * d);
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x44 * depthF)), 0x00FFFFFF, withA(0xC8F0FF, Math.round(0x2E * depthF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_IRIDESCENT_PRISM: {
                    int a = Math.round(225f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0x1C192A, a), withA(0x121420, Math.min(255, Math.round(a * 1.08f))) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    int pa = Math.round(0x52 * refl);
                    prismPaint.setShader(new LinearGradient(0f, 0f, w, h,
                            new int[] { withA(0xFF7AD9, pa), withA(0x70E8FF, pa), withA(0xFFE082, pa), withA(0x9D84FF, pa), withA(0xFF7AD9, pa) },
                            new float[] { 0f, 0.25f, 0.50f, 0.75f, 1f }, Shader.TileMode.REPEAT));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h * 0.52f,
                            new int[] { withA(0xFFFFFF, Math.round(0x44 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    int ba = Math.round(0xC8 * borderF);
                    outerRimPaint.setStrokeWidth(1.45f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, w, h,
                            new int[] { withA(0xFF9BE6, ba), withA(0x88EEFF, ba), withA(0xFFE39E, ba), withA(0xB39BFF, ba) },
                            new float[] { 0f, 0.33f, 0.66f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x46 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_JELLY_3D: {
                    int a = Math.round(238f * op);
                    int lighter = blendRgb(0xFF000000 | baseRgb, 0xFFFFFFFF, 0.22f) & 0x00FFFFFF;
                    int darker = blendRgb(0xFF000000 | baseRgb, 0xFF000000, 0.38f) & 0x00FFFFFF;
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(lighter, Math.round(a * 0.88f)), withA(baseRgb, a), withA(darker, Math.min(255, Math.round(a * 1.06f))) },
                            new float[] { 0f, 0.46f, 1f }, Shader.TileMode.CLAMP));
                    // Dimensional plump dome gloss at top + soft bounce light at bottom
                    secondaryPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x6E * hl)), 0x00FFFFFF, 0x00FFFFFF, withA(0xFFFFFF, Math.round(0x28 * depthF)) },
                            new float[] { 0f, 0.34f, 0.72f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new RadialGradient(w * 0.5f, -h * 0.28f, w * 0.62f,
                            new int[] { withA(0xFFFFFF, Math.round(0x52 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth((1.1f + 0.8f * depthF) * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0xD2 * borderF)), withA(0xFFFFFF, Math.round(0x26 * borderF)), withA(0x000000, Math.round(0x60 * depthF)) },
                            new float[] { 0f, 0.58f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setStrokeWidth(2.1f * d);
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x54 * depthF)), 0x00FFFFFF, withA(0xFFFFFF, Math.round(0x22 * depthF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_ACRYLIC_GLASS: {
                    int a = Math.round(228f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(baseRgb, Math.round(a * 0.90f)), withA(blendRgb(0xFF000000 | baseRgb, 0xFF000000, 0.25f) & 0x00FFFFFF, a) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    // Subtle Fluent luminosity wash
                    secondaryPaint.setColor(withA(0xFFFFFF, Math.round(0x14 * op)));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h * 0.5f,
                            new int[] { 0x1CFFFFFF, 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    noisePaint.setShader(getNoiseShader());
                    noisePaint.setAlpha(Math.round(88f * (clamp(c.noise) / 100f)));
                    outerRimPaint.setStrokeWidth(1.0f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x88 * borderF)), withA(0xFFFFFF, Math.round(0x36 * borderF)) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(null);
                    innerRimPaint.setColor(0);
                    break;
                }
                case STYLE_MICA: {
                    int a = Math.round(240f * op);
                    int mRgb = micaColor & 0x00FFFFFF;
                    int mTop = blendRgb(0xFF000000 | mRgb, 0xFFFFFFFF, 0.12f) & 0x00FFFFFF;
                    int mBot = blendRgb(0xFF000000 | mRgb, 0xFF000000, 0.26f) & 0x00FFFFFF;
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(mTop, Math.round(a * 0.92f)), withA(mBot, a) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, w, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x1A * op)), 0x00FFFFFF },
                            new float[] { 0f, 0.7f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth(1.0f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x70 * borderF)), withA(0xFFFFFF, Math.round(0x28 * borderF)) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(null);
                    innerRimPaint.setColor(0);
                    break;
                }
                case STYLE_TINTED_STAINED: {
                    int a = Math.round(224f * op);
                    int topT = blendRgb(0xFF000000 | baseRgb, 0xFFFFFFFF, 0.18f) & 0x00FFFFFF;
                    int botT = blendRgb(0xFF000000 | baseRgb, 0xFF000000, 0.42f) & 0x00FFFFFF;
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(topT, Math.round(a * 0.78f)), withA(baseRgb, Math.round(a * 0.68f)), withA(botT, Math.round(a * 0.86f)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, w * 0.45f, h * 0.75f,
                            new int[] { withA(0xFFFFFF, Math.round(0x52 * refl)), withA(0xFFFFFF, Math.round(0x12 * refl)), 0x00FFFFFF },
                            new float[] { 0f, 0.45f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth(1.3f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, w * 0.5f, h,
                            new int[] { withA(topT, Math.round(0xE8 * borderF)), withA(baseRgb, Math.round(0x64 * borderF)), withA(topT, Math.round(0xA4 * borderF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x50 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
                case STYLE_RIBBED_FLUTED: {
                    int a = Math.round(234f * op);
                    bodyPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(baseRgb, Math.round(a * 0.88f)), withA(blendRgb(0xFF000000 | baseRgb, 0xFF000000, 0.25f) & 0x00FFFFFF, a) },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    // Vertical fluted glass ribs repeating across width
                    float fluteW = Math.max(8f * d, (6f + 6f * depthF) * d);
                    int ridgeBright = withA(0xFFFFFF, Math.round(0x3E * refl));
                    int ridgeMid = withA(0xFFFFFF, Math.round(0x0A * refl));
                    int ridgeDark = withA(0x000000, Math.round(0x46 * depthF));
                    flutePaint.setShader(new LinearGradient(0f, 0f, fluteW, 0f,
                            new int[] { ridgeDark, ridgeBright, ridgeMid, ridgeDark },
                            new float[] { 0f, 0.30f, 0.65f, 1f }, Shader.TileMode.REPEAT));
                    sheenPaint.setShader(new LinearGradient(0f, 0f, 0f, h * 0.5f,
                            new int[] { withA(0xFFFFFF, Math.round(0x34 * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    outerRimPaint.setStrokeWidth(1.25f * d);
                    outerRimPaint.setShader(new LinearGradient(0f, 0f, w * 0.5f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0xAC * borderF)), withA(0xFFFFFF, Math.round(0x3E * borderF)), withA(0xFFFFFF, Math.round(0x7A * borderF)) },
                            new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                    innerRimPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                            new int[] { withA(0xFFFFFF, Math.round(0x3E * hl)), 0x00FFFFFF },
                            new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                    break;
                }
            }

            // Active tab capsule styling (subtle crystal frost pill for Liquid Glass; accent tint for other styles)
            boolean isLight = isLightSurface(c, micaColor);
            float padV = 4.5f * d;
            if (c.styleId == STYLE_LIQUID_GLASS) {
                // Quiet recessed translucent pill at rest (matches reference video 00:00 / 00:08 / 00:10)
                boolean adaptDark = !isLight;
                capsuleFillPaint.setShader(new LinearGradient(0f, padV, 0f, h - padV,
                        adaptDark
                                ? new int[] { 0x3C0A0B0F, 0x4E06070A, 0x400A0B0F }
                                : new int[] { 0x1E000000, 0x2A000000, 0x20000000 },
                        new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                capsuleGlowPaint.setShader(new LinearGradient(0f, padV, 0f, h * 0.50f,
                        new int[] { 0x0CFFFFFF, 0x00FFFFFF }, new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                capsuleBorderPaint.setStrokeWidth(0.75f * d);
                capsuleBorderPaint.setShader(new LinearGradient(0f, padV, 0f, h - padV,
                        new int[] { 0x1EFFFFFF, 0x06FFFFFF, 0x12FFFFFF }, new float[] { 0f, 0.52f, 1f }, Shader.TileMode.CLAMP));
            } else if (c.styleId == STYLE_CLEAR_WATERDROP) {
                capsuleFillPaint.setShader(new LinearGradient(0f, padV, 0f, h - padV,
                        new int[] { 0x22FFFFFF, 0x0CFFFFFF, 0x18FFFFFF }, new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                capsuleGlowPaint.setShader(new LinearGradient(0f, padV, 0f, h * 0.50f,
                        new int[] { 0x2AFFFFFF, 0x00FFFFFF }, new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                capsuleBorderPaint.setStrokeWidth(0.95f * d);
                capsuleBorderPaint.setShader(new LinearGradient(0f, padV, 0f, h - padV,
                        new int[] { 0x82FFFFFF, 0x24FFFFFF, 0x52FFFFFF }, new float[] { 0f, 0.52f, 1f }, Shader.TileMode.CLAMP));
            } else {
                int accent = (c.styleId == STYLE_TINTED_STAINED) ? (0xFF000000 | baseRgb) : LiquidGlassNavBarHelper.BRAND_ORANGE;
                int capTop = isLight ? withA(accent, 0x38) : withA(accent, 0x2A);
                int capMid = isLight ? withA(accent, 0x22) : withA(accent, 0x16);
                int capBot = isLight ? withA(accent, 0x30) : withA(accent, 0x22);
                capsuleFillPaint.setShader(new LinearGradient(0f, padV, 0f, h - padV,
                        new int[] { capTop, capMid, capBot }, new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP));
                capsuleGlowPaint.setShader(new LinearGradient(0f, padV, 0f, h * 0.52f,
                        new int[] { isLight ? 0x32FFFFFF : 0x22FFFFFF, 0x00FFFFFF }, new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
                capsuleBorderPaint.setStrokeWidth(1.0f * d);
                capsuleBorderPaint.setShader(new LinearGradient(0f, padV, 0f, h - padV,
                        new int[] { withA(accent, 0x8A), withA(accent, 0x38), withA(accent, 0x64) }, new float[] { 0f, 0.52f, 1f }, Shader.TileMode.CLAMP));
            }
        }

        public static boolean isLightSurfaceStatic(Config c, int micaColor) {
            if (c.styleId == STYLE_FROSTED_GLASS && c.opacity >= 42) return true;
            if (c.styleId == STYLE_CLEAR_WATERDROP && c.opacity >= 55) return true;
            if (c.styleId == STYLE_TINTED_STAINED || c.styleId == STYLE_GLASSMORPHISM || c.styleId == STYLE_ACRYLIC_GLASS || c.styleId == STYLE_JELLY_3D) {
                int rgb = c.tintColor & 0x00FFFFFF;
                double lum = (0.299 * ((rgb >> 16) & 0xFF) + 0.587 * ((rgb >> 8) & 0xFF) + 0.114 * (rgb & 0xFF)) / 255.0;
                return lum > 0.62 && c.opacity >= 48;
            }
            if (c.styleId == STYLE_MICA) {
                int rgb = micaColor & 0x00FFFFFF;
                double lum = (0.299 * ((rgb >> 16) & 0xFF) + 0.587 * ((rgb >> 8) & 0xFF) + 0.114 * (rgb & 0xFF)) / 255.0;
                return lum > 0.62 && c.opacity >= 55;
            }
            return false;
        }

        public boolean isLightSurface(Config c, int micaColor) {
            return isLightSurfaceStatic(c, micaColor);
        }

        public static boolean isEffectiveLightSurface(Config c, int micaColor, float adaptiveLuma) {
            if (isLightSurfaceStatic(c, micaColor)) return true;
            // Adaptive Liquid Glass flips light/dark like iOS 26 when scrolling onto bright white pages
            if (c.styleId == STYLE_LIQUID_GLASS && c.opacity < 48 && adaptiveLuma >= 0.66f) {
                return true;
            }
            return false;
        }

        /** Draw ambient layered shadow below pill (zero MaskFilter lag on modern hardware). */
        public void drawShadow(Canvas canvas, Context ctx, int w, int h, Config c) {
            drawShadow(canvas, ctx, w, h, c, 0f, 0.25f, 1f);
        }

        /**
         * Adaptive Liquid Glass shadow: darkens dynamically when text/busy content slides under the pill,
         * softens over plain uniform/white pages, and ramps smoothly with optical formation.
         */
        public void drawShadow(Canvas canvas, Context ctx, int w, int h, Config c,
                               float adaptiveBusyness, float adaptiveLuma, float formation) {
            float sh = clamp(c.shadow) / 100f;
            float form = Math.max(0f, Math.min(1f, formation));
            if (sh <= 0.01f || form <= 0.01f) return;
            float busy = Math.max(0f, Math.min(1f, adaptiveBusyness));
            float luma = Math.max(0f, Math.min(1f, adaptiveLuma));
            // Over plain bright/white pages: lighten shadow; over busy/text content: deepen for legibility
            float adaptFactor = 1f;
            if (c.styleId == STYLE_LIQUID_GLASS) {
                float whiteSoft = (luma > 0.65f && busy < 0.25f) ? 0.62f : 1f;
                adaptFactor = Math.min(1.85f, whiteSoft + busy * 0.90f);
            }
            float effSh = Math.min(1.25f, sh * adaptFactor) * form;
            float d = dp(ctx, 1f);
            float r = c.resolveCornerPx(ctx, h);
            float yOff = (2.2f + 2.8f * Math.min(1f, effSh)) * d;
            shadowPaint.setAlpha(Math.min(120, Math.round(0x16 * effSh)));
            canvas.drawRoundRect(-4f * d, yOff - 1f * d, w + 4f * d, h + yOff + 5f * d, r + 4f * d, r + 4f * d, shadowPaint);
            shadowPaint.setAlpha(Math.min(150, Math.round(0x2A * effSh)));
            canvas.drawRoundRect(-1.5f * d, yOff, w + 1.5f * d, h + yOff + 2.5f * d, r + 1.5f * d, r + 1.5f * d, shadowPaint);
            shadowPaint.setAlpha(Math.min(165, Math.round(0x36 * effSh)));
            canvas.drawRoundRect(0f, yOff * 0.6f, w, h + yOff * 0.6f, r, r, shadowPaint);
        }

        /** Draw the surface layers INSIDE an already-clipped pill path (after backdrop lens/blur). */
        public void drawSurfaceLayers(Canvas canvas, Context ctx, int w, int h, Config c, float animPhase) {
            drawSurfaceLayers(canvas, ctx, w, h, c, animPhase, 0f, -0.45f, -1f, -1f, 0f, 0.22f, 0f, 1f);
        }

        /**
         * Full Liquid Glass surface renderer supporting:
         * - Adaptive tint glaze (flips gently light↔dark & boosts legibility over busy text)
         * - Virtual specular lights driven by device tilt (lightDirX, lightDirY)
         * - Interactive internal under-finger illumination (touchX, touchY, touchGlow)
         * - Optical formation reveal (formation 0..1)
         */
        public void drawSurfaceLayers(
                Canvas canvas, Context ctx, int w, int h, Config c, float animPhase,
                float lightDirX, float lightDirY,
                float touchX, float touchY, float touchGlow,
                float adaptiveLuma, float adaptiveBusyness, float formation
        ) {
            ensureShaders(ctx, w, h, c);
            float r = c.resolveCornerPx(ctx, h);
            float d = dp(ctx, 1f);
            float form = Math.max(0f, Math.min(1f, formation));
            float busy = Math.max(0f, Math.min(1f, adaptiveBusyness));
            float luma = Math.max(0f, Math.min(1f, adaptiveLuma));

            if (form < 0.999f) {
                bodyPaint.setAlpha(Math.round(255f * (0.20f + 0.80f * form)));
            } else {
                bodyPaint.setAlpha(255);
            }
            canvas.drawRoundRect(pillRect, r, r, bodyPaint);

            // Adaptive light/dark shift & text-busy legibility glaze for Liquid Glass
            if (c.styleId == STYLE_LIQUID_GLASS && form > 0.01f) {
                float tintMode = clamp(c.opacity) / 100f;
                int adaptColor;
                int adaptAlpha;
                if (luma > 0.56f && tintMode < 0.45f) {
                    // Bright/sunset/white page: flip gently toward airy light frost glass
                    float t = Math.min(1f, (luma - 0.56f) / 0.34f);
                    adaptColor = 0xFFFFFF;
                    adaptAlpha = Math.round((0x18 + 0x26 * t + 0x16 * busy) * form);
                } else {
                    // Dark/night content: crisp clear shadow glaze that deepens subtly when text passes under
                    adaptColor = 0x0A0C12;
                    adaptAlpha = Math.round((0x08 + 0x26 * busy + 0x1E * Math.max(0f, tintMode - 0.15f)) * form);
                }
                if (adaptAlpha > 1) {
                    adaptiveGlazePaint.setColor(withA(adaptColor, adaptAlpha));
                    canvas.drawRoundRect(pillRect, r, r, adaptiveGlazePaint);
                }
            }

            if (secondaryPaint.getShader() != null || secondaryPaint.getColor() != 0) {
                canvas.drawRoundRect(pillRect, r, r, secondaryPaint);
            }

            if (flutePaint.getShader() != null) {
                float shift = (c.animation / 100f) * animPhase * 24f * d;
                animMatrix.reset();
                animMatrix.setTranslate(shift, 0f);
                flutePaint.getShader().setLocalMatrix(animMatrix);
                canvas.drawRoundRect(pillRect, r, r, flutePaint);
            }

            if (prismPaint.getShader() != null) {
                float shift = (c.animation / 100f) * animPhase * w;
                animMatrix.reset();
                animMatrix.setTranslate(shift, 0f);
                prismPaint.getShader().setLocalMatrix(animMatrix);
                canvas.drawRoundRect(pillRect, r, r, prismPaint);
            }

            if (noisePaint.getShader() != null && noisePaint.getAlpha() > 0) {
                canvas.drawRoundRect(pillRect, r, r, noisePaint);
            }

            // Virtual specular light reflection driven by ambient shimmer + phone tilt
            if (c.animation > 0 && (c.styleId == STYLE_LIQUID_GLASS || c.styleId == STYLE_CLEAR_WATERDROP || c.styleId == STYLE_JELLY_3D)) {
                float drift = (float) Math.sin(animPhase * Math.PI * 2.0) * (w * 0.12f) * (c.animation / 100f);
                float tiltShiftX = lightDirX * (w * 0.24f);
                float tiltShiftY = lightDirY * (h * 0.18f);
                animMatrix.reset();
                animMatrix.setTranslate(drift + tiltShiftX, tiltShiftY);
                if (sheenPaint.getShader() != null) {
                    sheenPaint.getShader().setLocalMatrix(animMatrix);
                }
            } else if (sheenPaint.getShader() != null) {
                animMatrix.reset();
                if (c.styleId == STYLE_LIQUID_GLASS) {
                    animMatrix.setTranslate(lightDirX * (w * 0.24f), lightDirY * (h * 0.18f));
                }
                sheenPaint.getShader().setLocalMatrix(animMatrix);
            }
            if (sheenPaint.getShader() != null) {
                sheenPaint.setAlpha(Math.round(255f * form));
                canvas.drawRoundRect(pillRect, r, r, sheenPaint);
            }

            // Dynamic tilted specular spot (virtual light shining across curved glass surface)
            if (c.styleId == STYLE_LIQUID_GLASS && c.reflection > 4 && form > 0.05f) {
                float refl = clamp(c.reflection) / 100f;
                float lx = Math.max(-1f, Math.min(1f, lightDirX));
                float ly = Math.max(-1f, Math.min(1f, lightDirY));
                if (Math.abs(lx - lastLightX) > 0.015f || Math.abs(ly - lastLightY) > 0.015f
                        || tiltSheenPaint.getShader() == null) {
                    lastLightX = lx;
                    lastLightY = ly;
                    float sx = w * (0.5f + lx * 0.42f);
                    float sy = h * (0.28f + ly * 0.35f);
                    float rad = Math.max(h * 1.4f, w * 0.34f);
                    tiltSheenPaint.setShader(new RadialGradient(sx, sy, rad,
                            new int[] { withA(0xFFFFFF, Math.round(0x2E * refl)), withA(0xDFF4FF, Math.round(0x0E * refl)), 0x00FFFFFF },
                            new float[] { 0f, 0.46f, 1f }, Shader.TileMode.CLAMP));
                }
                tiltSheenPaint.setAlpha(Math.round(255f * form));
                canvas.drawRoundRect(pillRect, r, r, tiltSheenPaint);
            }

            // Interactive under-finger internal glass illumination ("lights up from inside right under your finger")
            if (touchGlow > 0.01f && touchX >= -h && touchX <= w + h) {
                float tg = Math.max(0f, Math.min(1f, touchGlow));
                float ty = (touchY >= 0f && touchY <= h) ? touchY : (h * 0.5f);
                float tRad = Math.max(h * 1.35f, w * 0.24f);
                int tAlpha = Math.round(0x1C * tg);
                if (Math.abs(touchX - lastTouchX) > 1.5f || Math.abs(ty - lastTouchY) > 1.5f
                        || Math.abs(tRad - lastTouchRad) > 2f || tAlpha != lastTouchAlpha) {
                    lastTouchX = touchX;
                    lastTouchY = ty;
                    lastTouchRad = tRad;
                    lastTouchAlpha = tAlpha;
                    touchGlowPaint.setShader(new RadialGradient(touchX, ty, tRad,
                            new int[] { withA(0xFFFFFF, tAlpha), withA(0xE8F6FF, Math.round(tAlpha * 0.42f)), 0x00FFFFFF },
                            new float[] { 0f, 0.45f, 1f }, Shader.TileMode.CLAMP));
                }
                canvas.drawRoundRect(pillRect, r, r, touchGlowPaint);
            }
        }

        public void drawInnerLip(Canvas canvas, Context ctx, int w, int h, Config c) {
            drawInnerLip(canvas, ctx, w, h, c, 1f);
        }

        public void drawInnerLip(Canvas canvas, Context ctx, int w, int h, Config c, float formation) {
            ensureShaders(ctx, w, h, c);
            if (innerRimPaint.getShader() == null && innerRimPaint.getColor() == 0) return;
            float form = Math.max(0f, Math.min(1f, formation));
            if (form <= 0.01f) return;
            float r = c.resolveCornerPx(ctx, h);
            float innerR = Math.max(4f, r - dp(ctx, 1.25f));
            innerRimPaint.setAlpha(Math.round(255f * form));
            canvas.drawRoundRect(innerRect, innerR, innerR, innerRimPaint);
        }

        public void drawOuterBorder(Canvas canvas, Context ctx, int w, int h, Config c) {
            drawOuterBorder(canvas, ctx, w, h, c, 0f, -0.45f, 1f);
        }

        public void drawOuterBorder(Canvas canvas, Context ctx, int w, int h, Config c,
                                    float lightDirX, float lightDirY, float formation) {
            ensureShaders(ctx, w, h, c);
            if (!c.borderEnabled) return;
            float form = Math.max(0f, Math.min(1f, formation));
            if (form <= 0.01f) return;
            float r = c.resolveCornerPx(ctx, h);
            float strokeHalf = outerRimPaint.getStrokeWidth() * 0.5f;
            borderRect.set(strokeHalf, strokeHalf, w - strokeHalf, h - strokeHalf);
            outerRimPaint.setAlpha(Math.round(255f * form));
            canvas.drawRoundRect(borderRect, Math.max(2f, r - strokeHalf), Math.max(2f, r - strokeHalf), outerRimPaint);

            // Tilt-reactive specular rim glint along curved edge (subtle on Liquid Glass)
            if (c.styleId == STYLE_LIQUID_GLASS && c.reflection > 8) {
                float d = dp(ctx, 1f);
                float refl = clamp(c.reflection) / 100f;
                float lx = Math.max(-1f, Math.min(1f, lightDirX));
                float ly = Math.max(-1f, Math.min(1f, lightDirY));
                float gx = w * (0.5f + lx * 0.45f);
                float gy = h * (0.5f + ly * 0.45f);
                tiltRimPaint.setStrokeWidth(1.05f * d);
                tiltRimPaint.setShader(new RadialGradient(gx, gy, Math.max(h * 1.15f, w * 0.30f),
                        new int[] { withA(0xFFFFFF, Math.round(0xA8 * refl * form)), withA(0xBEEBFF, Math.round(0x36 * refl * form)), 0x00FFFFFF },
                        new float[] { 0f, 0.55f, 1f }, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(borderRect, Math.max(2f, r - strokeHalf), Math.max(2f, r - strokeHalf), tiltRimPaint);
            }
        }

        public void drawCapsule(Canvas canvas, Context ctx, RectF rect, float liftFade, float glowBoost, int w, int h, Config c) {
            ensureShaders(ctx, w, h, c);
            float d = dp(ctx, 1f);
            float capR = Math.min(rect.height() * 0.5f, Math.max(dp(ctx, 8f), c.resolveCornerPx(ctx, h) - dp(ctx, 4f)));

            capsuleShadowPaint.setAlpha(Math.round(0x34 * liftFade));
            canvas.drawRoundRect(rect.left, rect.top + 1.5f * d, rect.right, rect.bottom + 1.5f * d, capR, capR, capsuleShadowPaint);

            int extraGlow = Math.round(glowBoost * 50f);
            capsuleGlowPaint.setAlpha(Math.round(Math.min(255, 200 + extraGlow) * liftFade));
            capsuleFillPaint.setAlpha(Math.round(Math.min(255, 225 + Math.round(glowBoost * 30f)) * liftFade));
            capsuleBorderPaint.setAlpha(Math.round(255f * liftFade));
            canvas.drawRoundRect(rect, capR, capR, capsuleFillPaint);
            canvas.drawRoundRect(rect, capR, capR, capsuleGlowPaint);
            canvas.drawRoundRect(rect, capR, capR, capsuleBorderPaint);
        }
    }

    // ==========================================
    // Small Icon Drawable for Mod Settings Row
    // ==========================================
    public static Drawable createStyleIconDrawable(final Context ctx, final int sizeDp, final Config cfg) {
        final int px = Math.round(dp(ctx, sizeDp));
        final float d = dp(ctx, 1f);
        return new Drawable() {
            private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF r = new RectF();
            @Override
            public void draw(Canvas c) {
                android.graphics.Rect b = getBounds();
                r.set(b.left + 1.5f * d, b.top + 6.5f * d, b.right - 1.5f * d, b.bottom - 6.5f * d);
                float rad = r.height() * 0.5f;
                int tint = (cfg != null) ? cfg.tintColor : 0xFF101218;
                fill.setColor(withA(tint & 0x00FFFFFF, 0xCC));
                c.drawRoundRect(r, rad, rad, fill);
                // Active tab mini pill
                fill.setColor(0x66F47521);
                c.drawRoundRect(r.left + 2.5f * d, r.top + 2f * d, r.left + r.width() * 0.42f, r.bottom - 2f * d, rad, rad, fill);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(1.25f * d);
                stroke.setColor((cfg != null && cfg.styleId == STYLE_IRIDESCENT_PRISM) ? 0xDD99EEFF : 0xCCFFFFFF);
                c.drawRoundRect(r, rad, rad, stroke);
            }
            @Override public int getIntrinsicWidth() { return px; }
            @Override public int getIntrinsicHeight() { return px; }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    // ==========================================
    // Real-Time 6-Tab Bottom NavBar Preview View
    // ==========================================
    private static final class NavBarPreviewView extends View {
        private static final String[] TABS = new String[] { "Home", "My Lists", "Browse", "Simulcasts", "Downloads", "Account" };
        private final GlassStyleRenderer renderer = new GlassStyleRenderer();
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint avatarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF capsuleRect = new RectF();
        private final Path pillClip = new Path();
        private final RectF barRect = new RectF();
        private Config config;
        private boolean lightBackdrop = false;
        private int selectedTab = 0;
        private float animPhase = 0f;
        private ValueAnimator phaseAnim = null;
        private Bitmap cachedBackdrop = null;
        private Bitmap cachedBlurred = null;
        private BitmapShader blurShader = null;
        private final Paint blurPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Matrix blurMatrix = new Matrix();
        private int lastBgW = -1, lastBgH = -1, lastBlurVal = -1;
        private boolean lastBgLight = false;

        NavBarPreviewView(Context ctx, Config initial) {
            super(ctx);
            this.config = initial.copy();
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            labelPaint.setTextAlign(Paint.Align.CENTER);
        }

        void updateConfig(Config c) {
            this.config = c.copy();
            this.renderer.invalidateCache();
            syncAnimator();
            invalidate();
        }

        void setLightBackdrop(boolean light) {
            if (this.lightBackdrop == light) return;
            this.lightBackdrop = light;
            lastBgW = -1;
            invalidate();
        }

        private void syncAnimator() {
            if (config.hasAnimatedEffect() && isAttachedToWindow()) {
                if (phaseAnim == null) {
                    phaseAnim = ValueAnimator.ofFloat(0f, 1f);
                    phaseAnim.setDuration(4200L);
                    phaseAnim.setRepeatCount(ValueAnimator.INFINITE);
                    phaseAnim.setInterpolator(new LinearInterpolator());
                    phaseAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            animPhase = (Float) animation.getAnimatedValue();
                            invalidate();
                        }
                    });
                    phaseAnim.start();
                } else if (!phaseAnim.isRunning()) {
                    phaseAnim.start();
                }
            } else {
                stopAnimator();
            }
        }

        void stopAnimator() {
            if (phaseAnim != null) {
                phaseAnim.cancel();
                phaseAnim = null;
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            syncAnimator();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopAnimator();
            if (cachedBackdrop != null) { cachedBackdrop.recycle(); cachedBackdrop = null; }
            if (cachedBlurred != null) { cachedBlurred.recycle(); cachedBlurred = null; }
            super.onDetachedFromWindow();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_UP) {
                float d = dp(getContext(), 1f);
                float padX = 10f * d;
                float barW = getWidth() - padX * 2f;
                if (barW > 0) {
                    int idx = (int) Math.floor(((event.getX() - padX) / barW) * TABS.length);
                    idx = Math.max(0, Math.min(TABS.length - 1, idx));
                    if (event.getAction() == MotionEvent.ACTION_UP && idx != selectedTab) {
                        selectedTab = idx;
                        invalidate();
                    }
                    return true;
                }
            }
            return super.onTouchEvent(event);
        }

        private void ensureBackdropAndBlur(int w, int h) {
            float d = dp(getContext(), 1f);
            int blurR = Math.max(0, Math.round(config.resolveStackBlurRadius() * 0.9f));
            if (w != lastBgW || h != lastBgH || lightBackdrop != lastBgLight || cachedBackdrop == null) {
                lastBgW = w; lastBgH = h; lastBgLight = lightBackdrop; lastBlurVal = -1;
                if (cachedBackdrop != null) cachedBackdrop.recycle();
                cachedBackdrop = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                Canvas bc = new Canvas(cachedBackdrop);
                // Rich colorful anime-card-inspired backdrop so transparency/blur/fluted/waterdrop stand out clearly!
                bgPaint.setShader(new LinearGradient(0f, 0f, w, h,
                        lightBackdrop
                                ? new int[] { 0xFFEFF2F7, 0xFFE2E8F5, 0xFFFCE9DF }
                                : new int[] { 0xFF0A0D16, 0xFF141826, 0xFF1B1218 },
                        new float[] { 0f, 0.55f, 1f }, Shader.TileMode.CLAMP));
                bc.drawRect(0f, 0f, w, h, bgPaint);

                // Crisp diagonal bands + vivid orbs behind the navbar for unmistakable blur & refraction feedback
                orbPaint.setColor(lightBackdrop ? 0xCCF47521 : 0xDDF47521);
                bc.drawCircle(w * 0.20f, h * 0.58f, 34f * d, orbPaint);
                orbPaint.setColor(lightBackdrop ? 0xBB38BDF8 : 0xCC00C8FF);
                bc.drawCircle(w * 0.52f, h * 0.42f, 38f * d, orbPaint);
                orbPaint.setColor(lightBackdrop ? 0xBBA855F7 : 0xCC9B5DE5);
                bc.drawCircle(w * 0.80f, h * 0.62f, 32f * d, orbPaint);
                orbPaint.setColor(lightBackdrop ? 0x99F43F5E : 0xAAFF4D79);
                bc.drawRoundRect(w * 0.30f, h * 0.16f, w * 0.42f, h * 0.90f, 8f * d, 8f * d, orbPaint);
                orbPaint.setColor(lightBackdrop ? 0x9910B981 : 0xAA22C55E);
                bc.drawRoundRect(w * 0.63f, h * 0.12f, w * 0.72f, h * 0.92f, 8f * d, 8f * d, orbPaint);
            }
            if (blurR != lastBlurVal || cachedBlurred == null) {
                lastBlurVal = blurR;
                int bw = Math.max(8, Math.round(w * 0.35f));
                int bh = Math.max(8, Math.round(h * 0.35f));
                if (cachedBlurred != null) cachedBlurred.recycle();
                cachedBlurred = Bitmap.createScaledBitmap(cachedBackdrop, bw, bh, true);
                if (blurR > 0) {
                    LiquidGlassNavBarHelper.fastStackBlur(cachedBlurred, Math.min(12, blurR));
                }
                blurShader = new BitmapShader(cachedBlurred, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                blurMatrix.reset();
                blurMatrix.setScale((float) w / (float) bw, (float) h / (float) bh);
                blurShader.setLocalMatrix(blurMatrix);
                blurPaint.setShader(blurShader);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float d = dp(getContext(), 1f);

            // Clip preview frame
            float frameR = 16f * d;
            Path frameClip = new Path();
            frameClip.addRoundRect(0f, 0f, w, h, frameR, frameR, Path.Direction.CW);
            int fSave = canvas.save();
            canvas.clipPath(frameClip);

            ensureBackdropAndBlur(w, h);
            canvas.drawBitmap(cachedBackdrop, 0f, 0f, null);

            // Position floating bottom navbar pill cleanly inside preview
            float padX = 10f * d;
            float barH = Math.min(58f * d, h - 28f * d);
            float barW = w - padX * 2f;
            float barLeft = padX;
            float barTop = h - barH - 12f * d;
            int bw = Math.round(barW);
            int bh = Math.round(barH);
            float r = config.resolveCornerPx(getContext(), barH);

            int bSave = canvas.save();
            canvas.translate(barLeft, barTop);
            renderer.drawShadow(canvas, getContext(), bw, bh, config, 0f, lightBackdrop ? 0.85f : 0.18f, 1f);

            barRect.set(0f, 0f, barW, barH);
            pillClip.reset();
            pillClip.addRoundRect(barRect, r, r, Path.Direction.CW);
            int pSave = canvas.save();
            canvas.clipPath(pillClip);

            // Draw real blurred backdrop inside the pill (skipped at 0% blur for pure optical lensing)
            if (blurShader != null && config.blur > 0) {
                blurMatrix.reset();
                blurMatrix.setScale((float) w / cachedBlurred.getWidth(), (float) h / cachedBlurred.getHeight());
                blurMatrix.postTranslate(-barLeft, -barTop);
                blurShader.setLocalMatrix(blurMatrix);
                canvas.drawRoundRect(barRect, r, r, blurPaint);
            }

            // Glass style body + reflections + noise + flutes + prism + adaptive tint + virtual specular light
            renderer.drawSurfaceLayers(canvas, getContext(), bw, bh, config, animPhase,
                    0.20f, -0.45f, -1f, -1f, 0f, lightBackdrop ? 0.85f : 0.18f, 0.12f, 1f);

            // Selected tab capsule
            float slotW = barW / TABS.length;
            float capPad = 4f * d;
            capsuleRect.set(selectedTab * slotW + 3f * d, capPad, (selectedTab + 1) * slotW - 3f * d, barH - capPad);
            renderer.drawCapsule(canvas, getContext(), capsuleRect, 1f, 0.25f, bw, bh, config);

            renderer.drawInnerLip(canvas, getContext(), bw, bh, config, 1f);
            canvas.restoreToCount(pSave);

            renderer.drawOuterBorder(canvas, getContext(), bw, bh, config, 0.20f, -0.45f, 1f);

            // Draw all 6 actual navigation items with readable adaptive contrast
            boolean lightSurf = GlassStyleRenderer.isEffectiveLightSurface(
                    config, (config.styleId == STYLE_MICA) ? resolveMicaColor(getContext()) : 0,
                    lightBackdrop ? 0.85f : 0.18f);
            int selColor = (config.styleId == STYLE_TINTED_STAINED && !lightSurf) ? 0xFFFFFFFF : LiquidGlassNavBarHelper.BRAND_ORANGE;
            int unselColor = lightSurf ? 0xCC181B24 : 0xD8FFFFFF;
            if (!lightSurf) {
                labelPaint.setShadowLayer(2.2f * d, 0f, 0.8f * d, 0x88000000);
            } else {
                labelPaint.setShadowLayer(0f, 0f, 0f, 0);
            }

            labelPaint.setTextSize(8.2f * d);
            for (int i = 0; i < TABS.length; i++) {
                float cx = (i + 0.5f) * slotW;
                float iy = barH * 0.38f;
                boolean sel = (i == selectedTab);
                int col = sel ? selColor : unselColor;
                iconPaint.setColor(col);
                iconPaint.setStrokeWidth((sel ? 1.8f : 1.45f) * d);
                drawTabIcon(canvas, i, cx, iy, 7.2f * d, sel, d);
                labelPaint.setColor(col);
                labelPaint.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                canvas.drawText(TABS[i], cx, barH - 9.5f * d, labelPaint);
            }
            canvas.restoreToCount(bSave);

            // Subtle corner badge indicating current backdrop mode
            labelPaint.setShadowLayer(0f, 0f, 0f, 0);
            labelPaint.setTextSize(8.5f * d);
            labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
            labelPaint.setColor(lightBackdrop ? 0xCC1E222E : 0xB8FFFFFF);
            canvas.drawText(lightBackdrop ? "LIGHT BACKDROP" : "DARK BACKDROP", 46f * d, 16f * d, labelPaint);

            canvas.restoreToCount(fSave);
        }

        private void drawTabIcon(Canvas c, int idx, float cx, float cy, float s, boolean sel, float d) {
            Path p = new Path();
            switch (idx) {
                case 0: // Home
                    p.moveTo(cx - s, cy + s * 0.1f);
                    p.lineTo(cx, cy - s * 0.85f);
                    p.lineTo(cx + s, cy + s * 0.1f);
                    p.moveTo(cx - s * 0.68f, cy - s * 0.1f);
                    p.lineTo(cx - s * 0.68f, cy + s * 0.85f);
                    p.lineTo(cx + s * 0.68f, cy + s * 0.85f);
                    p.lineTo(cx + s * 0.68f, cy - s * 0.1f);
                    c.drawPath(p, iconPaint);
                    break;
                case 1: // My Lists (bookmark)
                    p.moveTo(cx - s * 0.62f, cy - s * 0.82f);
                    p.lineTo(cx + s * 0.62f, cy - s * 0.82f);
                    p.lineTo(cx + s * 0.62f, cy + s * 0.85f);
                    p.lineTo(cx, cy + s * 0.35f);
                    p.lineTo(cx - s * 0.62f, cy + s * 0.85f);
                    p.close();
                    c.drawPath(p, iconPaint);
                    break;
                case 2: // Browse (4 squares grid)
                    float g = s * 0.2f;
                    float bs = s * 0.56f;
                    c.drawRoundRect(cx - bs - g * 0.5f, cy - bs - g * 0.5f, cx - g * 0.5f, cy - g * 0.5f, 1.5f * d, 1.5f * d, iconPaint);
                    c.drawRoundRect(cx + g * 0.5f, cy - bs - g * 0.5f, cx + bs + g * 0.5f, cy - g * 0.5f, 1.5f * d, 1.5f * d, iconPaint);
                    c.drawRoundRect(cx - bs - g * 0.5f, cy + g * 0.5f, cx - g * 0.5f, cy + bs + g * 0.5f, 1.5f * d, 1.5f * d, iconPaint);
                    c.drawRoundRect(cx + g * 0.5f, cy + g * 0.5f, cx + bs + g * 0.5f, cy + bs + g * 0.5f, 1.5f * d, 1.5f * d, iconPaint);
                    break;
                case 3: // Simulcasts (sparkle)
                    p.moveTo(cx, cy - s * 0.9f);
                    p.quadTo(cx, cy, cx + s * 0.85f, cy);
                    p.quadTo(cx, cy, cx, cy + s * 0.9f);
                    p.quadTo(cx, cy, cx - s * 0.85f, cy);
                    p.close();
                    c.drawPath(p, iconPaint);
                    break;
                case 4: // Downloads (arrow + tray)
                    c.drawLine(cx, cy - s * 0.8f, cx, cy + s * 0.35f, iconPaint);
                    p.moveTo(cx - s * 0.5f, cy - s * 0.05f);
                    p.lineTo(cx, cy + s * 0.42f);
                    p.lineTo(cx + s * 0.5f, cy - s * 0.05f);
                    p.moveTo(cx - s * 0.72f, cy + s * 0.82f);
                    p.lineTo(cx + s * 0.72f, cy + s * 0.82f);
                    c.drawPath(p, iconPaint);
                    break;
                case 5: // Account (mini avatar circle)
                    avatarPaint.setShader(new LinearGradient(cx - s, cy - s, cx + s, cy + s,
                            new int[] { 0xFF60A5FA, 0xFFF47521 }, null, Shader.TileMode.CLAMP));
                    c.drawCircle(cx, cy, s * 0.86f, avatarPaint);
                    c.drawCircle(cx, cy, s * 0.92f, iconPaint);
                    break;
            }
        }
    }

    // ==========================================
    // Mod Settings Dialog (Appearance -> Bottom Navigation Bar)
    // ==========================================
    public static void showAppearanceDialog(
            final Context ctx,
            final TextView liveSummaryTv,
            final ImageView liveIconIv,
            final Object prefObj
    ) {
        if (ctx == null) return;
        try {
            final float d = dp(ctx, 1f);
            final Config working = loadConfig(ctx).copy();
            final boolean[] suppressText = new boolean[] { false };

            final Dialog dialog = new Dialog(ctx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(16f * d);
            root.setPadding(pad, Math.round(14f * d), pad, Math.round(12f * d));
            GradientDrawable rootBg = new GradientDrawable();
            rootBg.setCornerRadius(22f * d);
            rootBg.setColor(0xF511131A);
            rootBg.setStroke(Math.max(1, Math.round(d)), 0x42FFFFFF);
            root.setBackground(rootBg);

            // Header row + Dark/Light preview toggle
            LinearLayout hdr = new LinearLayout(ctx);
            hdr.setOrientation(LinearLayout.HORIZONTAL);
            hdr.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout hdrText = new LinearLayout(ctx);
            hdrText.setOrientation(LinearLayout.VERTICAL);
            hdrText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView titleTv = new TextView(ctx);
            titleTv.setText("Bottom Navigation Bar");
            titleTv.setTextColor(Color.WHITE);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
            titleTv.setTypeface(Typeface.DEFAULT_BOLD);
            hdrText.addView(titleTv);
            TextView catTv = new TextView(ctx);
            catTv.setText("Appearance  •  Navigation Bar Glass Style");
            catTv.setTextColor(0x9EFFFFFF);
            catTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            hdrText.addView(catTv);
            hdr.addView(hdrText);

            final TextView bgToggle = new TextView(ctx);
            bgToggle.setText("Light BG");
            bgToggle.setTextColor(Color.WHITE);
            bgToggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            bgToggle.setTypeface(Typeface.DEFAULT_BOLD);
            bgToggle.setPadding(Math.round(10f * d), Math.round(5f * d), Math.round(10f * d), Math.round(5f * d));
            GradientDrawable bgT = new GradientDrawable();
            bgT.setCornerRadius(12f * d);
            bgT.setColor(0x33FFFFFF);
            bgToggle.setBackground(bgT);
            hdr.addView(bgToggle);
            root.addView(hdr);

            // Real-time 6-tab preview
            final NavBarPreviewView preview = new NavBarPreviewView(ctx, working);
            LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.round(112f * d));
            prevLp.topMargin = Math.round(10f * d);
            prevLp.bottomMargin = Math.round(8f * d);
            root.addView(preview, prevLp);

            final boolean[] lightMode = new boolean[] { false };
            bgToggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    lightMode[0] = !lightMode[0];
                    preview.setLightBackdrop(lightMode[0]);
                    bgToggle.setText(lightMode[0] ? "Dark BG" : "Light BG");
                }
            });

            // Scrollable body for 12 styles + dynamic controls
            ScrollView scroll = new ScrollView(ctx);
            scroll.setVerticalScrollBarEnabled(false);
            LinearLayout body = new LinearLayout(ctx);
            body.setOrientation(LinearLayout.VERTICAL);

            final TextView styleDescTv = new TextView(ctx);
            styleDescTv.setText(STYLE_DESCRIPTIONS[working.styleId]);
            styleDescTv.setTextColor(0xB3FFFFFF);
            styleDescTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
            LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descLp.topMargin = Math.round(6f * d);
            descLp.bottomMargin = Math.round(10f * d);

            // 12 selectable glass style chips (horizontal scroll row)
            HorizontalScrollView chipScroll = new HorizontalScrollView(ctx);
            chipScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout chipRow = new LinearLayout(ctx);
            chipRow.setOrientation(LinearLayout.HORIZONTAL);
            final TextView[] styleChips = new TextView[STYLE_COUNT];

            // Dynamic controls container (rebuilt per style so ONLY relevant controls appear!)
            final LinearLayout controlsBox = new LinearLayout(ctx);
            controlsBox.setOrientation(LinearLayout.VERTICAL);

            final Runnable applyLive = new Runnable() {
                @Override
                public void run() {
                    preview.updateConfig(working);
                    saveConfig(ctx, working);
                    if (liveSummaryTv != null) liveSummaryTv.setText(STYLE_NAMES[working.styleId] + "  •  " + working.opacity + "% opacity");
                    if (liveIconIv != null) liveIconIv.setImageDrawable(createStyleIconDrawable(ctx, 24, working));
                    if (prefObj != null) {
                        try {
                            LiquidGlassNavBarHelper.setFieldValue(prefObj, "i", STYLE_NAMES[working.styleId] + "  •  " + working.opacity + "% opacity");
                            LiquidGlassNavBarHelper.setFieldValue(prefObj, "k", createStyleIconDrawable(ctx, 24, working));
                            try {
                                prefObj.getClass().getMethod("j").invoke(prefObj);
                            } catch (Throwable ignoredJ) {
                                try {
                                    java.lang.reflect.Method notify = prefObj.getClass().getDeclaredMethod("g");
                                    notify.setAccessible(true);
                                    notify.invoke(prefObj);
                                } catch (Throwable ignoredG) {}
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            };

            final Runnable[] refreshUiRef = new Runnable[1];
            refreshUiRef[0] = new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < STYLE_COUNT; i++) {
                        boolean sel = (i == working.styleId);
                        GradientDrawable cb = new GradientDrawable();
                        cb.setCornerRadius(14f * d);
                        cb.setColor(sel ? 0x38F47521 : 0xFF1A1D26);
                        cb.setStroke(Math.round((sel ? 1.5f : 1f) * d), sel ? 0xFFF47521 : 0x33FFFFFF);
                        styleChips[i].setBackground(cb);
                        styleChips[i].setTextColor(sel ? 0xFFFFFFFF : 0xCCFFFFFF);
                        styleChips[i].setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    }
                    styleDescTv.setText(STYLE_DESCRIPTIONS[working.styleId]);
                    controlsBox.removeAllViews();
                    int mask = STYLE_CONTROLS[working.styleId];

                    if (working.styleId == STYLE_LIQUID_GLASS) {
                        int initCt = Math.max(0, Math.min(100, Math.round((working.opacity - 6f) / 0.58f)));
                        addClearTintedSlider(ctx, controlsBox, initCt, d, new IntListener() {
                            @Override public void onChange(int v) {
                                float t = v / 100f;
                                // Apple-style Clear <-> Tinted slider: shifts transparency, subtle blur, and contrast shadow together
                                working.opacity = Math.round(6f + 58f * t);
                                working.blur = Math.round(28f * t * t);
                                working.shadow = Math.round(18f + 44f * t);
                                working.borderIntensity = Math.round(78f - 14f * t);
                                applyLive.run();
                            }
                        });
                    }

                    if ((mask & CTRL_OPACITY) != 0) {
                        addSlider(ctx, controlsBox, "Transparency / Opacity", working.opacity, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.opacity = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_BLUR) != 0) {
                        addSlider(ctx, controlsBox, "Background Blur Intensity", working.blur, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.blur = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_TINT) != 0) {
                        addTintPicker(ctx, controlsBox, working, suppressText, d, applyLive);
                    }
                    if ((mask & CTRL_BORDER) != 0) {
                        addBorderControls(ctx, controlsBox, working, d, applyLive);
                    }
                    if ((mask & CTRL_REFLECTION) != 0) {
                        addSlider(ctx, controlsBox, "Reflection Intensity", working.reflection, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.reflection = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_HIGHLIGHT) != 0) {
                        addSlider(ctx, controlsBox, "Highlight Intensity", working.highlight, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.highlight = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_CORNER) != 0) {
                        addSlider(ctx, controlsBox, "Corner Radius", working.cornerRadius, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.cornerRadius = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_SHADOW) != 0) {
                        addSlider(ctx, controlsBox, "Shadow Intensity", working.shadow, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.shadow = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_NOISE) != 0) {
                        addSlider(ctx, controlsBox, "Noise Texture Intensity", working.noise, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.noise = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_DEPTH) != 0) {
                        addSlider(ctx, controlsBox, "Glass Depth / Thickness", working.depth, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.depth = v; applyLive.run(); }
                        });
                    }
                    if ((mask & CTRL_ANIMATION) != 0) {
                        addSlider(ctx, controlsBox, "Animation Intensity", working.animation, "%", d, new IntListener() {
                            @Override public void onChange(int v) { working.animation = v; applyLive.run(); }
                        });
                    }
                }
            };

            for (int i = 0; i < STYLE_COUNT; i++) {
                final int idx = i;
                TextView chip = new TextView(ctx);
                chip.setText(STYLE_NAMES[i]);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                chip.setPadding(Math.round(12f * d), Math.round(7f * d), Math.round(12f * d), Math.round(7f * d));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) clp.leftMargin = Math.round(7f * d);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Config next = loadConfigForStyle(ctx, idx);
                        copyInto(next, working);
                        refreshUiRef[0].run();
                        applyLive.run();
                    }
                });
                styleChips[i] = chip;
                chipRow.addView(chip, clp);
            }
            chipScroll.addView(chipRow);
            body.addView(chipScroll);
            body.addView(styleDescTv, descLp);
            body.addView(controlsBox);
            scroll.addView(body);

            int maxScrollH = Math.round(Math.min(340f * d, ctx.getResources().getDisplayMetrics().heightPixels * 0.44f));
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxScrollH));

            // Bottom buttons: Reset to Default | Done
            LinearLayout footer = new LinearLayout(ctx);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = Math.round(10f * d);

            TextView resetBtn = new TextView(ctx);
            resetBtn.setText("Reset to Default");
            resetBtn.setTextColor(0xC0FFFFFF);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            resetBtn.setPadding(Math.round(8f * d), Math.round(8f * d), Math.round(8f * d), Math.round(8f * d));
            resetBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    resetStyleToDefault(ctx, working.styleId);
                    copyInto(defaultsForStyle(STYLE_LIQUID_GLASS), working);
                    refreshUiRef[0].run();
                    applyLive.run();
                    Toast.makeText(ctx, "Reset to Liquid Glass default", Toast.LENGTH_SHORT).show();
                }
            });
            footer.addView(resetBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView doneBtn = new TextView(ctx);
            doneBtn.setText("Done");
            doneBtn.setTextColor(Color.WHITE);
            doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            doneBtn.setTypeface(Typeface.DEFAULT_BOLD);
            doneBtn.setPadding(Math.round(20f * d), Math.round(9f * d), Math.round(20f * d), Math.round(9f * d));
            GradientDrawable db = new GradientDrawable();
            db.setCornerRadius(16f * d);
            db.setColor(LiquidGlassNavBarHelper.BRAND_ORANGE);
            doneBtn.setBackground(db);
            doneBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            footer.addView(doneBtn);
            root.addView(footer, flp);

            refreshUiRef[0].run();
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface di) {
                    preview.stopAnimator();
                }
            });
            dialog.setContentView(root);
            if (dialog.getWindow() != null) {
                int dw = Math.round(Math.min(ctx.getResources().getDisplayMetrics().widthPixels * 0.94f, 440f * d));
                dialog.getWindow().setLayout(dw, WindowManager.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassNav", "showAppearanceDialog failed", t);
        }
    }

    private interface IntListener { void onChange(int val); }

    private static void addClearTintedSlider(Context ctx, LinearLayout parent, int initial, float d, final IntListener cb) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        int cp = Math.round(10f * d);
        card.setPadding(cp, Math.round(8f * d), cp, Math.round(6f * d));
        GradientDrawable cbg = new GradientDrawable();
        cbg.setCornerRadius(12f * d);
        cbg.setColor(0x22FFFFFF);
        cbg.setStroke(Math.max(1, Math.round(d)), 0x38FFFFFF);
        card.setBackground(cbg);

        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView lt = new TextView(ctx);
        lt.setText("Clear  ↔  Tinted");
        lt.setTextColor(Color.WHITE);
        lt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
        lt.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.addView(lt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView vt = new TextView(ctx);
        vt.setText(initial < 25 ? "Clear" : (initial > 70 ? "Tinted" : "Balanced"));
        vt.setTextColor(LiquidGlassNavBarHelper.BRAND_ORANGE);
        vt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        vt.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.addView(vt);
        card.addView(hdr);

        SeekBar sb = new SeekBar(ctx);
        sb.setMax(100);
        sb.setProgress(clamp(initial));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            sb.setProgressTintList(ColorStateList.valueOf(LiquidGlassNavBarHelper.BRAND_ORANGE));
            sb.setThumbTintList(ColorStateList.valueOf(LiquidGlassNavBarHelper.BRAND_ORANGE));
        }
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                vt.setText(progress < 25 ? "Clear" : (progress > 70 ? "Tinted" : "Balanced"));
                if (fromUser) cb.onChange(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        card.addView(sb, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Math.round(10f * d);
        parent.addView(card, clp);
    }

    private static void addSlider(Context ctx, LinearLayout parent, String label, int initial, final String unit, float d, final IntListener cb) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView lt = new TextView(ctx);
        lt.setText(label);
        lt.setTextColor(0xE0FFFFFF);
        lt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lt.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(lt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView vt = new TextView(ctx);
        vt.setText(initial + unit);
        vt.setTextColor(LiquidGlassNavBarHelper.BRAND_ORANGE);
        vt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        vt.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(vt);
        parent.addView(row);

        SeekBar sb = new SeekBar(ctx);
        sb.setMax(100);
        sb.setProgress(clamp(initial));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            sb.setProgressTintList(ColorStateList.valueOf(LiquidGlassNavBarHelper.BRAND_ORANGE));
            sb.setThumbTintList(ColorStateList.valueOf(LiquidGlassNavBarHelper.BRAND_ORANGE));
        }
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                vt.setText(progress + unit);
                if (fromUser) cb.onChange(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Math.round(7f * d);
        parent.addView(sb, lp);
    }

    private static void addBorderControls(Context ctx, LinearLayout parent, final Config working, final float d, final Runnable applyLive) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView lt = new TextView(ctx);
        lt.setText("Border Visibility");
        lt.setTextColor(0xE0FFFFFF);
        lt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lt.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(lt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(ctx);
        sw.setChecked(working.borderEnabled);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean isChecked) {
                working.borderEnabled = isChecked;
                applyLive.run();
            }
        });
        row.addView(sw);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = Math.round(4f * d);
        parent.addView(row, rlp);

        addSlider(ctx, parent, "Border Intensity", working.borderIntensity, "%", d, new IntListener() {
            @Override public void onChange(int v) { working.borderIntensity = v; applyLive.run(); }
        });
    }

    private static void addTintPicker(Context ctx, LinearLayout parent, final Config working, final boolean[] suppressText, float d, final Runnable applyLive) {
        TextView lt = new TextView(ctx);
        lt.setText("Glass Tint Color (Hex)");
        lt.setTextColor(0xE0FFFFFF);
        lt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lt.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.bottomMargin = Math.round(5f * d);
        parent.addView(lt, llp);

        LinearLayout hexRow = new LinearLayout(ctx);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);

        final View swatch = new View(ctx);
        final GradientDrawable swBg = new GradientDrawable();
        swBg.setCornerRadius(9f * d);
        swBg.setColor(working.tintColor);
        swBg.setStroke(Math.max(1, Math.round(d)), 0x66FFFFFF);
        swatch.setBackground(swBg);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(Math.round(34f * d), Math.round(34f * d));
        swLp.rightMargin = Math.round(8f * d);
        hexRow.addView(swatch, swLp);

        final EditText input = new EditText(ctx);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(9) });
        input.setText(String.format(Locale.US, "#%06X", working.tintColor & 0x00FFFFFF));
        input.setTextColor(Color.WHITE);
        input.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        input.setPadding(Math.round(10f * d), Math.round(6f * d), Math.round(10f * d), Math.round(6f * d));
        GradientDrawable ib = new GradientDrawable();
        ib.setCornerRadius(9f * d);
        ib.setColor(0xFF1B1E28);
        ib.setStroke(Math.max(1, Math.round(d)), 0x38FFFFFF);
        input.setBackground(ib);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (suppressText[0]) return;
                Integer parsed = parseHex(s != null ? s.toString() : null);
                if (parsed != null) {
                    working.tintColor = parsed.intValue();
                    swBg.setColor(working.tintColor);
                    applyLive.run();
                }
            }
        });
        hexRow.addView(input, new LinearLayout.LayoutParams(0, Math.round(34f * d), 1f));
        parent.addView(hexRow);

        final int[] presets = new int[] { 0xFFF47521, 0xFF00C2FF, 0xFF9B5DE5, 0xFFFF3D7F, 0xFF10B981, 0xFF1E222B, 0xFFE6ECF5 };
        LinearLayout pRow = new LinearLayout(ctx);
        pRow.setOrientation(LinearLayout.HORIZONTAL);
        pRow.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.topMargin = Math.round(7f * d);
        pLp.bottomMargin = Math.round(10f * d);
        for (int i = 0; i < presets.length; i++) {
            final int pc = presets[i];
            View dot = new View(ctx);
            GradientDrawable db = new GradientDrawable();
            db.setShape(GradientDrawable.OVAL);
            db.setColor(pc);
            db.setStroke(Math.max(1, Math.round(d)), 0x55FFFFFF);
            dot.setBackground(db);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Math.round(24f * d), Math.round(24f * d));
            if (i > 0) dlp.leftMargin = Math.round(10f * d);
            dot.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    working.tintColor = pc;
                    swBg.setColor(pc);
                    suppressText[0] = true;
                    input.setText(String.format(Locale.US, "#%06X", pc & 0x00FFFFFF));
                    input.setSelection(input.getText().length());
                    suppressText[0] = false;
                    applyLive.run();
                }
            });
            pRow.addView(dot, dlp);
        }
        parent.addView(pRow, pLp);
    }

    private static void copyInto(Config src, Config dst) {
        dst.styleId = src.styleId;
        dst.opacity = src.opacity;
        dst.blur = src.blur;
        dst.tintColor = src.tintColor;
        dst.borderEnabled = src.borderEnabled;
        dst.borderIntensity = src.borderIntensity;
        dst.reflection = src.reflection;
        dst.highlight = src.highlight;
        dst.cornerRadius = src.cornerRadius;
        dst.shadow = src.shadow;
        dst.noise = src.noise;
        dst.depth = src.depth;
        dst.animation = src.animation;
    }

    private static Integer parseHex(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 3) s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        if (s.length() == 8) s = s.substring(2);
        if (s.length() != 6) return null;
        try { return Integer.valueOf(0xFF000000 | Integer.parseInt(s, 16)); }
        catch (Throwable ignored) { return null; }
    }

    private static int clampStyle(int id) { return Math.max(0, Math.min(STYLE_COUNT - 1, id)); }
    private static int clamp(int v) { return Math.max(0, Math.min(100, v)); }
    private static int alphaOf(int maxAlpha, float frac) { return Math.max(0, Math.min(255, Math.round(maxAlpha * frac))); }
    private static int withA(int rgb, int a) { return ((Math.max(0, Math.min(255, a))) << 24) | (rgb & 0x00FFFFFF); }
    private static float dp(Context ctx, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }
    private static int blendRgb(int c1, int c2, float t) {
        int r = Math.round(((c1 >> 16) & 0xFF) * (1f - t) + ((c2 >> 16) & 0xFF) * t);
        int g = Math.round(((c1 >> 8) & 0xFF) * (1f - t) + ((c2 >> 8) & 0xFF) * t);
        int b = Math.round((c1 & 0xFF) * (1f - t) + (c2 & 0xFF) * t);
        return 0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }
}
