package dev.jason.gboardpatches.extension.expressive;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.content.res.ColorStateList;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.util.concurrent.ConcurrentHashMap;

/** Manages Expressive Keyboard custom fonts, weights, dot-matrix labels, and key text styling. */
public final class ExpressiveFontManager {
    private static final ConcurrentHashMap<String, Typeface> TYPEFACE_CACHE =
            new ConcurrentHashMap<>();
    private static volatile BitmapShader dotMatrixShader;
    private static volatile int dotMatrixShaderColor;

    private ExpressiveFontManager() {
    }

    public static Typeface resolveTypeface(ExpressiveConfig.Snapshot snap) {
        if (snap == null) return Typeface.DEFAULT;
        if (snap.fontStyle == ExpressiveConfig.FontStyle.CUSTOM
                && snap.customFontPath != null && !snap.customFontPath.isEmpty()) {
            Typeface cached = TYPEFACE_CACHE.get(snap.customFontPath);
            if (cached != null) return applyWeight(cached, snap.fontWeight);
            File f = new File(snap.customFontPath);
            if (f.isFile()) {
                try {
                    Typeface tf = Typeface.createFromFile(f);
                    TYPEFACE_CACHE.put(snap.customFontPath, tf);
                    return applyWeight(tf, snap.fontWeight);
                } catch (Throwable ignored) {
                }
            }
        }

        Typeface base;
        if (snap.fontStyle == ExpressiveConfig.FontStyle.SERIF) {
            base = Typeface.SERIF;
        } else if (snap.fontStyle == ExpressiveConfig.FontStyle.MONO) {
            base = Typeface.MONOSPACE;
        } else if (snap.fontStyle == ExpressiveConfig.FontStyle.ROUNDED) {
            Typeface rounded = trySystemFont("google-sans-flex");
            if (rounded == null) rounded = trySystemFont("sans-serif-rounded");
            base = rounded != null ? rounded : Typeface.SANS_SERIF;
        } else {
            base = Typeface.SANS_SERIF;
        }
        return applyWeight(base, snap.fontWeight);
    }

    private static Typeface trySystemFont(String family) {
        try {
            Typeface tf = Typeface.create(family, Typeface.NORMAL);
            return tf != null ? tf : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Typeface applyWeight(Typeface base, int weight) {
        if (Build.VERSION.SDK_INT >= 28 && weight > 0) {
            try {
                return Typeface.create(base, Math.max(100, Math.min(1000, weight)), false);
            } catch (Throwable ignored) {
            }
        }
        return weight >= 600 ? Typeface.create(base, Typeface.BOLD) : base;
    }

    private static final int TAG_ORIG_TEXT_SIZE = 0x7f0b7771;
    private static final int TAG_ORIG_TEXT_COLORS = 0x7f0b7778;
    private static final int TAG_ORIG_TYPEFACE = 0x7f0b7779;
    private static final int TAG_ORIG_VISIBILITY = 0x7f0b777a;
    private static final int TAG_ICON_TINTED = 0x7f0b777b;

    public static void applyToSoftKeyView(View softKeyView, ExpressiveConfig.Snapshot snap,
            ExpressiveSkinModel.ParsedSkin skin, ExpressiveSkinModel.KeyStyle style) {
        applyToSoftKeyView(softKeyView, snap, skin, style, false, false);
    }

    public static void applyToSoftKeyView(View softKeyView, ExpressiveConfig.Snapshot snap,
            ExpressiveSkinModel.ParsedSkin skin, ExpressiveSkinModel.KeyStyle style,
            boolean isActionKey, boolean isFuncKey) {
        if (softKeyView == null || snap == null || !snap.enabled) return;
        Typeface tf = (snap.fontStyle == ExpressiveConfig.FontStyle.SYSTEM
                && Math.abs(snap.fontWeight - 400) < 100)
                ? null
                : resolveTypeface(snap);
        int fallbackColor = isActionKey && skin != null ? skin.accentTextColor
                : (isFuncKey && skin != null ? skin.funcTextColor
                : (skin != null ? skin.keyTextColor : Color.BLACK));
        int textColor = style != null && style.textColor != null
                ? style.textColor
                : fallbackColor;
        boolean dotMatrix = snap.fontStyle == ExpressiveConfig.FontStyle.DOT_MATRIX
                || (style != null && style.labelEffect == ExpressiveSkinModel.LabelEffect.DOTS);
        float styleFontScale = style != null && style.fontScale > 0f ? style.fontScale : 1f;
        applyRecursive(softKeyView, tf, textColor,
                (snap.fontScalePercent / 100f) * styleFontScale,
                snap.hideKeyHints, dotMatrix, 0);
    }

    public static void restoreSoftKeyTree(View view, int depth) {
        if (view == null || depth > 6) return;
        if (view instanceof TextView tv) {
            Object origVis = tv.getTag(TAG_ORIG_VISIBILITY);
            if (origVis instanceof Integer v) {
                tv.setVisibility(v);
                tv.setTag(TAG_ORIG_VISIBILITY, null);
            }
            Object origColors = tv.getTag(TAG_ORIG_TEXT_COLORS);
            if (origColors instanceof ColorStateList csl) {
                tv.setTextColor(csl);
                tv.setTag(TAG_ORIG_TEXT_COLORS, null);
            }
            Object origTf = tv.getTag(TAG_ORIG_TYPEFACE);
            if (origTf instanceof Typeface tf) {
                tv.setTypeface(tf);
                tv.setTag(TAG_ORIG_TYPEFACE, null);
            }
            Object origSize = tv.getTag(TAG_ORIG_TEXT_SIZE);
            if (origSize instanceof Float px) {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
                tv.setTag(TAG_ORIG_TEXT_SIZE, null);
            }
            tv.getPaint().setShader(null);
        } else if (view instanceof ImageView iv) {
            if (Boolean.TRUE.equals(iv.getTag(TAG_ICON_TINTED))) {
                iv.clearColorFilter();
                iv.setTag(TAG_ICON_TINTED, null);
            }
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                restoreSoftKeyTree(group.getChildAt(i), depth + 1);
            }
        }
    }

    private static void applyRecursive(View view, Typeface tf, int textColor, float scale,
            boolean hideHints, boolean dotMatrix, int depth) {
        if (view instanceof TextView tv) {
            Object tagObj = tv.getTag();
            String tag = tagObj instanceof String ? (String) tagObj : "";
            if (tag.contains("hint")) {
                if (hideHints) {
                    if (tv.getTag(TAG_ORIG_VISIBILITY) == null) {
                        tv.setTag(TAG_ORIG_VISIBILITY, tv.getVisibility());
                    }
                    tv.setVisibility(View.INVISIBLE);
                    return;
                } else {
                    Object origVis = tv.getTag(TAG_ORIG_VISIBILITY);
                    if (origVis instanceof Integer v) {
                        tv.setVisibility(v);
                        tv.setTag(TAG_ORIG_VISIBILITY, null);
                    }
                }
            }
            if (tf != null) {
                if (tv.getTag(TAG_ORIG_TYPEFACE) == null && tv.getTypeface() != null) {
                    tv.setTag(TAG_ORIG_TYPEFACE, tv.getTypeface());
                }
                tv.setTypeface(tf);
            }
            if (tv.getTag(TAG_ORIG_TEXT_COLORS) == null && tv.getTextColors() != null) {
                tv.setTag(TAG_ORIG_TEXT_COLORS, tv.getTextColors());
            }
            tv.setTextColor(tag.contains("hint")
                    ? ExpressiveConfig.Snapshot.withAlpha(textColor, 0.72f)
                    : textColor);
            if (Math.abs(scale - 1f) > 0.02f) {
                Object origSize = tv.getTag(TAG_ORIG_TEXT_SIZE);
                float basePx;
                if (origSize instanceof Float) {
                    basePx = (Float) origSize;
                } else {
                    basePx = tv.getTextSize();
                    tv.setTag(TAG_ORIG_TEXT_SIZE, basePx);
                }
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, basePx * scale);
            } else {
                Object origSize = tv.getTag(TAG_ORIG_TEXT_SIZE);
                if (origSize instanceof Float basePx) {
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, basePx);
                }
            }
            if (dotMatrix) {
                tv.getPaint().setShader(getDotMatrixShader(textColor));
            } else {
                tv.getPaint().setShader(null);
            }
        } else if (view instanceof ImageView iv) {
            Object tagObj = iv.getTag();
            String tag = tagObj instanceof String ? (String) tagObj : "";
            if (!tag.contains(".background-icon")) {
                iv.setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
                iv.setTag(TAG_ICON_TINTED, Boolean.TRUE);
            }
        } else if (view instanceof ViewGroup group && depth < 5) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRecursive(group.getChildAt(i), tf, textColor, scale, hideHints,
                        dotMatrix, depth + 1);
            }
        }
    }

    private static Shader getDotMatrixShader(int color) {
        BitmapShader existing = dotMatrixShader;
        if (existing != null && dotMatrixShaderColor == color) return existing;
        int cell = 6;
        Bitmap bmp = Bitmap.createBitmap(cell, cell, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        c.drawCircle(cell * 0.5f, cell * 0.5f, cell * 0.34f, p);
        BitmapShader shader = new BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        dotMatrixShader = shader;
        dotMatrixShaderColor = color;
        return shader;
    }
}
