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
 * Live keyboard theme palette sampler for the Rambler Floating Voice Toolbar, Circular Orb,
 * Contextual Backspace Satellite Chip, Command Feedback Pill, and GTA 5 Radial Selection Wheel.
 *
 * <p>Walks Gboard's live attached {@code InputView} subtree (depth &le; 10) to extract surface,
 * key-pill, foreground text, and saturated action-key accent colors directly from opaque or
 * semi-opaque drawables ({@link ColorDrawable}, {@link GradientDrawable}, {@link DrawableWrapper},
 * {@link LayerDrawable}). Handles Light Gboard themes on Dark OS, Dark Gboard themes on Light OS,
 * colored custom themes, AMOLED Dark Keyboard overrides, and Frosted Glass / transparent
 * drawables (gracefully falling back to OS night mode + Material You when sampled alpha &lt; 64),
 * while guaranteeing WCAG-readable foreground/onAccent/badge contrast ratios.</p>
 */
public final class RamblerKeyboardThemeSampler {
    private static final int MAX_VIEW_DEPTH = 10;
    private static final int MAX_DRAWABLE_DEPTH = 4;
    private static final int MAX_VISITED_VIEWS = 256;
    private static final int MIN_OPAQUE_ALPHA = 64;
    private static final int MIN_ACCENT_ALPHA = 128;
    private static final double MIN_TEXT_CONTRAST = 4.5;

    private static final int DEFAULT_ACCENT = 0xFF4285F4;
    private static final int DEFAULT_DARK_SURFACE = 0xFF1E2025;
    private static final int DEFAULT_DARK_ELEVATED = 0xFF2C303A;
    private static final int DEFAULT_DARK_BADGE_BG = 0xFF2B2F39;
    private static final int DEFAULT_LIGHT_SURFACE = 0xFFF4F6FA;
    private static final int DEFAULT_LIGHT_ELEVATED = 0xFFE3E8F2;
    private static final int DEFAULT_AMOLED_ELEVATED = 0xFF161922;
    private static final int DEFAULT_AMOLED_BADGE_BG = 0xFF14161B;
    private static final int DEFAULT_LIGHT_TEXT = 0xFFF1F3F6;
    private static final int DEFAULT_DARK_TEXT = 0xFF1A1D24;
    private static final int PURE_DARK_INK = 0xFF111318;

    private RamblerKeyboardThemeSampler() {
    }

    /** Immutable resolved color palette matching the active Gboard keyboard theme. */
    public static final class KeyboardPalette {
        public final boolean dark;
        public final boolean amoled;
        public final int surface;
        public final int surfaceElevated;
        public final int border;
        public final int foreground;
        public final int foregroundMuted;
        public final int accent;
        public final int onAccent;
        public final int badgeBg;
        public final int badgeFg;

        public KeyboardPalette(
                boolean dark,
                boolean amoled,
                int surface,
                int surfaceElevated,
                int border,
                int foreground,
                int foregroundMuted,
                int accent,
                int onAccent,
                int badgeBg,
                int badgeFg) {
            this.dark = dark;
            this.amoled = amoled;
            this.surface = surface;
            this.surfaceElevated = surfaceElevated;
            this.border = border;
            this.foreground = foreground;
            this.foregroundMuted = foregroundMuted;
            this.accent = accent;
            this.onAccent = onAccent;
            this.badgeBg = badgeBg;
            this.badgeFg = badgeFg;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof KeyboardPalette that)) {
                return false;
            }
            return dark == that.dark
                    && amoled == that.amoled
                    && surface == that.surface
                    && surfaceElevated == that.surfaceElevated
                    && border == that.border
                    && foreground == that.foreground
                    && foregroundMuted == that.foregroundMuted
                    && accent == that.accent
                    && onAccent == that.onAccent
                    && badgeBg == that.badgeBg
                    && badgeFg == that.badgeFg;
        }

        @Override
        public int hashCode() {
            return Objects.hash(
                    dark, amoled, surface, surfaceElevated, border,
                    foreground, foregroundMuted, accent, onAccent, badgeBg, badgeFg);
        }

        @Override
        public String toString() {
            return "KeyboardPalette{dark=" + dark
                    + ", amoled=" + amoled
                    + ", surface=#" + Integer.toHexString(surface)
                    + ", accent=#" + Integer.toHexString(accent) + '}';
        }
    }

    private static final class SampleAccumulator {
        Integer surfaceColor;
        int surfaceDepth = -1;
        Integer keySurfaceColor;
        Integer neutralForegroundColor;
        Integer fallbackForegroundColor;
        Integer accentColor;
        float bestAccentScore = 0f;
        int visitedViews = 0;
        final float[] hsv = new float[3];
    }

    /** Samples live palette from {@code inputView}, falling back to OS night mode + Material You. */
    public static KeyboardPalette sampleFromInputView(Context context, View inputView) {
        return sampleFromInputView(context, inputView, null, false);
    }

    /**
     * Samples live palette from {@code inputView}, using {@code forcedDarkMode} only when
     * {@code inputView} has no opaque/semi-opaque surface drawable to sample from.
     */
    public static KeyboardPalette sampleFromInputView(
            Context context, View inputView, Boolean forcedDarkMode) {
        return sampleFromInputView(context, inputView, forcedDarkMode, false);
    }

    static KeyboardPalette sampleFromInputView(
            Context context, View inputView, Boolean forcedDarkMode, boolean allowHiddenRoot) {
        SampleAccumulator acc = new SampleAccumulator();
        if (inputView != null) {
            try {
                boolean rootVisible = inputView.getVisibility() == View.VISIBLE || allowHiddenRoot;
                if (rootVisible && inputView.getAlpha() >= (MIN_OPAQUE_ALPHA / 255f)) {
                    int rootW = inputView.getWidth() > 0
                            ? inputView.getWidth()
                            : inputView.getMeasuredWidth();
                    int rootH = inputView.getHeight() > 0
                            ? inputView.getHeight()
                            : inputView.getMeasuredHeight();
                    boolean measured = rootW > 0 && rootH > 0;
                    walkViewHierarchy(inputView, inputView, rootW, rootH, measured, 0, allowHiddenRoot, acc);
                }
            } catch (Throwable ignored) {
                // Fall back safely to OS night mode + Material You.
            }
        }
        return assemblePalette(context, forcedDarkMode, acc);
    }

    /** Builds a clean OS night mode + AMOLED + Material You fallback palette without a live InputView. */
    public static KeyboardPalette fallbackPalette(Context context, Boolean forcedDarkMode) {
        return assemblePalette(context, forcedDarkMode, new SampleAccumulator());
    }

    private static void walkViewHierarchy(
            View root,
            View current,
            int rootW,
            int rootH,
            boolean measured,
            int depth,
            boolean allowHiddenRoot,
            SampleAccumulator acc) {
        if (current == null || depth > MAX_VIEW_DEPTH || acc.visitedViews >= MAX_VISITED_VIEWS) {
            return;
        }
        if (RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG.equals(current.getTag())) {
            return;
        }
        if (current != root && current.getVisibility() != View.VISIBLE) {
            return;
        }
        if (current == root && !allowHiddenRoot && current.getVisibility() != View.VISIBLE) {
            return;
        }
        float viewAlpha = current.getAlpha();
        if (viewAlpha < (MIN_OPAQUE_ALPHA / 255f)) {
            return;
        }
        acc.visitedViews++;

        boolean isSurfaceCandidate = isSurfaceContainer(root, current, rootW, rootH, measured);
        Integer bg = extractDrawableColor(current.getBackground(), 0);
        if (bg != null) {
            int effectiveAlpha = Math.round(Color.alpha(bg) * Math.min(1f, viewAlpha));
            if (effectiveAlpha < MIN_OPAQUE_ALPHA) {
                bg = null;
            } else {
                bg = (effectiveAlpha << 24) | (bg & 0x00FFFFFF);
            }
        }

        boolean currentHasSaturatedBg = false;
        if (bg != null) {
            int opaqueBg = toOpaque(bg);
            Color.colorToHSV(opaqueBg, acc.hsv);
            float sat = acc.hsv[1];
            float val = acc.hsv[2];
            currentHasSaturatedBg = (Color.alpha(bg) >= MIN_ACCENT_ALPHA && sat >= 0.42f && val >= 0.25f);

            if (isSurfaceCandidate) {
                if (measured) {
                    if (acc.surfaceColor == null || depth >= acc.surfaceDepth) {
                        acc.surfaceColor = bg;
                        acc.surfaceDepth = depth;
                    }
                } else if (acc.surfaceColor == null) {
                    acc.surfaceColor = bg;
                    acc.surfaceDepth = depth;
                }
            } else {
                if (currentHasSaturatedBg) {
                    float score = sat * (0.55f + 0.45f * val);
                    if (score > acc.bestAccentScore) {
                        acc.bestAccentScore = score;
                        acc.accentColor = bg;
                    }
                } else if (acc.keySurfaceColor == null && sat < 0.45f) {
                    acc.keySurfaceColor = bg;
                }
            }
        }

        if (current instanceof TextView tv) {
            int textColor = tv.getCurrentTextColor();
            if (Color.alpha(textColor) >= MIN_ACCENT_ALPHA) {
                int opaqueText = toOpaque(textColor);
                if (!currentHasSaturatedBg && acc.neutralForegroundColor == null) {
                    acc.neutralForegroundColor = opaqueText;
                }
                if (acc.fallbackForegroundColor == null) {
                    acc.fallbackForegroundColor = opaqueText;
                }
            }
        }

        if (current instanceof ViewGroup group && depth < MAX_VIEW_DEPTH) {
            int childCount = group.getChildCount();
            for (int i = 0; i < childCount && acc.visitedViews < MAX_VISITED_VIEWS; i++) {
                walkViewHierarchy(
                        root, group.getChildAt(i), rootW, rootH, measured,
                        depth + 1, allowHiddenRoot, acc);
            }
        }
    }

    private static boolean isSurfaceContainer(
            View root, View current, int rootW, int rootH, boolean measured) {
        if (current == root) {
            return true;
        }
        if (measured) {
            int w = current.getWidth() > 0 ? current.getWidth() : current.getMeasuredWidth();
            int h = current.getHeight() > 0 ? current.getHeight() : current.getMeasuredHeight();
            return w >= Math.round(rootW * 0.65f) && h >= Math.round(rootH * 0.18f);
        }
        return (current instanceof ViewGroup group) && group.getChildCount() > 0;
    }

    static Integer extractDrawableColor(Drawable drawable, int depth) {
        if (drawable == null || depth > MAX_DRAWABLE_DEPTH) {
            return null;
        }
        // Inspect LayerDrawable BEFORE checking drawable.getAlpha() because Android's
        // LayerDrawable.getAlpha() delegates to layer 0 (which may be a transparent ripple/mask
        // beneath an opaque theme background layer).
        if (drawable instanceof LayerDrawable layerDrawable) {
            for (int i = layerDrawable.getNumberOfLayers() - 1; i >= 0; i--) {
                Integer layerColor = extractDrawableColor(
                        layerDrawable.getDrawable(i), depth + 1);
                if (layerColor != null) {
                    return layerColor;
                }
            }
            return null;
        }
        int drawableAlpha = drawable.getAlpha();
        if (drawableAlpha < MIN_OPAQUE_ALPHA) {
            return null;
        }
        if (drawable instanceof ColorDrawable colorDrawable) {
            int c = colorDrawable.getColor();
            return Color.alpha(c) >= MIN_OPAQUE_ALPHA ? Integer.valueOf(c) : null;
        }
        if (drawable instanceof GradientDrawable gradientDrawable) {
            ColorStateList csl = gradientDrawable.getColor();
            if (csl != null) {
                int c = csl.getDefaultColor();
                int effA = combineAlpha(Color.alpha(c), drawableAlpha);
                if (effA >= MIN_OPAQUE_ALPHA) {
                    return Integer.valueOf((effA << 24) | (c & 0x00FFFFFF));
                }
            }
            int[] colors = gradientDrawable.getColors();
            if (colors != null) {
                for (int c : colors) {
                    int effA = combineAlpha(Color.alpha(c), drawableAlpha);
                    if (effA >= MIN_OPAQUE_ALPHA) {
                        return Integer.valueOf((effA << 24) | (c & 0x00FFFFFF));
                    }
                }
            }
            return null;
        }
        if (drawable instanceof DrawableWrapper wrapper) {
            Integer inner = extractDrawableColor(wrapper.getDrawable(), depth + 1);
            return modulateColorAlpha(inner, drawableAlpha);
        }
        Drawable current = drawable.getCurrent();
        if (current != null && current != drawable) {
            Integer inner = extractDrawableColor(current, depth + 1);
            return modulateColorAlpha(inner, drawableAlpha);
        }
        return null;
    }

    private static KeyboardPalette assemblePalette(
            Context context, Boolean forcedDarkMode, SampleAccumulator acc) {
        boolean hasSampledSurface = acc.surfaceColor != null;
        boolean dark;
        if (hasSampledSurface) {
            dark = isDarkColor(acc.surfaceColor);
        } else if (forcedDarkMode != null) {
            dark = forcedDarkMode.booleanValue();
        } else {
            dark = isOsDarkMode(context);
        }

        boolean amoled = dark && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(context);

        int surface;
        if (amoled) {
            surface = Color.BLACK;
        } else if (hasSampledSurface) {
            surface = toOpaque(acc.surfaceColor);
        } else {
            surface = dark ? DEFAULT_DARK_SURFACE : DEFAULT_LIGHT_SURFACE;
        }

        int surfaceElevated;
        if (amoled) {
            surfaceElevated = DEFAULT_AMOLED_ELEVATED;
        } else if (acc.keySurfaceColor != null) {
            int keyOpaque = toOpaque(acc.keySurfaceColor);
            if (isDarkColor(keyOpaque) == dark && colorDistance(keyOpaque, surface) >= 8) {
                surfaceElevated = keyOpaque;
            } else {
                surfaceElevated = deriveElevatedSurface(surface, dark, hasSampledSurface);
            }
        } else {
            surfaceElevated = deriveElevatedSurface(surface, dark, hasSampledSurface);
        }

        int border = amoled
                ? 0x3DFFFFFF
                : (dark ? 0x2EFFFFFF : 0x22000000);

        int foreground = resolveReadableForeground(
                acc.neutralForegroundColor, acc.fallbackForegroundColor, surface, dark);
        int foregroundMuted = applyAlpha(foreground, dark ? 0.72f : 0.70f);

        int accent = acc.accentColor != null
                ? toOpaque(acc.accentColor)
                : resolveSystemAccent(context);
        int onAccent = chooseHigherContrast(Color.WHITE, PURE_DARK_INK, accent);

        int badgeBg;
        if (amoled) {
            badgeBg = DEFAULT_AMOLED_BADGE_BG;
        } else if (!hasSampledSurface && acc.keySurfaceColor == null) {
            badgeBg = dark ? DEFAULT_DARK_BADGE_BG : DEFAULT_LIGHT_ELEVATED;
        } else if (colorDistance(surfaceElevated, surface) >= 8) {
            badgeBg = surfaceElevated;
        } else {
            badgeBg = dark
                    ? blendColor(surface, Color.WHITE, 0.14f)
                    : blendColor(surface, Color.BLACK, 0.07f);
        }

        int badgeFg = contrastRatio(foreground, badgeBg) >= MIN_TEXT_CONTRAST
                ? foreground
                : chooseHigherContrast(DEFAULT_LIGHT_TEXT, DEFAULT_DARK_TEXT, badgeBg);
        if (contrastRatio(badgeFg, badgeBg) < MIN_TEXT_CONTRAST) {
            badgeFg = chooseHigherContrast(Color.WHITE, PURE_DARK_INK, badgeBg);
        }

        return new KeyboardPalette(
                dark,
                amoled,
                surface,
                surfaceElevated,
                border,
                foreground,
                foregroundMuted,
                accent,
                onAccent,
                badgeBg,
                badgeFg);
    }

    private static int deriveElevatedSurface(int surface, boolean dark, boolean hasSampledSurface) {
        if (!hasSampledSurface) {
            return dark ? DEFAULT_DARK_ELEVATED : DEFAULT_LIGHT_ELEVATED;
        }
        if (dark) {
            return blendColor(surface, Color.WHITE, 0.11f);
        }
        return relativeLuminance(surface) > 0.88
                ? blendColor(surface, Color.BLACK, 0.06f)
                : blendColor(surface, Color.WHITE, 0.36f);
    }

    private static int resolveReadableForeground(
            Integer neutralCandidate, Integer fallbackCandidate, int surface, boolean dark) {
        if (neutralCandidate != null && contrastRatio(neutralCandidate, surface) >= MIN_TEXT_CONTRAST) {
            return toOpaque(neutralCandidate);
        }
        if (fallbackCandidate != null && contrastRatio(fallbackCandidate, surface) >= MIN_TEXT_CONTRAST) {
            return toOpaque(fallbackCandidate);
        }
        int preferred = dark ? DEFAULT_LIGHT_TEXT : DEFAULT_DARK_TEXT;
        if (contrastRatio(preferred, surface) >= MIN_TEXT_CONTRAST) {
            return preferred;
        }
        return chooseHigherContrast(Color.WHITE, PURE_DARK_INK, surface);
    }

    private static int chooseHigherContrast(int candidateA, int candidateB, int background) {
        return contrastRatio(candidateA, background) >= contrastRatio(candidateB, background)
                ? candidateA
                : candidateB;
    }

    /** Returns {@code true} if the perceived brightness of {@code argb} is dark (luma &lt; 128). */
    public static boolean isDarkColor(int argb) {
        int luma = (299 * Color.red(argb)
                + 587 * Color.green(argb)
                + 114 * Color.blue(argb)) / 1000;
        return luma < 128;
    }

    /** Computes WCAG 2.1 relative luminance in {@code [0, 1]} for the RGB channels of {@code color}. */
    public static double relativeLuminance(int color) {
        double r = linearizeChannel(Color.red(color) / 255.0);
        double g = linearizeChannel(Color.green(color) / 255.0);
        double b = linearizeChannel(Color.blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    /** Computes WCAG 2.1 contrast ratio in {@code [1, 21]} between {@code colorA} and {@code colorB}. */
    public static double contrastRatio(int colorA, int colorB) {
        double l1 = relativeLuminance(colorA);
        double l2 = relativeLuminance(colorB);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double linearizeChannel(double c) {
        return c <= 0.03928 ? (c / 12.92) : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int combineAlpha(int colorAlpha, int drawableAlpha) {
        if (drawableAlpha >= 255) {
            return colorAlpha;
        }
        return (colorAlpha * drawableAlpha) / 255;
    }

    private static Integer modulateColorAlpha(Integer color, int wrapperAlpha) {
        if (color == null) {
            return null;
        }
        if (wrapperAlpha >= 255) {
            return color;
        }
        int effA = (Color.alpha(color) * wrapperAlpha) / 255;
        return effA >= MIN_OPAQUE_ALPHA
                ? Integer.valueOf((effA << 24) | (color & 0x00FFFFFF))
                : null;
    }

    private static int toOpaque(int color) {
        return 0xFF000000 | (color & 0x00FFFFFF);
    }

    private static int colorDistance(int c1, int c2) {
        return Math.abs(Color.red(c1) - Color.red(c2))
                + Math.abs(Color.green(c1) - Color.green(c2))
                + Math.abs(Color.blue(c1) - Color.blue(c2));
    }

    private static int applyAlpha(int color, float factor) {
        float clamped = Math.max(0f, Math.min(1f, factor));
        int a = Math.round(Color.alpha(color) * clamped);
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int blendColor(int base, int overlay, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio));
        int a = Color.alpha(base);
        int r = Math.round(Color.red(base) * (1f - t) + Color.red(overlay) * t);
        int g = Math.round(Color.green(base) * (1f - t) + Color.green(overlay) * t);
        int b = Math.round(Color.blue(base) * (1f - t) + Color.blue(overlay) * t);
        return Color.argb(a, r, g, b);
    }

    private static boolean isOsDarkMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int resolveSystemAccent(Context context) {
        if (context == null) {
            return DEFAULT_ACCENT;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return toOpaque(context.getColor(android.R.color.system_accent1_500));
            } catch (Throwable ignored) {
                // Fall back to theme attribute.
            }
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return toOpaque(out.data);
            }
        } catch (Throwable ignored) {
            // Fall back to default accent.
        }
        return DEFAULT_ACCENT;
    }
}
