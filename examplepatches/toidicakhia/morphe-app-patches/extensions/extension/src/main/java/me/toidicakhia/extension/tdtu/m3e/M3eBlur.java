package me.toidicakhia.extension.tdtu.m3e;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.util.Locale;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;

/**
 * Pure-Android blur and frosted-glass configuration engine for Material 3 Expressive surfaces.
 * Resolves immutable {@link BlurSpec} presets without touching Android color/text APIs so preset
 * logic stays JVM-testable, and isolates all API 31+ blur calls inside {@link Api31Blur}.
 */
@SuppressWarnings("unused")
public final class M3eBlur {

    public static final String LEVEL_OFF = "off";
    public static final String LEVEL_SUBTLE = "subtle";
    public static final String LEVEL_MEDIUM = "medium";
    public static final String LEVEL_STRONG = "strong";

    public static final class BlurSpec {
        public final String level;
        public final float renderRadiusDp;
        public final float windowBlurRadiusDp;
        public final int glassAlphaDark;
        public final int glassAlphaLight;
        public final int scrimAlphaDark;
        public final int scrimAlphaLight;
        public final int rimAlphaDark;
        public final int rimAlphaLight;
        public final float backdropRadiusDp;
        public final int backdropTintAlphaDark;
        public final int backdropTintAlphaLight;

        BlurSpec(
                String level,
                float renderRadiusDp,
                float windowBlurRadiusDp,
                int glassAlphaDark,
                int glassAlphaLight,
                int scrimAlphaDark,
                int scrimAlphaLight,
                int rimAlphaDark,
                int rimAlphaLight,
                float backdropRadiusDp,
                int backdropTintAlphaDark,
                int backdropTintAlphaLight
        ) {
            this.level = level;
            this.renderRadiusDp = renderRadiusDp;
            this.windowBlurRadiusDp = windowBlurRadiusDp;
            this.glassAlphaDark = glassAlphaDark;
            this.glassAlphaLight = glassAlphaLight;
            this.scrimAlphaDark = scrimAlphaDark;
            this.scrimAlphaLight = scrimAlphaLight;
            this.rimAlphaDark = rimAlphaDark;
            this.rimAlphaLight = rimAlphaLight;
            this.backdropRadiusDp = backdropRadiusDp;
            this.backdropTintAlphaDark = backdropTintAlphaDark;
            this.backdropTintAlphaLight = backdropTintAlphaLight;
        }
    }

    private static final BlurSpec SPEC_OFF = new BlurSpec(
            LEVEL_OFF, 0f, 0f, 255, 255, 170, 120, 0, 0, 0f, 255, 255);
    private static final BlurSpec SPEC_SUBTLE = new BlurSpec(
            LEVEL_SUBTLE, 10f, 16f, 228, 232, 128, 88, 72, 64, 12f, 184, 196);
    private static final BlurSpec SPEC_MEDIUM = new BlurSpec(
            LEVEL_MEDIUM, 18f, 28f, 204, 214, 104, 72, 60, 52, 22f, 160, 174);
    private static final BlurSpec SPEC_STRONG = new BlurSpec(
            LEVEL_STRONG, 28f, 44f, 182, 194, 84, 58, 48, 44, 34f, 136, 152);

    private static final class CachedLevel {
        final String raw;
        final BlurSpec spec;

        CachedLevel(String raw, BlurSpec spec) {
            this.raw = raw;
            this.spec = spec;
        }
    }

    private static volatile CachedLevel lastCache;

    private M3eBlur() {
    }

    public static BlurSpec resolveSpec(String level) {
        if (level == null) {
            return SPEC_MEDIUM;
        }
        CachedLevel cached = lastCache;
        if (cached != null && (cached.raw == level || cached.raw.equals(level))) {
            return cached.spec;
        }
        String normalized = level.trim().toLowerCase(Locale.US);
        BlurSpec spec;
        switch (normalized) {
            case LEVEL_OFF:
                spec = SPEC_OFF;
                break;
            case LEVEL_SUBTLE:
                spec = SPEC_SUBTLE;
                break;
            case LEVEL_STRONG:
                spec = SPEC_STRONG;
                break;
            case LEVEL_MEDIUM:
            default:
                spec = SPEC_MEDIUM;
                break;
        }
        lastCache = new CachedLevel(level, spec);
        return spec;
    }

    public static BlurSpec currentSpec() {
        return resolveSpec(TdtuRuntimeConfig.m3eBlurLevel);
    }

    public static boolean isEnabled() {
        return !LEVEL_OFF.equals(currentSpec().level);
    }

    public static float computeBackdropDownscale(float radiusPx) {
        if (radiusPx <= 0f) {
            return 1f;
        }
        if (radiusPx >= 16f) {
            return 4f;
        }
        if (radiusPx >= 8f) {
            return 2f;
        }
        return 1f;
    }

    public static int computeBackdropPaddingPx(float radiusPx) {
        if (radiusPx <= 0f) {
            return 0;
        }
        return Math.min(144, Math.max(4, Math.round(radiusPx)));
    }

    public static boolean shouldRecaptureBackdrop(
            long lastGen,
            long curGen,
            int lastX,
            int curX,
            int lastY,
            int curY,
            int lastW,
            int curW,
            int lastH,
            int curH,
            String lastLevel,
            String curLevel,
            int lastBg,
            int curBg
    ) {
        if (lastGen != curGen
                || lastX != curX
                || lastY != curY
                || lastW != curW
                || lastH != curH
                || lastBg != curBg) {
            return true;
        }
        return lastLevel == null ? curLevel != null : !lastLevel.equals(curLevel);
    }

    /**
     * FrameLayout container that increments a monotonic generation counter whenever its subtree
     * invalidates, scrolls, or re-layouts so sibling {@link M3eBackdropBlurView} instances can
     * re-capture only when backdrop pixels actually changed.
     */
    public static class BackdropSourceLayout extends FrameLayout {
        private long generation = 1L;

        public BackdropSourceLayout(Context context) {
            super(context);
        }

        public BackdropSourceLayout(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public BackdropSourceLayout(Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        public long getBackdropGeneration() {
            return generation;
        }

        public void bumpBackdropGeneration() {
            generation++;
        }

        @Override
        public void invalidate() {
            bumpBackdropGeneration();
            super.invalidate();
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (changed) {
                bumpBackdropGeneration();
            }
        }

        @Override
        @SuppressWarnings("deprecation")
        public android.view.ViewParent invalidateChildInParent(int[] location, Rect dirty) {
            bumpBackdropGeneration();
            return super.invalidateChildInParent(location, dirty);
        }

        @Override
        public void onDescendantInvalidated(View child, View target) {
            bumpBackdropGeneration();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                super.onDescendantInvalidated(child, target);
            }
        }
    }

    public static void applyViewBlur(View target, Context ctx, boolean enable) {
        if (target == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        try {
            BlurSpec spec = currentSpec();
            float radiusPx = (enable && !LEVEL_OFF.equals(spec.level) && spec.renderRadiusDp > 0f)
                    ? dpF(ctx != null ? ctx : target.getContext(), spec.renderRadiusDp)
                    : 0f;
            Api31Blur.setBlur(target, radiusPx);
        } catch (Throwable ignored) {
        }
    }

    public static void applySheetWindowBlur(Window window, Context ctx, int scrimColor) {
        if (window == null) {
            return;
        }
        try {
            float dimAmount = ((scrimColor >>> 24) & 0xFF) / 255f;
            WindowManager.LayoutParams params = window.getAttributes();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isEnabled()) {
                Context resolvedCtx = ctx != null ? ctx : window.getContext();
                if (Api31Blur.isCrossWindowBlurEnabled(resolvedCtx)) {
                    BlurSpec spec = currentSpec();
                    int blurPx = Math.max(0, Math.round(dpF(resolvedCtx, spec.windowBlurRadiusDp)));
                    int bgBlurPx = Math.max(0, Math.round(dpF(resolvedCtx, spec.windowBlurRadiusDp)));
                    Api31Blur.applyWindowBlur(window, params, blurPx, bgBlurPx,
                            Math.max(0.18f, dimAmount * 0.62f));
                    return;
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Api31Blur.clearWindowBlur(window, params, dimAmount);
            } else if (params != null) {
                params.dimAmount = dimAmount;
                window.setAttributes(params);
            }
        } catch (Throwable ignored) {
        }
    }

    public static GradientDrawable createGlassBackground(
            Context ctx,
            M3eColorScheme scheme,
            int baseColor,
            float radiusDp,
            boolean withRim
    ) {
        BlurSpec spec = currentSpec();
        boolean isDark = scheme != null && scheme.isDark;
        int alpha = isDark ? spec.glassAlphaDark : spec.glassAlphaLight;
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(M3eColorScheme.withAlpha(baseColor, alpha));
        gd.setCornerRadius(dpF(ctx, radiusDp));
        applyGlassRim(gd, ctx, scheme, spec, withRim);
        return gd;
    }

    public static Drawable createAsymmetricGlassBackground(
            Context ctx,
            M3eColorScheme scheme,
            int baseColor,
            float tl,
            float tr,
            float br,
            float bl
    ) {
        BlurSpec spec = currentSpec();
        boolean isDark = scheme != null && scheme.isDark;
        int alpha = isDark ? spec.glassAlphaDark : spec.glassAlphaLight;
        float[] radii = M3eShapes.asymmetricRadii(ctx, tl, tr, br, bl);
        GradientDrawable fill = new GradientDrawable();
        fill.setShape(GradientDrawable.RECTANGLE);
        fill.setColor(M3eColorScheme.withAlpha(baseColor, alpha));
        fill.setCornerRadii(radii);

        boolean flushBottom = br == 0f && bl == 0f;
        if (!flushBottom || scheme == null || LEVEL_OFF.equals(spec.level)) {
            applyGlassRim(fill, ctx, scheme, spec, true);
            return fill;
        }
        int strokePx = Math.max(1, Math.round(dpF(ctx, 0.75f)));
        int rimBase = isDark ? 0xFFFFFFFF : scheme.outlineVariant;
        int rimAlpha = isDark ? spec.rimAlphaDark : spec.rimAlphaLight;
        if (rimAlpha <= 0) {
            return fill;
        }
        GradientDrawable rim = new GradientDrawable();
        rim.setShape(GradientDrawable.RECTANGLE);
        rim.setColor(0x00000000);
        rim.setCornerRadii(radii);
        rim.setStroke(strokePx, M3eColorScheme.withAlpha(rimBase, rimAlpha));
        LayerDrawable layer = new LayerDrawable(new Drawable[]{fill, rim});
        layer.setLayerInset(1, -strokePx, 0, -strokePx, -strokePx);
        return layer;
    }

    private static void applyGlassRim(
            GradientDrawable gd,
            Context ctx,
            M3eColorScheme scheme,
            BlurSpec spec,
            boolean withRim
    ) {
        if (!withRim || scheme == null || LEVEL_OFF.equals(spec.level)) {
            return;
        }
        int strokePx = Math.max(1, Math.round(dpF(ctx, 0.75f)));
        int rimBase = scheme.isDark ? 0xFFFFFFFF : scheme.outlineVariant;
        int rimAlpha = scheme.isDark ? spec.rimAlphaDark : spec.rimAlphaLight;
        if (rimAlpha > 0) {
            gd.setStroke(strokePx, M3eColorScheme.withAlpha(rimBase, rimAlpha));
        }
    }

    private static float dpF(Context ctx, float dp) {
        float density = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        return dp * density;
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static final class Api31Blur {
        private Api31Blur() {
        }

        static void setBlur(View target, float radiusPx) {
            if (radiusPx > 0f) {
                target.setRenderEffect(
                        RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP));
            } else {
                target.setRenderEffect(null);
            }
        }

        static boolean isCrossWindowBlurEnabled(Context ctx) {
            if (ctx == null) {
                return false;
            }
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            return wm != null && wm.isCrossWindowBlurEnabled();
        }

        static void applyWindowBlur(
                Window window,
                WindowManager.LayoutParams params,
                int blurBehindPx,
                int bgBlurPx,
                float dimAmount
        ) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            if (params != null) {
                params.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                params.setBlurBehindRadius(blurBehindPx);
                params.dimAmount = dimAmount;
                window.setAttributes(params);
            }
        }

        static void clearWindowBlur(
                Window window,
                WindowManager.LayoutParams params,
                float dimAmount
        ) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            if (params != null) {
                params.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                params.setBlurBehindRadius(0);
                params.dimAmount = dimAmount;
                window.setAttributes(params);
            }
            window.setBackgroundBlurRadius(0);
        }
    }
}
