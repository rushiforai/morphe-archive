package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Objects;

/**
 * Live keyboard theme palette sampler for Rambler overlays (Floating Voice Toolbar, Orb,
 * Backspace Satellite Chip, Command Feedback Pill, and Radial Selection Wheel).
 */
public final class RamblerKeyboardThemeSampler {
    private static final int MAX_VIEW_DEPTH = 10, MAX_DRAWABLE_DEPTH = 4, MAX_VISITED_VIEWS = 256;
    private static final int MIN_OPAQUE_ALPHA = 64, MIN_ACCENT_ALPHA = 128;
    private static final double MIN_TEXT_CONTRAST = 4.5;

    private static final int DEFAULT_ACCENT = 0xFF4285F4, PURE_DARK_INK = 0xFF111318;
    private static final int DEFAULT_DARK_SURFACE = 0xFF1E2025, DEFAULT_DARK_ELEVATED = 0xFF2C303A;
    private static final int DEFAULT_DARK_BADGE_BG = 0xFF2B2F39;
    private static final int DEFAULT_LIGHT_SURFACE = 0xFFF4F6FA, DEFAULT_LIGHT_ELEVATED = 0xFFE3E8F2;
    private static final int DEFAULT_AMOLED_ELEVATED = 0xFF161922, DEFAULT_AMOLED_BADGE_BG = 0xFF14161B;
    private static final int DEFAULT_LIGHT_TEXT = 0xFFF1F3F6, DEFAULT_DARK_TEXT = 0xFF1A1D24;

    private RamblerKeyboardThemeSampler() {}

    /** Immutable resolved color palette matching the active Gboard keyboard theme. */
    public static final class KeyboardPalette {
        public final boolean dark, amoled;
        public final int surface, surfaceElevated, border, foreground, foregroundMuted;
        public final int accent, onAccent, badgeBg, badgeFg;

        public KeyboardPalette(boolean dark, boolean amoled, int surface, int surfaceElevated,
                int border, int foreground, int foregroundMuted, int accent, int onAccent,
                int badgeBg, int badgeFg) {
            this.dark = dark; this.amoled = amoled;
            this.surface = surface; this.surfaceElevated = surfaceElevated; this.border = border;
            this.foreground = foreground; this.foregroundMuted = foregroundMuted;
            this.accent = accent; this.onAccent = onAccent;
            this.badgeBg = badgeBg; this.badgeFg = badgeFg;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof KeyboardPalette that)) return false;
            return dark == that.dark && amoled == that.amoled
                    && surface == that.surface && surfaceElevated == that.surfaceElevated
                    && border == that.border && foreground == that.foreground
                    && foregroundMuted == that.foregroundMuted && accent == that.accent
                    && onAccent == that.onAccent && badgeBg == that.badgeBg && badgeFg == that.badgeFg;
        }

        @Override
        public int hashCode() {
            return Objects.hash(dark, amoled, surface, surfaceElevated, border,
                    foreground, foregroundMuted, accent, onAccent, badgeBg, badgeFg);
        }

        @Override
        public String toString() {
            return "KeyboardPalette{dark=" + dark + ", amoled=" + amoled
                    + ", surface=#" + Integer.toHexString(surface)
                    + ", accent=#" + Integer.toHexString(accent) + '}';
        }
    }

    private static final class SampleAccumulator {
        Integer surfaceColor, keySurfaceColor, neutralForegroundColor, fallbackForegroundColor, accentColor;
        int surfaceDepth = -1, visitedViews = 0;
        float bestAccentScore = 0f;
        final float[] hsv = new float[3];
    }

    public static KeyboardPalette sampleFromInputView(Context context, View inputView) {
        return sampleFromInputView(context, inputView, null, false);
    }

    public static KeyboardPalette sampleFromInputView(Context context, View inputView, Boolean forcedDarkMode) {
        return sampleFromInputView(context, inputView, forcedDarkMode, false);
    }

    static KeyboardPalette sampleFromInputView(
            Context context, View inputView, Boolean forcedDarkMode, boolean allowHiddenRoot) {
        SampleAccumulator acc = new SampleAccumulator();
        if (inputView != null) {
            try {
                if ((inputView.getVisibility() == View.VISIBLE || allowHiddenRoot)
                        && inputView.getAlpha() >= (MIN_OPAQUE_ALPHA / 255f)) {
                    int rootW = viewExtent(inputView.getWidth(), inputView.getMeasuredWidth());
                    int rootH = viewExtent(inputView.getHeight(), inputView.getMeasuredHeight());
                    walkViewHierarchy(inputView, inputView, rootW, rootH,
                            rootW > 0 && rootH > 0, 0, allowHiddenRoot, acc);
                }
            } catch (Throwable ignored) {}
        }
        return assemblePalette(context, forcedDarkMode, acc);
    }

    public static KeyboardPalette fallbackPalette(Context context, Boolean forcedDarkMode) {
        return assemblePalette(context, forcedDarkMode, new SampleAccumulator());
    }

    private static int viewExtent(int layoutSize, int measuredSize) {
        return layoutSize > 0 ? layoutSize : measuredSize;
    }

    private static void walkViewHierarchy(View root, View current, int rootW, int rootH,
            boolean measured, int depth, boolean allowHiddenRoot, SampleAccumulator acc) {
        if (current == null || depth > MAX_VIEW_DEPTH || acc.visitedViews >= MAX_VISITED_VIEWS
                || RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG.equals(current.getTag())) {
            return;
        }
        if (current.getVisibility() != View.VISIBLE && (current != root || !allowHiddenRoot)) return;
        float viewAlpha = current.getAlpha();
        if (viewAlpha < (MIN_OPAQUE_ALPHA / 255f)) return;
        acc.visitedViews++;

        Integer bg = extractDrawableColor(current.getBackground(), 0);
        if (bg != null) {
            int effA = Math.round(Color.alpha(bg) * Math.min(1f, viewAlpha));
            bg = effA < MIN_OPAQUE_ALPHA ? null : ((effA << 24) | (bg & 0x00FFFFFF));
        }

        boolean saturatedBg = false;
        if (bg != null) {
            Color.colorToHSV(toOpaque(bg), acc.hsv);
            float sat = acc.hsv[1], val = acc.hsv[2];
            saturatedBg = Color.alpha(bg) >= MIN_ACCENT_ALPHA && sat >= 0.42f && val >= 0.25f;
            if (isSurfaceContainer(root, current, rootW, rootH, measured)) {
                if (acc.surfaceColor == null || (measured && depth >= acc.surfaceDepth)) {
                    acc.surfaceColor = bg;
                    acc.surfaceDepth = depth;
                }
            } else if (saturatedBg) {
                float score = sat * (0.55f + 0.45f * val);
                if (score > acc.bestAccentScore) {
                    acc.bestAccentScore = score;
                    acc.accentColor = bg;
                }
            } else if (acc.keySurfaceColor == null && sat < 0.45f) {
                acc.keySurfaceColor = bg;
            }
        }

        if (current instanceof TextView tv) {
            int textColor = tv.getCurrentTextColor();
            if (Color.alpha(textColor) >= MIN_ACCENT_ALPHA) {
                int opaqueText = toOpaque(textColor);
                if (!saturatedBg && acc.neutralForegroundColor == null) acc.neutralForegroundColor = opaqueText;
                if (acc.fallbackForegroundColor == null) acc.fallbackForegroundColor = opaqueText;
            }
        }

        if (current instanceof ViewGroup group && depth < MAX_VIEW_DEPTH) {
            for (int i = 0, n = group.getChildCount(); i < n && acc.visitedViews < MAX_VISITED_VIEWS; i++) {
                walkViewHierarchy(root, group.getChildAt(i), rootW, rootH, measured,
                        depth + 1, allowHiddenRoot, acc);
            }
        }
    }

    private static boolean isSurfaceContainer(View root, View current, int rootW, int rootH, boolean measured) {
        if (current == root) return true;
        if (measured) {
            return viewExtent(current.getWidth(), current.getMeasuredWidth()) >= Math.round(rootW * 0.65f)
                    && viewExtent(current.getHeight(), current.getMeasuredHeight()) >= Math.round(rootH * 0.18f);
        }
        return current instanceof ViewGroup group && group.getChildCount() > 0;
    }

    static Integer extractDrawableColor(Drawable drawable, int depth) {
        if (drawable == null || depth > MAX_DRAWABLE_DEPTH) return null;
        // Inspect LayerDrawable BEFORE getAlpha() because Android delegates to layer 0 (often a ripple).
        if (drawable instanceof LayerDrawable layer) {
            for (int i = layer.getNumberOfLayers() - 1; i >= 0; i--) {
                Integer c = extractDrawableColor(layer.getDrawable(i), depth + 1);
                if (c != null) return c;
            }
            return null;
        }
        int drawableAlpha = drawable.getAlpha();
        if (drawableAlpha < MIN_OPAQUE_ALPHA) return null;
        if (drawable instanceof ColorDrawable cd) {
            int c = cd.getColor();
            return Color.alpha(c) >= MIN_OPAQUE_ALPHA ? c : null;
        }
        if (drawable instanceof GradientDrawable gd) {
            ColorStateList csl = gd.getColor();
            if (csl != null) {
                Integer modulated = modulateAlpha(csl.getDefaultColor(), drawableAlpha);
                if (modulated != null) return modulated;
            }
            int[] colors = gd.getColors();
            if (colors != null) {
                for (int c : colors) {
                    Integer modulated = modulateAlpha(c, drawableAlpha);
                    if (modulated != null) return modulated;
                }
            }
            return null;
        }
        if (drawable instanceof DrawableWrapper wrapper) {
            return modulateAlpha(extractDrawableColor(wrapper.getDrawable(), depth + 1), drawableAlpha);
        }
        Drawable current = drawable.getCurrent();
        return (current != null && current != drawable)
                ? modulateAlpha(extractDrawableColor(current, depth + 1), drawableAlpha) : null;
    }

    private static KeyboardPalette assemblePalette(Context context, Boolean forcedDarkMode, SampleAccumulator acc) {
        boolean hasSampledSurface = acc.surfaceColor != null;
        boolean dark = hasSampledSurface ? isDarkColor(acc.surfaceColor)
                : (forcedDarkMode != null ? forcedDarkMode : isOsDarkMode(context));
        boolean amoled = dark && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(context);

        int surface = amoled ? Color.BLACK
                : hasSampledSurface ? toOpaque(acc.surfaceColor)
                : (dark ? DEFAULT_DARK_SURFACE : DEFAULT_LIGHT_SURFACE);

        int surfaceElevated = amoled ? DEFAULT_AMOLED_ELEVATED
                : deriveSurfaceElevated(surface, acc.keySurfaceColor, dark, hasSampledSurface);
        int border = amoled ? 0x3DFFFFFF : (dark ? 0x2EFFFFFF : 0x22000000);
        int foreground = resolveReadableForeground(
                acc.neutralForegroundColor, acc.fallbackForegroundColor, surface, dark);
        int foregroundMuted = applyAlpha(foreground, dark ? 0.72f : 0.70f);
        int accent = acc.accentColor != null ? toOpaque(acc.accentColor) : resolveSystemAccent(context);
        int onAccent = chooseHigherContrast(Color.WHITE, PURE_DARK_INK, accent);

        int badgeBg = amoled ? DEFAULT_AMOLED_BADGE_BG
                : (!hasSampledSurface && acc.keySurfaceColor == null)
                        ? (dark ? DEFAULT_DARK_BADGE_BG : DEFAULT_LIGHT_ELEVATED)
                : colorDistance(surfaceElevated, surface) >= 8 ? surfaceElevated
                : dark ? blendColor(surface, Color.WHITE, 0.14f) : blendColor(surface, Color.BLACK, 0.07f);

        int badgeFg = contrastRatio(foreground, badgeBg) >= MIN_TEXT_CONTRAST
                ? foreground : chooseHigherContrast(DEFAULT_LIGHT_TEXT, DEFAULT_DARK_TEXT, badgeBg);
        if (contrastRatio(badgeFg, badgeBg) < MIN_TEXT_CONTRAST) {
            badgeFg = chooseHigherContrast(Color.WHITE, PURE_DARK_INK, badgeBg);
        }

        return new KeyboardPalette(dark, amoled, surface, surfaceElevated, border,
                foreground, foregroundMuted, accent, onAccent, badgeBg, badgeFg);
    }

    private static int deriveSurfaceElevated(
            int surface, Integer keySurfaceColor, boolean dark, boolean hasSampledSurface) {
        if (keySurfaceColor != null) {
            int keyOpaque = toOpaque(keySurfaceColor);
            if (isDarkColor(keyOpaque) == dark && colorDistance(keyOpaque, surface) >= 8) return keyOpaque;
        }
        if (!hasSampledSurface) return dark ? DEFAULT_DARK_ELEVATED : DEFAULT_LIGHT_ELEVATED;
        if (dark) return blendColor(surface, Color.WHITE, 0.11f);
        return relativeLuminance(surface) > 0.88
                ? blendColor(surface, Color.BLACK, 0.06f) : blendColor(surface, Color.WHITE, 0.36f);
    }

    private static int resolveReadableForeground(Integer neutral, Integer fallback, int surface, boolean dark) {
        if (neutral != null && contrastRatio(neutral, surface) >= MIN_TEXT_CONTRAST) return toOpaque(neutral);
        if (fallback != null && contrastRatio(fallback, surface) >= MIN_TEXT_CONTRAST) return toOpaque(fallback);
        int preferred = dark ? DEFAULT_LIGHT_TEXT : DEFAULT_DARK_TEXT;
        return contrastRatio(preferred, surface) >= MIN_TEXT_CONTRAST
                ? preferred : chooseHigherContrast(Color.WHITE, PURE_DARK_INK, surface);
    }

    private static int chooseHigherContrast(int a, int b, int background) {
        return contrastRatio(a, background) >= contrastRatio(b, background) ? a : b;
    }

    public static boolean isDarkColor(int argb) {
        return (299 * Color.red(argb) + 587 * Color.green(argb) + 114 * Color.blue(argb)) / 1000 < 128;
    }

    public static double relativeLuminance(int color) {
        return 0.2126 * linearize(Color.red(color) / 255.0)
                + 0.7152 * linearize(Color.green(color) / 255.0)
                + 0.0722 * linearize(Color.blue(color) / 255.0);
    }

    public static double contrastRatio(int colorA, int colorB) {
        double l1 = relativeLuminance(colorA), l2 = relativeLuminance(colorB);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? (c / 12.92) : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static Integer modulateAlpha(Integer color, int alpha) {
        if (color == null) return null;
        int effA = alpha >= 255 ? Color.alpha(color) : (Color.alpha(color) * alpha) / 255;
        return effA >= MIN_OPAQUE_ALPHA ? ((effA << 24) | (color & 0x00FFFFFF)) : null;
    }

    private static int toOpaque(int color) { return 0xFF000000 | (color & 0x00FFFFFF); }

    private static int colorDistance(int c1, int c2) {
        return Math.abs(Color.red(c1) - Color.red(c2))
                + Math.abs(Color.green(c1) - Color.green(c2))
                + Math.abs(Color.blue(c1) - Color.blue(c2));
    }

    private static int applyAlpha(int color, float factor) {
        int a = Math.round(Color.alpha(color) * Math.max(0f, Math.min(1f, factor)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int blendColor(int base, int overlay, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio)), inv = 1f - t;
        return Color.argb(Color.alpha(base),
                Math.round(Color.red(base) * inv + Color.red(overlay) * t),
                Math.round(Color.green(base) * inv + Color.green(overlay) * t),
                Math.round(Color.blue(base) * inv + Color.blue(overlay) * t));
    }

    private static boolean isOsDarkMode(Context context) {
        if (context == null || context.getResources() == null) return true;
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int resolveSystemAccent(Context context) {
        if (context == null) return DEFAULT_ACCENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try { return toOpaque(context.getColor(android.R.color.system_accent1_500)); }
            catch (Throwable ignored) {}
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return toOpaque(out.data);
            }
        } catch (Throwable ignored) {}
        return DEFAULT_ACCENT;
    }
}
