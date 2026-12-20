package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Objects;

/** Live keyboard theme palette sampler for Rambler overlays (Toolbar, Orb, Chips, Pill, and Wheel). */
public final class RamblerKeyboardThemeSampler {
    private static final int MAX_VIEW_DEPTH = 10, MAX_DRAWABLE_DEPTH = 4, MAX_VISITED_VIEWS = 256;
    private static final int MIN_OPAQUE_ALPHA = 64, MIN_ACCENT_ALPHA = 128;
    private static final double MIN_TEXT_CONTRAST = 4.5;
    private static final int PURE_DARK_INK = 0xFF111318, DEFAULT_DARK_SURFACE = 0xFF1E2025,
            DEFAULT_DARK_ELEVATED = 0xFF2C303A, DEFAULT_DARK_BADGE_BG = 0xFF2B2F39,
            DEFAULT_LIGHT_SURFACE = 0xFFF4F6FA, DEFAULT_LIGHT_ELEVATED = 0xFFE3E8F2,
            DEFAULT_AMOLED_ELEVATED = 0xFF161922, DEFAULT_AMOLED_BADGE_BG = 0xFF14161B,
            DEFAULT_LIGHT_TEXT = 0xFFF1F3F6, DEFAULT_DARK_TEXT = 0xFF1A1D24;

    private RamblerKeyboardThemeSampler() {}

    /** Immutable resolved color palette matching the active Gboard keyboard theme. */
    public static final class KeyboardPalette {
        public final boolean dark, amoled;
        public final int surface, surfaceElevated, border, foreground, foregroundMuted, accent, onAccent, badgeBg, badgeFg;

        public KeyboardPalette(boolean dark, boolean amoled, int surface, int surfaceElevated, int border,
                int foreground, int foregroundMuted, int accent, int onAccent, int badgeBg, int badgeFg) {
            this.dark = dark; this.amoled = amoled; this.surface = surface; this.surfaceElevated = surfaceElevated;
            this.border = border; this.foreground = foreground; this.foregroundMuted = foregroundMuted;
            this.accent = accent; this.onAccent = onAccent; this.badgeBg = badgeBg; this.badgeFg = badgeFg;
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof KeyboardPalette t)) return false;
            return dark == t.dark && amoled == t.amoled && surface == t.surface && surfaceElevated == t.surfaceElevated
                    && border == t.border && foreground == t.foreground && foregroundMuted == t.foregroundMuted
                    && accent == t.accent && onAccent == t.onAccent && badgeBg == t.badgeBg && badgeFg == t.badgeFg;
        }
        @Override public int hashCode() { return Objects.hash(dark, amoled, surface, surfaceElevated, border, foreground, foregroundMuted, accent, onAccent, badgeBg, badgeFg); }
        @Override public String toString() { return "KeyboardPalette{dark=" + dark + ", amoled=" + amoled + ", surface=#" + Integer.toHexString(surface) + ", accent=#" + Integer.toHexString(accent) + '}'; }
    }

    private static final class SampleAccumulator {
        Integer surfaceColor, keySurfaceColor, neutralForegroundColor, fallbackForegroundColor, accentColor;
        int surfaceDepth = -1, visitedViews;
        float bestAccentScore;
        final float[] hsv = new float[3];
    }

    public static KeyboardPalette sampleFromInputView(Context ctx, View v) { return sampleFromInputView(ctx, v, null, false); }
    public static KeyboardPalette sampleFromInputView(Context ctx, View v, Boolean d) { return sampleFromInputView(ctx, v, d, false); }
    public static KeyboardPalette fallbackPalette(Context ctx, Boolean forcedDarkMode) { return assemblePalette(ctx, forcedDarkMode, new SampleAccumulator()); }

    static KeyboardPalette sampleFromInputView(Context context, View inputView, Boolean forcedDarkMode, boolean allowHiddenRoot) {
        SampleAccumulator acc = new SampleAccumulator();
        if (inputView != null) try {
            if ((inputView.getVisibility() == View.VISIBLE || allowHiddenRoot) && inputView.getAlpha() >= (MIN_OPAQUE_ALPHA / 255f)) {
                int rw = viewExtent(inputView.getWidth(), inputView.getMeasuredWidth()), rh = viewExtent(inputView.getHeight(), inputView.getMeasuredHeight());
                walkViewHierarchy(inputView, inputView, rw, rh, rw > 0 && rh > 0, 0, allowHiddenRoot, acc);
            }
        } catch (Throwable ignored) {}
        return assemblePalette(context, forcedDarkMode, acc);
    }

    private static int viewExtent(int a, int m) { return a > 0 ? a : m; }

    private static void walkViewHierarchy(View root, View cur, int rootW, int rootH, boolean measured, int depth, boolean allowHiddenRoot, SampleAccumulator acc) {
        if (cur == null || depth > MAX_VIEW_DEPTH || acc.visitedViews >= MAX_VISITED_VIEWS
                || RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG.equals(cur.getTag())
                || (cur.getVisibility() != View.VISIBLE && (cur != root || !allowHiddenRoot))) return;
        float viewAlpha = cur.getAlpha();
        if (viewAlpha < (MIN_OPAQUE_ALPHA / 255f)) return;
        acc.visitedViews++;

        Integer bg = extractDrawableColor(cur.getBackground(), 0);
        if (bg != null) {
            int effA = Math.round(Color.alpha(bg) * Math.min(1f, viewAlpha));
            bg = effA < MIN_OPAQUE_ALPHA ? null : ((effA << 24) | (bg & 0x00FFFFFF));
        }
        boolean saturatedBg = false;
        if (bg != null) {
            Color.colorToHSV(toOpaque(bg), acc.hsv);
            float sat = acc.hsv[1], val = acc.hsv[2];
            saturatedBg = Color.alpha(bg) >= MIN_ACCENT_ALPHA && sat >= 0.42f && val >= 0.25f;
            boolean isSurface = cur == root || (measured ? (viewExtent(cur.getWidth(), cur.getMeasuredWidth()) >= Math.round(rootW * 0.65f)
                    && viewExtent(cur.getHeight(), cur.getMeasuredHeight()) >= Math.round(rootH * 0.18f)) : (cur instanceof ViewGroup g && g.getChildCount() > 0));
            if (isSurface) {
                if (acc.surfaceColor == null || (measured && depth >= acc.surfaceDepth)) { acc.surfaceColor = bg; acc.surfaceDepth = depth; }
            } else if (saturatedBg) {
                float score = sat * (0.55f + 0.45f * val);
                if (score > acc.bestAccentScore) { acc.bestAccentScore = score; acc.accentColor = bg; }
            } else if (acc.keySurfaceColor == null && sat < 0.45f) acc.keySurfaceColor = bg;
        }
        if (cur instanceof TextView tv && Color.alpha(tv.getCurrentTextColor()) >= MIN_ACCENT_ALPHA) {
            int opaque = toOpaque(tv.getCurrentTextColor());
            if (!saturatedBg && acc.neutralForegroundColor == null) acc.neutralForegroundColor = opaque;
            if (acc.fallbackForegroundColor == null) acc.fallbackForegroundColor = opaque;
        }
        if (cur instanceof ViewGroup group && depth < MAX_VIEW_DEPTH) {
            for (int i = 0, n = group.getChildCount(); i < n && acc.visitedViews < MAX_VISITED_VIEWS; i++) {
                walkViewHierarchy(root, group.getChildAt(i), rootW, rootH, measured, depth + 1, allowHiddenRoot, acc);
            }
        }
    }

    static Integer extractDrawableColor(Drawable d, int depth) {
        if (d == null || depth > MAX_DRAWABLE_DEPTH) return null;
        if (d instanceof LayerDrawable layer) {
            for (int i = layer.getNumberOfLayers() - 1; i >= 0; i--) {
                Integer c = extractDrawableColor(layer.getDrawable(i), depth + 1);
                if (c != null) return c;
            }
            return null;
        }
        int alpha = d.getAlpha();
        if (alpha < MIN_OPAQUE_ALPHA) return null;
        if (d instanceof ColorDrawable cd) return Color.alpha(cd.getColor()) >= MIN_OPAQUE_ALPHA ? cd.getColor() : null;
        if (d instanceof GradientDrawable gd) {
            ColorStateList csl = gd.getColor();
            if (csl != null) { Integer m = modulateAlpha(csl.getDefaultColor(), alpha); if (m != null) return m; }
            int[] colors = gd.getColors();
            if (colors != null) for (int c : colors) { Integer m = modulateAlpha(c, alpha); if (m != null) return m; }
            return null;
        }
        if (d instanceof DrawableWrapper wrapper) return modulateAlpha(extractDrawableColor(wrapper.getDrawable(), depth + 1), alpha);
        Drawable cur = d.getCurrent();
        return (cur != null && cur != d) ? modulateAlpha(extractDrawableColor(cur, depth + 1), alpha) : null;
    }

    private static KeyboardPalette assemblePalette(Context ctx, Boolean forcedDark, SampleAccumulator acc) {
        boolean hasSurface = acc.surfaceColor != null;
        boolean dark = hasSurface ? isDarkColor(acc.surfaceColor) : (forcedDark != null ? forcedDark : RamblerWaveformPrimitives.isDarkMode(ctx));
        boolean amoled = dark && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
        int surface = amoled ? Color.BLACK : hasSurface ? toOpaque(acc.surfaceColor) : (dark ? DEFAULT_DARK_SURFACE : DEFAULT_LIGHT_SURFACE);
        int elevated = amoled ? DEFAULT_AMOLED_ELEVATED : deriveSurfaceElevated(surface, acc.keySurfaceColor, dark, hasSurface);
        int border = amoled ? 0x3DFFFFFF : (dark ? 0x2EFFFFFF : 0x22000000);
        int fg = resolveReadableForeground(acc.neutralForegroundColor, acc.fallbackForegroundColor, surface, dark);
        int fgMuted = RamblerWaveformPrimitives.applyAlpha(fg, dark ? 0.72f : 0.70f);
        int accent = acc.accentColor != null ? toOpaque(acc.accentColor) : toOpaque(RamblerWaveformPrimitives.resolveThemeAccent(ctx));
        int onAccent = chooseHigherContrast(Color.WHITE, PURE_DARK_INK, accent);
        int badgeBg = amoled ? DEFAULT_AMOLED_BADGE_BG : (!hasSurface && acc.keySurfaceColor == null)
                ? (dark ? DEFAULT_DARK_BADGE_BG : DEFAULT_LIGHT_ELEVATED)
                : colorDistance(elevated, surface) >= 8 ? elevated : RamblerWaveformPrimitives.blendColor(surface, dark ? Color.WHITE : Color.BLACK, dark ? 0.14f : 0.07f);
        int badgeFg = contrastRatio(fg, badgeBg) >= MIN_TEXT_CONTRAST ? fg : chooseHigherContrast(DEFAULT_LIGHT_TEXT, DEFAULT_DARK_TEXT, badgeBg);
        if (contrastRatio(badgeFg, badgeBg) < MIN_TEXT_CONTRAST) badgeFg = chooseHigherContrast(Color.WHITE, PURE_DARK_INK, badgeBg);
        return new KeyboardPalette(dark, amoled, surface, elevated, border, fg, fgMuted, accent, onAccent, badgeBg, badgeFg);
    }

    private static int deriveSurfaceElevated(int surface, Integer keyColor, boolean dark, boolean hasSurface) {
        if (keyColor != null) { int op = toOpaque(keyColor); if (isDarkColor(op) == dark && colorDistance(op, surface) >= 8) return op; }
        if (!hasSurface) return dark ? DEFAULT_DARK_ELEVATED : DEFAULT_LIGHT_ELEVATED;
        if (dark) return RamblerWaveformPrimitives.blendColor(surface, Color.WHITE, 0.11f);
        return relativeLuminance(surface) > 0.88 ? RamblerWaveformPrimitives.blendColor(surface, Color.BLACK, 0.06f) : RamblerWaveformPrimitives.blendColor(surface, Color.WHITE, 0.36f);
    }

    private static int resolveReadableForeground(Integer neutral, Integer fallback, int surface, boolean dark) {
        if (neutral != null && contrastRatio(neutral, surface) >= MIN_TEXT_CONTRAST) return toOpaque(neutral);
        if (fallback != null && contrastRatio(fallback, surface) >= MIN_TEXT_CONTRAST) return toOpaque(fallback);
        int preferred = dark ? DEFAULT_LIGHT_TEXT : DEFAULT_DARK_TEXT;
        return contrastRatio(preferred, surface) >= MIN_TEXT_CONTRAST ? preferred : chooseHigherContrast(Color.WHITE, PURE_DARK_INK, surface);
    }

    private static int chooseHigherContrast(int a, int b, int bg) { return contrastRatio(a, bg) >= contrastRatio(b, bg) ? a : b; }
    public static boolean isDarkColor(int argb) { return (299 * Color.red(argb) + 587 * Color.green(argb) + 114 * Color.blue(argb)) / 1000 < 128; }
    public static double relativeLuminance(int c) { return 0.2126 * lin(Color.red(c) / 255.0) + 0.7152 * lin(Color.green(c) / 255.0) + 0.0722 * lin(Color.blue(c) / 255.0); }
    public static double contrastRatio(int a, int b) { double l1 = relativeLuminance(a), l2 = relativeLuminance(b); return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05); }
    private static double lin(double c) { return c <= 0.03928 ? (c / 12.92) : Math.pow((c + 0.055) / 1.055, 2.4); }
    private static Integer modulateAlpha(Integer c, int alpha) {
        if (c == null) return null;
        int effA = alpha >= 255 ? Color.alpha(c) : (Color.alpha(c) * alpha) / 255;
        return effA >= MIN_OPAQUE_ALPHA ? ((effA << 24) | (c & 0x00FFFFFF)) : null;
    }
    private static int toOpaque(int color) { return 0xFF000000 | (color & 0x00FFFFFF); }
    private static int colorDistance(int c1, int c2) { return Math.abs(Color.red(c1) - Color.red(c2)) + Math.abs(Color.green(c1) - Color.green(c2)) + Math.abs(Color.blue(c1) - Color.blue(c2)); }
}
